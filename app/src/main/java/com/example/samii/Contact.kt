package com.example.samii

data class Contact(
    val name: String,
    val phone: String,
    val email: String,
    val initial: String = if (name.isNotEmpty()) name[0].uppercase() else "?"
)
