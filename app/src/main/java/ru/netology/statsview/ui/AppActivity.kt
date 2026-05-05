package ru.netology.statsview.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.SeekBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ru.netology.statsview.databinding.ActivityAppBinding

class AppActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAppBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityAppBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Кнопка: Заполнить на 25%
        binding.button25.setOnClickListener {
            binding.stats.data = listOf(250F, 250F, 250F, 250F)
        }

        // Кнопка: Заполнить на 50%
        binding.button50.setOnClickListener {
            binding.stats.data = listOf(500F, 500F, 500F, 500F)
        }

        // Кнопка: Заполнить на 75%
        binding.button75.setOnClickListener {
            binding.stats.data = listOf(750F, 750F, 750F, 750F)
        }

        // Кнопка: Заполнить на 100%
        binding.button100.setOnClickListener {
            binding.stats.data = listOf(1000F, 1000F, 1000F, 1000F)
        }

        // Кнопка: Случайные данные
        binding.buttonRandom.setOnClickListener {
            val randomData = listOf(
                (0..1000).random().toFloat(),
                (0..1000).random().toFloat(),
                (0..1000).random().toFloat(),
                (0..1000).random().toFloat(),
            )
            binding.stats.data = randomData
        }

        // Кнопка: Сброс (0%)
        binding.buttonReset.setOnClickListener {
            binding.stats.data = listOf(0F, 0F, 0F, 0F)
        }

        // Инициализация с тестовыми данными
        binding.stats.data = listOf(500F, 500F, 500F, 500F)
    }
}