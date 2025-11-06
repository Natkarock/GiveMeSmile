## Перевод напоминаний на WorkManager, депрекейт AlarmManager/BroadcastReceiver

**Главные изменения и подходы:**
- Реализован переход напоминаний и восстановления после перезагрузки на WorkManager.
- Добавлены новые классы: `SmileReminderWorker`, `ReminderScheduler`, `NotificationHelper`.
- Депрекейтированы и удалены компоненты: AlarmManager, SmileAlarmManager, SmileReceiver, BootAlarmReceiver, разрешение SCHEDULE_EXACT_ALARM.
- Строгая проверка и логгирование через Timber.
- Интеграция поддержки Hilt для новых компонентов.
- Добавлены unit/instrument тесты для WorkManager-напоминаний.
- Проверка POST_NOTIFICATIONS для Android 13+.
- Все пользовательские строки взяты из strings.xml.

**Кратко по структуре:**
- Новая директория: `frameworks/reminder` для новых компонентов.
- Все напоминания и резкое восстановление — только через WorkManager, без wake-lock и точных alarm.
- Изменён DI (удален AlarmModule, добавлен ReminderModule).
- Очищен AndroidManifest.xml.
- Добавлена динамическая проверка разрешений уведомлений (13+).

**Рекомендуется:**
- Провести ручное тестирование в эмуляторе: (Doze, reboot, kill app, установка разных времен уведомлений).
- Обратить внимание на поведение WorkManager при недоступности устройства.
