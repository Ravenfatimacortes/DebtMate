package ph.net.debtmate

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class PaidActivity : Activity() {
    private lateinit var paidListView: ListView
    private lateinit var deletedListView: ListView
    private lateinit var emptyPaidView: TextView
    private lateinit var emptyDeletedView: TextView
    private lateinit var clearPaidButton: ImageView
    private lateinit var clearDeletedButton: ImageView
    private lateinit var backButton: ImageView

    private val paidItems = mutableListOf<String>()
    private val deletedItems = mutableListOf<String>()
    private lateinit var paidAdapter: ArrayAdapter<String>
    private lateinit var deletedAdapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_paid)

        paidListView = findViewById(R.id.paidListView)
        deletedListView = findViewById(R.id.deletedListView)
        emptyPaidView = findViewById(R.id.emptyPaidView)
        emptyDeletedView = findViewById(R.id.emptyDeletedView)
        clearPaidButton = findViewById(R.id.clearPaidButton)
        clearDeletedButton = findViewById(R.id.clearDeletedButton)
        backButton = findViewById(R.id.backButton)

        paidAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, paidItems)
        deletedAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, deletedItems)
        paidListView.adapter = paidAdapter
        deletedListView.adapter = deletedAdapter

        loadItems()

        backButton.setOnClickListener {
            finish()
        }

        clearPaidButton.setOnClickListener {
            showClearConfirmation("paid")
        }

        clearDeletedButton.setOnClickListener {
            showClearConfirmation("deleted")
        }

        paidListView.setOnItemClickListener { _, _, position, _ ->
            showItemDetails(paidItems[position], "paid")
        }

        deletedListView.setOnItemClickListener { _, _, position, _ ->
            showItemDetails(deletedItems[position], "deleted")
        }
    }

    private fun loadItems() {
        val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)

        val paidEntries = prefs.getStringSet("paid_debts", emptySet()) ?: emptySet()
        paidItems.clear()
        paidEntries.forEach { entry ->
            try {
                val parts = entry.split("|")
                if (parts.size >= 6) {
                    val personName = parts[0]
                    val amount = parts[2].toDoubleOrNull() ?: 0.0
                    val formattedAmount = NumberFormat.getCurrencyInstance().format(amount)
                    paidItems.add("$personName - $formattedAmount")
                }
            } catch (e: Exception) {
            }
        }
        paidAdapter.notifyDataSetChanged()
        updateEmptyView(paidListView, emptyPaidView, paidItems.isEmpty())

        val deletedEntries = prefs.getStringSet("deleted_items", emptySet()) ?: emptySet()
        deletedItems.clear()
        deletedItems.addAll(deletedEntries)
        deletedAdapter.notifyDataSetChanged()
        updateEmptyView(deletedListView, emptyDeletedView, deletedItems.isEmpty())
    }

    private fun showClearConfirmation(type: String) {
        val message = if (type == "paid") "Clear all paid items?" else "Clear all deleted items?"
        AlertDialog.Builder(this)
            .setTitle("Clear Items")
            .setMessage(message)
            .setPositiveButton("Clear") { _, _ ->
                clearItems(type)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearItems(type: String) {
        val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
        val editor = prefs.edit()

        if (type == "paid") {
            editor.putStringSet("paid_debts", emptySet())
            paidItems.clear()
            paidAdapter.notifyDataSetChanged()
            updateEmptyView(paidListView, emptyPaidView, true)
        } else {
            editor.putStringSet("deleted_items", emptySet())
            deletedItems.clear()
            deletedAdapter.notifyDataSetChanged()
            updateEmptyView(deletedListView, emptyDeletedView, true)
        }

        editor.apply()
        Toast.makeText(this, "Items cleared successfully", Toast.LENGTH_SHORT).show()
    }

    private fun showItemDetails(item: String, type: String) {
        val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
        val entries = if (type == "paid") {
            prefs.getStringSet("paid_debts", emptySet()) ?: emptySet()
        } else {
            prefs.getStringSet("deleted_items", emptySet()) ?: emptySet()
        }

        val fullEntry = entries.find { entry ->
            val parts = entry.split("|")
            if (parts.size >= 6) {
                val personName = parts[0]
                val amount = parts[2].toDoubleOrNull() ?: 0.0
                val formattedAmount = NumberFormat.getCurrencyInstance().format(amount)
                "$personName - $formattedAmount" == item
            } else false
        }

        fullEntry?.let { entry ->
            val parts = entry.split("|")
            if (parts.size >= 6) {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val dueDate = dateFormat.parse("${parts[3]} ${parts[4]}") ?: Date()
                val formattedDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(dueDate)
                val amount = parts[2].toDoubleOrNull() ?: 0.0
                val formattedAmount = NumberFormat.getCurrencyInstance().format(amount)

                val message = """
                    Person: ${parts[0]}
                    Type: ${parts[1]}
                    Amount: $formattedAmount
                    Due Date: $formattedDate
                    Description: ${parts[5]}
                """.trimIndent()

                AlertDialog.Builder(this)
                    .setTitle("Item Details")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    private fun updateEmptyView(listView: ListView, emptyView: TextView, isEmpty: Boolean) {
        if (isEmpty) {
            listView.visibility = ListView.GONE
            emptyView.visibility = TextView.VISIBLE
        } else {
            listView.visibility = ListView.VISIBLE
            emptyView.visibility = TextView.GONE
        }
    }
}