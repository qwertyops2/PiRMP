package com.example.myapplication

import android.content.Context
import android.os.Handler
import android.os.Message
import android.util.Log

class ThreadTask(
    private val context: Context,
    private val thrHandler: Handler,
    private val delaySeconds: Int
) {
    fun <T> doSomething(query: (DatabaseHandler) -> T) {
        Thread {

            Log.i("ThreadTask", "Начало работы потока: ${Thread.currentThread().name}")

            val message = Message.obtain()

            try {
                if (delaySeconds > 0) {
                    Thread.sleep(delaySeconds * 1000L)
                }

                val database = DatabaseHandler(context)
                try {
                    message.obj = query(database)
                    message.sendingUid = 1
                } finally {
                    database.close()
                }
            } catch (e: Exception) {
                message.sendingUid = 2
                message.obj = e
            }

            Log.i("ThreadTask", "Отправка сообщения c: ${Thread.currentThread().name}")
            thrHandler.sendMessage(message)
            Log.i("ThreadTask", "Завершение работы потока: ${Thread.currentThread().name}")
        }.start()
    }
}