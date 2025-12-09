package com.baruna240.prak8

data class Book(
    var id: String? = null,
    val title: String? = null,
    val des: String? = null,
    val releaseDate: String? = null,
    val isCompleted: Boolean = false // Properti status selesai
)