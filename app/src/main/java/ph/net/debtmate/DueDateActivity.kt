package ph.net.debtmate

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class DueDateActivity : Activity() {
    private lateinit var personNameInput: EditText
    private lateinit var amountInput: EditText
    private lateinit var dueDateInput: EditText
    private lateinit var dueTimeInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var youOweRadio: RadioButton
    private lateinit var owedToYouRadio: RadioButton
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button

    private var selectedDate: Calendar = Calendar.getInstance()
    private var selectedTime: Calendar = Calendar.getInstance()
    private var isEditMode = false
    private var originalDebtEntry: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_due_date)

        try {
            personNameInput = findViewById(R.id.personNameInput)
            amountInput = findViewById(R.id.amountInput)
            dueDateInput = findViewById(R.id.dueDateInput)
            dueTimeInput = findViewById(R.id.dueTimeInput)
            descriptionInput = findViewById(R.id.descriptionInput)
            youOweRadio = findViewById(R.id.youOweRadio)
            owedToYouRadio = findViewById(R.id.owedToYouRadio)
            saveButton = findViewById(R.id.saveButton)
            cancelButton = findViewById(R.id.cancelButton)

            youOweRadio.isChecked = true

            isEditMode = intent.getBooleanExtra("EDIT_MODE", false)
            if (isEditMode) {
                intent.getStringExtra("PERSON_NAME")?.let { personNameInput.setText(it) }
                intent.getDoubleExtra("AMOUNT", 0.0).let { amountInput.setText(it.toString()) }
                intent.getStringExtra("DUE_DATE")?.let { dueDateInput.setText(it) }
                intent.getStringExtra("DUE_TIME")?.let { dueTimeInput.setText(it) }
                intent.getStringExtra("DESCRIPTION")?.let { descriptionInput.setText(it) }

                if (intent.getBooleanExtra("IS_YOU_OWE", true)) {
                    youOweRadio.isChecked = true
                } else {
                    owedToYouRadio.isChecked = true
                }

                originalDebtEntry = "${personNameInput.text}|${if (youOweRadio.isChecked) "You Owe" else "Owed to You"}|${amountInput.text}|${dueDateInput.text}|${dueTimeInput.text}|${descriptionInput.text}"
            }

            if (intent.getBooleanExtra("LOCK_YOU_OWE", false)) {
                youOweRadio.isChecked = true
                youOweRadio.isEnabled = false
                owedToYouRadio.isEnabled = false
            }

            if (intent.getBooleanExtra("LOCK_OWED_TO_YOU", false)) {
                owedToYouRadio.isChecked = true
                youOweRadio.isEnabled = false
                owedToYouRadio.isEnabled = false
            }

            intent.getStringExtra("SELECTED_PERSON")?.let { selectedPerson ->
                personNameInput.setText(selectedPerson)
                youOweRadio.isChecked = true
            }
            dueDateInput.setOnClickListener {
                showDatePicker()
            }
            dueTimeInput.setOnClickListener {
                showTimePicker()
            }
            saveButton.setOnClickListener {
                if (validateInputs()) {
                    saveDebt()
                }
            }
            cancelButton.setOnClickListener {
                finish()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error initializing activity: ${e.message}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, day ->
                selectedDate.set(year, month, day)
                dueDateInput.setText(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedDate.time))
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            this,
            { _, hour, minute ->
                selectedTime.set(Calendar.HOUR_OF_DAY, hour)
                selectedTime.set(Calendar.MINUTE, minute)
                dueTimeInput.setText(SimpleDateFormat("HH:mm", Locale.getDefault()).format(selectedTime.time))
            },
            selectedTime.get(Calendar.HOUR_OF_DAY),
            selectedTime.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun validateInputs(): Boolean {
        try {
            if (personNameInput.text.toString().trim().isEmpty()) {
                personNameInput.error = "Please enter a name"
                return false
            }

            if (amountInput.text.toString().trim().isEmpty()) {
                amountInput.error = "Please enter an amount"
                return false
            }

            if (dueDateInput.text.toString().trim().isEmpty()) {
                dueDateInput.error = "Please select a date"
                return false
            }

            if (dueTimeInput.text.toString().trim().isEmpty()) {
                dueTimeInput.error = "Please select a time"
                return false
            }

            if (!youOweRadio.isChecked && !owedToYouRadio.isChecked) {
                Toast.makeText(this, "Please select who owes the money", Toast.LENGTH_SHORT).show()
                return false
            }

            return true
        } catch (e: Exception) {
            Toast.makeText(this, "Error validating inputs: ${e.message}", Toast.LENGTH_SHORT).show()
            return false
        }
    }

    private fun saveDebt() {
        try {
            val prefs = getSharedPreferences("DebtPrefs", MODE_PRIVATE)
            val editor = prefs.edit()

            val debtEntries = prefs.getStringSet("debt_list", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

            if (isEditMode && originalDebtEntry != null) {
                debtEntries.remove(originalDebtEntry)
            }

            val debtType = if (youOweRadio.isChecked) "You Owe" else "Owed to You"
            val newDebtEntry = "${personNameInput.text}|$debtType|${amountInput.text}|${dueDateInput.text}|${dueTimeInput.text}|${descriptionInput.text}"

            debtEntries.add(newDebtEntry)

            editor.putStringSet("debt_list", debtEntries)
            editor.apply()

            val message = if (isEditMode) "Debt updated successfully" else "Debt added successfully"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

            setResult(RESULT_OK)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Error saving debt: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
