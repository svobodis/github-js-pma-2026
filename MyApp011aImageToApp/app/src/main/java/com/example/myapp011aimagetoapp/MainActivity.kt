package com.example.myapp011aimagetoapp

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp011aimagetoapp.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // ViewBinding pro bezpečný přístup k prvkům z activity_main.xml
    private lateinit var binding: ActivityMainBinding
    private var currentImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Propojení XML layoutu s aktivitou
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Registrace "spouštěče", který otevře systémový výběr obsahu a počká na výsledek.
        val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { selectedUri ->
                currentImageUri = selectedUri

                // Reset rotace při výběru nového obrázku
                binding.ivImage.rotation = 0f
                binding.ivImage.setImageURI(selectedUri)

                // Aktivace tlačítek po výběru obrázku
                binding.btnRotate.isEnabled = true
                binding.btnShare.isEnabled = true

                // Zobrazení metadat / informací o obrázku
                displayImageInfo(selectedUri)
            }
        }

        // Reakce na kliknutí na tlačítko "Vybrat obrázek"
        binding.btnTakeImage.setOnClickListener {
            getContent.launch("image/*")
        }

        // Reakce na kliknutí na tlačítko "Otočit"
        binding.btnRotate.setOnClickListener {
            binding.ivImage.rotation = (binding.ivImage.rotation + 90f) % 360f
        }

        // Reakce na kliknutí na tlačítko "Sdílet"
        binding.btnShare.setOnClickListener {
            currentImageUri?.let { uri ->
                shareImage(uri)
            }
        }
    }

    private fun displayImageInfo(uri: Uri) {
        val (width, height) = getImageDimensions(uri)
        val fileSizeFormatted = getFileSizeFormatted(uri)

        val infoText = StringBuilder()
        if (width > 0 && height > 0) {
            infoText.append("Rozlišení: $width × $height px")
        }
        if (fileSizeFormatted.isNotEmpty()) {
            if (infoText.isNotEmpty()) infoText.append(" | ")
            infoText.append("Velikost: $fileSizeFormatted")
        }

        binding.tvImageInfo.text = if (infoText.isNotEmpty()) {
            infoText.toString()
        } else {
            "Informace o obrázku nejsou k dispozici"
        }
    }

    private fun getImageDimensions(uri: Uri): Pair<Int, Int> {
        return try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                BitmapFactory.decodeStream(inputStream, null, options)
                Pair(options.outWidth, options.outHeight)
            } ?: Pair(0, 0)
        } catch (_: Exception) {
            Pair(0, 0)
        }
    }

    private fun getFileSizeFormatted(uri: Uri): String {
        var sizeInBytes: Long = -1

        try {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1 && cursor.moveToFirst()) {
                    sizeInBytes = cursor.getLong(sizeIndex)
                }
            }
        } catch (_: Exception) {}

        if (sizeInBytes <= 0) {
            try {
                contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    sizeInBytes = pfd.statSize
                }
            } catch (_: Exception) {}
        }

        if (sizeInBytes <= 0) return ""

        return when {
            sizeInBytes < 1024 -> "$sizeInBytes B"
            sizeInBytes < 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f KB", sizeInBytes / 1024.0)
            else -> String.format(Locale.getDefault(), "%.2f MB", sizeInBytes / (1024.0 * 1024.0))
        }
    }

    private fun shareImage(uri: Uri) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "Sdílet obrázek přes"))
    }
}