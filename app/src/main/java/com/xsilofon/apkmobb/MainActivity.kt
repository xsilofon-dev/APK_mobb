package com.xsilofon.apkmobb

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val button = findViewById<Button>(R.id.checkButton)
        val result = findViewById<TextView>(R.id.resultText)
        val ipButton = findViewById<Button>(R.id.ipButton)
        val ipText = findViewById<TextView>(R.id.ipText)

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

        ipButton.setOnClickListener {
            ipButton.isEnabled = false
            ipText.text = "Визначення…"
            Thread {
                val text = lookupIpAndProvider()
                runOnUiThread {
                    ipText.text = text
                    ipButton.isEnabled = true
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

    private fun httpGet(urlStr: String): String? {
        return try {
            val conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.requestMethod = "GET"
            conn.setRequestProperty("User-Agent", "APK_mobb/1.0.1")
            val code = conn.responseCode
            if (code in 200..299) {
                val body = conn.inputStream.bufferedReader().readText()
                conn.disconnect()
                body
            } else {
                conn.disconnect()
                null
            }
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

    private fun lookupIpAndProvider(): String {
        var ip: String? = null
        var isp: String? = null

        val body1 = httpGet("https://ipinfo.io/json")
        if (body1 != null) {
            try {
                val o = JSONObject(body1)
                ip = o.optString("ip", "").ifBlank { null }
                isp = o.optString("org", "").ifBlank { null }
            } catch (e: Exception) {
            }
        }

        if (ip == null || isp == null) {
            val body2 = httpGet("https://ipwho.is/")
            if (body2 != null) {
                try {
                    val o = JSONObject(body2)
                    if (o.optBoolean("success", true)) {
                        if (ip == null) ip = o.optString("ip", "").ifBlank { null }
                        if (isp == null) {
                            val conn = o.optJSONObject("connection")
                            isp = conn?.optString("isp", "")?.ifBlank { null }
                                ?: conn?.optString("org", "")?.ifBlank { null }
                        }
                    }
                } catch (e: Exception) {
                }
            }
        }

        if (ip == null && isp == null) {
            return "Не вдалося визначити IP/провайдера"
        }

        return "IP: ${ip ?: "?"}\nПровайдер: ${isp ?: "?"}"
    }
}
