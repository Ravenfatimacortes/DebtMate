package ph.net.debtmate

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class ChatActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        val messageContainer = findViewById<LinearLayout>(R.id.messageContainer)
        val inputMessage = findViewById<EditText>(R.id.editTextMessage)
        val sendBtn = findViewById<Button>(R.id.buttonSend)
        val homeBtn = findViewById<Button>(R.id.buttonHome)
        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)

        val suggestedMessage1 = findViewById<Button>(R.id.suggestedMessage1)
        val suggestedMessage2 = findViewById<Button>(R.id.suggestedMessage2)
        val suggestedMessage3 = findViewById<Button>(R.id.suggestedMessage3)

        fun addMessage(message: String, isUser: Boolean) {
            val messageLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
                gravity = if (isUser) Gravity.END else Gravity.START
            }

            val messageBubble = TextView(this).apply {
                text = message
                textSize = 16f
                setTextColor(Color.BLACK)
                setPadding(16, 12, 16, 12)
                maxWidth = (resources.displayMetrics.widthPixels * 0.75).toInt()
                setBackgroundResource(if (isUser) R.drawable.user_message_bg else R.drawable.ai_message_bg)
            }

            messageLayout.addView(messageBubble)
            messageContainer.addView(messageLayout)

            scrollView.post {
                scrollView.fullScroll(View.FOCUS_DOWN)
            }
        }

        fun getAIResponse(userMessage: String): String {
            return when {
                userMessage.contains("hello", ignoreCase = true) -> "Hello! How can I help you today?"
                userMessage.contains("help", ignoreCase = true) -> "I can help you with:\n- Managing your debts\n- Financial advice\n- Payment scheduling\n- General questions"
                userMessage.contains("debt", ignoreCase = true) -> "I can help you track and manage your debts. Would you like to see your current debt status?"
                userMessage.contains("payment", ignoreCase = true) -> "I can help you schedule payments or check your payment history. What would you like to know?"
                userMessage.contains("thank", ignoreCase = true) -> "You're welcome! Is there anything else I can help you with?"
                else -> "I'm here to help with your financial needs. You can ask me about debt management, payments, or general financial advice."
            }
        }

        fun handleUserMessage(message: String) {
            if (message.isNotEmpty()) {
                addMessage(message, true)
                inputMessage.text.clear()

                messageContainer.postDelayed({
                    val aiResponse = getAIResponse(message)
                    addMessage(aiResponse, false)
                }, 500)
            }
        }

        sendBtn.setOnClickListener {
            handleUserMessage(inputMessage.text.toString().trim())
        }

        suggestedMessage1.setOnClickListener {
            handleUserMessage("Help with debts")
        }

        suggestedMessage2.setOnClickListener {
            handleUserMessage("Payment schedule")
        }

        suggestedMessage3.setOnClickListener {
            handleUserMessage("Financial advice")
        }

        homeBtn.setOnClickListener {
            finish()
        }

        addMessage("Hello! I'm your financial assistant. How can I help you today?", false)
    }
}
