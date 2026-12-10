package com.nicopaul.mankuro.models

import java.io.Serializable

data class Work(
    val id: Int,
    var title: String,
    var type: String,
    var currentChapter: Int,
    var totalChapters: Int,
    var rating: Double
) : Serializable
