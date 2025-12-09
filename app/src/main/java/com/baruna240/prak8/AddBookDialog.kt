package com.baruna240.prak8

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.baruna240.prak8.databinding.UploadDialogBinding
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DatabaseReference
import java.util.Calendar

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {
    fun show() {
        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // 🔑 Listener Klik untuk Input Tanggal
        binding.editTextRelease.setOnClickListener {
            showDatePicker(context, binding.editTextRelease)
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle("Tambah Buku Baru")
            .setView(binding.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {

                // Ambil Data
                val title = binding.editTextTitleBook.text.toString().trim()
                val des = binding.editTextdesBook.text.toString().trim()
                val releaseDate = binding.editTextRelease.text.toString().trim()

                // Validasi Judul
                if (title.isEmpty()) {
                    binding.editTextTitleBook.error = "Judul wajib diisi"
                    return@setOnClickListener
                }

                // LOGIKA TAMBAH (PUSH & SETVALUE)
                val newBookId = booksRef.push().key // Membuat ID baru
                if (newBookId != null) {
                    val newBook = Book(
                        id = newBookId,
                        title = title,
                        des = des,
                        releaseDate = releaseDate,
                        isCompleted = false
                    )

                    booksRef.child(newBookId).setValue(newBook)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Buku baru berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Gagal menambahkan buku: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        }
        dialog.show()
    }

    /**
     * Menampilkan Date Picker Dialog dan mengisi hasilnya ke TextInputEditText.
     */
    private fun showDatePicker(context: Context, editText: TextInputEditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                // Format tanggal: DD/MM/YYYY
                val date = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                editText.setText(date)
            },
            year, month, day
        )
        datePickerDialog.show()
    }
}