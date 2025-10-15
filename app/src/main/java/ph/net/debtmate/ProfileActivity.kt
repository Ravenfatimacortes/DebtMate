package ph.net.debtmate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class ProfileActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val backButton = findViewById<Button>(R.id.btn_back)
        val editProfileButton = findViewById<Button>(R.id.edit_profile)

        val profileBirthday = findViewById<TextView>(R.id.profile_birthday)
        val profilePhone = findViewById<TextView>(R.id.profile_phone)
        val profileAddress = findViewById<TextView>(R.id.profile_address)

        val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        val birthday = sharedPref.getString("birthday", "10-31-1997")
        val phone = sharedPref.getString("phone", "0985-147-8624")
        val address = sharedPref.getString("address", "Cebu City")

        profileBirthday.text = birthday
        profilePhone.text = phone
        profileAddress.text = address

        backButton.setOnClickListener {
            Toast.makeText(this, "Returning to homepage!", Toast.LENGTH_LONG).show()
            finish()
        }

        editProfileButton.setOnClickListener {
            Toast.makeText(this, "Editing profile", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, EditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        findViewById<TextView>(R.id.profile_birthday).text = sharedPref.getString("birthday", "10-31-1997")
        findViewById<TextView>(R.id.profile_phone).text = sharedPref.getString("phone", "0985-147-8624")
        findViewById<TextView>(R.id.profile_address).text = sharedPref.getString("address", "Cebu City")
    }

    companion object {
        private const val EDIT_PROFILE_REQUEST = 1
    }
}