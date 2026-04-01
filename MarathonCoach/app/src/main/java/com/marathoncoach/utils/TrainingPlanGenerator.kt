package com.marathoncoach.utils

import com.marathoncoach.data.models.*
import java.util.Calendar

object TrainingPlanGenerator {

    /**
     * Generates an 18-week marathon training plan with progressive overload,
     * psychological coaching notes, and a taper.
     */
    fun generatePlan(
        plan: TrainingPlan,
        startDate: Long
    ): List<WorkoutDay> {
        val workouts = mutableListOf<WorkoutDay>()
        val cal = Calendar.getInstance().apply { timeInMillis = startDate }

        // Align to Monday
        while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val schedule = buildSchedule(plan.fitnessLevel)

        for (week in 1..plan.totalWeeks) {
            val phase = getPhase(week)
            val weekSchedule = schedule[week - 1]

            for (day in 1..7) {
                val date = cal.timeInMillis
                val daySpec = weekSchedule[day - 1]

                workouts.add(
                    WorkoutDay(
                        planId = plan.id,
                        weekNumber = week,
                        dayOfWeek = day,
                        scheduledDate = date,
                        workoutType = daySpec.type,
                        targetDistanceKm = daySpec.distanceKm,
                        targetDurationMinutes = daySpec.durationMinutes,
                        description = daySpec.description,
                        coachingNote = daySpec.coachingNote,
                        psychNote = getPsychNote(week, day, daySpec.type, phase),
                        isRestDay = daySpec.isRest,
                        phase = phase
                    )
                )
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        return workouts
    }

    private fun getPhase(week: Int): TrainingPhase = when (week) {
        in 1..4 -> TrainingPhase.BASE
        in 5..10 -> TrainingPhase.BUILD
        in 11..16 -> TrainingPhase.PEAK
        in 17..18 -> TrainingPhase.TAPER
        else -> TrainingPhase.RACE_WEEK
    }

    private fun getPsychNote(week: Int, day: Int, type: RunType, phase: TrainingPhase): String {
        return when {
            type == RunType.LONG_RUN && week <= 4 ->
                "Your longest run yet! This is going to feel different. Embrace the discomfort — it's progress."
            type == RunType.LONG_RUN && week in 5..10 ->
                "Building your aerobic cathedral. Every long run plants deep roots."
            type == RunType.LONG_RUN && week >= 11 ->
                "Peak long run territory. You've earned every kilometer. Run with confidence."
            type == RunType.TEMPO ->
                "Tempo discomfort is normal. You're teaching your body to be uncomfortable at pace. That's the goal."
            type == RunType.INTERVAL ->
                "Intervals hurt. That's the whole point. Each rep makes your VO2max engine bigger."
            type == RunType.RECOVERY ->
                "Today is NOT easy miles — it's ACTIVE recovery. Run slow with purpose. Your body is rebuilding."
            phase == TrainingPhase.TAPER ->
                "You might feel sluggish during taper. That's normal! Your muscles are storing glycogen. Trust it."
            week == 1 ->
                "Week one! You've begun something incredible. Just show up — that's all you need to do."
            else -> MotivationalMessages.getPhaseMotivation(phase)
        }
    }

    data class DaySpec(
        val type: RunType = RunType.EASY,
        val distanceKm: Double = 0.0,
        val durationMinutes: Int = 0,
        val description: String = "",
        val coachingNote: String = "",
        val isRest: Boolean = false
    )

    private val REST = DaySpec(isRest = true, description = "Rest Day", coachingNote = "Rest is where the magic happens. Your body adapts during recovery, not during the run.")
    private val CROSS = DaySpec(type = RunType.CROSS_TRAINING, durationMinutes = 45, description = "Cross Training", coachingNote = "Swim, cycle, yoga — anything low-impact. Keep the engine warm without the pounding.")

    private fun easy(km: Double, note: String = "") = DaySpec(
        type = RunType.EASY, distanceKm = km,
        durationMinutes = (km * 7.5).toInt(),
        description = "Easy Run ${km}km",
        coachingNote = note.ifEmpty { "Run at a conversational pace. You should be able to hold a full conversation." }
    )

    private fun tempo(km: Double) = DaySpec(
        type = RunType.TEMPO, distanceKm = km,
        durationMinutes = (km * 6.0).toInt(),
        description = "Tempo Run ${km}km",
        coachingNote = "Comfortably hard. You can speak in short phrases but not full sentences."
    )

    private fun intervals(reps: Int, repDistKm: Double) = DaySpec(
        type = RunType.INTERVAL,
        distanceKm = reps * repDistKm + 3.0, // warm-up + cool-down
        durationMinutes = (reps * repDistKm * 5.0 + 20).toInt(),
        description = "${reps}x${(repDistKm * 1000).toInt()}m Intervals",
        coachingNote = "Hard effort on each rep — around 5K race pace. Full recovery between reps."
    )

    private fun longRun(km: Double) = DaySpec(
        type = RunType.LONG_RUN, distanceKm = km,
        durationMinutes = (km * 8.0).toInt(),
        description = "Long Run ${km}km",
        coachingNote = "Run easy — this is about time on feet, not pace. Fuel every 45min. Stay relaxed."
    )

    private fun recovery(km: Double) = DaySpec(
        type = RunType.RECOVERY, distanceKm = km,
        durationMinutes = (km * 9.0).toInt(),
        description = "Recovery Run ${km}km",
        coachingNote = "Very easy. If in doubt, slow down. This run should feel almost too easy."
    )

    // Mon=1, Tue=2, Wed=3, Thu=4, Fri=5, Sat=6, Sun=7
    // Default: Mon=easy, Tue=tempo/intervals, Wed=rest, Thu=easy, Fri=easy, Sat=long, Sun=cross/rest
    @Suppress("LongMethod")
    private fun buildSchedule(level: FitnessLevel): List<List<DaySpec>> {
        val isIntermediate = level != FitnessLevel.BEGINNER

        return listOf(
            // WEEK 1 — BASE
            listOf(easy(6.0, "Week 1! Start easy. Don't blow your load on day one."), tempo(8.0), REST, easy(6.0), recovery(5.0), longRun(13.0), CROSS),
            // WEEK 2
            listOf(easy(6.0), intervals(6, 0.4), REST, easy(7.0), recovery(5.0), longRun(16.0), CROSS),
            // WEEK 3 — step up
            listOf(easy(8.0), tempo(10.0), REST, easy(7.0), recovery(6.0), longRun(19.0), CROSS),
            // WEEK 4 — recovery week
            listOf(easy(6.0), easy(8.0), REST, easy(6.0), recovery(5.0), longRun(14.0, "Recovery week long run — keep it easy!"), REST),

            // WEEK 5 — BUILD
            listOf(easy(8.0), tempo(10.0), REST, easy(8.0), recovery(6.0), longRun(21.0), CROSS),
            // WEEK 6
            listOf(easy(9.0), intervals(8, 0.4), REST, easy(8.0), recovery(6.0), longRun(22.0), CROSS),
            // WEEK 7 — step up
            listOf(easy(10.0), tempo(11.0), REST, easy(9.0), recovery(7.0), longRun(24.0), CROSS),
            // WEEK 8 — recovery
            listOf(easy(8.0), easy(10.0), REST, easy(8.0), recovery(6.0), longRun(18.0, "Recovery week. Honour your body."), REST),
            // WEEK 9
            listOf(easy(10.0), intervals(10, 0.4), REST, easy(9.0), recovery(7.0), longRun(25.0), CROSS),
            // WEEK 10
            listOf(easy(10.0), tempo(12.0), REST, easy(10.0), recovery(8.0), longRun(26.0), CROSS),

            // WEEK 11 — PEAK
            listOf(easy(11.0), tempo(12.0), REST, easy(10.0), recovery(8.0), longRun(27.0), CROSS),
            // WEEK 12
            listOf(easy(11.0), intervals(10, 0.6), REST, easy(10.0), recovery(8.0), longRun(28.0), CROSS),
            // WEEK 13 — recovery
            listOf(easy(9.0), tempo(10.0), REST, easy(9.0), recovery(7.0), longRun(21.0, "Recovery week in peak phase. Very necessary."), REST),
            // WEEK 14
            listOf(easy(12.0), intervals(12, 0.6), REST, easy(11.0), recovery(8.0), longRun(29.0), CROSS),
            // WEEK 15
            listOf(easy(12.0), tempo(13.0), REST, easy(11.0), recovery(9.0), longRun(30.0), CROSS),
            // WEEK 16 — highest mileage
            listOf(easy(13.0), tempo(14.0), REST, easy(12.0), recovery(9.0), longRun(32.0), CROSS),

            // WEEK 17 — TAPER
            listOf(easy(10.0, "Taper week 1. Mileage drops but intensity stays. This is right."), tempo(10.0), REST, easy(8.0), recovery(6.0), longRun(22.0), CROSS),
            // WEEK 18 — FINAL TAPER / RACE WEEK
            listOf(easy(6.0, "Final week. Short runs only. You're ready."), easy(5.0), REST, easy(4.0), recovery(3.0), REST, DaySpec(type = RunType.RACE, distanceKm = 42.195, durationMinutes = 0, description = "RACE DAY! 42.195km Marathon", coachingNote = "This is it. All of those months come down to today. Trust your training. Run your race. YOU ARE READY."))
        )
    }
}
