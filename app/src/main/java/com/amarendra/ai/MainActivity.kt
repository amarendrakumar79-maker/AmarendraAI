
package com.amarendra.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var textToSpeech: TextToSpeech
    private lateinit var statusText: TextView

    private val requestAudioPermission = 101
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        textToSpeech = TextToSpeech(this, this)

        createScreen()

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            statusText.text = "Speech recognition is not available."
            return
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer.setRecognitionListener(createRecognitionListener())

        checkMicrophonePermission()
    }

    private fun createScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(0xFF102D21.toInt())
        }

        val heading = TextView(this).apply {
            text = "AMARENDRA AI"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "Namaste! Main aapka assistant hoon."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
        }

        val speakButton = Button(this).apply {
            text = "🎤  Boliye - Amarendra AI"
            setOnClickListener {
                startListening()
            }
        }

        val stopButton = Button(this).apply {
            text = "Stop Voice"
            setOnClickListener {
                if (ttsReady) textToSpeech.stop()
                statusText.text = "Voice stopped."
            }
        }

        layout.addView(heading)
        layout.addView(statusText)

        layout.addView(
            speakButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        layout.addView(
            stopButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        setContentView(layout)
    }

    private fun checkMicrophonePermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                requestAudioPermission
            )
        }
    }

    private fun startListening() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            checkMicrophonePermission()
            return
        }

        statusText.text = "Listening... Aap boliye."

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }

        try {
            speechRecognizer.startListening(intent)
        } catch (e: Exception) {
            statusText.text = "Voice service start nahi ho payi."
        }
    }

    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                statusText.text = "Sun raha hoon..."
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                statusText.text = "Processing..."
            }

            override fun onError(error: Int) {
                statusText.text = "Awaaz samajh nahi aayi. Dobara boliye."
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )

                val command = matches?.firstOrNull()

                if (command != null) {
                    statusText.text = "Aapne kaha: $command"
                    processCommand(command)
                } else {
                    statusText.text = "Command nahi mili."
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }

    private fun processCommand(command: String) {
        val text = command.lowercase(Locale.ROOT)

        when {
            text.contains("youtube music") ||
            text.contains("गाना") ||
            text.contains("song") ||
            text.contains("music") -> {

                val query = command
                    .replace("youtube music", "", ignoreCase = true)
                    .replace("गाना चलाओ", "", ignoreCase = true)
                    .replace("song play", "", ignoreCase = true)
                    .trim()

                speak("YouTube Music khol raha hoon.")
                openUrl(
                    "https://music.youtube.com/search?q=" +
                    Uri.encode(query)
                )
            }

            text.contains("youtube") ||
            text.contains("वीडियो") ||
            text.contains("video") -> {

                val query = command
                    .replace("youtube", "", ignoreCase = true)
                    .replace("video search", "", ignoreCase = true)
                    .trim()

                speak("YouTube khol raha hoon.")
                openUrl(
                    "https://www.youtube.com/results?search_query=" +
                    Uri.encode(query)
                )
            }

            text.contains("hello") ||
            text.contains("नमस्ते") ||
            text.contains("namaste") -> {
                speak("Namaste! Bataiye, main aapki kya madad kar sakta hoon?")
            }

            text.contains("time") ||
            text.contains("समय") -> {
                val time = java.text.SimpleDateFormat(
                    "hh:mm a",
                    Locale.getDefault()
                ).format(java.util.Date())

                speak("Abhi samay hai $time")
            }

            else -> {
                speak("Aapki command mili hai. Is feature ko agle version mein AI se connect karenge.")
            }
        }
    }

    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            speak("Link open nahi ho paya.")
        }
    }

    private fun speak(message: String) {
        statusText.text = message

        if (ttsReady) {
            textToSpeech.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "amarendra_ai_voice"
            )
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech.setLanguage(Locale("hi", "IN"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                       result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    override fun onDestroy() {
        if (::speechRecognizer.isInitialized) {
            speechRecognizer.destroy()
        }

        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }

        super.onDestroy()
    }
}
