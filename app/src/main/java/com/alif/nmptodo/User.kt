package com.alif.nmptodo

data class User(
    val id: Int,
    val username: String,
    var xp: Int,
    var gold: Int,
    var skin: Int,
    var job: String,
    val rank: String? = null,
    val xp_penalty: Int = 0
)
