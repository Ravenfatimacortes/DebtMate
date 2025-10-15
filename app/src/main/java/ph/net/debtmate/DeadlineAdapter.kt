package ph.net.debtmate

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class DeadlineAdapter(
    context: Context,
    private val deadlines: List<Deadline>
) : ArrayAdapter<DeadlineAdapter.Deadline>(context, R.layout.deadline_item, deadlines) {

    data class Deadline(
        val personName: String,
        val amount: Double,
        val dueDate: Date,
        val description: String,
        val isYouOwe: Boolean
    )

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.deadline_item, parent, false)

        val deadline = getItem(position)
        deadline?.let {
            view.findViewById<TextView>(R.id.personName).text = it.personName
            view.findViewById<TextView>(R.id.amount).text = formatCurrency(it.amount)
            view.findViewById<TextView>(R.id.dueDate).text = formatDate(it.dueDate)
            view.findViewById<TextView>(R.id.description).text = it.description
            view.findViewById<TextView>(R.id.debtType).text = if (it.isYouOwe) "You Owe" else "They Owe"
        }

        return view
    }

    private fun formatCurrency(amount: Double): String {
        return String.format("₱%.2f", amount)
    }

    private fun formatDate(date: Date): String {
        return SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(date)
    }

    fun getUpcomingDeadlines(): List<Deadline> {
        val now = Calendar.getInstance().time
        return deadlines.filter { it.dueDate.after(now) }
            .sortedBy { it.dueDate }
    }

    fun getOverdueDeadlines(): List<Deadline> {
        val now = Calendar.getInstance().time
        return deadlines.filter { it.dueDate.before(now) }
            .sortedBy { it.dueDate }
    }

    fun getDeadlinesByPerson(personName: String): List<Deadline> {
        return deadlines.filter { it.personName.equals(personName, ignoreCase = true) }
            .sortedBy { it.dueDate }
    }

    fun getTotalAmount(): Double {
        return deadlines.sumOf { it.amount }
    }

    fun getTotalAmountByPerson(personName: String): Double {
        return deadlines.filter { it.personName.equals(personName, ignoreCase = true) }
            .sumOf { it.amount }
    }
}