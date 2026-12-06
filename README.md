<div align="center">
  <img src="docs/screenshots/icon.png" width="120" alt="Иконка Moodly" />
  <h1>Moodly</h1>
  <p>Трекер настроения для Android: ежедневные отметки, эмоции и причины, календарь, график и анализ месяца.</p>
  <p><b>made by DeepDev</b></p>

  <p>
    <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" />
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" />
    <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?logo=jetpackcompose&logoColor=white" />
    <img alt="minSdk 26" src="https://img.shields.io/badge/minSdk-26-8B6CFF" />
  </p>

  <p>
    <a href="https://github.com/Alexvoda12/Moodly/releases/latest"><b>Скачать APK</b></a>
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

## Стек

- **Kotlin 2.0.21** + **Jetpack Compose** (BOM `2024.10.01`, Material 3)
- `minSdk 26`, `compileSdk`/`targetSdk 35`
- Локальное хранение: `SharedPreferences` + `org.json`
- Напоминания: `AlarmManager` + `BroadcastReceiver`
- Шрифт Manrope, встроенный в приложение

## Сборка

Нужен JDK 17 и Android SDK 35.

```bash
git clone https://github.com/Alexvoda12/Moodly.git
cd Moodly

# debug APK
./gradlew :app:assembleDebug

# release APK
./gradlew :app:assembleRelease
```

Готовые APK:

- debug: `app/build/outputs/apk/debug/app-debug.apk`
- release: `app/build/outputs/apk/release/app-release.apk`

> В этой сборке release подписан debug-ключом, чтобы APK можно было сразу установить на устройство для тестирования. Для публикации в Google Play нужен собственный release-ключ.

## Структура

```text
app/src/main/java/ru/moodly/app/
├── data/           # модели, репозиторий, статистика, даты
├── notifications/  # каналы, уведомления и планировщик напоминаний
└── ui/             # экраны, компоненты и тема Compose
```

## Демо-данные

В «Настройках» есть пункт **«Добавить демо-данные»** — он заполняет последние дни примерами, чтобы сразу посмотреть календарь, график и анализ. Там же можно удалить все отметки.

---

made by DeepDev · Сделано с 💜 для ежедневной заботы о себе.
