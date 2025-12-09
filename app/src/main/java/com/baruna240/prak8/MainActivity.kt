package com.baruna240.prak8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.baruna240.prak8.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var booksRef: DatabaseReference
    private lateinit var adapter: BookAdapter
    private val booksList = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        // ✅ Pemanggilan BookAdapter dengan SEMUA 4 PARAMETER
        adapter = BookAdapter(booksList,
            // 1. onItemClick (Single Click untuk Edit)
            onItemClick = { book ->
                EditBookDialog(this, booksRef, book).show()
            },
            // 2. onDeleteClick (Hapus)
            onDeleteClick = { book ->
                book.id?.let { id ->
                    booksRef.child(id).removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(this, "Buku dihapus", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Gagal menghapus: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            },
            // 3. onItemLongClick (Long Click untuk Toggle Status Selesai)
            onItemLongClick = { book ->
                book.id?.let { id ->
                    val newStatus = !book.isCompleted
                    booksRef.child(id).child("isCompleted").setValue(newStatus)
                    Toast.makeText(this,
                        if (newStatus) "${book.title} Selesai dibaca!" else "${book.title} Belum selesai.",
                        Toast.LENGTH_SHORT).show()
                }
                true // Wajib mengembalikan true
            }
        )

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = adapter

        // FAB Click (untuk Tambah)
        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, booksRef).show()
        }

        fetchData()
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                booksList.clear()
                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)?.apply {
                        id = data.key
                    }
                    if (book != null) booksList.add(book)
                }
                adapter.notifyDataSetChanged()

                binding.emptyView.root.visibility = if (booksList.isEmpty()) View.VISIBLE else View.GONE
                binding.rvBooks.visibility = if (booksList.isEmpty()) View.GONE else View.VISIBLE
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, error.message, Toast.LENGTH_SHORT).show()
            }
        })
    }
}