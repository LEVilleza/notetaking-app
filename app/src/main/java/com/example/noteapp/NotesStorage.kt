package com.example.noteapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class NotesStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "notes_preferences",
        Context.MODE_PRIVATE
    )

    //Retrieve saved notes
    fun getNotes(): List<Note> {

        val notes = mutableListOf<Note>()

        val savedData = preferences.getString("notes", "[]")
        val jsonArray = JSONArray(savedData)

        for (i in 0 until jsonArray.length()) {

            val jsonObject = jsonArray.getJSONObject(i)

            notes.add(
                Note(
                    id = jsonObject.getInt("id"),
                    date = jsonObject.getString("date"),
                    content = jsonObject.getString("content"),
                    category = jsonObject.optString("category", "Other"),
                    imageUri = if (jsonObject.isNull("imageUri")) {
                        null
                    } else {
                        jsonObject.optString("imageUri")
                    }
                )
            )
        }

        return notes
    }

    //Add a new note
    fun addNote(
        date: String,
        content: String,
        category: String = "Other",
        imageUri: String? = null
    ) {

        val notes = getNotes()

        val nextId = (notes.maxOfOrNull { it.id } ?: 0) + 1

        val newNote = Note(
            id = nextId,
            date = date,
            content = content,
            category = category,
            imageUri = imageUri
        )

        writeNotes(notes + newNote)
    }

    //Update existing note
    fun updateNote(updatedNote: Note) {

        val notes = getNotes().map { note ->

            if (note.id == updatedNote.id) {
                updatedNote
            } else {
                note
            }
        }

        writeNotes(notes)
    }

    //Delete note using ID
    fun deleteNote(noteId: Int) {

        val notes = getNotes().filter { note ->
            note.id != noteId
        }

        writeNotes(notes)
    }

    //Write note list to SharedPreferences
    private fun writeNotes(notes: List<Note>) {

        val jsonArray = JSONArray()

        for (note in notes) {

            val jsonObject = JSONObject().apply {
                put("id", note.id)
                put("date", note.date)
                put("content", note.content)
                put("category", note.category)
                put("imageUri", note.imageUri ?: JSONObject.NULL)
            }

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString("notes", jsonArray.toString())
            .apply()
    }
}