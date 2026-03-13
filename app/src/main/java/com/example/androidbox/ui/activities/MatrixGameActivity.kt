package com.example.androidbox.ui.activities

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.example.androidbox.R
import com.example.androidbox.databinding.ActivityMatrixGameBinding

class MatrixGameActivity : AppCompatActivity() {
    lateinit var binding: ActivityMatrixGameBinding

    private var gridSize = 0
    private var totalBoxes = 0
    private var phase = 0
    private var coloredCount = 0

    // Phase Colors: Green → Blue → Yellow
    private val phaseColors = listOf(
        Color.GREEN,
        Color.BLUE,
        Color.YELLOW
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_matrix_game)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    private fun initView() {
        binding.btnStart.setOnClickListener {
            val num = binding.etNumber.text.toString().toIntOrNull()
            if (num == null || num !in 2..6) {
                binding.etNumber.error = "Enter number between 2 to 6"
                return@setOnClickListener
            }
            startGame(num)
        }

        binding.btnRemove.setOnClickListener {
            gridSize = 0
            totalBoxes = 0
            phase = 0
            coloredCount = 0
            binding.gridLayout.removeAllViews()
        }
    }

    private fun startGame(n: Int) {
        gridSize = n
        totalBoxes = n * n
        phase = 0
        coloredCount = 0

        binding.gridLayout.removeAllViews()
        binding.gridLayout.columnCount = n
        binding.gridLayout.rowCount = n

        val screenWidth = resources.displayMetrics.widthPixels
        val boxSize = screenWidth / n

        repeat(totalBoxes) {
            val box = View(this)

            val params = GridLayout.LayoutParams().apply {
                width = boxSize
                height = boxSize
                setMargins(6, 6, 6, 6)
            }

            box.layoutParams = params
            box.background = getBoxDrawable(Color.WHITE)

            box.setOnClickListener {
                handleBoxClick(box)
            }

            binding.gridLayout.addView(box)
        }
    }

    private fun getBoxDrawable(fillColor: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f
            setColor(fillColor)        // andar ka color
            setStroke(4, Color.BLACK)  // black border always
        }
    }

    private fun handleBoxClick(box: View) {

        val bgDrawable = box.background as GradientDrawable
        val currentColor = bgDrawable.color?.defaultColor
        val targetColor = phaseColors[phase]

        // Agar box already isi phase ka color hai → ignore tap
        if (currentColor == targetColor) return

        // Color change with border safe
        box.background = getBoxDrawable(targetColor)
        coloredCount++

        // All boxes done?
        if (coloredCount == totalBoxes) {
            nextPhase()
        }
    }

    private fun nextPhase() {
        phase++
        coloredCount = 0

        // All phases complete
        if (phase > 2) {
            showGameOverDialog()
            return
        }

        // Reset all boxes to white
        for (i in 0 until binding.gridLayout.childCount) {
            val box = binding.gridLayout.getChildAt(i)
//            box.setBackgroundColor(Color.WHITE)
            box.background = getBoxDrawable(Color.WHITE)
        }
    }

    private fun showGameOverDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Game Over 🎉")
            .setMessage("All boxes completed!")
            .setPositiveButton("Restart", null)
            .create()

        dialog.setOnShowListener {
            val restartBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            restartBtn.setOnClickListener {
                dialog.dismiss()
                gridSize = 0
                totalBoxes = 0
                phase = 0
                coloredCount = 0
                binding.gridLayout.removeAllViews()
            }
        }

        dialog.show()
    }
}