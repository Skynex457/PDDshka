package com.example.pddshka.data

import com.example.pddshka.R

object QuestionsRepository {

    val warningQuestions = listOf(
        Question(
            signResId = R.drawable.ic_sign_crosswalk,
            questionText = "Что означает этот знак?",
            options = listOf("Пешеходный переход", "Дети", "Дорожные работы", "Остановка запрещена"),
            correctIndex = 0
        ),
        Question(
            signResId = R.drawable.ic_sign_warning,
            questionText = "Что означает этот знак?",
            options = listOf("Опасный поворот", "Прочие опасности", "Неровная дорога", "Скользкая дорога"),
            correctIndex = 1
        )
    )

    val prohibitionQuestions = listOf(
        Question(
            signResId = R.drawable.ic_sign_no_entry,
            questionText = "Что означает этот знак?",
            options = listOf("Въезд запрещён", "Движение запрещено", "Остановка запрещена", "Стоянка запрещена"),
            correctIndex = 0
        ),
        Question(
            signResId = R.drawable.ic_sign_speed,
            questionText = "Какой скоростной режим устанавливает этот знак?",
            options = listOf("Не более 40 км/ч", "Не более 60 км/ч", "Не более 80 км/ч", "Рекомендуемая 60 км/ч"),
            correctIndex = 1
        )
    )

    val specialQuestions = listOf(
        Question(
            signResId = R.drawable.ic_sign_stop,
            questionText = "Что означает этот знак?",
            options = listOf("Движение без остановки запрещено", "Стоп-линия", "Уступи дорогу", "Главная дорога"),
            correctIndex = 0
        ),
        Question(
            signResId = R.drawable.ic_sign_parking,
            questionText = "Что означает этот знак?",
            options = listOf("Место стоянки", "Парковка запрещена", "Место остановки автобуса", "Пункт питания"),
            correctIndex = 0
        )
    )

    val allQuestions = warningQuestions + prohibitionQuestions + specialQuestions
}