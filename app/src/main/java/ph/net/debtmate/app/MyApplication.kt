package ph.net.debtmate.app

import android.app.Application
import android.util.Log

class MyApplication : Application() {
    // Existing properties
    var username: String = ""
    var password: String = ""
    var fullname: String = ""
    var email: String = ""
    var firstname: String = ""
    var lastname: String = ""

    // Add new properties for the edit screen
    var birthday: String = ""
    var phone: String = ""
    var address: String = ""


    override fun onCreate() {
        super.onCreate()
        Log.e("Tutorial", "My Application is called")
    }
}