
package com.example.noteapp

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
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
        val editButton: Button = itemView.findViewById(R.id.editNote_button)
        val deleteButton: Button = itemView.findViewById(R.id.deleteNote_button)
        val noteImage: ImageView = itemView.findViewById(R.id.noteItemImage)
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

        //Display attached photo
        if (note.imageUri.isNullOrEmpty()) {
            holder.noteImage.setImageDrawable(null)
            holder.noteImage.visibility = View.GONE
        } else {
            try {
                holder.noteImage.setImageURI(Uri.parse(note.imageUri))
                holder.noteImage.visibility = View.VISIBLE
            } catch (e: Exception) {
                holder.noteImage.setImageDrawable(null)
                holder.noteImage.visibility = View.GONE
            }
        }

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
