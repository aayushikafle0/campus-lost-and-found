package com.example.campuslostandfound

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ResultsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_results)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val playerName = intent.getStringExtra("playerName") ?: "Player"
        val score = intent.getIntExtra("score", 0)
        val totalClues = intent.getIntExtra("totalClues", 5)

        findViewById<TextView>(R.id.resultMessage).text =
            "$playerName, you found $score out of $totalClues items!"

        findViewById<Button>(R.id.playAgainButton).setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }

        findViewById<Button>(R.id.shareScoreButton).setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "I found $score out of $totalClues items in Campus Lost and Found!"
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Share your score"))
        }
    }
}