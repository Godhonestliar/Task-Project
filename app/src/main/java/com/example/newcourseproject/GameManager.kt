package com.example.newcourseproject

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class GameManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    var currentExp: Int
        get() = prefs.getInt("current_exp", 0)
        set(value) = prefs.edit().putInt("current_exp", value).apply()

    var currentLevel: Int
        get() = prefs.getInt("current_level", 1)
        set(value) = prefs.edit().putInt("current_level", value).apply()

    var nextLevelExp: Int
        get() = prefs.getInt("next_level_exp", 100)
        set(value) = prefs.edit().putInt("next_level_exp", value).apply()

    var age: Int
        get() = prefs.getInt("user_age", 0)
        set(value) = prefs.edit().putInt("user_age", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "Hero") ?: "Hero"
        set(value) = prefs.edit().putString("user_name", value).apply()

    fun addExp(amount: Int): Boolean {
        currentExp += amount
        var leveledUp = false
        while (currentExp >= nextLevelExp) {
            currentExp -= nextLevelExp
            currentLevel++
            nextLevelExp = (nextLevelExp * 1.10).toInt()
            leveledUp = true
        }
        return leveledUp
    }

    fun saveTasks(tasks: List<Task>) {
        val json = gson.toJson(tasks)
        prefs.edit().putString("tasks", json).apply()
    }

    fun getTasks(): MutableList<Task> {
        val json = prefs.getString("tasks", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Task>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addCompletedTask(taskName: String, timeTaken: String) {
        val completed = getCompletedTasks()
        val entry = "$taskName (Time: $timeTaken)"
        completed.add(0, entry) // Add to beginning
        if (completed.size > 10) completed.removeAt(completed.size - 1) // Keep last 10
        val json = gson.toJson(completed)
        prefs.edit().putString("completed_tasks", json).apply()
    }

    fun getCompletedTasks(): MutableList<String> {
        val json = prefs.getString("completed_tasks", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<String>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearAge() {
        prefs.edit().remove("user_age").apply()
    }

    fun clearName() {
        prefs.edit().remove("user_name").apply()
    }
}
