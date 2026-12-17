package com.example.finalproject.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GenerateScheduleUseCaseTest {

    private val generateSchedule = GenerateScheduleUseCase()
    private val today = 100L

    @Test
    fun spreadsTopicsEvenlyWhenThereAreMoreDaysThanTopics() {
        assertEquals(listOf(100L, 102L, 104L), generateSchedule(3, today, examDate = 106L))
    }

    @Test
    fun putsSeveralTopicsOnTheSameDayWhenThereAreFewDays() {
        assertEquals(
            listOf(100L, 100L, 100L, 101L, 101L),
            generateSchedule(5, today, examDate = 102L)
        )
    }

    @Test
    fun leavesFreeDaysBeforeTheExamToReview() {
        assertEquals(listOf(100L, 103L, 106L), generateSchedule(3, today, examDate = 110L))
    }

    @Test
    fun putsEverythingTodayWhenTheExamIsTomorrow() {
        assertEquals(listOf(100L, 100L), generateSchedule(2, today, examDate = 101L))
    }

    @Test
    fun neverSchedulesATopicOnTheExamDay() {
        for (topicCount in 1..30) {
            for (daysLeft in 1L..30L) {
                val examDate = today + daysLeft
                val schedule = generateSchedule(topicCount, today, examDate)
                assertEquals(topicCount, schedule.size)
                assertEquals(today, schedule.first())
                assertEquals(schedule.sorted(), schedule)
                assertEquals(true, schedule.last() < examDate)
            }
        }
    }

    @Test
    fun rejectsAnExamThatIsNotInTheFuture() {
        assertThrows(IllegalArgumentException::class.java) {
            generateSchedule(2, today, examDate = today)
        }
    }
}
