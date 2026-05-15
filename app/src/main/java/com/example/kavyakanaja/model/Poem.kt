package com.example.kavyakanaja.model

data class Poem(
    val id: Int,
    val title: String,
    val poet: String,
    val poetBio: String,
    val content: String,
    val bhavartha: String,
    val meanings: Map<String, String>,
    val audioFileName: String,
)
