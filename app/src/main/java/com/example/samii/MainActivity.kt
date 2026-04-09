package com.example.samii

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ContactAdapter
    private val contacts = mutableListOf<Contact>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val listView = findViewById<ListView>(R.id.listView)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val fab = findViewById<FloatingActionButton>(R.id.fab)
        val emptyView = findViewById<TextView>(R.id.emptyView)

        // Initial Data
        contacts.add(Contact("Sami", "01700000000", "sami@example.com"))
        contacts.add(Contact("John Doe", "01800000000", "john@example.com"))

        adapter = ContactAdapter(this, contacts)
        listView.adapter = adapter

        // Handle Item Click
        listView.setOnItemClickListener { _, _, position, _ ->
            val contact = adapter.getItem(position)
            contact?.let {
                val details = "Name: ${it.name}\nPhone: ${it.phone}\nEmail: ${it.email}"
                Toast.makeText(this, details, Toast.LENGTH_LONG).show()
            }
        }

        // Handle Long Click for Deletion
        listView.setOnItemLongClickListener { _, _, position, _ ->
            val contact = adapter.getItem(position)
            contact?.let {
                showDeleteConfirmation(it)
            }
            true
        }

        // Handle FAB Click
        fab.setOnClickListener {
            showAddContactDialog()
        }

        // Handle Search
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter.filter(newText)
                return true
            }
        })
        
        // Connect ListView and EmptyView
        listView.emptyView = emptyView
    }

    private fun showAddContactDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null)
        val nameInput = dialogView.findViewById<EditText>(R.id.name_input)
        val phoneInput = dialogView.findViewById<EditText>(R.id.phone_input)
        val emailInput = dialogView.findViewById<EditText>(R.id.email_input)

        AlertDialog.Builder(this)
            .setTitle(R.string.add_new_contact)
            .setView(dialogView)
            .setPositiveButton(R.string.add) { _, _ ->
                val name = nameInput.text.toString()
                val phone = phoneInput.text.toString()
                val email = emailInput.text.toString()

                if (name.isNotEmpty() && phone.isNotEmpty()) {
                    val newContact = Contact(name, phone, email)
                    contacts.add(newContact)
                    adapter.notifyDataSetChanged()
                    Toast.makeText(this, R.string.contact_added, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.fill_required, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showDeleteConfirmation(contact: Contact) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_contact)
            .setMessage(getString(R.string.delete_msg, contact.name))
            .setPositiveButton(R.string.delete) { _, _ ->
                contacts.remove(contact)
                adapter.notifyDataSetChanged()
                Toast.makeText(this, R.string.contact_deleted, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
