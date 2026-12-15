package com.example.myappparkspot

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myappparkspot.Util.Util
import com.example.myappparkspot.Util.SessionManager
import com.example.myappparkspot.data.memory.UserMemoryManager
import com.example.myappparkspot.viewmodel.UserViewModel
import com.example.myappparkspot.domain.model.UserRole

class LoginActivity : AppCompatActivity() {

    private lateinit var userViewModel: UserViewModel

    private lateinit var txtUsername: EditText
    private lateinit var txtPassword: EditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)

        userViewModel = UserViewModel(UserMemoryManager())

        initializeComponents()
        initializeEvents()
    }

    private fun initializeComponents() {

        txtUsername = findViewById(R.id.txtUsername)
        txtPassword = findViewById(R.id.txtPassword)
        btnLogin = findViewById(R.id.btnLogin)
    }

    private fun initializeEvents() {

        btnLogin.setOnClickListener {
            login()
        }
    }

    private fun login() {

        val username = txtUsername.text.toString().trim()
        val password = txtPassword.text.toString()

        if (username.isEmpty() || password.isBlank()) {

            Toast.makeText(
                this,
                getString(R.string.required_credentials),
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            val user = userViewModel.login(username, password)

            SessionManager.login(user)

            val userName = when (user.role) {

                UserRole.ADMIN -> getString(R.string.administrator)

                UserRole.CUSTOMER -> getString(R.string.customer)
            }

            Toast.makeText(
                this,
                getString(R.string.welcome_user, userName),
                Toast.LENGTH_SHORT
            ).show()

            Util.openActivity(this, MainActivity::class.java)

            finish()

        } catch (e: IllegalArgumentException) {

            Toast.makeText(
                this,
                getString(R.string.invalid_credentials),
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                this,
                getString(R.string.login_error),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}