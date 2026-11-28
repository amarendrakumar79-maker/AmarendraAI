
package com.amarendra.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import android.view.Gravity
import android.graphics.Color
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 48, 36, 48)
            setBackgroundColor(Color.rgb(16, 45, 33))
        }

        val title = TextView(this).apply {
            text = "AMARENDRA AI"
            setTextColor(Color.WHITE)
            textSize = 28f
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "नमस्ते! मैं Amarendra AI हूँ।"
            setTextColor(Color.WHITE)
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 40)
        }

        val talk = Button(this).apply {
            text = "🎙 बोलें / Talk"
            setOnClickListener { startListening() }
        }

        val youtube = Button(this).apply {
            text = "YouTube खोलें"
            setOnClickListener {
                openUrl("https://www.youtube.com")
            }
        }

        val music = Button(this).apply {
            text = "Music Search"
            setOnClickListener {
                openUrl("https://music.youtube.com")
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(talk)
        layout.addView(youtube)
        layout.addView(music)

        setContentView(layout)
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    private fun startListening() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                41
            )
            return
        }

        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        try {
            startActivityForResult(intent, 42)
        } catch (e: Exception) {
            status.text = "Speech Recognition उपलब्ध नहीं है।"
        }
    }

    @Deprecated("Compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 42 && resultCode == RESULT_OK) {
            val command = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.firstOrNull().orEmpty().lowercase()

            status.text = "आपने कहा: $command"
            handleCommand(command)
        }
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("youtube") ||
            command.contains("यूट्यूब") -> {
                val query = command
                    .replace("youtube", "")
                    .replace("यूट्यूब", "")
                    .replace("खोलो", "")
                    .replace("चलाओ", "")
                    .trim()

                if (query.isEmpty()) {
                    speak("यूट्यूब खोल रहा हूँ")
                    openUrl("https://www.youtube.com")
                } else {
                    speak("$query खोज रहा हूँ")
                    openUrl(
                        "https://www.youtube.com/results?search_query=" +
                        Uri.encode(query)
                    )
                }
            }

            command.contains("music") ||
            command.contains("गाना") ||
            command.contains("म्यूजिक") -> {
                speak("म्यूजिक खोल रहा हूँ")
                openUrl("https://music.youtube.com")
            }

            else -> speak(
                "यह सुविधा अगले अपडेट में जोड़ी जाएगी।"
            )
        }
    }

    private fun openUrl(url: String) {
        startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
        )
    }

    private fun speak(message: String) {
        status.text = message
        tts.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "amarendra-ai"
        )
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
