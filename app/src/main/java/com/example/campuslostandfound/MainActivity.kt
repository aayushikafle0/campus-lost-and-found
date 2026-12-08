package com.example.campuslostandfound

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private data class Clue(
        val question: String,
        val locations: List<String>,
        val correctLocation: String
    )

    private val clues = arrayOf(
        Clue(
            "I left my goggles where we wore lab coats.",
            listOf("Library", "Science Lab", "Dining Hall"),
            "Science Lab"
        ),
        Clue(
            "My notebook is where I borrowed a book for class.",
            listOf("Library", "Gym", "Parking Lot"),
            "Library"
        ),
        Clue(
            "I left my water bottle next to the treadmill.",
            listOf("Student Union", "Library", "Gym"),
            "Gym"
        ),
        Clue(
            "My keys fell out while I was getting into my car.",
            listOf("Parking Lot", "Science Lab", "Library"),
            "Parking Lot"
        ),
        Clue(
            "I left my cap beside my lunch tray.",
            listOf("Gym", "Dining Hall", "Science Lab"),
            "Dining Hall"
        )
    )

    private var roundIndex = 0
    private var score = 0
    private var playerName = ""
    private var gameStarted = false

    private lateinit var welcomePanel: View
    private lateinit var gamePanel: View
    private lateinit var nameInput: EditText
    private lateinit var roundLabel: TextView
    private lateinit var scoreLabel: TextView
    private lateinit var clueLabel: TextView
    private lateinit var answerButtons: List<Button>
    private val resultsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                roundIndex = 0
                score = 0
                gameStarted = true
                showRound()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.gameToolbar)
        val rulesItem = toolbar.menu.add("Rules")
        rulesItem.setShowAsAction(android.view.MenuItem.SHOW_AS_ACTION_ALWAYS)
        rulesItem.setOnMenuItemClickListener {
            AlertDialog.Builder(this)
                .setTitle("How to Play")
                .setMessage(
                    "Read each clue and choose where the item was left. " +
                            "Each correct answer earns one point. The game ends after five clues."
                )
                .setPositiveButton("OK", null)
                .show()
            true
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        welcomePanel = findViewById(R.id.welcomePanel)
        gamePanel = findViewById(R.id.gamePanel)
        nameInput = findViewById(R.id.playerNameInput)
        roundLabel = findViewById(R.id.roundLabel)
        scoreLabel = findViewById(R.id.scoreLabel)
        clueLabel = findViewById(R.id.clueLabel)
        answerButtons = listOf(
            findViewById<Button>(R.id.answerOne),
            findViewById<Button>(R.id.answerTwo),
            findViewById<Button>(R.id.answerThree)
        )

        if (savedInstanceState != null) {
            roundIndex = savedInstanceState.getInt("roundIndex")
            score = savedInstanceState.getInt("score")
            playerName = savedInstanceState.getString("playerName").orEmpty()
            gameStarted = savedInstanceState.getBoolean("gameStarted")
        }

        findViewById<Button>(R.id.startGameButton).setOnClickListener {
            playerName = nameInput.text.toString().trim().ifBlank { "Player" }
            roundIndex = 0
            score = 0
            gameStarted = true

            val keyboard = getSystemService(Context.INPUT_METHOD_SERVICE)
                    as InputMethodManager
            keyboard.hideSoftInputFromWindow(nameInput.windowToken, 0)
            nameInput.clearFocus()

            showRound()
        }

        if (gameStarted) {
            showRound(animateClue = false)
        }
    }

    private fun showRound(animateClue: Boolean = true) {
        welcomePanel.visibility = View.GONE

        if (roundIndex == clues.size) {
            gamePanel.visibility = View.GONE
            showFinalScore()
            return
        }

        gamePanel.visibility = View.VISIBLE
        val clue = clues[roundIndex]
        roundLabel.text = "Clue ${roundIndex + 1} of ${clues.size}"
        scoreLabel.text = "Score: $score"
        clueLabel.text = clue.question
        clueLabel.animate().cancel()
        clueLabel.alpha = 1f
        if (animateClue) {
            clueLabel.alpha = 0f
            clueLabel.animate().alpha(1f).setDuration(280).start()
        }

        scoreLabel.setOnLongClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.secret_hint_title)
                .setMessage(getString(R.string.secret_hint_message, clue.correctLocation))
                .setPositiveButton(android.R.string.ok, null)
                .show()
            true
        }

        answerButtons.forEachIndexed { index, button ->
            val location = clue.locations[index]
            button.text = location
            button.setOnClickListener {
                if (location == clue.correctLocation) {
                    score++
                }
                roundIndex++
                showRound()
            }
        }
    }
    private fun showFinalScore() {
        val resultsIntent = Intent(this, ResultsActivity::class.java).apply {
            putExtra("playerName", playerName)
            putExtra("score", score)
            putExtra("totalClues", clues.size)
        }

        gameStarted = false
        welcomePanel.visibility = View.VISIBLE
        gamePanel.visibility = View.GONE

        resultsLauncher.launch(resultsIntent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("roundIndex", roundIndex)
        outState.putInt("score", score)
        outState.putString("playerName", playerName)
        outState.putBoolean("gameStarted", gameStarted)
    }
}