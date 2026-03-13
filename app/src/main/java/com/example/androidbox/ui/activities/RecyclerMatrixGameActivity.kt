package com.example.androidbox.ui.activities

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.GridLayoutManager
import com.example.androidbox.R
import com.example.androidbox.data.model.BoxItem
import com.example.androidbox.databinding.ActivityRecyclerMatrixGameBinding
import com.example.androidbox.ui.adapters.BoxAdapter

class RecyclerMatrixGameActivity : AppCompatActivity() {
    lateinit var binding: ActivityRecyclerMatrixGameBinding
    private var gridSize = 0
    private var totalBoxes = 0
    private var phase = 0
    private var filledCount = 0
    private var currentIndex = -1

    private val boxList = mutableListOf<BoxItem>()
    private lateinit var adapter: BoxAdapter

    private val phaseColors = listOf(
        Color.GREEN,
        Color.BLUE,
        Color.YELLOW
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_recycler_matrix_game)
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
    }

    private fun startGame(n: Int) {
        gridSize = n
        totalBoxes = n * n
        phase = 0
        filledCount = 0

        boxList.clear()
        repeat(totalBoxes) { boxList.add(BoxItem()) }

        adapter = BoxAdapter(boxList, gridSize) { index ->
            onBoxClicked(index)
        }

        binding.rvMatrix.layoutManager = GridLayoutManager(this, n)
        binding.rvMatrix.adapter = adapter

        startPhase()
    }

    private fun startPhase() {

        filledCount = 0

        boxList.forEach {
            it.color = Color.WHITE
            it.isFilled = false
            it.isCurrent = false
        }

        currentIndex = (0 until totalBoxes).random()

        val item = boxList[currentIndex]
        item.isCurrent = true
        item.color = phaseColors[phase]

        adapter.notifyDataSetChanged()
    }

    private fun onBoxClicked(index: Int) {
        // only current box clickable
        if (index != currentIndex) return

        fillRandomBox()
    }

    private fun fillRandomBox() {

        // current box ko filled karo
        val currentItem = boxList[currentIndex]
        currentItem.isFilled = true
        currentItem.isCurrent = false
        currentItem.color = phaseColors[phase]

        filledCount++

        // remaining unfilled boxes
        val remaining = mutableListOf<Int>()

        for (i in boxList.indices) {
            if (!boxList[i].isFilled) {
                remaining.add(i)
            }
        }

        // agar koi box nahi bacha
        if (remaining.isEmpty()) {
            Handler().postDelayed({
                nextPhase()
            }, 400)
            return
        }

        // agar sirf ek box bacha hai → auto fill
        if (remaining.size == 1) {

            val lastIndex = remaining[0]
            val lastItem = boxList[lastIndex]

            lastItem.isFilled = true
            lastItem.color = phaseColors[phase]

            adapter.notifyDataSetChanged()

            Handler().postDelayed({
                nextPhase()
            }, 400)

            return
        }

        // random next current
        val randomIndex = remaining.random()
        val nextItem = boxList[randomIndex]

        nextItem.isCurrent = true
        nextItem.color = phaseColors[phase]

        currentIndex = randomIndex

        adapter.notifyDataSetChanged()
    }

    private fun nextPhase() {
        phase++
        if (phase > 2) {
            showGameOverDialog()
            return
        }
        startPhase()
    }

    private fun showGameOverDialog() {
        AlertDialog.Builder(this)
            .setTitle("Game Over 🎉")
            .setMessage("All phases completed!")
            .setPositiveButton("Restart") { _, _ ->
                startGame(gridSize)
            }
            .show()
    }
}