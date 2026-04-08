package com.nomorebets.app.util

import java.util.concurrent.TimeUnit

object StreakUtils {

    fun getDaysFromTimestamp(startTimestamp: Long): Int {
        if (startTimestamp == 0L) return 0
        val now = System.currentTimeMillis()
        val diff = now - startTimestamp
        return TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }

    fun getMilestone(days: Int): Milestone? {
        return when (days) {
            1 -> Milestone(1, "First Day", "You made it through day 1!")
            3 -> Milestone(3, "3 Days Strong", "3 days free. Keep going!")
            7 -> Milestone(7, "One Week", "A full week gambling-free!")
            14 -> Milestone(14, "Two Weeks", "Two weeks of strength!")
            30 -> Milestone(30, "One Month", "One month — incredible!")
            60 -> Milestone(60, "Two Months", "Two months strong!")
            90 -> Milestone(90, "90 Days", "90 days — life is changing!")
            180 -> Milestone(180, "6 Months", "Half a year free!")
            365 -> Milestone(365, "One Year", "One full year. You did it!")
            else -> null
        }
    }

    fun getStreakMessage(days: Int): String {
        return when {
            days == 0 -> "Today is day one. You've got this."
            days == 1 -> "1 day down. Keep going."
            days < 7 -> "$days days strong."
            days < 30 -> "$days days. Building momentum."
            days < 90 -> "$days days. You're changing your life."
            days < 365 -> "$days days. Incredible strength."
            else -> "$days days. You are an inspiration."
        }
    }

    fun isTrialExpired(trialStartDate: Long): Boolean {
        if (trialStartDate == 0L) return false
        val diff = System.currentTimeMillis() - trialStartDate
        return TimeUnit.MILLISECONDS.toDays(diff) >= 3
    }
}

data class Milestone(
    val days: Int,
    val title: String,
    val message: String
)