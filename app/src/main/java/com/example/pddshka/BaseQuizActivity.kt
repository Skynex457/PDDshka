package com.example.pddshka

import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.pddshka.data.Question
import com.example.pddshka.databinding.ActivityQuizBinding
abstract class BaseQuizActivity : AppCompatActivity() {

    private var _binding: ActivityQuizBinding? = null
    protected val binding get() = _binding!!

    protected var questions: List<Question> = emptyList()
    protected var currentIndex = 0
    protected var score = 0
    protected var answerLocked = false
    protected var timer: CountDownTimer? = null

    protected abstract fun getTitleText(): String
    protected abstract fun loadQuestions(): List<Question>
    protected open fun useTimer(): Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.tvQuizTitle.text = getTitleText()
        questions = loadQuestions()

        binding.btnNext.setOnClickListener { goNext() }
        if (useTimer()) startTimer()
        showQuestion()
    }
    protected fun startTimer() {
        timer?.cancel()
        binding.tvTimer.isVisible = true
        timer = object : CountDownTimer(60_000L, 1000L) {
            override fun onTick(ms: Long) {
                binding.tvTimer.text = getString(R.string.timer_format, ms / 1000)
            }
            override fun onFinish() {
                finishQuiz()
            }
        }.start()
    }
    protected fun showQuestion() {
        if (currentIndex >= questions.size) {
            finishQuiz()
            return
        }
        answerLocked = false
        val q = questions[currentIndex]
        binding.ivSign.setImageResource(q.signResId)
        binding.tvQuestion.text = q.questionText
        binding.tvResult.isVisible = false
        binding.btnNext.isVisible = false

        val btns = listOf(binding.btnAnswer1, binding.btnAnswer2, binding.btnAnswer3, binding.btnAnswer4)
        btns.forEachIndexed { i, b ->
            b.text = q.options[i]
            b.isEnabled = true
            setButtonBackground(b, R.drawable.bg_answer_default)
            b.setOnClickListener { onAnswerSelected(i, q) }
        }
    }
    private fun onAnswerSelected(index: Int, q: Question) {
        if (answerLocked) return
        answerLocked = true

        val btns = listOf(binding.btnAnswer1, binding.btnAnswer2, binding.btnAnswer3, binding.btnAnswer4)
        btns.forEach { it.isEnabled = false }

        if (index == q.correctIndex) {
            setButtonBackground(btns[index], R.drawable.bg_answer_correct)
            binding.tvResult.text = getString(R.string.result_correct)
            binding.tvResult.setTextColor(Color.parseColor("#2E7D32"))
            score++
            window.statusBarColor = Color.parseColor("#2E7D32")
        } else {
            setButtonBackground(btns[index], R.drawable.bg_answer_wrong)
            setButtonBackground(btns[q.correctIndex], R.drawable.bg_answer_correct)
            binding.tvResult.text = getString(R.string.result_wrong, q.options[q.correctIndex])
            binding.tvResult.setTextColor(Color.parseColor("#C62828"))
            window.statusBarColor = Color.parseColor("#C62828")
        }
        binding.tvResult.isVisible = true
        binding.btnNext.isVisible = true
    }
    private fun goNext() {
        currentIndex++
        window.statusBarColor = getColor(R.color.primary)
        if (currentIndex >= questions.size) finishQuiz() else showQuestion()
    }
    protected fun finishQuiz() {
        timer?.cancel()
        timer = null

        binding.tvResult.text = if (useTimer())
            getString(R.string.result_time_finish, score)
        else
            getString(R.string.result_finish, score, questions.size)

        binding.tvResult.setTextColor(Color.parseColor("#1565C0"))
        binding.tvResult.isVisible = true
        binding.btnNext.text = getString(R.string.btn_restart)
        binding.btnNext.isVisible = true
        binding.btnNext.setOnClickListener { restart() }

        listOf(binding.btnAnswer1, binding.btnAnswer2, binding.btnAnswer3, binding.btnAnswer4)
            .forEach { it.isEnabled = false }
    }
    private fun restart() {
        currentIndex = 0
        score = 0
        binding.btnNext.text = getString(R.string.btn_next)
        binding.btnNext.setOnClickListener { goNext() }
        if (useTimer()) startTimer()
        showQuestion()
    }
    protected fun setButtonBackground(button: android.widget.Button, resId: Int) {
        button.backgroundTintList = null
        button.setBackgroundResource(resId)
    }
    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        _binding = null
    }
}