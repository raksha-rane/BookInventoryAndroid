package com.raksha404.final_rca2

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class BookAdapter(context: Context, private val books: MutableList<Book>) : ArrayAdapter<Book>(context, 0, books) {

    override fun getCount(): Int {
        return books.size
    }

    override fun getItem(position: Int): Book? {
        return if (position >= 0 && position < books.size) books[position] else null
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false)
        val book = getItem(position)
        if (book != null) {
            val text1 = view.findViewById<TextView>(android.R.id.text1)
            val text2 = view.findViewById<TextView>(android.R.id.text2)
            text1.text = book.title
            text2.text = "By: ${book.author} - \$${String.format("%.2f", book.price)}"
        }
        return view
    }
}



