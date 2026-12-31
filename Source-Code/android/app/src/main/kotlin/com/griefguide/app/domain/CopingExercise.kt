package com.griefguide.app.domain

enum class ExerciseKind {
    BREATHING,
    GROUNDING,
    MINDFULNESS,
    GRATITUDE,
    WRITING,
    SELF_CARE
}

data class CopingExercise(
    val id: String,
    val title: String,
    val description: String,
    val durationLabel: String,
    val kind: ExerciseKind,
    val steps: List<String>
)

object LocalCopingExercises {
    val all: List<CopingExercise> = listOf(
        CopingExercise(
            id = "breathing",
            title = "Five-Minute Breathing",
            description = "Follow a slow, steady rhythm to help your body settle when waves of grief feel heavy.",
            durationLabel = "5 min",
            kind = ExerciseKind.BREATHING,
            steps = listOf(
                "Find a comfortable position and let your shoulders drop.",
                "Inhale gently for 4 seconds, hold for 4 seconds, and exhale slowly for 6 seconds."
            )
        ),
        CopingExercise(
            id = "grounding",
            title = "Five-Senses Grounding",
            description = "Reconnect with the present moment by noticing what is around you right now.",
            durationLabel = "3–5 min",
            kind = ExerciseKind.GROUNDING,
            steps = listOf(
                "Notice 5 things you can see around you.",
                "Notice 4 things you can gently touch or feel.",
                "Notice 3 things you can hear in this moment.",
                "Notice 2 things you can smell.",
                "Notice 1 thing you can taste, or take one slow breath."
            )
        ),
        CopingExercise(
            id = "mindfulness",
            title = "Gentle Mindfulness",
            description = "A quiet pause to observe your feelings without judging or rushing them.",
            durationLabel = "4 min",
            kind = ExerciseKind.MINDFULNESS,
            steps = listOf(
                "Rest your hands comfortably and soften your gaze.",
                "Notice where you feel tension, without trying to force it away.",
                "Remind yourself: it is okay to feel whatever is here right now.",
                "Take three unhurried breaths before returning to your day."
            )
        ),
        CopingExercise(
            id = "gratitude",
            title = "Gratitude & Remembrance",
            description = "Hold space for a warm memory, a small kindness, or something you are thankful for.",
            durationLabel = "3 min",
            kind = ExerciseKind.GRATITUDE,
            steps = listOf(
                "Think of one small, comforting memory or moment of warmth.",
                "Notice a detail from that memory—a sound, a place, or a feeling.",
                "Offer yourself a quiet moment of thanks for what that memory means to you."
            )
        ),
        CopingExercise(
            id = "writing",
            title = "Expressing Emotions Through Writing",
            description = "Put unspoken thoughts into words in a private, unhurried space.",
            durationLabel = "5–10 min",
            kind = ExerciseKind.WRITING,
            steps = listOf(
                "Prompt: \"Right now, my heart feels...\"",
                "Write freely without worrying about grammar or structure."
            )
        ),
        CopingExercise(
            id = "self_care",
            title = "Taking a Small Self-Care Break",
            description = "A gentle reminder to care for your basic needs, one small step at a time.",
            durationLabel = "5 min",
            kind = ExerciseKind.SELF_CARE,
            steps = listOf(
                "Drink a glass of water slowly.",
                "Stretch your neck and shoulders gently.",
                "Step near a window or fresh air for a moment."
            )
        )
    )
}
