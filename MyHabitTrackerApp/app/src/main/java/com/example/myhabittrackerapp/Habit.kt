package com.example.myhabittrackerapp

import java.text.SimpleDateFormat
import java.util.*

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var size: String,
    var sizeType: String,
    var habitType: String,
    var isCompleted: Boolean = false,
    val createdDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
)
