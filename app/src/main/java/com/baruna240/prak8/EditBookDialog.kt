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

class EditBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val book: Book // Objek buku yang akan diedit
) {
    fun show() {
        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // 1. MEMUAT DATA LAMA
        binding.editTextTitleBook.setText(book.title)
        binding.editTextdesBook.setText(book.des)
        binding.editTextRelease.setText(book.releaseDate)

        // 🔑 Listener Klik untuk Input Tanggal
        binding.editTextRelease.setOnClickListener {
            showDatePicker(context, binding.editTextRelease)
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle("Edit Buku: ${book.title}")
            .setView(binding.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {

                // 2. Ambil data baru
                val newTitle = binding.editTextTitleBook.text.toString().trim()
                val newDes = binding.editTextdesBook.text.toString().trim()
                val newRelease = binding.editTextRelease.text.toString().trim()

                if (newTitle.isEmpty()) {
                    binding.editTextTitleBook.error = "Judul wajib diisi"
                    return@setOnClickListener
                }

                // LOGIKA EDIT (UPDATECHILDREN)
                val updateMap = mapOf<String, Any>(
                    "title" to newTitle,
                    "des" to newDes,
                    "releaseDate" to newRelease
                    // isCompleted tidak perlu di-update di sini, karena diurus oleh Long Click
                )

                book.id?.let { id ->
                    booksRef.child(id).updateChildren(updateMap)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Buku berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Gagal memperbarui buku: ${it.message}", Toast.LENGTH_SHORT).show()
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