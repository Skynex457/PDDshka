package com.example.pddshka

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pddshka.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnAuthor.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
        binding.btnCategoryMode.setOnClickListener {
            startActivity(Intent(this, CategoryActivity::class.java))
        }
        binding.btnRouletteMode.setOnClickListener {
            startActivity(Intent(this, RouletteActivity::class.java))
        }
        binding.btnTimedMode.setOnClickListener {
            startActivity(Intent(this, TimedActivity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}