package com.alif.nmptodo

data class Quest(
    val id: Int,
    val user_id: Int,
    val name: String,
    val difficulty: String,
    val detail: String?,
    val deadline: String,
    val is_recurring: Int,
    val interval_days: Int?,
    val status: String,
    val days_left: Int
)
