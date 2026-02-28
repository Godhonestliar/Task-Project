package com.example.newcourseproject

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onTaskCompleted: (Task) -> Unit,
    private val onProgressChanged: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val taskName: TextView = view.findViewById(R.id.taskName)
        val taskDifficulty: TextView = view.findViewById(R.id.taskDifficulty)
        val taskProgressBar: ProgressBar = view.findViewById(R.id.taskProgressBar)
        val tvProgressPercent: TextView = view.findViewById(R.id.tvProgressPercent)
        val btnIncreaseProgress: Button = view.findViewById(R.id.btnIncreaseProgress)
        val btnEditTask: Button = view.findViewById(R.id.btnEditTask)
        val btnComplete: Button = view.findViewById(R.id.btnComplete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.taskName.text = task.name
        holder.taskDifficulty.text = "Difficulty: ${task.difficulty.name} (${task.difficulty.expValue} EXP)"
        holder.taskProgressBar.progress = task.progress
        holder.tvProgressPercent.text = "${task.progress}%"

        holder.btnIncreaseProgress.setOnClickListener {
            if (task.progress < 100) {
                task.progress = (task.progress + 25).coerceAtMost(100)
                holder.taskProgressBar.progress = task.progress
                holder.tvProgressPercent.text = "${task.progress}%"
                onProgressChanged(task)
                holder.btnComplete.isEnabled = task.progress == 100
            }
        }

        holder.btnEditTask.setOnClickListener {
            val intent = Intent(holder.itemView.context, CreateTaskActivity::class.java).apply {
                putExtra("TASK_ID", task.id)
            }
            holder.itemView.context.startActivity(intent)
        }

        holder.btnComplete.isEnabled = task.progress == 100
        holder.btnComplete.setOnClickListener {
            task.isCompleted = true
            onTaskCompleted(task)
        }
    }

    override fun getItemCount() = tasks.size
}
