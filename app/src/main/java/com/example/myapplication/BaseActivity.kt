package com.example.myapplication

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf

open class BaseActivity : ComponentActivity() {

    protected var dbBusy = mutableStateOf(false)
        private set

    protected fun <T> runDatabaseTask(
        query: (DatabaseHandler) -> T,
        onResult: (T) -> Unit
    ) {
        if (dbBusy.value) return
        dbBusy.value = true

        val handler = object : Handler(Looper.getMainLooper()) {
            override fun handleMessage(msg: Message) {
                Log.i("ThreadTask", "Получение сообщения: ${Thread.currentThread().name}")

                dbBusy.value = false
                if (isFinishing || isDestroyed) return

                when (msg.sendingUid) {
                    1 -> onResult(msg.obj as T)
                    2 -> {
                        Log.e("ThreadTask", "Ошибка обращения к БД", msg.obj as Exception)
                        Toast.makeText(
                            this@BaseActivity,
                            R.string.database_error,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        val delaySeconds = getSharedPreferences("settings", MODE_PRIVATE)
            .getInt("db_delay_seconds", 0)

        ThreadTask(applicationContext, handler, delaySeconds).doSomething(query)
    }

    private val darkThemeState = mutableStateOf(false)

    protected val isDarkTheme: Boolean get() = darkThemeState.value
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readSavedTheme()
    }

    override fun onResume() {
        super.onResume()
        readSavedTheme()
    }

    protected fun setDarkTheme(enabled: Boolean) {
        getSharedPreferences("settings", MODE_PRIVATE)
            .edit()
            .putBoolean("dark_mode", enabled)
            .apply()
        darkThemeState.value = enabled
    }

    private fun readSavedTheme() {
        darkThemeState.value = getSharedPreferences("settings", MODE_PRIVATE)
            .getBoolean("dark_mode", false)
    }
}