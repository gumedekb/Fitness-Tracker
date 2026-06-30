package com.fitness.tracker.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import com.fitness.tracker.model.Catalog

/**
 * Single source of truth for app state, scoped to the Activity so every screen
 * obtained via [androidx.lifecycle.viewmodel.compose.viewModel] shares one instance.
 * State is persisted to [android.content.SharedPreferences] so it survives restarts.
 */
class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("fitness_tracker", Context.MODE_PRIVATE)

    var userName by mutableStateOf(prefs.getString(KEY_NAME, "Gcina") ?: "Gcina")
        private set
    var selectedCategory by mutableStateOf(prefs.getString(KEY_CATEGORY, "Gym") ?: "Gym")
        private set
    var selectedLevel by mutableStateOf(prefs.getString(KEY_LEVEL, "Beginner") ?: "Beginner")
        private set
    var selectedDay by mutableIntStateOf(prefs.getInt(KEY_DAY, 3))
        private set

    val completedExercises: SnapshotStateList<String> =
        mutableStateListOf<String>().also { it.addAll(prefs.getStringSet(KEY_DONE, emptySet()).orEmpty()) }
    val favoriteExercises: SnapshotStateList<String> =
        mutableStateListOf<String>().also { it.addAll(prefs.getStringSet(KEY_FAV, emptySet()).orEmpty()) }
    val eatenMeals: SnapshotStateList<String> =
        mutableStateListOf<String>().also { it.addAll(prefs.getStringSet(KEY_MEALS, emptySet()).orEmpty()) }

    // --- Mutations -----------------------------------------------------------

    fun updateUserName(name: String) {
        userName = name.trim().ifBlank { "Gcina" }
        prefs.edit().putString(KEY_NAME, userName).apply()
    }

    fun selectCategory(category: String) {
        selectedCategory = category
        prefs.edit().putString(KEY_CATEGORY, category).apply()
    }

    fun selectLevel(level: String) {
        selectedLevel = level
        prefs.edit().putString(KEY_LEVEL, level).apply()
    }

    fun selectDay(day: Int) {
        selectedDay = day
        prefs.edit().putInt(KEY_DAY, day).apply()
    }

    fun toggleFavorite(id: String) {
        if (!favoriteExercises.remove(id)) favoriteExercises.add(id)
        prefs.edit().putStringSet(KEY_FAV, favoriteExercises.toSet()).apply()
    }

    fun isFavorite(id: String): Boolean = favoriteExercises.contains(id)

    fun setExerciseDone(id: String, done: Boolean) {
        if (done) {
            if (!completedExercises.contains(id)) completedExercises.add(id)
        } else {
            completedExercises.remove(id)
        }
        prefs.edit().putStringSet(KEY_DONE, completedExercises.toSet()).apply()
    }

    fun toggleExerciseDone(id: String) = setExerciseDone(id, !completedExercises.contains(id))

    fun isExerciseDone(id: String): Boolean = completedExercises.contains(id)

    fun toggleMeal(key: String) {
        if (!eatenMeals.remove(key)) eatenMeals.add(key)
        prefs.edit().putStringSet(KEY_MEALS, eatenMeals.toSet()).apply()
    }

    fun isMealEaten(key: String): Boolean = eatenMeals.contains(key)

    fun resetToday() {
        completedExercises.clear()
        eatenMeals.clear()
        prefs.edit().remove(KEY_DONE).remove(KEY_MEALS).apply()
    }

    // --- Derived progress (read inside composition for live updates) ---------

    val exerciseProgress: Float
        get() = if (Catalog.exercises.isEmpty()) 0f
        else completedExercises.size.toFloat() / Catalog.exercises.size * 100f

    val dietProgress: Float
        get() = if (Catalog.totalMealItems == 0) 0f
        else eatenMeals.size.toFloat() / Catalog.totalMealItems * 100f

    private companion object {
        const val KEY_NAME = "userName"
        const val KEY_CATEGORY = "category"
        const val KEY_LEVEL = "level"
        const val KEY_DAY = "day"
        const val KEY_DONE = "doneExercises"
        const val KEY_FAV = "favoriteExercises"
        const val KEY_MEALS = "eatenMeals"
    }
}
