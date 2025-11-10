package com.example.myhabittrackerapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HabitAdapter(
    private val habits: List<Habit>,
    private val onHabitAction: (Habit, String) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit)
    }

    override fun getItemCount(): Int = habits.size

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val habitName: TextView = itemView.findViewById(R.id.habit_name)
        private val habitSize: TextView = itemView.findViewById(R.id.habit_size)
        private val habitCheckbox: CheckBox = itemView.findViewById(R.id.habit_checkbox)
        private val editButton: ImageView = itemView.findViewById(R.id.edit_button)
        private val deleteButton: ImageView = itemView.findViewById(R.id.delete_button)
        
        private var currentHabit: Habit? = null

        fun bind(habit: Habit) {
            // Store reference to current habit
            currentHabit = habit
            
            habitName.text = habit.name
            habitSize.text = "${habit.size} ${habit.sizeType}"
            
            // Remove previous listener to prevent conflicts
            habitCheckbox.setOnCheckedChangeListener(null)
            
            // Set the checkbox state
            habitCheckbox.isChecked = habit.isCompleted
            
            // Set new listener
            habitCheckbox.setOnCheckedChangeListener { _, isChecked ->
                // Only trigger action if the state actually changed
                if (currentHabit?.isCompleted != isChecked) {
                    currentHabit?.let { habit ->
                        onHabitAction(habit, "check")
                    }
                }
            }

            editButton.setOnClickListener {
                currentHabit?.let { habit ->
                    onHabitAction(habit, "edit")
                }
            }

            deleteButton.setOnClickListener {
                currentHabit?.let { habit ->
                    onHabitAction(habit, "delete")
                }
            }
        }
    }
}
