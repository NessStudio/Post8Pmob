package com.nemesis.prakpmob8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.nemesis.prakpmob8.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var rvBooks: RecyclerView
    private lateinit var booksRef : DatabaseReference
    private lateinit var binding: ActivityMainBinding
    private lateinit var bookAdapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvBooks = binding.rvBooks
        rvBooks.layoutManager = LinearLayoutManager(this)

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        bookAdapter = BookAdapter(emptyList(), booksRef)
        rvBooks.adapter = bookAdapter

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {

        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val books = mutableListOf<Book>()
                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    if (book != null) {
                        book.id = data.key
                        books.add(book)
                    }
                }

                val sortedBooks = books.sortedWith(compareBy { it.check })

                if (sortedBooks.isEmpty()) {
                    binding.ivEmptyTask.visibility = View.VISIBLE
                    binding.tvEmptyTask.visibility = View.VISIBLE
                    binding.tvEmptyTask2.visibility = View.VISIBLE
                } else {
                    binding.ivEmptyTask.visibility = View.GONE
                    binding.tvEmptyTask.visibility = View.GONE
                    binding.tvEmptyTask2.visibility = View.GONE
                }

                bookAdapter.updateData(sortedBooks)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            val dialog = AddBookDialog(this, booksRef)
            dialog.show()
        }
    }
}
