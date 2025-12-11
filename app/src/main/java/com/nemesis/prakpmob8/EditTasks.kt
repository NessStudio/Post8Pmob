package com.nemesis.prakpmob8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.nemesis.prakpmob8.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTasks(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))


        dialogBinding.editTextTitleBook.setText(book.title)
        dialogBinding.editTextDesc.setText(book.description)
        dialogBinding.editTextRelease.setText(book.releaseDate)

        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    dialogBinding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )
            datePickerDialog.datePicker.minDate = calendar.timeInMillis
            datePickerDialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Edit Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val title = dialogBinding.editTextTitleBook.text.toString()
                val desc = dialogBinding.editTextDesc.text.toString()
                val release = dialogBinding.editTextRelease.text.toString()

                if (title.isEmpty() || release.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    updateDataInFirebase(title, desc, release)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }


    private fun updateDataInFirebase(title: String, desc: String, release: String) {
        val bookId = book.id
        if (bookId == null) {
            Toast.makeText(context, "Error: ID tugas tidak ditemukan.", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedBook = Book(id = bookId, title = title, description = desc, releaseDate = release)

        booksRef.child(bookId).setValue(updatedBook)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
    }
}
