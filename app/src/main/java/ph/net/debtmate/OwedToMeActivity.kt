package ph.net.debtmate

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class OwedToMeActivity : Activity() {
    private lateinit var debtListView: ListView
    private lateinit var emptyView: TextView
    private lateinit var totalDebtAmount: TextView
    private lateinit var adapter: ArrayAdapter<String>
    private val nameList = mutableListOf<String>()
    private val debtDetails = mutableMapOf<String, String>()
    private val debtEntries = mutableMapOf<String, String>()
    private val readStatus = mutableMapOf<String, Boolean>()
    private var totalAmount = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owed_to_me)

        try {
            debtListView = findViewById(R.id.debtListView)
            emptyView = findViewById(R.id.emptyView)
            totalDebtAmount = findViewById(R.id.totalDebtAmount)
            val backButton = findViewById<ImageView>(R.id.backButton)
            val addDebtButton = findViewById<ImageView>(R.id.addDebtButton)

            totalAmount = 0.0
            updateTotalAmount(0.0)

            adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, nameList)
            debtListView.adapter = adapter

            loadDebts()

            backButton?.setOnClickListener {
                finish()
            }

            addDebtButton?.setOnClickListener {
                val intent = Intent(this, DueDateActivity::class.java)
                intent.putExtra("LOCK_OWED_TO_YOU", true)
                startActivityForResult(intent, 1)
            }

            debtListView.setOnItemClickListener { _, _, position, _ ->
                if (position >= 0 && position < nameList.size) {
                    val selectedName = nameList[position]
                    showDebtDetails(selectedName)
                }
            }

            updateEmptyView()

        } catch (e: Exception) {
            finish()
        }
    }

    private fun loadDebts() {
        try {
            val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
            val entries = prefs.getStringSet("debt_list", emptySet()) ?: emptySet()
            val readStatusPrefs = getSharedPreferences("ReadStatusPrefs", MODE_PRIVATE)

            nameList.clear()
            debtDetails.clear()
            debtEntries.clear()
            readStatus.clear()
            totalAmount = 0.0

            entries.forEach { entry ->
                try {
                    val parts = entry.split("|")
                    if (parts.size >= 6) {
                        if (parts[1] == "Owed to You") {
                            val amount = parts[2].toDoubleOrNull() ?: 0.0
                            totalAmount += amount

                            val formattedAmount = NumberFormat.getCurrencyInstance().format(amount)
                            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                            val dueDate = dateFormat.parse("${parts[3]} ${parts[4]}")
                            val formattedDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(dueDate ?: Date())

                            val debtInfo = """
                                Person: ${parts[0]}
                                Amount: $formattedAmount
                                Due: $formattedDate
                                Description: ${parts[5]}
                            """.trimIndent()

                            nameList.add(parts[0])
                            debtDetails[parts[0]] = debtInfo
                            debtEntries[parts[0]] = entry
                            readStatus[parts[0]] = readStatusPrefs.getBoolean(parts[0], false)
                        }
                    }
                } catch (e: Exception) {
                }
            }

            adapter.notifyDataSetChanged()
            updateTotalAmount(totalAmount)
            updateEmptyView()
        } catch (e: Exception) {
            updateTotalAmount(0.0)
        }
    }

    private fun showDebtDetails(name: String) {
        val details = debtDetails[name] ?: return
        AlertDialog.Builder(this)
            .setTitle("Debt Details")
            .setMessage(details)
            .setPositiveButton("OK") { _, _ ->
                markAsRead(name)
            }
            .setNeutralButton("Mark as Paid") { _, _ ->
                showMarkAsPaidConfirmation(name)
            }
            .setNegativeButton("Delete") { _, _ ->
                showDeleteConfirmation(name)
            }
            .show()
    }

    private fun showMarkAsPaidConfirmation(name: String) {
        AlertDialog.Builder(this)
            .setTitle("Mark as Paid")
            .setMessage("Are you sure you want to mark this debt as paid?")
            .setPositiveButton("Yes") { _, _ ->
                markAsPaid(name)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun markAsRead(name: String) {
        try {
            val prefs = getSharedPreferences("ReadStatusPrefs", MODE_PRIVATE)
            val editor = prefs.edit()
            editor.putBoolean(name, true)
            editor.apply()
            readStatus[name] = true
            adapter.notifyDataSetChanged()
        } catch (e: Exception) {
        }
    }

    private fun markAsPaid(name: String) {
        try {
            val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
            val editor = prefs.edit()
            val entries = prefs.getStringSet("debt_list", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
            val paidEntries = prefs.getStringSet("paid_debts", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

            debtEntries[name]?.let { entry ->
                if (paidEntries.contains(entry)) {
                    Toast.makeText(this, "This debt is already marked as paid.", Toast.LENGTH_SHORT).show()
                    return
                }
                entries.remove(entry)
                paidEntries.add(entry)
                editor.putStringSet("debt_list", entries)
                editor.putStringSet("paid_debts", paidEntries)
                editor.apply()

                val readStatusPrefs = getSharedPreferences("ReadStatusPrefs", MODE_PRIVATE)
                readStatusPrefs.edit().remove(name).apply()

                nameList.remove(name)
                debtDetails.remove(name)
                debtEntries.remove(name)
                readStatus.remove(name)
                adapter.notifyDataSetChanged()
                updateEmptyView()
                loadDebts()

                Toast.makeText(this, "Debt marked as paid", Toast.LENGTH_SHORT).show()
            } ?: run {
                Toast.makeText(this, "Debt not found or already marked as paid", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error marking debt as paid: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteConfirmation(name: String) {
        AlertDialog.Builder(this)
            .setTitle("Delete Debt")
            .setMessage("Are you sure you want to delete this debt?")
            .setPositiveButton("Delete") { _, _ ->
                deleteDebt(name)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteDebt(name: String) {
        try {
            val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
            val editor = prefs.edit()
            val entries = prefs.getStringSet("debt_list", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
            val deletedEntries = prefs.getStringSet("deleted_items", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

            debtEntries[name]?.let { entry ->
                if (deletedEntries.contains(entry)) {
                    Toast.makeText(this, "This debt is already deleted.", Toast.LENGTH_SHORT).show()
                    return
                }
                entries.remove(entry)
                deletedEntries.add(entry)
                editor.putStringSet("debt_list", entries)
                editor.putStringSet("deleted_items", deletedEntries)
                editor.apply()

                val readStatusPrefs = getSharedPreferences("ReadStatusPrefs", MODE_PRIVATE)
                readStatusPrefs.edit().remove(name).apply()

                nameList.remove(name)
                debtDetails.remove(name)
                debtEntries.remove(name)
                readStatus.remove(name)
                adapter.notifyDataSetChanged()
                updateEmptyView()
                loadDebts()

                Toast.makeText(this, "Debt moved to deleted items", Toast.LENGTH_SHORT).show()
            } ?: run {
                Toast.makeText(this, "Debt not found or already deleted", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error deleting debt: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTotalAmount(amount: Double) {
        try {
            totalDebtAmount.text = NumberFormat.getCurrencyInstance().format(amount)
        } catch (e: Exception) {
            totalDebtAmount.text = "₱0.00"
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            loadDebts()
            updateEmptyView()
        }
    }

    private fun updateEmptyView() {
        try {
            if (nameList.isEmpty()) {
                debtListView.visibility = ListView.GONE
                emptyView.visibility = TextView.VISIBLE
            } else {
                debtListView.visibility = ListView.VISIBLE
                emptyView.visibility = TextView.GONE
            }
        } catch (e: Exception) {
        }
    }
}