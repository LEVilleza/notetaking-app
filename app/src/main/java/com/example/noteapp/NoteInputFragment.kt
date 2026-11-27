
package com.example.noteapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class NoteInputFragment : Fragment() {

    private lateinit var viewModel: MyViewModel
    private var editingNote: Note? = null

    private var selectedImageUri: Uri? = null
    private lateinit var photoPreview: ImageView
    private lateinit var attachPhotoButton: Button
    private lateinit var removePhotoButton: Button

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                selectedImageUri = uri
                updateImagePreview()

            } catch (e: SecurityException) {
                Toast.makeText(
                    requireContext(),
                    "Unable to access the selected image.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        viewModel = ViewModelProvider(
            requireActivity()
        )[MyViewModel::class.java]

        val view = inflater.inflate(
            R.layout.note_input_fragment,
            container,
            false
        )

        val dateText = view.findViewById<TextView>(R.id.noteDate_text)
        val noteInput = view.findViewById<EditText>(R.id.note_input)
        val categorySpinner = view.findViewById<Spinner>(R.id.noteCategory_spinner)
        val clearButton = view.findViewById<Button>(R.id.clearNote_button)
        val saveButton = view.findViewById<Button>(R.id.saveNote_button)
        photoPreview = view.findViewById(R.id.photo_preview)
        attachPhotoButton = view.findViewById(R.id.attachPhoto_button)
        removePhotoButton = view.findViewById(R.id.removePhoto_button)


        //Populate category dropdown
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            NoteCategories.categories
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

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

                //Restore category belonging to the note
                val categoryPosition = NoteCategories.categories.indexOf(note.category)
                categorySpinner.setSelection(
                    categoryPosition.coerceAtLeast(0)
                )

                saveButton.text = "Update Note"

                selectedImageUri = note.imageUri?.let {
                    Uri.parse(it)
                }

                updateImagePreview()

            } else {//Default Category
                noteInput.text.clear()
                categorySpinner.setSelection(NoteCategories.categories.indexOf("Other"))
                selectedImageUri = null
                updateImagePreview()
                saveButton.text = "Save Note"
            }
        }

        attachPhotoButton.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        removePhotoButton.setOnClickListener {
            selectedImageUri = null
            updateImagePreview()
        }

        clearButton.setOnClickListener {
            noteInput.text.clear()
            selectedImageUri = null
            updateImagePreview()
        }

        saveButton.setOnClickListener {
            val date = viewModel.selectedDate.value
            val content = noteInput.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()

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
                        content = content,
                        category = category,
                        imageUri = selectedImageUri?.toString()
                    )

                    viewModel.updateNote(updatedNote)
                    viewModel.finishEditing()

                    Toast.makeText(
                        requireContext(),
                        "Note updated successfully.",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {
                    viewModel.addNote(
                        date,
                        content,
                        category,
                        selectedImageUri?.toString()
                    )

                    Toast.makeText(
                        requireContext(),
                        "Note saved successfully.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                noteInput.text.clear()
                selectedImageUri = null
                updateImagePreview()
            }
        }
        return view
    }
    private fun updateImagePreview() {

        if (selectedImageUri != null) {

            photoPreview.setImageURI(selectedImageUri)
            photoPreview.visibility = View.VISIBLE
            removePhotoButton.visibility = View.VISIBLE

        } else {

            photoPreview.setImageURI(null)
            photoPreview.visibility = View.GONE
            removePhotoButton.visibility = View.GONE
        }
    }
}
