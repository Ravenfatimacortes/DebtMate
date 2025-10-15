package ph.net.debtmate

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.Toast

class ContactActivity : Activity() {
    private lateinit var contactListView: ListView
    private lateinit var searchEditText: EditText
    private lateinit var adapter: ArrayAdapter<String>
    private val allContacts = listOf(
        "John Doe - 09123456789",
        "Jane Smith - 09234567890",
        "Mike Johnson - 09345678901",
        "Sarah Wilson - 09456789012",
        "Tom Brown - 09567890123",
        "Lisa Davis - 09678901234"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact)

        contactListView = findViewById(R.id.contactListView)
        searchEditText = findViewById(R.id.searchContact)
        val backButton = findViewById<ImageView>(R.id.backButton)
        val addContactButton = findViewById<ImageView>(R.id.addContactButton)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, allContacts)
        contactListView.adapter = adapter

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterContacts(s.toString())
            }
        })

        contactListView.setOnItemClickListener { _, _, position, _ ->
            val contact = adapter.getItem(position)
            contact?.let {
                val phoneNumber = it.split(" - ")[1]
                try {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:$phoneNumber")
                    }
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Cannot make call", Toast.LENGTH_SHORT).show()
                }
            }
        }

        backButton.setOnClickListener {
            finish()
        }

        addContactButton.setOnClickListener {
            Toast.makeText(this, "Add contact feature coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun filterContacts(query: String) {
        val filteredList = if (query.isEmpty()) {
            allContacts
        } else {
            allContacts.filter { it.contains(query, ignoreCase = true) }
        }
        adapter.clear()
        adapter.addAll(filteredList)
        adapter.notifyDataSetChanged()
    }
} 