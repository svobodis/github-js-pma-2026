package com.example.myapp012arandomapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp012arandomapp.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    // ViewBinding – umožňuje bezpečně přistupovat k prvkům z activity_main.xml bez findViewById
    private lateinit var binding: ActivityMainBinding

    // Proměnná pro uložení tajného čísla, které uživatel hádá
    private var secretNumber = 0

    // Počítadlo pokusů v aktuálním kolo
    private var attempts = 0

    // Maximální hodnota rozsahu podle zvolené obtížnosti (výchozí 10)
    private var maxRange = 10

    // Seznam pro ukládání historie tipů v aktuální hře
    private val historyList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Propojení XML layoutu s touto aktivitou pomocí ViewBindingu
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hned po spuštění aplikace zahájíme novou hru podle výchozí obtížnosti
        newGame()

        // Reakce na změnu zvolené obtížnosti (RadioGroup)
        binding.rgDifficulty.setOnCheckedChangeListener { _, checkedId ->
            maxRange = when (checkedId) {
                R.id.rbRange50 -> 50
                R.id.rbRange100 -> 100
                else -> 10
            }
            // Při změně obtížnosti ihned vygenerujeme novou hru
            newGame()
        }

        // Reakce na kliknutí na tlačítko "Nová hra"
        binding.btnNewGame.setOnClickListener {
            newGame()
            Toast.makeText(this, "Nová hra byla spuštěna!", Toast.LENGTH_SHORT).show()
        }

        // Reakce na kliknutí na tlačítko "Zkontrolovat tip"
        binding.btnCheck.setOnClickListener {
            // Načteme text z EditTextu a převedeme ho na String
            val guessText = binding.etGuess.text.toString()

            // Bezpečný převod textu na celé číslo (Int).
            // Pokud je pole prázdné nebo neplatné, vrátí null místo toho, aby aplikace spadla.
            val guess = guessText.toIntOrNull()

            // Kontrola, zda uživatel vůbec zadal číslo
            if (guess == null) {
                Toast.makeText(this, "Musíš zadat číslo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Kontrola, zda je zadané číslo v povoleném rozsahu podle obtížnosti
            if (guess !in 1..maxRange) {
                Toast.makeText(this, "Zadej číslo od 1 do $maxRange!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Platný tip – přičteme 1 pokus
            attempts++

            val resultText: String
            when {
                guess == secretNumber -> {
                    resultText = "Správně :-) Počet pokusů: $attempts"
                    Toast.makeText(this, resultText, Toast.LENGTH_SHORT).show()

                    historyList.add("$guess (Správně)")
                    binding.tvFeedback.text = "Správně! Udělal/a jsi $attempts pokusů."
                    binding.tvAttempts.text = "Počet pokusů: $attempts"
                    binding.tvHistory.text = "Historie tipů: ${historyList.joinToString(", ")}"

                    // Vygenerujeme nové číslo pro další kolo a vynulujeme pokusy
                    generateSecretNumber()
                    attempts = 0
                    binding.etGuess.text.clear()
                    return@setOnClickListener
                }
                guess < secretNumber -> {
                    resultText = "Vedle! Zkus větší číslo."
                    Toast.makeText(this, resultText, Toast.LENGTH_SHORT).show()
                    historyList.add("$guess (větší)")
                }
                else -> {
                    resultText = "Vedle! Zkus menší číslo."
                    Toast.makeText(this, resultText, Toast.LENGTH_SHORT).show()
                    historyList.add("$guess (menší)")
                }
            }

            // Aktualizace textů přímo na obrazovce
            binding.tvFeedback.text = resultText
            binding.tvAttempts.text = "Počet pokusů: $attempts"
            binding.tvHistory.text = "Historie tipů: ${historyList.joinToString(", ")}"

            // Vyčistíme textové pole, aby uživatel nemusel předchozí tip ručně mazat
            binding.etGuess.text.clear()
        }
    }

    // Funkce pro restartování celé hry (vynulování počítadel, historie a vygenerování nového čísla)
    private fun newGame() {
        generateSecretNumber()
        attempts = 0
        historyList.clear()

        binding.tvInstruction.text = "Uhádni číslo v intervalu 1 až $maxRange"
        binding.tvFeedback.text = ""
        binding.tvAttempts.text = "Počet pokusů: 0"
        binding.tvHistory.text = "Historie tipů: -"
        binding.etGuess.text.clear()
    }

    // Pomocná funkces pro vygenerování náhodného čísla v intervalu 1 až maxRange
    private fun generateSecretNumber() {
        secretNumber = Random.nextInt(1, maxRange + 1)
    }
}