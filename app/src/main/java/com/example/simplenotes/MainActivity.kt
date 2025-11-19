package com.example.simplenotes

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.simplenotes.databinding.ActivityMainBinding
import com.example.simplenotes.databinding.DialogAddNoteBinding
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val database by lazy { NoteDatabase.getDatabase(this) }
    private lateinit var notesAdapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        notesAdapter = NotesAdapter(
            onNoteClick = { note ->
                // Можно добавить редактирование при клике на заметку
                showEditNoteDialog(note)
            },
            onDeleteClick = { note -> deleteNote(note) }
        )

        binding.recyclerView.apply {
            adapter = notesAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            database.noteDao().getAllNotes().collect { notesList ->
                notesAdapter.submitList(notesList)
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            showAddNoteDialog()
        }
    }

    private fun showAddNoteDialog() {
        val dialogBinding = DialogAddNoteBinding.inflate(layoutInflater)

        AlertDialog.Builder(this)
            .setTitle("Новая заметка")
            .setView(dialogBinding.root)
            .setPositiveButton("Добавить") { _, _ ->
                val title = dialogBinding.etTitle.text.toString()
                val content = dialogBinding.etContent.text.toString()

                if (title.isNotEmpty()) {
                    val newNote = Note(
                        title = title,
                        content = content,
                        timestamp = System.currentTimeMillis()
                    )
                    insertNote(newNote)
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEditNoteDialog(note: Note) {
        val dialogBinding = DialogAddNoteBinding.inflate(layoutInflater)
        dialogBinding.etTitle.setText(note.title)
        dialogBinding.etContent.setText(note.content)

        AlertDialog.Builder(this)
            .setTitle("Редактировать заметку")
            .setView(dialogBinding.root)
            .setPositiveButton("Сохранить") { _, _ ->
                val title = dialogBinding.etTitle.text.toString()
                val content = dialogBinding.etContent.text.toString()

                if (title.isNotEmpty()) {
                    val updatedNote = note.copy(
                        title = title,
                        content = content
                    )
                    insertNote(updatedNote)
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun insertNote(note: Note) {
        lifecycleScope.launch {
            database.noteDao().insert(note)
        }
    }

    private fun deleteNote(note: Note) {
        lifecycleScope.launch {
            database.noteDao().delete(note)
        }
    }
    private fun ERROR.setPositiveButton(string: String, function: Any) {}

    annotation class ERROR


}


