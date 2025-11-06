# Миграция с AlarmManager/BroadcastReceiver на WorkManager для напоминаний

## Основные изменения
- Добавлены зависимости WorkManager, Hilt-Worker.
- Удалены устаревшие классы: SmileAlarmManager, SmileReceiver, BootAlarmReceiver, SmileManager, а также их DI.
- Введён ReminderScheduler (синглтон, Hilt), отвечающий за планирование и отмену напоминаний с помощью WorkManager (Period/OneTime work).
- Добавлен Worker (`SmileReminderWorker`), который вызывает NotificationHelper.
- Реализован NotificationHelper (инъекция через DI) для создания уведомления, с поддержкой перехода на CameraX экран.
- Проверка разрешения POST_NOTIFICATIONS на Android 13+ добавлена к NotificationHelper.
- DI-модуль AlarmModule переделан: убраны AlarmManager и SmileManager, добавлена NotificationHelper, ReminderScheduler.
- AndroidManifest.xml: убраны все old receivers, добавлена service для HiltWorker при нужде.
- Удалена вся работа с Alarm/PendingIntent (и отмена, и set*Alarm()). Миграция логики в ReminderScheduler и Scheduler-интерфейс.
- Миграция вызова установки напоминаний: во всех местах `smileManager.setAlarmPerDay(count)` заменено на `reminderScheduler.scheduleDaily(count)`/`scheduleOnce()`.
- Добавлены/заменены тесты для ReminderScheduler/SmileReminderWorker/NotificationHelper.
- Документация обновлена.

# Детали
- Напоминания допускают неточность до 15 минут (WorkManager позволяет это).
- Напоминания восстанавливаются после перезапуска устройства благодаря WorkManager.
- И daily, и oneTime напоминания поддерживаются Scheduler-интерфейсом.
- Для перехода по уведомлению открывается MainActivity с аргументом (deep link), а дальше роутинг на CameraX.
- PendingIntent формируется с флагом для единственной активити.
- No WakeLock, No ForegroundService.

Требования:
- minSdk 21.
- Реализованы новые unit и instrumented тесты для напоминаний и helper.

---

## ВНИМАНИЕ
- Старый код с AlarmManager/SmileReceiver/BootAlarmReceiver снять с DI-модулей/поставщиков и удалить.
- Проверьте вызовы Scheduler'а — должны быть только через единую точку.
- Все важные строки вынести в strings.xml.

## Тестирование:
- Юнит тесты на Data formation/WorkManager/NotificationHelper.
- Интеграционные (instrumented) тесты на доставку WorkManager и вызов уведомления.
- Ручное: Doze/idle/убит процесс, reboot устройства, тап по уведомлению.

## Итог
Приложение использует WorkManager для надёжных напоминаний, старый код удалён, нет разрешения на точные будильники, энергопотребление снижено, поддержка ускорена.