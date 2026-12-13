package com.example.pddshka

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.Outline
import android.os.Bundle
import android.view.View
import android.view.ViewOutlineProvider
import android.view.ViewTreeObserver
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.view.isVisible
import com.example.pddshka.data.Question
import com.example.pddshka.data.QuestionsRepository
import com.example.pddshka.data.ScoreManager
import com.example.pddshka.databinding.ActivityRouletteBinding

class RouletteActivity : BaseQuizActivity() {

    private lateinit var bindingR: ActivityRouletteBinding
    private lateinit var scoreManager: ScoreManager
    private val baseQuestions = QuestionsRepository.allQuestions
    private var spinInProgress = false
    private var animator: ValueAnimator? = null
    private val REPEAT = 4
    private var slotSizePx = 0
    private var slotMarginPx = 0
    private var slotTotalPx = 0
    private var edgeSpacerCount = 0
    private var rouletteReady = false

    override fun getTitleText(): String = getString(R.string.title_roulette)
    override fun loadQuestions(): List<Question> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bindingR = ActivityRouletteBinding.inflate(layoutInflater)
        setContentView(bindingR.root)

        scoreManager = ScoreManager(this)
        score = scoreManager.getScore()

        bindingR.tvScore.text = getString(R.string.score_format, score)

        bindingR.flRoulette.clipToOutline = true
        bindingR.flRoulette.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                if (view.width == 0 || view.height == 0) return
                val radius = 16 * resources.displayMetrics.density
                outline.setRoundRect(0, 0, view.width, view.height, radius)
            }
        }

        bindingR.btnBack.setOnClickListener { finish() }
        bindingR.btnSpin.setOnClickListener { spin() }
        bindingR.btnSpin.isEnabled = false

        bindingR.tvScore.text = getString(R.string.score_format, score)

        bindingR.hsvRoulette.viewTreeObserver.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    if (bindingR.hsvRoulette.width <= 0) return
                    bindingR.hsvRoulette.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    buildRouletteSlots()
                }
            }
        )
    }
    private fun buildRouletteSlots() {
        bindingR.llSlots.removeAllViews()
        rouletteReady = false

        val density = resources.displayMetrics.density
        slotSizePx = (72 * density).toInt()
        slotMarginPx = (8 * density).toInt()
        slotTotalPx = slotSizePx + slotMarginPx * 2

        val viewWidth = bindingR.hsvRoulette.width
        if (viewWidth <= 0) return

        edgeSpacerCount = (viewWidth / 2) / slotTotalPx + 1

        repeat(edgeSpacerCount) { addSpacer() }

        repeat(REPEAT) {
            baseQuestions.forEachIndexed { index, q ->
                val iv = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(slotSizePx, slotSizePx).apply {
                        marginStart = slotMarginPx
                        marginEnd = slotMarginPx
                    }
                    setImageResource(q.signResId)
                    setBackgroundResource(R.drawable.bg_roulette_slot)
                    setPadding(8, 8, 8, 8)
                    tag = index
                }
                bindingR.llSlots.addView(iv)
            }
        }

        repeat(edgeSpacerCount + baseQuestions.size * 2) { addSpacer() }

        bindingR.llSlots.post {
            bindingR.llSlots.post {
                val startX = computeScrollXForCopy(REPEAT / 2, 0)
                if (startX >= 0) bindingR.hsvRoulette.scrollTo(startX, 0)
                rouletteReady = true
                bindingR.btnSpin.isEnabled = true
            }
        }
    }
    private fun addSpacer() {
        val v = View(this)
        v.layoutParams = LinearLayout.LayoutParams(slotSizePx, slotSizePx).apply {
            marginStart = slotMarginPx
            marginEnd = slotMarginPx
        }
        bindingR.llSlots.addView(v)
    }

    private fun copyWidthPx(): Int = baseQuestions.size * slotTotalPx
    private fun computeScrollXForCopy(copyIndex: Int, signIndex: Int): Int {
        val childIndex = edgeSpacerCount + copyIndex * baseQuestions.size + signIndex
        val child = bindingR.llSlots.getChildAt(childIndex) ?: return -1
        val viewCenter = bindingR.hsvRoulette.width / 2
        val childCenter = child.left + child.width / 2
        return childCenter - viewCenter
    }
    private fun isReachable(targetScroll: Int): Boolean {
        val maxScroll = (bindingR.llSlots.width - bindingR.hsvRoulette.width).coerceAtLeast(0)
        return targetScroll in 0..maxScroll
    }
    private fun normalizeScroll() {
        val copyW = copyWidthPx()
        if (copyW <= 0) return
        val edge = edgeSpacerCount * slotTotalPx
        var x = bindingR.hsvRoulette.scrollX

        if (x < edge) {
            while (x < edge) x += copyW
        } else if (x >= edge + copyW) {
            while (x >= edge + copyW) x -= copyW
        }

        if (x != bindingR.hsvRoulette.scrollX) {
            bindingR.hsvRoulette.scrollTo(x, 0)
        }
    }

    private fun spin() {
        if (spinInProgress) return
        if (!rouletteReady) return

        spinInProgress = true
        bindingR.btnSpin.isEnabled = false
        bindingR.tvResult.isVisible = false
        resetAnswers()

        animator?.cancel()

        val randomSignIndex = (0 until baseQuestions.size).random()

        var targetCopy = REPEAT - 1
        var targetScroll = computeScrollXForCopy(targetCopy, randomSignIndex)
        while (targetCopy > 0 && (targetScroll < 0 || !isReachable(targetScroll))) {
            targetCopy--
            targetScroll = computeScrollXForCopy(targetCopy, randomSignIndex)
        }

        if (targetScroll < 0) {
            spinInProgress = false
            bindingR.btnSpin.isEnabled = true
            return
        }

        val startScroll = bindingR.hsvRoulette.scrollX
        if (targetScroll <= startScroll) {
            val newStart = computeScrollXForCopy(0, 0)
            if (newStart >= 0) bindingR.hsvRoulette.scrollTo(newStart, 0)
        }

        val realStart = bindingR.hsvRoulette.scrollX

        animator = ValueAnimator.ofInt(realStart, targetScroll).apply {
            duration = 2000L
            interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { va ->
                bindingR.hsvRoulette.scrollTo(va.animatedValue as Int, 0)
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    bindingR.hsvRoulette.scrollTo(targetScroll, 0)
                    normalizeScroll()
                    spinInProgress = false
                    bindingR.btnSpin.isEnabled = true
                    onSignDropped(randomSignIndex)
                }
            })
            start()
        }
    }
    private fun onSignDropped(signIndex: Int) {
        val q = baseQuestions[signIndex]
        bindingR.tvQuestion.text = q.questionText
        bindingR.tvQuestion.isVisible = true
        bindingR.llAnswers.isVisible = true

        val buttons = listOf(
            bindingR.btnAnswer1, bindingR.btnAnswer2,
            bindingR.btnAnswer3, bindingR.btnAnswer4
        )
        buttons.forEachIndexed { i, b ->
            b.text = q.options[i]
            b.isEnabled = true
            setButtonBackground(b, R.drawable.bg_answer_default)
            b.setOnClickListener { checkAnswer(i, q) }
        }
    }
    private fun checkAnswer(index: Int, q: Question) {
        val buttons = listOf(
            bindingR.btnAnswer1, bindingR.btnAnswer2,
            bindingR.btnAnswer3, bindingR.btnAnswer4
        )
        buttons.forEach { it.isEnabled = false }

        if (index == q.correctIndex) {
            setButtonBackground(buttons[index], R.drawable.bg_answer_correct)
            bindingR.tvResult.text = getString(R.string.result_correct)
            bindingR.tvResult.setTextColor(Color.parseColor("#2E7D32"))
            window.statusBarColor = Color.parseColor("#2E7D32")
            score++
            scoreManager.saveScore(score)
            bindingR.tvScore.text = getString(R.string.score_format, score)

        } else {
            setButtonBackground(buttons[index], R.drawable.bg_answer_wrong)
            setButtonBackground(buttons[q.correctIndex], R.drawable.bg_answer_correct)

            bindingR.tvResult.text = getString(R.string.result_wrong, q.options[q.correctIndex]) + "\nСчёт сброшен!"
            bindingR.tvResult.setTextColor(Color.parseColor("#C62828"))
            window.statusBarColor = Color.parseColor("#C62828")

            score = 0
            scoreManager.saveScore(score)
            bindingR.tvScore.text = getString(R.string.score_format, score)
        }

        bindingR.tvResult.isVisible = true
    }
    private fun resetAnswers() {
        bindingR.tvQuestion.isVisible = false
        bindingR.llAnswers.isVisible = false
        listOf(
            bindingR.btnAnswer1, bindingR.btnAnswer2,
            bindingR.btnAnswer3, bindingR.btnAnswer4
        ).forEach {
            it.isEnabled = true
            setButtonBackground(it, R.drawable.bg_answer_default)
            it.text = ""
            it.setOnClickListener(null)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        animator?.cancel()
    }
}