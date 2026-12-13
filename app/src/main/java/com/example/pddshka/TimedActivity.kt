package com.example.pddshka

import com.example.pddshka.data.Question
import com.example.pddshka.data.QuestionsRepository

class TimedActivity : BaseQuizActivity() {

    override fun getTitleText(): String = getString(R.string.title_timed)

    override fun loadQuestions(): List<Question> =
        QuestionsRepository.allQuestions.shuffled()

    override fun useTimer(): Boolean = true
}