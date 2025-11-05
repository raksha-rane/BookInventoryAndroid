package com.raksha404.final_rca2

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: BookAdapter
    private var selectedBookId = -1
    private val books = mutableListOf<Book>()
    private val TAG = "BookInventory"
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        dbHelper = DatabaseHelper(this)
        val titleInput = findViewById<EditText>(R.id.titleInput)
        val authorInput = findViewById<EditText>(R.id.authorInput)
        val priceInput = findViewById<EditText>(R.id.priceInput)
        val addButton = findViewById<Button>(R.id.addButton)
        val updateButton = findViewById<Button>(R.id.updateButton)
        val editButton = findViewById<Button>(R.id.editButton)
        val deleteButton = findViewById<Button>(R.id.deleteButton)
        val listView = findViewById<ListView>(R.id.bookListView)

        adapter = BookAdapter(this, books)
        listView.adapter = adapter
        loadBooks()

        // CREATE - Add new book
        addButton.setOnClickListener {
            val title = titleInput.text.toString()
            val author = authorInput.text.toString()
            val priceStr = priceInput.text.toString()
            if (title.isNotEmpty() && author.isNotEmpty() && priceStr.isNotEmpty()) {
                try {
                    val price = priceStr.toDouble()
                    val result = dbHelper.addBook(title, author, price)
                    Log.d(TAG, "Book added with ID: $result")
                    titleInput.text.clear()
                    authorInput.text.clear()
                    priceInput.text.clear()
                    isEditMode = false
                    selectedBookId = -1
                    loadBooks()
                    Toast.makeText(this, "Book added!", Toast.LENGTH_SHORT).show()
                } catch (e: NumberFormatException) {
                    Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        // EDIT - Load selected book data into input fields
        editButton.setOnClickListener {
            if (selectedBookId != -1) {
                val book = books.find { it.id == selectedBookId }
                if (book != null) {
                    titleInput.setText(book.title)
                    authorInput.setText(book.author)
                    priceInput.setText(book.price.toString())
                    isEditMode = true
                    Toast.makeText(
                        this,
                        "Edit mode enabled. Modify and click Update.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(this, "Select a book first", Toast.LENGTH_SHORT).show()
            }
        }

        // UPDATE - Save changes to selected book
        updateButton.setOnClickListener {
            if (isEditMode && selectedBookId != -1) {
                val title = titleInput.text.toString()
                val author = authorInput.text.toString()
                val priceStr = priceInput.text.toString()
                if (title.isNotEmpty() && author.isNotEmpty() && priceStr.isNotEmpty()) {
                    try {
                        val price = priceStr.toDouble()
                        dbHelper.updateBook(selectedBookId, title, author, price)
                        Log.d(TAG, "Book updated with ID: $selectedBookId")
                        titleInput.text.clear()
                        authorInput.text.clear()
                        priceInput.text.clear()
                        isEditMode = false
                        selectedBookId = -1
                        loadBooks()
                        Toast.makeText(this, "Book updated!", Toast.LENGTH_SHORT).show()
                    } catch (e: NumberFormatException) {
                        Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(
                    this,
                    "Click Edit first to select a book to update",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // DELETE - Remove selected book
        deleteButton.setOnClickListener {
            if (selectedBookId != -1) {
                dbHelper.deleteBook(selectedBookId)
                Log.d(TAG, "Book deleted with ID: $selectedBookId")
                selectedBookId = -1
                isEditMode = false
                titleInput.text.clear()
                authorInput.text.clear()
                priceInput.text.clear()
                loadBooks()
                Toast.makeText(this, "Book deleted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Select a book first", Toast.LENGTH_SHORT).show()
            }
        }

        // READ - Select book from list
        listView.setOnItemClickListener { _, _, position, _ ->
            val book = adapter.getItem(position)
            selectedBookId = book?.id ?: -1
            Log.d(TAG, "Selected book ID: $selectedBookId - ${book?.title}")
            Toast.makeText(this, "Selected: ${book?.title}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadBooks() {
        books.clear()
        val dbBooks = dbHelper.getAllBooks()
        Log.d(TAG, "Loaded ${dbBooks.size} books from database")
        books.addAll(dbBooks)
        adapter.notifyDataSetChanged()
        Log.d(TAG, "Adapter now has ${adapter.count} items")
    }
}