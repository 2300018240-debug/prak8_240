package com.baruna240.prak8

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.baruna240.prak8.databinding.ItemBookBinding

class BookAdapter(
    // ✅ Parameter harus lengkap
    private val booksList: MutableList<Book>,
    private val onItemClick: (Book) -> Unit,
    private val onDeleteClick: (Book) -> Unit,
    private val onItemLongClick: (Book) -> Boolean
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) {
            binding.tvTitle.text = book.title ?: "Judul Tidak Ada"
            binding.tvDes.text = book.des ?: "-"

            // Logika Tampilan Status Selesai
            val cardColor = if (book.isCompleted) {
                // Gunakan warna abu-abu (darker_gray) untuk yang sudah selesai
                ContextCompat.getColor(binding.root.context, android.R.color.darker_gray)
            } else {
                // Gunakan warna utama (teal_700)
                ContextCompat.getColor(binding.root.context, R.color.teal_700)
            }
            binding.root.setCardBackgroundColor(cardColor)

            // Setup Event Listener
            binding.root.setOnClickListener { onItemClick(book) }
            binding.btnDelete.setOnClickListener { onDeleteClick(book) }

            // Long Click untuk Toggle Status Selesai
            binding.root.setOnLongClickListener {
                onItemLongClick(book)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(booksList[position])
    }

    override fun getItemCount(): Int = booksList.size
}