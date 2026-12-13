package com.example.pddshka.data

import android.content.Context
import android.content.SharedPreferences

class ScoreManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("pdd_scores", Context.MODE_PRIVATE)

    fun getScore(): Int = prefs.getInt(KEY_SCORE, 0)

    fun saveScore(score: Int) {
        prefs.edit().putInt(KEY_SCORE, score).apply()
    }

    fun incrementScore(currentScore: Int): Int {
        val newScore = currentScore + 1
        saveScore(newScore)
        return newScore
    }

    fun resetScore() {
        prefs.edit().remove(KEY_SCORE).apply()
    }

    companion object {
        private const val KEY_SCORE = "roulette_score"
    }
}