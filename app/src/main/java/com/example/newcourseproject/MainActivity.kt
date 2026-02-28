package com.example.newcourseproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var gameManager: GameManager
    private lateinit var adapter: TaskAdapter
    private lateinit var tasks: MutableList<Task>

    private lateinit var tvLevel: TextView
    private lateinit var tvExp: TextView
    private lateinit var pbExp: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameManager = GameManager(this)
        tasks = gameManager.getTasks()

        setupUI()
        updateStats()
        setupRecyclerView()
        setupNavigation()
    }

    private fun setupUI() {
        tvLevel = findViewById(R.id.tvLevel)
        tvExp = findViewById(R.id.tvExp)
        pbExp = findViewById(R.id.pbExp)
    }

    private fun updateStats() {
        tvLevel.text = "Level: ${gameManager.currentLevel}"
        tvExp.text = "EXP: ${gameManager.currentExp}/${gameManager.nextLevelExp}"
        pbExp.max = gameManager.nextLevelExp
        pbExp.progress = gameManager.currentExp
    }

    private fun setupRecyclerView() {
        val rvTasks = findViewById<RecyclerView>(R.id.rvTasks)
        adapter = TaskAdapter(tasks, 
            onTaskCompleted = { task ->
                val endTime = System.currentTimeMillis()
                val durationMs = endTime - task.startTime
                
                val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
                val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60
                
                val timeTaken = if (hours > 0) {
                    String.format("%dh %dm %ds", hours, minutes, seconds)
                } else if (minutes > 0) {
                    String.format("%dm %ds", minutes, seconds)
                } else {
                    String.format("%ds", seconds)
                }

                val leveledUp = gameManager.addExp(task.difficulty.expValue)
                gameManager.addCompletedTask(task.name, timeTaken)
                
                val position = tasks.indexOf(task)
                if (position != -1) {
                    tasks.removeAt(position)
                    adapter.notifyItemRemoved(position)
                }
                
                updateStats()
                gameManager.saveTasks(tasks)
                
                if (leveledUp) {
                    Toast.makeText(this, "LEVEL UP! Now Level ${gameManager.currentLevel}", Toast.LENGTH_SHORT).show()
                }
            },
            onProgressChanged = {
                gameManager.saveTasks(tasks)
            }
        )
        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = adapter
    }

    private fun setupNavigation() {
        findViewById<Button>(R.id.btnGoToTasks).setOnClickListener {
            // Already here
        }
        findViewById<Button>(R.id.btnGoToCreate).setOnClickListener {
            startActivity(Intent(this, CreateTaskActivity::class.java))
        }
        findViewById<Button>(R.id.btnGoToProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val newTasks = gameManager.getTasks()
        tasks.clear()
        tasks.addAll(newTasks)
        adapter.notifyDataSetChanged()
        updateStats()
    }
}
