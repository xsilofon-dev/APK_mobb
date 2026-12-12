package com.xsilofon.apkmobb

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val button = findViewById<Button>(R.id.checkButton)
        val result = findViewById<TextView>(R.id.resultText)

        button.setOnClickListener {
            button.isEnabled = false
            result.text = "Перевірка…"
            Thread {
                val text = checkInternet()
                runOnUiThread {
                    result.text = text
                    button.isEnabled = true
                }
            }.start()
        }
    }

    private fun pingHost(host: String): Long? {
        return try {
            val process = ProcessBuilder("/system/bin/ping", "-c", "1", "-W", "2", host)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().readText()
            process.waitFor()
            val match = Regex("time=([0-9.]+)\\s*ms").find(output)
            match?.groupValues?.get(1)?.toDouble()?.toLong()
        } catch (e: Exception) {
            null
        }
    }

    private fun httpCheck(urlStr: String): Long? {
        return try {
            val start = System.nanoTime()
            val conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.requestMethod = "GET"
            val code = conn.responseCode
            conn.disconnect()
            if (code in 200..399) (System.nanoTime() - start) / 1_000_000 else null
        } catch (e: Exception) {
            null
        }
    }

    private fun checkInternet(): String {
        val ping = pingHost("8.8.8.8") ?: pingHost("1.1.1.1")
        if (ping != null) return "Онлайн (ping): $ping мс"

        val http = httpCheck("https://clients3.google.com/generate_204")
            ?: httpCheck("https://www.cloudflare.com/cdn-cgi/trace")
        if (http != null) return "Онлайн (HTTP): $http мс"

        return "Офлайн — немає доступу до інтернету"
    }
}
