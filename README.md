<div align="center">
  <img src="docs/screenshots/icon.png" width="120" alt="Иконка Moodly" />
  <h1>Moodly</h1>
  <p>Трекер настроения для Android: ежедневные отметки, эмоции и причины, календарь, график и анализ месяца.</p>
  <p><b>made by DeepDev</b></p>

  <p>
    <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" />
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" />
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?logo=jetpackcompose&logoColor=white" />
    <img alt="Wear OS 3+" src="https://img.shields.io/badge/Wear_OS-3%2B-8B6CFF" />
    <img alt="minSdk 26" src="https://img.shields.io/badge/minSdk-26-8B6CFF" />
  </p>

  <p>
    <a href="https://github.com/Alexvoda12/Moodly/releases/latest"><b>Скачать APK для телефона</b></a>
    &nbsp;·&nbsp;
    <a href="#версия-для-часов"><b>Версия для часов</b></a>
  </p>
</div>

![Экраны Moodly](docs/screenshots/preview.png)

## Что умеет

- **Настроение дня** — пять состояний: «Отлично!», «Хорошо», «Неплохо», «Плохое» и «Ужасное».
- **Отметка за три шага** — общее настроение → эмоции → причины. К записи можно добавить заметку.
- **Календарь** — настроение каждого дня, детали выбранной даты, редактирование и удаление записей.
- **График и анализ** — динамика настроения за месяц, среднее значение и выводы о том, что чаще всего влияло на хорошие и плохие дни.
- **Ежедневное напоминание** — уведомление в выбранное время; расписание восстанавливается после перезагрузки и смены часового пояса.
- **Всё локально** — без аккаунта, регистрации и интернета. Данные хранятся только на устройстве.
- **Тёмный фиолетовый интерфейс** — крупные скруглённые карточки, мягкие акценты и иллюстрированные лица настроений.

## Экраны

| Сегодня | Календарь | Анализ |
|:---:|:---:|:---:|
| <img src="docs/screenshots/today.png" width="240" alt="Экран Сегодня" /> | <img src="docs/screenshots/calendar.png" width="240" alt="Экран Календарь" /> | <img src="docs/screenshots/analysis.png" width="240" alt="Экран Анализ" /> |

### Настройки

<p align="center">
  <img src="docs/screenshots/settings.png" width="280" alt="Экран Настройки" />
</p>

В настройках можно включить ежедневное напоминание, выбрать время, проверить уведомление, открыть системные настройки уведомлений и точных будильников, а также добавить демо-данные или очистить историю.

### Отметка настроения

| Шаг 1 | Шаг 2 | Шаг 3 |
|:---:|:---:|:---:|
| <img src="docs/screenshots/checkin_1.png" width="240" alt="Шаг 1: настроение" /> | <img src="docs/screenshots/checkin_2.png" width="240" alt="Шаг 2: эмоции" /> | <img src="docs/screenshots/checkin_3.png" width="240" alt="Шаг 3: причины" /> |

### График настроения

![График настроения](docs/screenshots/chart.png)

## Версия для часов

Moodly теперь есть и на **Wear OS**. Интерфейс сделан для круглого экрана, поэтому отметка настроения занимает пару секунд даже без телефона.

| Сегодня | Настроение | Эмоции | Причины | История |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/wear-home.png" width="150" alt="Moodly на часах: Сегодня" /> | <img src="docs/screenshots/wear-moods.png" width="150" alt="Выбор настроения на часах" /> | <img src="docs/screenshots/wear-emotions.png" width="150" alt="Выбор эмоций на часах" /> | <img src="docs/screenshots/wear-reasons.png" width="150" alt="Выбор причин на часах" /> | <img src="docs/screenshots/wear-history.png" width="150" alt="История на часах" /> |

- **Wear OS 3+** (`minSdk 30`), оптимизировано для круглых экранов 454×454.
- Те же пять настроений, быстрый выбор эмоций и причин, история последних дней.
- Часы работают **самостоятельно**: записи хранятся локально и доступны без телефона.
- Для часов предусмотрены короткие наборы эмоций и причин — чтобы не листать длинные списки на маленьком экране.
- Проверено на эмуляторе Wear OS 5; подходит для Galaxy Watch 8, Galaxy Watch Ultra и других часов с Wear OS.

### Синхронизация с телефоном

Синхронизация сделана на бесплатном **Wearable Data Layer** от Google Play services. Без сервера, аккаунта, подписки и платных API.

- Телефон публикует снимок истории в `/moodly/entries`.
- Часы отправляют новую отметку в `/moodly/watch-entry/<createdAt>`.
- Телефон применяет запись, удаляет элемент из Data Layer и отправляет свежий снимок обратно.
- Часы объединяют данные по дате: более новая запись побеждает, а пустые эмоции/причины не стирают данные, уже заполненные на телефоне.
- Если телефон недоступен, запись остаётся на часах и отправится позже.

Важно: для синхронизации APK телефона и часов должны быть подписаны **одним и тем же ключом** и иметь одинаковый `applicationId` (`ru.moodly.app`). В этой сборке оба APK подписаны debug-ключом. Для публикации в Google Play потребуется общий release-ключ.

Установка APK часов:

```bash
adb install -r MoodlyWear-1.1.apk
```

Или включите отладку по Wi-Fi на часах и установите APK через `adb connect <ip-часов>:5555`.

> Текущее ограничение первой версии: удаление или полная очистка истории на телефоне пока не удаляют старые записи на часах. Синхронизация проверена на уровне сборки и логики; для финальной проверки нужна сопряжённая пара «телефон + часы» с Google Play services.

## Стек

- **Kotlin 2.0.21** + **Jetpack Compose** (BOM `2024.10.01`, Material 3)
- **Wear OS**: Compose for Wear OS `1.4.0`, `minSdk 30`, `targetSdk 34`
- Телефон: `minSdk 26`, `compileSdk`/`targetSdk 35`
- Синхронизация: `com.google.android.gms:play-services-wearable` (Wearable Data Layer)
- Локальное хранение: `SharedPreferences` + `org.json`
- Напоминания: `AlarmManager` + `BroadcastReceiver`
- Шрифт Manrope, встроенный в приложение

## Сборка

Нужен JDK 17 и Android SDK 35.

```bash
git clone https://github.com/Alexvoda12/Moodly.git
cd Moodly

# debug APK телефона и часов
./gradlew :app:assembleDebug :wear:assembleDebug

# release APK телефона и часов
./gradlew :app:assembleRelease :wear:assembleRelease
```

Готовые APK:

- телефон, debug: `app/build/outputs/apk/debug/app-debug.apk`
- телефон, release: `app/build/outputs/apk/release/app-release.apk`
- часы, debug: `wear/build/outputs/apk/debug/wear-debug.apk`
- часы, release: `wear/build/outputs/apk/release/wear-release.apk`

> В этой сборке release подписан debug-ключом, чтобы APK можно было сразу установить на устройство для тестирования. Для публикации в Google Play нужен собственный release-ключ — **один и тот же** для телефона и часов, иначе синхронизация не увидит вторую сторону.

## Структура

```text
app/src/main/java/ru/moodly/app/
├── data/           # модели, репозиторий, статистика, даты
├── notifications/  # каналы, уведомления и планировщик напоминаний
├── sync/           # телефонная сторона Wearable Data Layer
└── ui/             # экраны, компоненты и тема Compose

wear/src/main/java/ru/moodly/wear/
├── data/           # локальные модели, JSON и репозиторий часов
├── sync/           # сторона часов Wearable Data Layer
└── ui/             # экраны и тема для круглого экрана
```

## Демо-данные

В «Настройках» есть пункт **«Добавить демо-данные»** — он заполняет последние дни примерами, чтобы сразу посмотреть календарь, график и анализ. Там же можно удалить все отметки.

---

made by DeepDev · Сделано с 💜 для ежедневной заботы о себе.
