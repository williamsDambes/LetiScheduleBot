package com.coursework.letibot

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component
import java.net.URL
import java.time.LocalDate
import java.util.*

@Component
class ScheduleLogic {

    private val mapper = ObjectMapper()

    fun getSchedule(group: String, dayRequest: String): String {
        try {
            // 1. Fetch data from the Real API
            val url = "https://digital.etu.ru/api/mobile/schedule?groupNumber=$group"
            val jsonRoot = mapper.readTree(URL(url))

            val groupNode = jsonRoot.path(group)
            if (groupNode.isMissingNode) return "Error: Group $group not found."

            // 2. Convert Day Name to Index (0 = Monday, 1 = Tuesday...)
            val dayIndex = getDayIndex(dayRequest)

            // 3. Get the data for that day
            val daysNode = groupNode.path("days")
            val dayObj = daysNode.path(dayIndex) // e.g. "0" for Monday

            if (dayObj.isMissingNode || dayObj.isEmpty) {
                return "No classes found for $dayRequest."
            }

            val lessonsArray = dayObj.path("lessons")
            if (lessonsArray.isEmpty) return "No classes found."

            // 4. Sort lessons into Week 1 (Odd) and Week 2 (Even)
            val week1Lessons = ArrayList<String>()
            val week2Lessons = ArrayList<String>()

            lessonsArray.forEach { lesson ->
                val weekType = lesson.path("week").asText() // "1" or "2"
                val name = lesson.path("name").asText()
                val type = lesson.path("subjectType").asText() // Lec/Pr/Lab
                val time = "${lesson.path("start_time").asText()} - ${lesson.path("end_time").asText()}"
                val room = lesson.path("room").asText()

                val lessonString = "⏰ $time | 📍 $room\n📚 $name ($type)"

                // Add to appropriate list
                if (weekType == "1") week1Lessons.add(lessonString)
                if (weekType == "2") week2Lessons.add(lessonString)
            }

            // 5. Build the Final Message
            val sb = StringBuilder("📅 *Schedule for $dayRequest*\n================\n")

            if (week1Lessons.isNotEmpty()) {
                sb.append("\n🔹 *Odd Week (1)*\n")
                week1Lessons.forEach { sb.append(it).append("\n\n") }
            }

            if (week2Lessons.isNotEmpty()) {
                sb.append("\n🔸 *Even Week (2)*\n")
                week2Lessons.forEach { sb.append(it).append("\n\n") }
            }

            return sb.toString()

        } catch (e: Exception) {
            return "Error: ${e.message}"
        }
    }

    private fun getDayIndex(dayRequest: String): String {
        var dayName = dayRequest.uppercase()

        if (dayName == "TOMORROW") {
            dayName = LocalDate.now().plusDays(1).dayOfWeek.name
        }

        return when (dayName) {
            "MONDAY"    -> "0"
            "TUESDAY"   -> "1"
            "WEDNESDAY" -> "2"
            "THURSDAY"  -> "3"
            "FRIDAY"    -> "4"
            "SATURDAY"  -> "5"
            "SUNDAY"    -> "6" // <--- ADD THIS LINE
            else        -> "0"
        }
    }
}