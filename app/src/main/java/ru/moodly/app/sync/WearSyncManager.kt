package ru.moodly.app.sync

import android.content.Context
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataItem
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import ru.moodly.app.data.MoodEntry
import ru.moodly.app.data.MoodRepository
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max

/**
 * Phone side of the free Wearable Data Layer sync.
 *
 * The phone is the source of truth for the full history. It publishes a compact
 * snapshot whenever local data changes and listens for one-item-per-entry writes
 * from the watch. No cloud or paid backend is involved.
 */
class WearSyncManager(
    context: Context,
    private val repository: MoodRepository,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext
    private val dataClient = Wearable.getDataClient(appContext)
    private val messageClient = Wearable.getMessageClient(appContext)
    private val started = AtomicBoolean(false)

    private val dataListener = DataClient.OnDataChangedListener { events ->
        events.forEach { event ->
            if (event.type == DataEvent.TYPE_CHANGED &&
                event.dataItem.uri.path?.startsWith(PATH_WATCH_ENTRY_PREFIX) == true
            ) {
                applyWatchEntry(event.dataItem)
            }
        }
    }

    private val messageListener = MessageClient.OnMessageReceivedListener { event ->
        if (event.path == PATH_REQUEST_SYNC) {
            publishEntries(repository.entries.value)
        }
    }

    fun start() {
        if (!started.compareAndSet(false, true)) return

        dataClient.addListener(dataListener)
        messageClient.addListener(messageListener)

        // StateFlow emits the current value immediately; this sends an initial snapshot
        // and keeps the watch up to date after every local change.
        scope.launch {
            repository.entries.collect { entries -> publishEntries(entries) }
        }

        // Data Items written while the phone app was not running are not replayed as
        // listener events, so process any pending watch entries once on startup.
        dataClient.getDataItems().addOnSuccessListener { items ->
            items.forEach { item ->
                if (item.uri.path?.startsWith(PATH_WATCH_ENTRY_PREFIX) == true) {
                    applyWatchEntry(item)
                }
            }
        }
    }

    fun stop() {
        if (!started.compareAndSet(true, false)) return
        dataClient.removeListener(dataListener)
        messageClient.removeListener(messageListener)
    }

    private fun publishEntries(entries: List<MoodEntry>) {
        // Keep the payload well below the 100 KB Data Layer limit. The watch only
        // needs recent history, while the phone keeps the complete list locally.
        var snapshot = entries
            .sortedWith(
                compareBy<MoodEntry> { it.date }
                    .thenBy { it.time }
                    .thenBy { it.createdAt }
            )
            .takeLast(MAX_SNAPSHOT_ENTRIES)
            .map { entry ->
                if (entry.note.length > MAX_NOTE_CHARS) {
                    entry.copy(note = entry.note.take(MAX_NOTE_CHARS))
                } else {
                    entry
                }
            }
        var payload = PhoneMoodJson.entriesToJson(snapshot)
            .toByteArray(Charsets.UTF_8)

        // A long note can still make a snapshot too large. Drop the oldest days
        // until it fits; mood history is more useful than a giant note on a watch.
        while (payload.size > MAX_PAYLOAD_BYTES && snapshot.size > 1) {
            snapshot = snapshot.drop(1)
            payload = PhoneMoodJson.entriesToJson(snapshot)
                .toByteArray(Charsets.UTF_8)
        }

        val request = PutDataMapRequest.create(PATH_ENTRIES)
            .apply {
                dataMap.putByteArray("payload", payload)
                dataMap.putLong("updatedAt", System.currentTimeMillis())
            }
            .asPutDataRequest()
            .setUrgent()

        dataClient.putDataItem(request)
    }

    private fun applyWatchEntry(item: DataItem) {
        val payload = DataMapItem.fromDataItem(item)
            .dataMap
            .getByteArray("payload")
            ?: return
        val remote = runCatching {
            PhoneMoodJson.parseEntry(payload.toString(Charsets.UTF_8))
        }.getOrNull() ?: return

        val local = repository.entryById(remote.id)
        val merged = if (local == null) {
            remote
        } else if (remote.createdAt >= local.createdAt) {
            remote.copy(
                emotions = remote.emotions.ifEmpty { local.emotions },
                reasons = remote.reasons.ifEmpty { local.reasons },
                note = remote.note.ifBlank { local.note },
                createdAt = max(remote.createdAt, local.createdAt)
            )
        } else {
            local.copy(
                emotions = local.emotions.ifEmpty { remote.emotions },
                reasons = local.reasons.ifEmpty { remote.reasons },
                note = local.note.ifBlank { remote.note }
            )
        }

        repository.upsert(merged)

        // Deleting the item acknowledges it and keeps the Data Layer store clean.
        dataClient.deleteDataItems(item.uri)
    }

    companion object {
        const val PATH_ENTRIES = "/moodly/entries"
        const val PATH_WATCH_ENTRY_PREFIX = "/moodly/watch-entry/"
        const val PATH_REQUEST_SYNC = "/moodly/request-sync"
        private const val MAX_SNAPSHOT_ENTRIES = 120
        private const val MAX_NOTE_CHARS = 2_000
        private const val MAX_PAYLOAD_BYTES = 90_000
    }
}
