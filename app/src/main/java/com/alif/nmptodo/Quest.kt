package com.alif.nmptodo

data class Quest(
    val id: Int,
    val iduser: Int,
    val name: String,
    val difficulty: String,
    val detail: String?,
    val deadline: String,
    val recurring: Int,
    val repeater: Int?,
    val status: String,
    val remaining: Int
)
