package ph.net.debtmate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import java.util.regex.Pattern

class EditActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        val cancelButton = findViewById<Button>(R.id.cancelButton)
        val saveButton = findViewById<Button>(R.id.Save)

        val editBirthday = findViewById<EditText>(R.id.edit_birthday).apply {
            addTextChangedListener(BirthdayTextWatcher(this))
        }
        val editPhone = findViewById<EditText>(R.id.edit_phone).apply {
            addTextChangedListener(PhoneTextWatcher(this))
        }
        val editAddress = findViewById<EditText>(R.id.edit_address)
        val editPassword = findViewById<EditText>(R.id.edit_password)
        val editInstagram = findViewById<EditText>(R.id.edit_instagram)

        editPassword?.isEnabled = false
        editInstagram?.isEnabled = false

        val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)

        editBirthday.setText(sharedPref.getString("birthday", "10-31-1997"))
        editPhone.setText(sharedPref.getString("phone", "0985-147-8624"))
        editAddress.setText(sharedPref.getString("address", "Cebu City"))
        editPassword?.setText("********")
        editInstagram?.setText("Infographicsdesign.co")

        cancelButton.setOnClickListener {
            Toast.makeText(this, "Cancelled editing profile!", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }

        saveButton.setOnClickListener {
            val birthday = editBirthday.text.toString().trim()
            val phone = editPhone.text.toString().trim()
            val address = editAddress.text.toString().trim()

            if (birthday.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Please fill all the information needed!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!validateFields(editBirthday, editPhone)) {
                return@setOnClickListener
            }

            val editor = sharedPref.edit()
            editor.putString("birthday", birthday)
            editor.putString("phone", phone)
            editor.putString("address", address)
            editor.apply()

            Toast.makeText(this, "Changes Saved!", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }

    private inner class BirthdayTextWatcher(private val editText: EditText) : TextWatcher {
        private var current = ""
        private val pattern = Pattern.compile("^(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])-(\\d{4})$")

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(s: Editable?) {
            try {
                if (s?.toString() != current) {
                    val clean = s?.toString()?.replace(Regex("[^\\d]"), "") ?: ""
                    val formatted = buildString {
                        when {
                            clean.length <= 2 -> append(clean.take(2))
                            clean.length <= 4 -> {
                                append(clean.take(2))
                                append("-")
                                append(clean.substring(2).take(2))
                            }
                            else -> {
                                append(clean.take(2))
                                append("-")
                                append(clean.substring(2, 4))
                                append("-")
                                append(clean.substring(4).take(4))
                            }
                        }
                    }

                    current = formatted
                    editText.removeTextChangedListener(this)
                    editText.setText(current)
                    editText.setSelection(current.length.coerceAtMost(editText.text?.length ?: 0))
                    editText.addTextChangedListener(this)

                    if (current.length == 10 && !pattern.matcher(current).matches()) {
                        editText.error = "Invalid date (MM-DD-YYYY)"
                    } else {
                        editText.error = null
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private inner class PhoneTextWatcher(private val editText: EditText) : TextWatcher {
        private var current = ""

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(s: Editable?) {
            try {
                if (s?.toString() != current) {
                    val clean = s?.toString()?.replace(Regex("[^\\d]"), "") ?: ""
                    val formatted = buildString {
                        when {
                            clean.length <= 4 -> append(clean.take(4))
                            clean.length <= 7 -> {
                                append(clean.take(4))
                                append("-")
                                append(clean.substring(4).take(3))
                            }
                            else -> {
                                append(clean.take(4))
                                append("-")
                                append(clean.substring(4, 7))
                                append("-")
                                append(clean.substring(7).take(4))
                            }
                        }
                    }

                    current = formatted
                    editText.removeTextChangedListener(this)
                    editText.setText(current)
                    editText.setSelection(current.length.coerceAtMost(editText.text?.length ?: 0))
                    editText.addTextChangedListener(this)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun validateFields(birthdayField: EditText, phoneField: EditText): Boolean {
        val birthday = birthdayField.text?.toString() ?: ""
        val phone = phoneField.text?.toString() ?: ""

        if (!Pattern.matches("^(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])-(\\d{4})$", birthday)) {
            birthdayField.error = "Invalid date (MM-DD-YYYY)"
            return false
        }

        if (!Pattern.matches("^\\d{4}-\\d{3}-\\d{4}$", phone)) {
            phoneField.error = "Invalid phone (XXXX-XXX-XXXX)"
            return false
        }

        return true
    }
}