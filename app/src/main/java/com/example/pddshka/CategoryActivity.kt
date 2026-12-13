package com.example.pddshka

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pddshka.databinding.ActivityCategoryBinding

class CategoryActivity : AppCompatActivity() {

    private var _binding: ActivityCategoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnWarning.setOnClickListener { open(CategoryQuizActivity.CATEGORY_WARNING) }
        binding.btnProhibition.setOnClickListener { open(CategoryQuizActivity.CATEGORY_PROHIBITION) }
        binding.btnSpecial.setOnClickListener { open(CategoryQuizActivity.CATEGORY_SPECIAL) }
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun open(category: String) {
        startActivity(Intent(this, CategoryQuizActivity::class.java)
            .putExtra(CategoryQuizActivity.EXTRA_CATEGORY, category))
    }

    override fun onDestroy() {
        super.onDestroy(); _binding = null
    }
}