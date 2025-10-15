package ph.net.debtmate

import android.app.Activity
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*

class NotificationActivity : Activity() {
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var notificationListView: ListView
    private lateinit var emptyView: TextView
    private lateinit var adapter: NotificationAdapter
    private val notifications = mutableListOf<Notification>()

    data class Notification(
        val title: String,
        val message: String,
        val time: Date,
        val type: NotificationType
    )

    enum class NotificationType {
        PAYMENT_DUE,
        PAYMENT_RECEIVED,
        NEW_DEBT,
        REMINDER,
        OVERDUE,
        SCHEDULED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        try {
            sharedPreferences = getSharedPreferences("debtmate_preferences", MODE_PRIVATE)

            notificationListView = findViewById(R.id.notificationListView)
            emptyView = findViewById(R.id.emptyView)
            val backButton = findViewById<ImageView>(R.id.backButton)
            val clearAllButton = findViewById<ImageView>(R.id.clearAllButton)

            loadNotificationsState()

            adapter = NotificationAdapter(this, notifications)
            notificationListView.adapter = adapter

            updateEmptyView()

            backButton.setOnClickListener {
                finish()
            }

            clearAllButton.setOnClickListener {
                try {
                    clearAllNotifications()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error clearing notifications", Toast.LENGTH_SHORT).show()
                }
            }

            notificationListView.setOnItemClickListener { _, _, position, _ ->
                try {
                    handleNotificationClick(position)
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error opening notification", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error initializing notifications", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadNotificationsState() {
        try {
            if (!sharedPreferences.contains("notifications_count")) {
                addSampleNotifications()
                saveNotificationsState()
            } else {
                loadSavedNotifications()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading notifications", Toast.LENGTH_SHORT).show()
            addSampleNotifications()
        }
    }

    private fun saveNotificationsState() {
        try {
            val editor = sharedPreferences.edit()
            editor.putInt("notifications_count", notifications.size)
            notifications.forEachIndexed { index, notification ->
                editor.putString("notification_${index}_title", notification.title)
                editor.putString("notification_${index}_message", notification.message)
                editor.putLong("notification_${index}_time", notification.time.time)
                editor.putString("notification_${index}_type", notification.type.name)
            }
            editor.apply()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error saving notifications", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadSavedNotifications() {
        try {
            val count = sharedPreferences.getInt("notifications_count", 0)
            for (i in 0 until count) {
                val title = sharedPreferences.getString("notification_${i}_title", "") ?: continue
                val message = sharedPreferences.getString("notification_${i}_message", "") ?: continue
                val time = Date(sharedPreferences.getLong("notification_${i}_time", 0))
                val type = NotificationType.valueOf(
                    sharedPreferences.getString("notification_${i}_type", NotificationType.REMINDER.name) ?: NotificationType.REMINDER.name
                )
                notifications.add(Notification(title, message, time, type))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading saved notifications", Toast.LENGTH_SHORT).show()
            notifications.clear()
            addSampleNotifications()
        }
    }

    private fun clearAllNotifications() {
        notifications.clear()
        adapter.notifyDataSetChanged()
        updateEmptyView()
        saveNotificationsState()
        Toast.makeText(this, "All notifications cleared", Toast.LENGTH_SHORT).show()
    }

    private fun handleNotificationClick(position: Int) {
        val notification = notifications[position]
        when (notification.type) {
            NotificationType.PAYMENT_DUE -> {
                Toast.makeText(this, "Opening payment details...", Toast.LENGTH_SHORT).show()
            }
            NotificationType.PAYMENT_RECEIVED -> {
                Toast.makeText(this, "Opening payment receipt...", Toast.LENGTH_SHORT).show()
            }
            else -> {
                Toast.makeText(this, "Opening notification details...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateEmptyView() {
        if (notifications.isEmpty()) {
            notificationListView.visibility = ListView.GONE
            emptyView.visibility = TextView.VISIBLE
        } else {
            notificationListView.visibility = ListView.VISIBLE
            emptyView.visibility = TextView.GONE
        }
    }

    private fun addSampleNotifications() {
        try {
            val calendar = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

            notifications.addAll(listOf(
                Notification(
                    "Payment Due",
                    "John Doe's payment of $50 is due tomorrow",
                    calendar.time,
                    NotificationType.PAYMENT_DUE
                ),
                Notification(
                    "Payment Received",
                    "Received $75 from Jane Smith",
                    calendar.apply { add(Calendar.HOUR, -2) }.time,
                    NotificationType.PAYMENT_RECEIVED
                ),
                Notification(
                    "New Debt Added",
                    "Mike Johnson borrowed $100",
                    calendar.apply { add(Calendar.HOUR, -5) }.time,
                    NotificationType.NEW_DEBT
                ),
                Notification(
                    "Payment Reminder",
                    "Sarah Wilson's payment of $25 is due in 3 days",
                    calendar.apply { add(Calendar.HOUR, -8) }.time,
                    NotificationType.REMINDER
                ),
                Notification(
                    "Payment Overdue",
                    "Tom Brown's payment of $150 is overdue",
                    calendar.apply { add(Calendar.DAY_OF_MONTH, -1) }.time,
                    NotificationType.OVERDUE
                ),
                Notification(
                    "Payment Scheduled",
                    "Lisa Davis's payment of $200 is scheduled for next week",
                    calendar.apply { add(Calendar.DAY_OF_MONTH, -2) }.time,
                    NotificationType.SCHEDULED
                )
            ))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error adding sample notifications", Toast.LENGTH_SHORT).show()
        }
    }

    private inner class NotificationAdapter(
        context: Activity,
        private val notifications: List<Notification>
    ) : ArrayAdapter<Notification>(context, R.layout.notification_item, notifications) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(context)
                .inflate(R.layout.notification_item, parent, false)

            try {
                val notification = getItem(position)
                notification?.let {
                    view.findViewById<TextView>(R.id.notificationTitle).text = it.title
                    view.findViewById<TextView>(R.id.notificationMessage).text = it.message
                    view.findViewById<TextView>(R.id.notificationTime).text = 
                        SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(it.time)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                view.findViewById<TextView>(R.id.notificationTitle).text = "Error loading notification"
                view.findViewById<TextView>(R.id.notificationMessage).text = ""
                view.findViewById<TextView>(R.id.notificationTime).text = ""
            }

            return view
        }
    }
}