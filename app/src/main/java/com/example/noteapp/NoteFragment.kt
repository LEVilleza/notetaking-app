package com.example.noteapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class NoteFragment : Fragment() {

    private lateinit var viewModel: MyViewModel

    private var editingNote: Note? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        viewModel = ViewModelProvider(
            requireActivity()
        )[MyViewModel::class.java]

        val view = inflater.inflate(
            R.layout.note_fragment,
            container,
            false
        )

        val dateText = view.findViewById<TextView>(
            R.id.noteDate_text
        )

        val noteInput = view.findViewById<EditText>(
            R.id.note_input
        )

        val clearButton = view.findViewById<Button>(
            R.id.clearNote_button
        )

        val saveButton = view.findViewById<Button>(
            R.id.saveNote_button
        )

        viewModel.selectedDate.observe(viewLifecycleOwner) { date ->

            dateText.text = if (date.isEmpty()) {
                "Selected date: None"
            } else {
                "Selected date: $date"
            }
        }

        viewModel.selectedNoteForEditing.observe(viewLifecycleOwner) { note ->

            editingNote = note

            if (note != null) {

                noteInput.setText(note.content)

                saveButton.text = "Update Note"

            } else {

                noteInput.text.clear()

                saveButton.text = "Save Note"
            }
        }

        clearButton.setOnClickListener {
            noteInput.text.clear()
        }

        saveButton.setOnClickListener {

            val date = viewModel.selectedDate.value
            val content = noteInput.text.toString().trim()

            if (date.isNullOrEmpty()) {

                Toast.makeText(
                    requireContext(),
                    "Please select a date first.",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (content.isEmpty()) {

                Toast.makeText(
                    requireContext(),
                    "Please enter a note.",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val currentNote = editingNote

                if (currentNote != null) {

                    val updatedNote = currentNote.copy(
                        date = date,
                        content = content
                    )

                    viewModel.updateNote(updatedNote)

                    viewModel.finishEditing()

                    Toast.makeText(
                        requireContext(),
                        "Note updated successfully.",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    viewModel.addNote(date, content)

                    Toast.makeText(
                        requireContext(),
                        "Note saved successfully.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                noteInput.text.clear()
            }
        }

        return view
    }
}