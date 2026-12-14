package com.ultronassistant

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var statusText: TextView
    private lateinit var transcriptText: TextView
    private lateinit var speakButton: Button

    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    companion object {
        private const val REQUEST_AUDIO = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        textToSpeech = TextToSpeech(this, this)
        buildScreen()

        speakButton.setOnClickListener {
            confirmSpeechProviderUse()
        }
    }

    private fun buildScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
            setBackgroundColor(0xFF101014.toInt())
        }

        val title = TextView(this).apply {
            text = "ULTRON"
            textSize = 34f
            setTextColor(0xFFFF4545.toInt())
            gravity = Gravity.CENTER
        }

        val tagline = TextView(this).apply {
            text = "Your Personal AI. Your Phone. Your Control."
            textSize = 14f
            setTextColor(0xFFE0E0E0.toInt())
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "System ready. Tap the button to speak."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        transcriptText = TextView(this).apply {
            text = "Your voice command will appear here."
            textSize = 16f
            setTextColor(0xFFBDBDBD.toInt())
            gravity = Gravity.CENTER
        }

        speakButton = Button(this).apply {
            text = "TAP TO TALK"
            isAllCaps = false
        }

        layout.addView(title, matchWrap())
        layout.addView(tagline, matchWrap())
        layout.addView(statusText, weightedParams())
        layout.addView(transcriptText, weightedParams())
        layout.addView(speakButton, matchWrap())

        setContentView(layout)
    }

    private fun matchWrap() =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 24
        }

    private fun weightedParams() =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )

    private fun confirmSpeechProviderUse() {
        AlertDialog.Builder(this)
            .setTitle("Speech privacy notice")
            .setMessage(
                "This starter uses the Android speech-recognition service " +
                "selected on your phone. That service may process audio " +
                "outside this app or send it to its provider. ULTRON does " +
                "not control that provider. Continue only if you accept " +
                "its privacy terms. A fully offline speech engine is " +
                "planned for a later version."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue") { _, _ ->
                startVoiceInput()
            }
            .show()
    }

    private fun startVoiceInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            statusText.text =
                "No speech-recognition service is available on this phone."
            return
        }

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_AUDIO
            )
            return
        }

        speechRecognizer?.destroy()

        speechRecognizer =
            SpeechRecognizer.createSpeechRecognizer(this).also { recognizer ->

                recognizer.setRecognitionListener(
                    object : RecognitionListener {

                        override fun onReadyForSpeech(params: Bundle?) {
                            statusText.text = "Listening..."
                        }

                        override fun onBeginningOfSpeech() {}

                        override fun onRmsChanged(rmsdB: Float) {}

                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            statusText.text = "Processing speech..."
                        }

                        override fun onError(error: Int) {
                            statusText.text =
                                "Couldn't recognize that. Please try again."
                        }

                        override fun onResults(results: Bundle?) {
                            val spokenText = results
                                ?.getStringArrayList(
                                    SpeechRecognizer.RESULTS_RECOGNITION
                                )
                                ?.firstOrNull()
                                .orEmpty()

                            transcriptText.text =
                                spokenText.ifBlank { "No speech detected." }

                            statusText.text =
                                if (spokenText.isBlank()) "Ready."
                                else "Command recognized."

                            if (spokenText.isNotBlank()) {
                                respondTo(spokenText)
                            }
                        }

                        override fun onPartialResults(
                            partialResults: Bundle?
                        ) {}

                        override fun onEvent(
                            eventType: Int,
                            params: Bundle?
                        ) {}
                    }
                )

                val intent = Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                ).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE,
                        Locale.getDefault()
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_PROMPT,
                        "Speak to ULTRON"
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_MAX_RESULTS,
                        3
                    )
                }

                recognizer.startListening(intent)
            }
    }

    private fun respondTo(command: String) {
        val normalized =
            command.lowercase(Locale.getDefault()).trim()

        val appToOpen = when {
            "instagram" in normalized ->
                "com.instagram.android"

            "youtube" in normalized ->
                "com.google.android.youtube"

            "whatsapp" in normalized ->
                "com.whatsapp"

            "chrome" in normalized ->
                "com.android.chrome"

            else -> null
        }

        if (appToOpen != null) {
            openInstalledApp(appToOpen)
            return
        }

        val response = when {
            "hello" in normalized || "hi" in normalized ->
                "Hello. ULTRON is online. How can I assist you?"

            "your name" in normalized ->
                "I am ULTRON Assistant."

            "how are you" in normalized ->
                "All systems are ready."

            else ->
                "I heard: $command. I can currently open Instagram, YouTube, WhatsApp, and Chrome."
        }

        statusText.text = response
        speak(response)
    }

    private fun openInstalledApp(packageName: String) {
        val launchIntent =
            packageManager.getLaunchIntentForPackage(packageName)

        val appName = when (packageName) {
            "com.instagram.android" -> "Instagram"
            "com.google.android.youtube" -> "YouTube"
            "com.whatsapp" -> "WhatsApp"
            else -> "Chrome"
        }

        if (launchIntent == null) {
            val message =
                "$appName is not installed or cannot be opened on this device."

            statusText.text = message
            speak(message)
            return
        }

        try {
            startActivity(launchIntent)
            statusText.text = "Opening $appName."
            speak("Opening $appName.")
        } catch (_: Exception) {
            statusText.text = "Android couldn't open $appName."
            speak("Android couldn't open $appName.")
        }
    }

    private fun speak(message: String) {
        if (ttsReady) {
            textToSpeech?.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "ultron-response"
            )
        }
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS

        if (ttsReady) {
            textToSpeech?.language = Locale.getDefault()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == REQUEST_AUDIO &&
            grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        ) {
            startVoiceInput()
        } else if (requestCode == REQUEST_AUDIO) {
            statusText.text =
                "Microphone permission is required for voice input."
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}
