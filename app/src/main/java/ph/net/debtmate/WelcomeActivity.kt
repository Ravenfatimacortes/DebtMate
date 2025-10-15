package ph.net.debtmate

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import ph.net.debtmate.app.MyApplication

class WelcomeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val fullname = (application as MyApplication).fullname
        val welcomeText = findViewById<TextView>(R.id.textview_welcome_message)
        welcomeText.text = if (fullname.isNullOrEmpty()) {
            "Welcome Back!!"
        } else {
            "Welcome!\n$fullname"
        }

        findViewById<View>(R.id.rootLayout).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }
}