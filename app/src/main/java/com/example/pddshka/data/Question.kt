package com.example.pddshka.data

import androidx.annotation.DrawableRes

data class Question(
    @DrawableRes val signResId: Int,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int
)