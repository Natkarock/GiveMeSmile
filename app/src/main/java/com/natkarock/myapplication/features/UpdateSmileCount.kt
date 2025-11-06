package com.natkarock.myapplication.features

import com.natkarock.myapplication.repository.CountRepository
import com.natkarock.myapplication.frameworks.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

class UpdateSmileCount @Inject constructor (
    private  val countRepository: CountRepository, 
    private val reminderScheduler: ReminderScheduler
) {
    private val countFlow = MutableSharedFlow<Int>()

    suspend fun setup(successCallback: (count: Int)->Unit){
        countFlow.
        onStart { getCount() }.
        collect { count ->
            successCallback.invoke(count)
        }
    }

    suspend fun update(count: Int){
        val updatedCount  = countRepository.updateCount(count)
        // Update reminders, here schedule as periodic (example: every interval = (1440/count)+ max 15min drift)
        val dayMinutes = 11 * 60 // 9:00 to 20:00 is 11 hours
        val intr = (dayMinutes/count).coerceAtLeast(15) // min 15min
        reminderScheduler.scheduleReminder(intr.toLong(), repeat = true)
        countFlow.emit(updatedCount)
    }

   suspend fun getCount(){
        val count = countRepository.getCount()
        countFlow.emit(count)
    }
}
