package com.example.myapp016arestapi

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp016arestapi.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Veřejné API pro programátorské vtipy (safe-mode filtruje nevhodný obsah)
    private val apiUrl = "https://v2.jokeapi.dev/joke/Programming?safe-mode&type=twopart"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Načtení nového vtipu po kliknutí na tlačítko
        binding.btnLoadJoke.setOnClickListener {
            loadJoke()
        }

        // Volitelně: načteme první vtip rovnou při spuštění aplikace
        loadJoke()
    }

    private fun loadJoke() {
        // Spustíme korutinu navázanou na životní cyklus aktivity (při zavření aplikace se sama zruší)
        lifecycleScope.launch {
            // 1. Příprava UI před stahováním (běží na hlavním vlákně)
            binding.progressBar.visibility = View.VISIBLE
            binding.btnLoadJoke.isEnabled = false

            try {
                // 2. Přepnutí na vlákno na pozadí (Dispatchers.IO) pro síťový požadavek
                val responseText = withContext(Dispatchers.IO) {
                    URL(apiUrl).readText()
                }

                // 3. Zpracování JSON odpovědi
                val json = JSONObject(responseText)
                val setup = json.getString("setup")
                val delivery = json.getString("delivery")

                // 4. Zobrazení výsledku v UI (jsme zpět na hlavním vlákně)
                binding.tvSetup.text = setup
                binding.tvDelivery.text = delivery

            } catch (e: Exception) {
                // Ošetření chyby (např. vypnutý internet nebo nedostupný server)
                binding.tvSetup.text = "Nepodařilo se načíst data."
                binding.tvDelivery.text = "Zkontroluj připojení k internetu."
                Toast.makeText(
                    this@MainActivity,
                    "Chyba připojení: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                // 5. Blok finally se provede vždy (při úspěchu i při chybě)
                binding.progressBar.visibility = View.GONE
                binding.btnLoadJoke.isEnabled = true
            }
        }
    }
}