package com.example.noteapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import java.util.Calendar

class NoteListFragment : Fragment() {

    private lateinit var viewModel: MyViewModel
    private lateinit var noteListAdapter: NoteListAdapter

    private var searchQuery = ""
    private var selectedFilterDate: String? = null

    private lateinit var searchInput: EditText
    private lateinit var filterDateButton: Button
    private lateinit var activeFilterText: TextView
    private lateinit var emptyText: TextView
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        viewModel = ViewModelProvider(
            requireActivity()
        )[MyViewModel::class.java]

        val view = inflater.inflate(
            R.layout.notes_fragment,
            container,
            false
        )

        searchInput = view.findViewById(R.id.searchNotesInput)

        filterDateButton = view.findViewById(R.id.filterDateButton)

        val clearFiltersButton = view.findViewById<Button>(
            R.id.clearFiltersButton
        )

        activeFilterText = view.findViewById(R.id.activeFilterText)

        emptyText = view.findViewById(R.id.emptyNotesText)

        recyclerView = view.findViewById(R.id.notesRecyclerView)

        noteListAdapter = NoteListAdapter(
            onEditClick = { note ->
                viewModel.startEditing(note)

                val viewPager = requireActivity()
                    .findViewById<ViewPager2>(R.id.pager)

                viewPager.currentItem = 1
            },

            onDeleteClick = { noteId ->
                showDeleteConfirmation(noteId)
            }
        )

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.adapter = noteListAdapter

        //Observe saved notes
        viewModel.notesList.observe(viewLifecycleOwner) { notes ->
            filterNotes(notes)
        }

        //Listen for search text changes
        searchInput.addTextChangedListener { text ->

            searchQuery = text.toString()

            filterNotes(viewModel.notesList.value ?: emptyList())
        }

        //Open date picker
        filterDateButton.setOnClickListener {
            showDatePicker()
        }

        //Clear filters
        clearFiltersButton.setOnClickListener {

            searchQuery = ""
            selectedFilterDate = null

            searchInput.text.clear()

            updateFilterLabel()

            filterNotes(viewModel.notesList.value ?: emptyList())
        }

        return view
    }
    private fun filterNotes(allNotes: List<Note>) {

        val filteredNotes = allNotes.filter { note ->

            val matchesSearch = note.content.contains(
                searchQuery,
                ignoreCase = true
            )

            val matchesDate = selectedFilterDate == null ||
                    note.date == selectedFilterDate

            matchesSearch && matchesDate
        }

        noteListAdapter.updateNotes(filteredNotes)

        if (filteredNotes.isEmpty()) {

            emptyText.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE

            emptyText.text = if (allNotes.isEmpty()) {
                "No notes have been saved yet."
            } else {
                "No notes match your search or filters."
            }

        } else {

            emptyText.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showDatePicker() {

        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->

                selectedFilterDate = String.format(
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    day
                )

                updateFilterLabel()

                filterNotes(viewModel.notesList.value ?: emptyList())
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.show()
    }

    private fun updateFilterLabel() {

        val date = selectedFilterDate

        if (date == null) {

            activeFilterText.visibility = View.GONE
            filterDateButton.text = "Filter by date"

        } else {

            activeFilterText.visibility = View.VISIBLE
            activeFilterText.text = "Showing notes for: $date"

            filterDateButton.text = "Change date"
        }
    }
    private fun showDeleteConfirmation(noteId: Int) {

        AlertDialog.Builder(requireContext())
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Delete") { _, _ ->

                viewModel.deleteNote(noteId)

            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}