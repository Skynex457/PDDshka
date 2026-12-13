package com.example.pddshka

import com.example.pddshka.data.Question
import com.example.pddshka.data.QuestionsRepository

class CategoryQuizActivity : BaseQuizActivity() {

    companion object {
        const val EXTRA_CATEGORY = "extra_category"
        const val CATEGORY_WARNING = "warning"
        const val CATEGORY_PROHIBITION = "prohibition"
        const val CATEGORY_SPECIAL = "special"
    }

    override fun getTitleText(): String = when (category()) {
        CATEGORY_WARNING -> getString(R.string.btn_warning)
        CATEGORY_PROHIBITION -> getString(R.string.btn_prohibition)
        else -> getString(R.string.btn_special)
    }

    override fun loadQuestions(): List<Question> = when (category()) {
        CATEGORY_WARNING -> QuestionsRepository.warningQuestions
        CATEGORY_PROHIBITION -> QuestionsRepository.prohibitionQuestions
        else -> QuestionsRepository.specialQuestions
    }

    private fun category() = intent.getStringExtra(EXTRA_CATEGORY) ?: CATEGORY_WARNING
}