# WorkManager-based Reminder Migration

## Кратко

- Напоминания переводятся на WorkManager.
- AlarmManager и связанные BroadcastReceiver переведены в legacy.
- Поддерживается двухрежимная работа: ежедневное и одноразовое напоминание (one-shot).
- Восстановление после перезагрузки — см. BootAlarmReceiver, который вызывает setAlarmPerDay сохранённого счётчика.
- Уведомления отображаются через NotificationHelper.
- Логгирование через Timber.
- Мин. отклонение времени: ±15 мин (имплицитное свойство WorkManager).

## Миграция и апи
* Добавлен SmileWorkManager : SmileManager (использует WorkManager)
* Весь внешний код должен работать только с SmileManager (через Hilt)
* Легаси SmileAlarmManager и SmileReceiver помечены DEPRECATED и не используются
* Разрешения SCHEDULE_EXACT_ALARM и WAKE_LOCK удалены (не нужны)
* Удалена регистрация SmileReceiver в AndroidManifest
* Для поддержки уведомлений на Android 13 добавлено разрешение POST_NOTIFICATIONS 
