package com.marathoncoach.utils

import com.marathoncoach.data.models.RunType
import com.marathoncoach.data.models.TrainingPhase

object MotivationalMessages {

    // ─── Pre-Run Messages (by mood and run type) ───────────────────────────────

    val preRunLowMood = listOf(
        "You don't have to feel like it to do it. That's actually what makes you a runner.",
        "Every single run you've done started as a run you didn't want to do. Then you did it anyway.",
        "The hardest part is lacing up. You've already started — keep going.",
        "Feelings lie. Your legs know what to do. Trust the process.",
        "Bad days don't mean bad runs. Sometimes the worst start becomes the best story.",
        "You showed up when you didn't have to. That matters more than you know.",
        "It's okay to not be okay. Run with whatever you've got today. It's enough.",
        "This run isn't about performance. It's about proving to yourself that you can."
    )

    val preRunNeutralMood = listOf(
        "Today you're adding another brick to something extraordinary.",
        "Every kilometer today is an investment in your race day.",
        "You're not just running. You're building mental armor for mile 20.",
        "Consistency beats intensity. You're here. That's already a win.",
        "The you who crosses that finish line is built by moments exactly like this one.",
        "Your future self is going to thank you for this run.",
        "You're doing the unsexy work that produces the spectacular result.",
        "Champions are made in training. Welcome to the factory."
    )

    val preRunHighMood = listOf(
        "This energy is EVERYTHING. Ride it but run smart — save something for later.",
        "You're flying today! Channel that into controlled power, not burning out.",
        "YES! Days like this are pure gold. Enjoy every single step.",
        "That energy you feel? Bottle it. You'll need to remember this on the hard days.",
        "You're in the zone before you've even started. Let's GO.",
        "This is your day. Run with joy. Run with gratitude. Run with everything you have."
    )

    // ─── During-Run Coaching (by distance checkpoints) ────────────────────────

    fun getDuringRunMessage(distanceKm: Double, runType: RunType, phase: TrainingPhase): String {
        return when {
            distanceKm < 1.0 -> getWarmUpMessage()
            distanceKm < 5.0 -> getEarlyRunMessage(runType)
            distanceKm < 10.0 -> getMidRunMessage(runType, phase)
            distanceKm < 15.0 -> getLateRunMessage(runType)
            distanceKm < 21.0 -> getHalfwayMessage()
            distanceKm < 28.0 -> getDeepEnduranceMessage()
            distanceKm < 32.0 -> getWallApproachMessage()
            distanceKm < 35.0 -> getWallMessage()
            else -> getHomeStraightMessage()
        }
    }

    private fun getWarmUpMessage(): String = warmUpMessages.random()
    private fun getEarlyRunMessage(type: RunType): String = earlyRunMessages.random()
    private fun getMidRunMessage(type: RunType, phase: TrainingPhase): String = midRunMessages.random()
    private fun getLateRunMessage(type: RunType): String = lateRunMessages.random()
    private fun getHalfwayMessage(): String = halfwayMessages.random()
    private fun getDeepEnduranceMessage(): String = deepEnduranceMessages.random()
    fun getWallApproachMessage(): String = wallApproachMessages.random()
    fun getWallMessage(): String = wallMessages.random()
    private fun getHomeStraightMessage(): String = homeStraightMessages.random()

    private val warmUpMessages = listOf(
        "Easy does it. Warm up that engine.",
        "Start slower than you think you should. That's not weakness — it's strategy.",
        "Let your body wake up. The first km belongs to finding your rhythm."
    )

    private val earlyRunMessages = listOf(
        "Good rhythm. Stay relaxed — race the miles, don't let the miles race you.",
        "Breathing comfortable? Good. Stay there.",
        "You're in the flow. This is what training feels like when it works."
    )

    private val midRunMessages = listOf(
        "Halfway through the hard part. You're doing it.",
        "This is where the mental game starts. Focus on form, not pace.",
        "Your body is working perfectly. Trust your training.",
        "Stay present. One kilometer at a time."
    )

    private val lateRunMessages = listOf(
        "Digging deep now. This is exactly where endurance is built.",
        "Every step past comfortable is a step toward extraordinary.",
        "Your body is tired. Your mind decides what happens next. Choose forward.",
        "Pain is temporary. This run is going into your permanent record of who you are."
    )

    private val halfwayMessages = listOf(
        "HALF MARATHON DISTANCE! You just ran a half marathon. That is incredible.",
        "21km. Think about that. You've run 21 kilometers today. Now let's bring it home.",
        "You've reached half marathon distance. Now the real marathon training begins."
    )

    private val deepEnduranceMessages = listOf(
        "This is the territory most people will never see. You're building something special.",
        "25km in. Your aerobic engine is firing on all cylinders. Pure endurance now.",
        "You're in the deep end. This is exactly where marathon fitness comes from.",
        "Your legs have done this before. Your mind just needs to remember."
    )

    val wallApproachMessages = listOf(
        "The wall is ahead. Here's the thing — you've trained for this. You're ready.",
        "Around 30km your glycogen hits empty. But you've trained fat adaptation. You have fuel.",
        "You might feel it getting harder soon. That's normal. That's the marathon. Breathe through it.",
        "The wall isn't a wall for you. It's a speed bump. You've done the long runs. Trust them."
    )

    val wallMessages = listOf(
        "THIS IS THE WALL. And you're still moving. You're breaking through it RIGHT NOW.",
        "Your mind is screaming to stop. But look — your feet are still moving. THAT IS YOU.",
        "Every step past 30km is a triumph. You're doing something extraordinary right now.",
        "Champions aren't made when things are easy. Champions are made RIGHT HERE. In this moment.",
        "You trained for EXACTLY this moment. Every long run, every early morning — this is why.",
        "The wall is in your head as much as your legs. Your mind is stronger than you know.",
        "You don't have to feel good to keep going. You just have to keep going. And you ARE.",
        "This suffering is temporary. The pride you'll feel when you finish? That's permanent."
    )

    private val homeStraightMessages = listOf(
        "YOU'RE IN THE HOME STRAIGHT. Everything hurts and you're still here. LEGENDARY.",
        "35km+. You are elite now. Most people will never know this place. You live here.",
        "Whatever's left in the tank — pour it all in. Nothing to save anymore. FLY.",
        "This is your moment. Don't just finish — ARRIVE."
    )

    // ─── Post-Run Messages ─────────────────────────────────────────────────────

    val postRunCelebration = listOf(
        "You did it. Seriously. YOU DID IT. Let that sink in.",
        "Another one in the bank. The finish line gets closer every day.",
        "That run just happened. You made it happen. Never forget that.",
        "Your future marathon self just got stronger because of what you did today.",
        "Rest. Recover. Then do it again. That's how legends are made.",
        "Today was hard and you did it anyway. That's the whole story of marathon training.",
        "Every run changes you. Today changed you. The question is: do you feel it?"
    )

    val postRunShortRun = listOf(
        "Short run done! Recovery work is just as important as the long stuff. Well done.",
        "Easy run in the books. Your aerobic base thanks you.",
        "Quick win today. These add up more than you know.",
        "Done! Rest days and easy days are what make the hard days possible."
    )

    val postRunLongRun = listOf(
        "LONG RUN COMPLETE. This is the cornerstone of your marathon training. Be proud.",
        "That long run is now part of who you are as a runner. Incredible work.",
        "You just built marathon fitness. Real, raw, earned marathon fitness.",
        "That distance is in your legs now. Your body remembers everything.",
        "Long run done. Eat, sleep, hydrate. You've earned full recovery mode."
    )

    // ─── Mental Crisis Support ─────────────────────────────────────────────────

    val crisisMessages = listOf(
        "I hear you. Marathon training is brutally hard. What you're feeling is real and valid.",
        "Wanting to quit is part of the process. Every single marathoner has been here. Every one.",
        "You don't have to be perfect. You just have to be consistent. And you are.",
        "Bad weeks happen. Injuries happen. Life happens. It's okay. You're still in this.",
        "The goal isn't to never struggle. The goal is to struggle and keep going anyway.",
        "What if the hardest moment in training was protecting you for the hardest moment in the race?",
        "You haven't come this far to only come this far.",
        "Permission granted: take a rest day. Or two. Your training will survive. YOU need to survive."
    )

    val injuryMessages = listOf(
        "Rest is not giving up. Rest is part of the plan. Your body is rebuilding right now.",
        "Champions take rest days. Champions take rest weeks when the body needs it.",
        "Listen to your body. Pushing through injury just delays the goal — it doesn't reach it.",
        "Modified training is still training. Cross-train, swim, cycle — keep the engine running.",
        "An injury is information, not a verdict. What is your body telling you?"
    )

    val setbackMessages = listOf(
        "Missed a week? That's okay. Your fitness doesn't disappear that fast. Get back out there.",
        "A setback is just the setup for a comeback. This story isn't over.",
        "Perfect training plans don't exist. Resilient runners do.",
        "The fact that you're still thinking about this run, still planning — that's a runner's mindset.",
        "Skip the guilt. Just decide what the next step is. Then take it."
    )

    // ─── Phase-Specific Motivation ─────────────────────────────────────────────

    fun getPhaseMotivation(phase: TrainingPhase): String = when (phase) {
        TrainingPhase.BASE -> basePhaseMessages.random()
        TrainingPhase.BUILD -> buildPhaseMessages.random()
        TrainingPhase.PEAK -> peakPhaseMessages.random()
        TrainingPhase.TAPER -> taperPhaseMessages.random()
        TrainingPhase.RACE_WEEK -> raceWeekMessages.random()
    }

    private val basePhaseMessages = listOf(
        "Base phase: You're laying the foundation. It feels slow because it IS slow — that's the point.",
        "Easy runs build aerobic engines. Right now you're installing the most important part.",
        "Trust the process in base phase. The magic isn't visible yet, but it's happening.",
        "Every easy run is a brick. You're building a cathedral, not a sandcastle."
    )

    private val buildPhaseMessages = listOf(
        "Build phase: you can feel yourself getting stronger, can't you?",
        "The work is getting harder because you're getting better. That's the whole point.",
        "Build phase is where runners separate from joggers. Welcome to the arena.",
        "You're not just training your legs. You're training your mind to handle discomfort."
    )

    private val peakPhaseMessages = listOf(
        "PEAK PHASE. This is it. The hard yards. The ones that build champions.",
        "You're at the summit of training. It's supposed to feel like this. This is the peak.",
        "Peak phase is where the race is actually run — in your head, weeks before the starting line.",
        "The hay is going in the barn. Every session now is gold in your race bank."
    )

    private val taperPhaseMessages = listOf(
        "Taper time. You've done the work. Now trust it.",
        "Taper madness is real — your legs feel heavy, your mind says more. Resist. TRUST THE TAPER.",
        "You're not getting slower during taper. You're getting READY.",
        "All that fitness from peak phase? It's setting in right now. That's what taper is.",
        "Rest is a weapon during taper. Use it without guilt."
    )

    private val raceWeekMessages = listOf(
        "RACE WEEK. Everything you've done for the past 18 weeks has been for THIS.",
        "You are ready. You have always been ready. The race just confirms what training built.",
        "Race week: nothing new. Trust your kit, trust your pace, trust yourself.",
        "The training is done. Now it's time to race. You know how to do this.",
        "All those dark mornings, all those tired legs, all those miles — they all converge on one finish line."
    )

    // ─── Daily Affirmations ────────────────────────────────────────────────────

    val dailyAffirmations = listOf(
        "I am building something extraordinary, one run at a time.",
        "I don't quit when I'm tired — I quit when I'm done.",
        "My consistency is my superpower.",
        "I run miles when others run excuses.",
        "Every step forward is a step away from who I used to be.",
        "I am made of miles and mornings and muscle and mind.",
        "The finish line doesn't care how I feel on training runs. It waits for the prepared.",
        "I am a marathoner in training. I already earned the title.",
        "Rest is part of my plan. Recovery is part of my strength.",
        "I trust the process even when I can't see the progress.",
        "Hard runs make easy races. I welcome the hard.",
        "My body is capable of more than my mind believes.",
        "I have run in the rain. I have run in the dark. I can run anywhere.",
        "Today's effort is tomorrow's ability.",
        "I am not training for a race. I am training to become the person who can run one."
    )
}
