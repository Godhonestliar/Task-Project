package com.example.newcourseproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {
    private lateinit var gameManager: GameManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        gameManager = GameManager(this)

        val etName = findViewById<EditText>(R.id.etName)
        val btnUpdateName = findViewById<Button>(R.id.btnUpdateName)
        val btnDeleteName = findViewById<Button>(R.id.btnDeleteName)
        
        val etAge = findViewById<EditText>(R.id.etAge)
        val btnUpdateAge = findViewById<Button>(R.id.btnUpdateAge)
        val btnDeleteAge = findViewById<Button>(R.id.btnDeleteAge)
        
        val tvLevelInfo = findViewById<TextView>(R.id.tvLevelInfo)
        val tvExpRemaining = findViewById<TextView>(R.id.tvExpRemaining)
        val tvCompletedTasksList = findViewById<TextView>(R.id.tvCompletedTasksList)

        // Initial setup for Name
        etName.setText(gameManager.userName)

        btnUpdateName.setOnClickListener {
            val nameStr = etName.text.toString()
            if (nameStr.isNotEmpty()) {
                gameManager.userName = nameStr
                Toast.makeText(this, "Name updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show()
            }
        }

        btnDeleteName.setOnClickListener {
            gameManager.clearName()
            etName.setText("Hero")
            Toast.makeText(this, "Name reset to default", Toast.LENGTH_SHORT).show()
        }

        // Initial setup for Age
        val currentAge = gameManager.age
        if (currentAge > 0) {
            etAge.setText(currentAge.toString())
        }

        btnUpdateAge.setOnClickListener {
            val ageStr = etAge.text.toString()
            if (ageStr.isNotEmpty()) {
                gameManager.age = ageStr.toInt()
                Toast.makeText(this, "Age updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter an age", Toast.LENGTH_SHORT).show()
            }
        }

        btnDeleteAge.setOnClickListener {
            gameManager.clearAge()
            etAge.setText("")
            Toast.makeText(this, "Age deleted", Toast.LENGTH_SHORT).show()
        }

        // Stats
        tvLevelInfo.text = "Level ${gameManager.currentLevel}"
        val remaining = gameManager.nextLevelExp - gameManager.currentExp
        tvExpRemaining.text = "EXP needed for next level: $remaining"

        // Completed tasks
        val completed = gameManager.getCompletedTasks()
        if (completed.isNotEmpty()) {
            tvCompletedTasksList.text = completed.joinToString("\n") { "• $it" }
        } else {
            tvCompletedTasksList.text = "No quests finished yet. Get to work, Hero!"
        }

        setupNavigation()
    }

    private fun setupNavigation() {
        findViewById<Button>(R.id.btnGoToTasks).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.btnGoToCreate).setOnClickListener {
            startActivity(Intent(this, CreateTaskActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.btnGoToProfile).setOnClickListener {
            // Already here
        }
    }
}
