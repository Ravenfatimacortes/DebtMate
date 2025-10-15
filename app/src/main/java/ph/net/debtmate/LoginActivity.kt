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
import ph.net.debtmate.utils.isNotValid
import ph.net.debtmate.utils.toast

class LoginActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val signupButton = findViewById<Button>(R.id.signupButton)
        signupButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        val usernameInput = findViewById<EditText>(R.id.usernameInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)

        val lowercaseValidation = findViewById<TextView>(R.id.lowercaseValidation)
        val numberValidation = findViewById<TextView>(R.id.numberValidation)
        val lengthValidation = findViewById<TextView>(R.id.lengthValidation)

        usernameInput.setText((application as MyApplication).username)
        passwordInput.setText((application as MyApplication).password)

        passwordInput.addTextChangedListener(object : TextWatcher {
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

                loginButton.isEnabled = hasLowercase && hasNumber && hasMinLength
            }
        })

        loginButton.setOnClickListener {
            val email = usernameInput.text.toString()
            val password = passwordInput.text.toString()

            if (usernameInput.isNotValid() || passwordInput.isNotValid()) {
                toast("Username and Password cannot be empty!")
                return@setOnClickListener
            }
            if (!isValidEmail(email)) {
                Toast.makeText(this, "Please enter a valid email \n(e.g., name@gmail.com)", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val app = application as MyApplication
            if (app.username != email) {
                Toast.makeText(this, "Email is not registered. Please sign up first.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val isPasswordValid = password.matches(Regex("^(?=.*[a-z])(?=.*\\d).{8,}$"))
            if (!isPasswordValid) {
                Toast.makeText(this, "Please enter a valid password", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            (application as MyApplication).username = email
            (application as MyApplication).password = password
            startActivity(Intent(this, WelcomeActivity::class.java))
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}