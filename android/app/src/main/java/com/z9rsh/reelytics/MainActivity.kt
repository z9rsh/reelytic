package com.z9rsh.reelytics

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private lateinit var status: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 40, 32, 24) }
        root.addView(TextView(this).apply { text = "Reelytics V2"; textSize = 28f })
        root.addView(TextView(this).apply { text = "Track Instagram and YouTube app session time."; textSize = 15f })
        val email = EditText(this).apply { hint = "Email"; inputType = 33 }
        val password = EditText(this).apply { hint = "Password"; inputType = 129 }
        root.addView(email); root.addView(password)
        status = TextView(this).apply { text = "Create an account or sign in."; textSize = 14f }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Create account"
            setOnClickListener { auth.createUserWithEmailAndPassword(email.text.toString().trim(), password.text.toString())
                .addOnSuccessListener { status.text = "Account created: ${it.user?.email}" }
                .addOnFailureListener { status.text = it.localizedMessage ?: "Sign-up failed" } }
        })
        root.addView(Button(this).apply {
            text = "Sign in"
            setOnClickListener { auth.signInWithEmailAndPassword(email.text.toString().trim(), password.text.toString())
                .addOnSuccessListener { status.text = "Signed in: ${it.user?.email}" }
                .addOnFailureListener { status.text = it.localizedMessage ?: "Sign-in failed" } }
        })
        root.addView(Button(this).apply {
            text = "Enable tracking in Android Settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Sign out"
            setOnClickListener { auth.signOut(); status.text = "Signed out." }
        })
        setContentView(ScrollView(this).apply { addView(root) })
        auth.currentUser?.let { status.text = "Signed in: ${it.email}" }
    }
}
