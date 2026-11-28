package com.amarendra.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    companion object {
        // Replace this with your deployed Cloudflare Worker URL before building the release APK.
        private const val AI_WORKER_URL = "https://YOUR-WORKER-NAME.YOUR-SUBDOMAIN.workers.dev/chat"
        private const val PREFS_NAME = "amarendra_ai_prefs"
        private const val PREF_INTERACTION_ID = "gemini_interaction_id"
    }

    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var textToSpeech: TextToSpeech
    private lateinit var statusText: TextView
    private val requestAudioPermission = 101
    private var ttsReady = false
    private val networkExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var interactionId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        interactionId = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getString(PREF_INTERACTION_ID, null)
        textToSpeech = TextToSpeech(this, this)
        createScreen()

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            statusText.text = "Speech recognition is not available on this phone."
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
            text = "Namaste! Main aapka AI assistant hoon."
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
        }
        val speakButton = Button(this).apply {
            text = "🎤  Boliye - Amarendra AI"
            setOnClickListener { startListening() }
        }
        val stopButton = Button(this).apply {
            text = "Stop Voice"
            setOnClickListener {
                if (::speechRecognizer.isInitialized) speechRecognizer.cancel()
                if (ttsReady) textToSpeech.stop()
                statusText.text = "Voice stopped."
            }
        }
        val newChatButton = Button(this).apply {
            text = "New Conversation"
            setOnClickListener {
                interactionId = null
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                    .remove(PREF_INTERACTION_ID).apply()
                speak("New conversation started.")
            }
        }
        layout.addView(heading)
        layout.addView(statusText)
        listOf(speakButton, stopButton, newChatButton).forEach { button ->
            layout.addView(button, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        setContentView(layout)
    }

    private fun checkMicrophonePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.RECORD_AUDIO), requestAudioPermission
            )
        }
    }

    private fun startListening() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            checkMicrophonePermission()
            return
        }
        statusText.text = "Listening... Aap boliye."
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        try {
            speechRecognizer.startListening(intent)
        } catch (_: Exception) {
            statusText.text = "Voice service start nahi ho payi."
        }
    }

    private fun createRecognitionListener(): RecognitionListener =
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { statusText.text = "Sun raha hoon..." }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { statusText.text = "Aapki baat samajh raha hoon..." }
            override fun onError(error: Int) {
                statusText.text = "Awaaz samajh nahi aayi. Dobara boliye."
            }
            override fun onResults(results: Bundle?) {
                val command = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (command.isNullOrBlank()) {
                    statusText.text = "Command nahi mili."
                } else {
                    statusText.text = "Aapne kaha: $command"
                    processCommand(command)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }

    private fun processCommand(command: String) {
        val text = command.lowercase(Locale.ROOT)
        when {
            text.contains("youtube music") || text.contains("गाना") ||
                text.contains("song") || text.contains("music") -> {
                val query = command.replace("youtube music", "", ignoreCase = true)
                    .replace("गाना चलाओ", "", ignoreCase = true)
                    .replace("song play", "", ignoreCase = true).trim()
                speak("YouTube Music khol raha hoon.")
                openUrl("https://music.youtube.com/search?q=" + Uri.encode(query))
            }
            text.contains("youtube") || text.contains("वीडियो") || text.contains("video") -> {
                val query = command.replace("youtube", "", ignoreCase = true)
                    .replace("video search", "", ignoreCase = true).trim()
                speak("YouTube khol raha hoon.")
                openUrl("https://www.youtube.com/results?search_query=" + Uri.encode(query))
            }
            text.contains("time") || text.contains("समय") -> {
                val time = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())
                    .format(java.util.Date())
                speak("Abhi samay hai $time")
            }
            else -> askGemini(command)
        }
    }

    private fun askGemini(command: String) {
        if (AI_WORKER_URL.contains("YOUR-WORKER-NAME")) {
            speak("AI server abhi configure nahi hua hai. Cloudflare Worker URL set karna baaki hai.")
            return
        }
        statusText.text = "Amarendra AI soch raha hai..."
        networkExecutor.execute {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(AI_WORKER_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 45000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
                val body = JSONObject().apply {
                    put("message", command)
                    interactionId?.let { put("previousInteractionId", it) }
                }.toString()
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    val detail = try { JSONObject(responseText).optString("error") }
                        catch (_: Exception) { "Server error ($code)" }
                    mainHandler.post { speak("AI service error: $detail") }
                    return@execute
                }
                val json = JSONObject(responseText)
                val answer = json.optString("answer")
                val newInteractionId = json.optString("interactionId").takeIf { it.isNotBlank() }
                if (newInteractionId != null) {
                    interactionId = newInteractionId
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                        .putString(PREF_INTERACTION_ID, newInteractionId).apply()
                }
                mainHandler.post {
                    if (answer.isBlank()) speak("AI se khaali jawab mila. Dobara try kijiye.")
                    else speak(answer)
                }
            } catch (_: Exception) {
                mainHandler.post { speak("AI server se connection nahi ho paaya. Internet aur Worker URL check kijiye.") }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            speak("Link open nahi ho paya.")
        }
    }

    private fun speak(message: String) {
        statusText.text = message
        if (ttsReady) textToSpeech.speak(
            message, TextToSpeech.QUEUE_FLUSH, null, "amarendra_ai_voice"
        )
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech.setLanguage(Locale("hi", "IN"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    override fun onDestroy() {
        if (::speechRecognizer.isInitialized) speechRecognizer.destroy()
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
        networkExecutor.shutdownNow()
        super.onDestroy()
    }
}
