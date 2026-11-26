
package com.example.noteapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NoteListAdapter(
    private val onEditClick: (Note) -> Unit,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<NoteListAdapter.NoteViewHolder>() {
    private var notes = listOf<Note>()

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val noteId: TextView = itemView.findViewById(R.id.noteItemId)
        val noteDate: TextView = itemView.findViewById(R.id.noteItemDate)
        val noteCategory: TextView = itemView.findViewById(R.id.noteItemCategory)
        val noteContent: TextView = itemView.findViewById(R.id.noteItemContent)
        val editButton: Button = itemView.findViewById(R.id.editNoteButton)
        val deleteButton: Button = itemView.findViewById(R.id.deleteNoteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            R.layout.note_item,
            parent,
            false
        )
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]

        holder.noteId.text = "Note ID: ${note.id}"
        holder.noteDate.text = note.date
        holder.noteCategory.text = "Category: ${note.category}"
        holder.noteContent.text = note.content

        holder.editButton.setOnClickListener {
            onEditClick(note)
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(note.id)
        }
    }

    override fun getItemCount(): Int { return notes.size }

    fun updateNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}
