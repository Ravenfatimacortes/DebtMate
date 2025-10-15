package ph.net.debtmate.utils

import android.app.Activity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

// Extension function for Activity
fun Activity.toast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
fun EditText.isNotValid():Boolean{
    return this.text.toString().isNullOrEmpty()
}
// Extension function for View
fun View.hide() {
    visibility = View.GONE
}

fun View.show() {
    visibility = View.VISIBLE
}

fun View.disable() {
    isEnabled = false
}

fun View.enable() {
    isEnabled = true
}

// Extension function for Button
fun Button.disableAndSetText(text: String) {
    this.text = text
    isEnabled = false
}

fun Button.enableAndSetText(text: String) {
    this.text = text
    isEnabled = true
}

// Extension function for EditText
fun EditText.clearText() {
    text.clear()
}

fun EditText.setHintColor(color: Int) {
    setHintTextColor(color)
}

// Extension function for TextView
fun TextView.setTextSizeSp(size: Float) {
    textSize = size
}

fun TextView.setCustomColor(color: Int) {
    setTextColor(color)
}
