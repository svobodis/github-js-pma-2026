package com.example.myapp010asharedtasklist

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp010asharedtasklist.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TaskAdapter

    private val collectionName = "tasks_2026"
    //proměnná pro uchování předchozího stavu seznamu
    private var previousTasks: List<Task> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = Firebase.firestore

        // Nastavení adapteru
        adapter = TaskAdapter(
            tasks = emptyList(),
            onChecked = { task -> toggleCompleted(task) },
            onDelete = { task -> deleteTask(task) },

        )

        binding.recyclerViewTasks.adapter = adapter
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)

        // Přidání úkolu
        binding.buttonAdd.setOnClickListener {
            val title = binding.inputTask.text.toString().trim()
            if (title.isNotEmpty()) {
                addTask(title)
                binding.inputTask.text.clear()
            }
        }
        createNotificationChannel()
        requestNotificationPermission()
        // Realtime sledování Firestore
        listenForTasks()
    }

    private fun addTask(title: String) {
        val task = Task(title = title, completed = false)
        db.collection(collectionName).add(task)
    }

    private fun toggleCompleted(task: Task) {
        // Vyhledá v databázi všechny dokumenty, které mají stejné title jako kliknutý úkol
        db.collection(collectionName)
            .whereEqualTo("title", task.title)
            .get()
            .addOnSuccessListener { docs ->
                // Pro každý nalezený dokument změní hodnotu "completed" na opačnou
                for (doc in docs) {
                    db.collection(collectionName)
                        .document(doc.id)
                        .update("completed", !task.completed)
                }
            }
    }

    private fun deleteTask(task: Task) {
        db.collection(collectionName)
            .whereEqualTo("title", task.title)
            .get()
            .addOnSuccessListener { docs ->
                for (doc in docs) {
                    db.collection(collectionName)
                        .document(doc.id)
                        .delete()
                }
            }
    }

    private fun listenForTasks() {
        db.collection(collectionName)
            // Sleduje kolekci tasks v reálném čase
            .addSnapshotListener { snapshots, _ ->

                // Převede dokumenty z Firestore na seznam objektů Task
                val taskList = snapshots?.toObjects(Task::class.java) ?: emptyList()

                // Porovná starý a nový seznam (detekce změn)
                detectChanges(previousTasks, taskList)

                // Uložíme aktuální stav jako "předchozí"
                previousTasks = taskList

                // Aktualizuje RecyclerView novým seznamem úkolů
                adapter.submitList(taskList)
            }
    }
    private fun createNotificationChannel() {

        // NotificationChannel existuje až od Androidu O (API 26)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "tasks_channel",
                "Task Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
    private fun showNotification(title: String, message: String) {

        // Kontrola povolení pro notifikace (API 33+)
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return  // povolení není -> notifikaci nezobrazíme
            }
        }

        val builder = NotificationCompat.Builder(this, "tasks_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(this)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }
    // Porovná starý a nový seznam úkolů a zjistí, zda některý nebyl nově dokončen
    private fun detectChanges(oldList: List<Task>, newList: List<Task>) {

        newList.forEach { newTask ->

            // Najdeme odpovídající úkol ve starém seznamu
            val oldTask = oldList.find { it.title == newTask.title }

            // Pokud dříve nebyl dokončený, ale teď je → zobrazíme notifikaci
            if (oldTask != null && !oldTask.completed && newTask.completed) {
                showNotification(
                    "Úkol dokončen",
                    "Úkol „${newTask.title}“ byl označen jako hotový."
                )
            }
        }
    }
}