package com.example.finalproject.domain

class GenerateScheduleUseCase {

    operator fun invoke(topicCount: Int, today: Long, examDate: Long): List<Long> {
        require(examDate > today) { "Exam date must be in the future" }
        val studyDays = examDate - today
        return List(topicCount) { index -> today + index * studyDays / topicCount }
    }
}
