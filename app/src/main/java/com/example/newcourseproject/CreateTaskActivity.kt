package com.example.newcourseproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CreateTaskActivity : AppCompatActivity() {
    private lateinit var gameManager: GameManager
    private var editingTaskId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_task)

        gameManager = GameManager(this)

        val tvCreateTitle = findViewById<TextView>(R.id.tvCreateTitle)
        val etTaskName = findViewById<EditText>(R.id.etTaskName)
        val rgDifficulty = findViewById<RadioGroup>(R.id.rgDifficulty)
        val btnSaveTask = findViewById<Button>(R.id.btnSaveTask)

        // Check if we are editing
        editingTaskId = intent.getLongExtra("TASK_ID", -1L).takeIf { it != -1L }
        
        if (editingTaskId != null) {
            tvCreateTitle.text = "Update Quest"
            btnSaveTask.text = "Save Changes"
            val taskToEdit = gameManager.getTasks().find { it.id == editingTaskId }
            taskToEdit?.let {
                etTaskName.setText(it.name)
                when (it.difficulty) {
                    Difficulty.EASY -> findViewById<RadioButton>(R.id.rbEasy).isChecked = true
                    Difficulty.MEDIUM -> findViewById<RadioButton>(R.id.rbMedium).isChecked = true
                    Difficulty.HARD -> findViewById<RadioButton>(R.id.rbHard).isChecked = true
                }
            }
        }

        btnSaveTask.setOnClickListener {
            val name = etTaskName.text.toString()
            if (name.isBlank()) {
                Toast.makeText(this, "Please enter a quest name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val difficulty = when (rgDifficulty.checkedRadioButtonId) {
                R.id.rbEasy -> Difficulty.EASY
                R.id.rbMedium -> Difficulty.MEDIUM
                R.id.rbHard -> Difficulty.HARD
                else -> Difficulty.EASY
            }

            val currentTasks = gameManager.getTasks()
            
            if (editingTaskId != null) {
                val index = currentTasks.indexOfFirst { it.id == editingTaskId }
                if (index != -1) {
                    val updatedTask = currentTasks[index].copy(name = name, difficulty = difficulty)
                    currentTasks[index] = updatedTask
                    Toast.makeText(this, "Quest Updated!", Toast.LENGTH_SHORT).show()
                }
            } else {
                val newTask = Task(name = name, difficulty = difficulty)
                currentTasks.add(newTask)
                Toast.makeText(this, "Quest Accepted!", Toast.LENGTH_SHORT).show()
            }
            
            gameManager.saveTasks(currentTasks)
            finish()
        }

        setupNavigation()
    }

    private fun setupNavigation() {
        findViewById<Button>(R.id.btnGoToTasks).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.btnGoToCreate).setOnClickListener {
            // Already here
        }
        findViewById<Button>(R.id.btnGoToProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }
}
