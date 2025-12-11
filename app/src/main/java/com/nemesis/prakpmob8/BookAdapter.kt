package com.nemesis.prakpmob8

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.nemesis.prakpmob8.databinding.ItemBookBinding

class BookAdapter(private var books: List<Book>, private val booksRef: DatabaseReference) :
    RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val tvTitle: TextView = binding.tvTitle
        private val tvDesc: TextView = binding.tvDesc
        val cbTask: CheckBox = binding.cbTask

        fun bind(book: Book){
            binding.tvTitle.text = book.title
            binding.tvRelease.text = book.releaseDate
            binding.tvDesc.text = book.description


            if (book.check) {
                tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvDesc.paintFlags = tvDesc.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                tvDesc.paintFlags = tvDesc.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]
        holder.bind(book)

        holder.cbTask.setOnCheckedChangeListener(null)

        holder.cbTask.isChecked = book.check
        holder.cbTask.setOnCheckedChangeListener { _, isChecked ->
            book.id?.let {
                booksRef.child(it).child("check").setValue(isChecked)
            }
        }

        holder.itemView.findViewById<ImageView>(R.id.ivDelete).setOnClickListener { view ->
            book.id?.let {
                booksRef.child(it).removeValue().addOnSuccessListener {
                    Toast.makeText(view.context, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                }
            }
        }

        holder.itemView.setOnClickListener {
            val dialog = EditTasks(holder.itemView.context, booksRef, book)
            dialog.show()
        }
    }

    override fun getItemCount() = books.size

    fun updateData(newBooks: List<Book>) {
        this.books = newBooks
        notifyDataSetChanged()
    }
}
