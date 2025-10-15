package ph.net.debtmate

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button

class DisplayActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_display)

        val btn_backhome = findViewById<Button>(R.id.btn_backhome)
        btn_backhome.setOnClickListener {
            val intent = Intent( this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
}