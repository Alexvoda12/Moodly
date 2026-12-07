package ru.moodly.wear.sync

import android.content.Context
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataItem
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.moodly.wear.data.MoodEntry
import ru.moodly.wear.data.MoodJson
import ru.moodly.wear.data.WearMoodRepository
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Free phone <-> watch sync through the Wearable Data Layer.
 *
 * Phone -> watch: one snapshot at /moodly/entries.
 * Watch -> phone: one item per entry at /moodly/watch-entry/<createdAt>.
 * The phone deletes each watch item after applying it, which doubles as an ack.
 *
 * No server, account or paid service is involved. The phone and watch apps must use
 * the same applicationId and signing key, which they do in this project.
 */
class WearSyncManager(
    context: Context,
    private val repository: WearMoodRepository
) {
    private val appContext = context.applicationContext
    private val dataClient = Wearable.getDataClient(appContext)
    private val messageClient = Wearable.getMessageClient(appContext)
    private val nodeClient = Wearable.getNodeClient(appContext)
    private val started = AtomicBoolean(false)

    private val _phoneConnected = MutableStateFlow(false)
    val phoneConnected: StateFlow<Boolean> = _phoneConnected.asStateFlow()

    private val _lastSync = MutableStateFlow(0L)
    val lastSync: StateFlow<Long> = _lastSync.asStateFlow()

    private val dataListener = DataClient.OnDataChangedListener { events ->
        events.forEach { event ->
            if (event.type == DataEvent.TYPE_CHANGED &&
                event.dataItem.uri.path == PATH_ENTRIES
            ) {
                handleSnapshot(event.dataItem)
            }
        }
    }

    private val messageListener = MessageClient.OnMessageReceivedListener { event ->
        if (event.path == PATH_ENTRIES && event.data.isNotEmpty()) {
            handleSnapshotPayload(event.data)
        }
    }

    fun start() {
        if (!started.compareAndSet(false, true)) return
        dataClient.addListener(dataListener)
            .addOnSuccessListener { readCachedSnapshot() }
        messageClient.addListener(messageListener)
        refreshConnection()
        requestSync()
    }

    fun stop() {
        if (!started.compareAndSet(true, false)) return
        dataClient.removeListener(dataListener)
        messageClient.removeListener(messageListener)
    }

    /**
     * Asks every connected node (the phone) for a fresh snapshot. Safe to call from a
     * button; it also updates the "phone nearby" indicator.
     */
    fun requestSync() {
        nodeClient.connectedNodes
            .addOnSuccessListener { nodes ->
                _phoneConnected.value = nodes.isNotEmpty()
                nodes.forEach { node ->
                    messageClient.sendMessage(
                        node.id,
                        PATH_REQUEST_SYNC,
                        ByteArray(0)
                    ).addOnFailureListener { _phoneConnected.value = false }
                }
            }
            .addOnFailureListener { _phoneConnected.value = false }
    }

    fun refreshConnection() {
        nodeClient.connectedNodes
            .addOnSuccessListener { nodes -> _phoneConnected.value = nodes.isNotEmpty() }
            .addOnFailureListener { _phoneConnected.value = false }
    }

    fun publishEntry(entry: MoodEntry) {
        val request = PutDataMapRequest
            .create(PATH_WATCH_ENTRY_PREFIX + entry.createdAt)
            .apply {
                dataMap.putByteArray(
                    "payload",
                    MoodJson.entryToJson(entry).toString().toByteArray(Charsets.UTF_8)
                )
                dataMap.putLong("createdAt", entry.createdAt)
            }
            .asPutDataRequest()
            .setUrgent()

        dataClient.putDataItem(request)
            .addOnSuccessListener { refreshConnection() }
            .addOnFailureListener { _phoneConnected.value = false }
    }

    private fun readCachedSnapshot() {
        dataClient.getDataItems().addOnSuccessListener { items ->
            items.forEach { item ->
                if (item.uri.path == PATH_ENTRIES) handleSnapshot(item)
            }
        }
    }

    private fun handleSnapshot(item: DataItem) {
        val payload = DataMapItem.fromDataItem(item)
            .dataMap
            .getByteArray("payload")
            ?: return
        handleSnapshotPayload(payload)
    }

    private fun handleSnapshotPayload(payload: ByteArray) {
        val entries = runCatching {
            MoodJson.parseEntries(payload.toString(Charsets.UTF_8))
        }.getOrNull() ?: return
        repository.mergeFromPhone(entries)
        _phoneConnected.value = true
        _lastSync.value = System.currentTimeMillis()
    }

    companion object {
        const val PATH_ENTRIES = "/moodly/entries"
        const val PATH_WATCH_ENTRY_PREFIX = "/moodly/watch-entry/"
        const val PATH_REQUEST_SYNC = "/moodly/request-sync"
    }
}
