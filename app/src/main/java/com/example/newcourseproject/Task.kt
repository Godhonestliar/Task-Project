package com.example.newcourseproject

data class Task(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val difficulty: Difficulty,
    var progress: Int = 0,
    var isCompleted: Boolean = false,
    val startTime: Long = System.currentTimeMillis()
)

enum class Difficulty(val expValue: Int) {
    EASY(10),
    MEDIUM(25),
    HARD(50)
}
