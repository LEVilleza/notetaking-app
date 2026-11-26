package com.example.noteapp

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

class NoteListFragment : Fragment() {

    private lateinit var viewModel: MyViewModel
    private lateinit var noteListAdapter: NoteListAdapter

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

        val recyclerView = view.findViewById<RecyclerView>(
            R.id.notesRecyclerView
        )

        val emptyText = view.findViewById<TextView>(
            R.id.emptyNotesText
        )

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

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = noteListAdapter

        viewModel.notesList.observe(viewLifecycleOwner) { notes ->

            noteListAdapter.updateNotes(notes)

            if (notes.isEmpty()) {
                emptyText.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyText.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }

        return view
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