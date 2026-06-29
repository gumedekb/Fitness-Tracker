package com.fitness.tracker.model

/** A single exercise definition shown in the workout list / player. */
data class ExerciseDef(
    val id: String,
    val name: String,
    val day: String,
    val durationMins: Int,
    val sets: Int
)

/** A meal and the food items that make it up. */
data class MealDef(
    val title: String,
    val items: List<String>
)

/** A selectable difficulty preset. */
data class LevelDef(
    val name: String,
    val duration: String,
    val exercises: Int
)

/**
 * Static content catalog for the app. Kept free of any Compose/Android types so it
 * can be shared between the UI layer and [com.fitness.tracker.ui.AppViewModel].
 */
object Catalog {
    val exercises = listOf(
        ExerciseDef("pushups", "Push Ups", "Day 26", 30, 15),
        ExerciseDef("pullups", "Pull Ups", "Day 26", 40, 10),
        ExerciseDef("squats", "Squats", "Day 26", 40, 5),
        ExerciseDef("plank", "Plank", "Day 26", 20, 8),
        ExerciseDef("lunges", "Lunges", "Day 26", 25, 12)
    )

    val meals = listOf(
        MealDef("Breakfast", listOf("Greek yogurt + berries", "Oatmeal with banana", "Black coffee")),
        MealDef("Meal #1", listOf("Handful of almonds", "Green apple")),
        MealDef("Lunch", listOf("Grilled chicken breast", "Quinoa salad", "Steamed broccoli")),
        MealDef("Meal #2", listOf("Protein shake", "Rice cakes")),
        MealDef("Dinner", listOf("Salmon fillet", "Sweet potato", "Asparagus")),
        MealDef("Meal #3", listOf("Cottage cheese", "Mixed nuts"))
    )

    val totalMealItems: Int = meals.sumOf { it.items.size }

    val categories = listOf("Gym", "Yoga", "Cardio", "Stretch")

    val levels = listOf(
        LevelDef("Beginner", "30 Mins", 10),
        LevelDef("Medium", "2 Hours", 30),
        LevelDef("Hardcore", "4 Hours", 60)
    )

    fun exerciseById(id: String): ExerciseDef? = exercises.firstOrNull { it.id == id }

    /** Stable key for tracking whether a specific meal item has been eaten. */
    fun mealItemKey(mealTitle: String, item: String): String = "$mealTitle::$item"
}
