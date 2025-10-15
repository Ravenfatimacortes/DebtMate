package ph.net.debtmate

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import ph.net.debtmate.app.MyApplication
import ph.net.debtmate.utils.toast

class RegisterActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val cancelButton = findViewById<Button>(R.id.cancelButton)
        cancelButton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        val EnterEmail = findViewById<EditText>(R.id.EnterEmail)
        val EnterPassword = findViewById<EditText>(R.id.EnterPassword)
        val EnterFullname = findViewById<EditText>(R.id.EnterFullname)
        val submitButton = findViewById<Button>(R.id.submitButton)

        val lowercaseValidation = findViewById<TextView>(R.id.lowercaseValidation)
        val numberValidation = findViewById<TextView>(R.id.numberValidation)
        val lengthValidation = findViewById<TextView>(R.id.lengthValidation)

        EnterPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val password = s.toString()

                val hasLowercase = password.matches(Regex(".*[a-z].*"))
                lowercaseValidation.text = if (hasLowercase) "✓ A lowercase letter" else "✗ A lowercase letter"
                lowercaseValidation.setTextColor(if (hasLowercase) Color.GREEN else Color.RED)

                val hasNumber = password.matches(Regex(".*\\d.*"))
                numberValidation.text = if (hasNumber) "✓ A number" else "✗ A number"
                numberValidation.setTextColor(if (hasNumber) Color.GREEN else Color.RED)

                val hasMinLength = password.length >= 8
                lengthValidation.text = if (hasMinLength) "✓ Minimum 8 characters" else "✗ Minimum 8 characters"
                lengthValidation.setTextColor(if (hasMinLength) Color.GREEN else Color.RED)

                submitButton.isEnabled = hasLowercase && hasNumber && hasMinLength
            }
        })

        submitButton.setOnClickListener {
            val email = EnterEmail.text.toString().trim()
            val password = EnterPassword.text.toString().trim()
            val fullname = EnterFullname.text.toString().trim()

            when {
                email.isEmpty() -> toast("Email is required")
                !isValidEmail(email) -> toast("Please enter a valid email \n(e.g., name@gmail.com)")
                password.isEmpty() -> toast("Password is required")
                fullname.isEmpty() -> toast("Full name?")

                else -> {
                    (application as MyApplication).apply {
                        this.username = email
                        this.password = password
                        this.fullname = fullname
                    }

                    val loginIntent = Intent(this, LoginActivity::class.java).apply {
                        putExtra("AUTO_FILL_EMAIL", email)
                        putExtra("AUTO_FILL_PASSWORD", password)
                    }

                    Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show()
                    startActivity(loginIntent)
                    finish()
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isPasswordValid(password: String): Boolean {
        return password.matches(Regex("^(?=.*[a-z])(?=.*\\d).{8,}$"))
    }
}