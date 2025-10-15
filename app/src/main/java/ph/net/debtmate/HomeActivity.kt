package ph.net.debtmate

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class HomeActivity : Activity() {
    private lateinit var deadlinesListView: ListView
    private lateinit var adapter: DeadlineAdapter
    private lateinit var totalDebtAmount: TextView
    private lateinit var totalOwedAmount: TextView
    private lateinit var emptyView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        deadlinesListView = findViewById(R.id.deadlinesListView)
        totalDebtAmount = findViewById(R.id.totalDebtAmount)
        totalOwedAmount = findViewById(R.id.totalOwedAmount)
        emptyView = findViewById(R.id.emptyView)

        setupDeadlinesList()

        val profile = findViewById<ImageView>(R.id.profile)
        profile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        val settings = findViewById<ImageView>(R.id.settings)
        settings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        val calculator = findViewById<ImageView>(R.id.calculator)
        calculator.setOnClickListener {
            val intent = Intent(this, CalculatorActivity::class.java)
            startActivity(intent)
        }
        val notification = findViewById<ImageView>(R.id.notification)
        notification.setOnClickListener {
            startActivity(Intent(this, NotificationActivity::class.java))
        }
        val duedate = findViewById<ImageView>(R.id.duedate)
        duedate.setOnClickListener {
            val intent = Intent(this, PaidActivity::class.java)
            startActivityForResult(intent, 1)
        }
        val novachat = findViewById<ImageView>(R.id.chat)
        novachat.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }
        val contacts = findViewById<ImageView>(R.id.contacts)
        contacts.setOnClickListener {
            startActivity(Intent(this, ContactActivity::class.java))
        }
        val iOweBox = findViewById<LinearLayout>(R.id.iOweBox)
        iOweBox.setOnClickListener {
            startActivity(Intent(this, DebtListActivity::class.java))
        }
        val iAmOwedBox = findViewById<LinearLayout>(R.id.iAmOwedBox)
        iAmOwedBox.setOnClickListener {
            startActivity(Intent(this, OwedToMeActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        setupDeadlinesList()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK) {
            setupDeadlinesList()
        }
    }

    private fun setupDeadlinesList() {
        val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
        val debtEntries = prefs.getStringSet("debt_list", emptySet()) ?: emptySet()

        val allDeadlines = debtEntries.mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 6) {
                try {
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    val dueDate = dateFormat.parse("${parts[3]} ${parts[4]}") ?: return@mapNotNull null

                    DeadlineAdapter.Deadline(
                        personName = parts[0],
                        amount = parts[2].toDouble(),
                        dueDate = dueDate,
                        description = parts[5],
                        isYouOwe = parts[1] == "You Owe"
                    )
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
        }

        val totalDebt = allDeadlines.filter { it.isYouOwe }.sumOf { it.amount }
        val totalOwed = 0.0
        totalDebtAmount.text = formatCurrency(totalDebt)
        totalOwedAmount.text = formatCurrency(totalOwed)

        val approachingDeadlines = allDeadlines
            .filter { deadline ->
                val daysUntilDue = daysBetween(Date(), deadline.dueDate)
                daysUntilDue in 0..7
            }
            .sortedBy { it.dueDate }

        if (approachingDeadlines.isEmpty()) {
            deadlinesListView.visibility = ListView.GONE
            emptyView.visibility = TextView.VISIBLE
            emptyView.text = "No upcoming deadlines"
        } else {
            deadlinesListView.visibility = ListView.VISIBLE
            emptyView.visibility = TextView.GONE

            val overdueCount = approachingDeadlines.count { daysBetween(Date(), it.dueDate) < 0 }
            val upcomingCount = approachingDeadlines.size - overdueCount

            if (overdueCount > 0) {
                Toast.makeText(this, "You have $overdueCount overdue payment(s)!", Toast.LENGTH_LONG).show()
            }
            if (upcomingCount > 0) {
                Toast.makeText(this, "You have $upcomingCount upcoming payment(s) in the next 7 days", Toast.LENGTH_LONG).show()
            }
        }

        adapter = DeadlineAdapter(this, approachingDeadlines)
        deadlinesListView.adapter = adapter

        deadlinesListView.setOnItemClickListener { _, _, position, _ ->
            adapter.getItem(position)?.let { deadline ->
                showDebtOptionsDialog(deadline, debtEntries)
            }
        }
    }

    private fun showDebtOptionsDialog(deadline: DeadlineAdapter.Deadline, debtEntries: Set<String>) {
        val options = arrayOf("View Details", "Edit", "Mark as Paid", "Delete")

        AlertDialog.Builder(this)
            .setTitle("Debt Options")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showDebtDetails(deadline)
                    1 -> editDebt(deadline)
                    2 -> markAsPaid(deadline, debtEntries)
                    3 -> deleteDebt(deadline, debtEntries)
                }
            }
            .show()
    }

    private fun showDebtDetails(deadline: DeadlineAdapter.Deadline) {
        val daysUntilDue = daysBetween(Date(), deadline.dueDate)
        val message = """
            ${deadline.personName}
            Amount: ${formatCurrency(deadline.amount)}
            Due: ${formatDate(deadline.dueDate)}
            ${if (daysUntilDue > 0) "Days until due: $daysUntilDue" else "OVERDUE!"}
            Description: ${deadline.description}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Debt Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun editDebt(deadline: DeadlineAdapter.Deadline) {
        val intent = Intent(this, DueDateActivity::class.java).apply {
            putExtra("EDIT_MODE", true)
            putExtra("PERSON_NAME", deadline.personName)
            putExtra("AMOUNT", deadline.amount)
            putExtra("DUE_DATE", SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(deadline.dueDate))
            putExtra("DUE_TIME", SimpleDateFormat("HH:mm", Locale.getDefault()).format(deadline.dueDate))
            putExtra("DESCRIPTION", deadline.description)
            putExtra("IS_YOU_OWE", deadline.isYouOwe)
        }
        startActivityForResult(intent, 1)
    }

    private fun markAsPaid(deadline: DeadlineAdapter.Deadline, debtEntries: Set<String>) {
        val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
        val editor = prefs.edit()

        val debtList = prefs.getStringSet("debt_list", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        val paidDebts = prefs.getStringSet("paid_debts", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

        val matchingEntry = debtEntries.find { entry ->
            val parts = entry.split("|")
            if (parts.size >= 6) {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val dueDate = dateFormat.parse("${parts[3]} ${parts[4]}") ?: return@find false
                parts[0] == deadline.personName &&
                parts[2].toDouble() == deadline.amount &&
                dueDate == deadline.dueDate
            } else {
                false
            }
        }

        if (matchingEntry == null) {
            Toast.makeText(this, "Debt not found or already marked as paid", Toast.LENGTH_SHORT).show()
            return
        }
        if (paidDebts.contains(matchingEntry)) {
            Toast.makeText(this, "This debt is already marked as paid.", Toast.LENGTH_SHORT).show()
            return
        }

        debtList.remove(matchingEntry)
        paidDebts.add(matchingEntry)
        editor.putStringSet("debt_list", debtList)
        editor.putStringSet("paid_debts", paidDebts)
        editor.apply()

        setupDeadlinesList()
        Toast.makeText(this, "Debt marked as paid", Toast.LENGTH_SHORT).show()
    }

    private fun deleteDebt(deadline: DeadlineAdapter.Deadline, debtEntries: Set<String>) {
        val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
        val editor = prefs.edit()

        val debtList = prefs.getStringSet("debt_list", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        val deletedItems = prefs.getStringSet("deleted_items", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

        val matchingEntry = debtEntries.find { entry ->
            val parts = entry.split("|")
            if (parts.size >= 6) {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val dueDate = dateFormat.parse("${parts[3]} ${parts[4]}") ?: return@find false
                parts[0] == deadline.personName &&
                parts[2].toDouble() == deadline.amount &&
                dueDate == deadline.dueDate
            } else {
                false
            }
        }

        if (matchingEntry == null) {
            Toast.makeText(this, "Debt not found or already deleted", Toast.LENGTH_SHORT).show()
            return
        }
        if (deletedItems.contains(matchingEntry)) {
            Toast.makeText(this, "This debt is already deleted.", Toast.LENGTH_SHORT).show()
            return
        }

        debtList.remove(matchingEntry)
        deletedItems.add(matchingEntry)
        editor.putStringSet("debt_list", debtList)
        editor.putStringSet("deleted_items", deletedItems)
        editor.apply()

        setupDeadlinesList()
        Toast.makeText(this, "Debt deleted", Toast.LENGTH_SHORT).show()
    }

    private fun daysBetween(startDate: Date, endDate: Date): Int {
        val diff = endDate.time - startDate.time
        return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS).toInt()
    }

    private fun formatDate(date: Date): String {
        return SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(date)
    }

    private fun formatCurrency(amount: Double): String {
        return NumberFormat.getCurrencyInstance().format(amount)
    }
}