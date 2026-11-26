package com.example.noteapp

data class Note(
    val id: Int,
    val date: String,
    val content: String,
    val category: String = "Other",
    val imageUri: String? = null
)