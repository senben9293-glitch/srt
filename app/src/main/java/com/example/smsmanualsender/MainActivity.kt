package com.example.smsmanualsender

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private lateinit var urlInput: EditText
    private lateinit var senderInput: EditText
    private lateinit var bodyInput: EditText
    private lateinit var status: TextView
    private lateinit var sendButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 40, 36, 28)
            setBackgroundColor(Color.rgb(248, 249, 252))
        }

        fun addLabel(value: String) {
            root.addView(TextView(this).apply {
                text = value
                textSize = 14f
                setTextColor(Color.DKGRAY)
                setPadding(0, 14, 0, 6)
            })
        }

        fun addInput(hintText: String, multi: Boolean = false): EditText {
            val input = EditText(this).apply {
                hint = hintText
                textSize = 15f
                setPadding(18, 12, 18, 12)
                setBackgroundColor(Color.WHITE)
                if (multi) {
                    minLines = 4
                    gravity = android.view.Gravity.TOP
                }
            }
            root.addView(input, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                if (multi) 150 else ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            return input
        }

        root.addView(TextView(this).apply {
            text = "SMS Webhook"
            textSize = 25f
            setTextColor(Color.rgb(28, 39, 60))
            setPadding(0, 0, 0, 8)
        })
        root.addView(TextView(this).apply {
            text = "Yalnızca buraya kendiniz girdiğiniz mesajı, Gönder'e bastığınızda sunucuya iletir. Telefon SMS kutusunu okumaz veya mesajları arka planda aktarmaz."
            textSize = 14f
            setTextColor(Color.DKGRAY)
        })

        addLabel("Webhook URL")
        urlInput = addInput("https://alanadiniz.com/receive_sms.php")
        addLabel("Gönderen (isteğe bağlı)")
        senderInput = addInput("+90...")
        addLabel("Mesaj içeriği")
        bodyInput = addInput("Göndermek istediğiniz metni buraya yapıştırın", true)

        sendButton = Button(this).apply {
            text = "Mesajı sunucuya gönder"
            setOnClickListener { sendMessage() }
        }
        root.addView(sendButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 22 })

        status = TextView(this).apply {
            text = "Durum: Hazır"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 18, 0, 0)
        }
        root.addView(status)

        setContentView(root)
    }

    private fun sendMessage() {
        val url = urlInput.text.toString().trim()
        val sender = senderInput.text.toString().trim()
        val body = bodyInput.text.toString().trim()

        if (!url.startsWith("https://")) {
            status.text = "Hata: Güvenlik için HTTPS adresi girin."
            return
        }
        if (body.isBlank()) {
            status.text = "Hata: Mesaj içeriği boş olamaz."
            return
        }

        sendButton.isEnabled = false
        status.text = "Gönderiliyor..."

        val json = JSONObject().apply {
            put("sender", sender)
            put("body", body)
            put("timestamp", System.currentTimeMillis())
        }
        val request = Request.Builder()
            .url(url)
            .post(json.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    sendButton.isEnabled = true
                    status.text = "Gönderilemedi: ${e.localizedMessage ?: "Bağlantı hatası"}"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    runOnUiThread {
                        sendButton.isEnabled = true
                        status.text = if (it.isSuccessful) {
                            "Başarılı: Sunucu HTTP ${it.code} yanıtı verdi."
                        } else {
                            "Sunucu hatası: HTTP ${it.code}"
                        }
                    }
                }
            }
        })
    }
}
