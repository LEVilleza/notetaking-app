package com.example.noteapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NoteListFragment : Fragment() {

    private lateinit var viewModel: MyViewModel
    private lateinit var notesAdapter: NoteListAdapter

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

        notesAdapter = NoteListAdapter()

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = notesAdapter

        viewModel.notesList.observe(viewLifecycleOwner) { notes ->

            notesAdapter.updateNotes(notes)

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
}