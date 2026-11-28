# Amarendra AI

Android voice assistant prototype with Hindi speech recognition and text-to-speech.

## Version 2
- Preserves local YouTube, YouTube Music, and time commands.
- Sends other voice commands to Gemini through a Cloudflare Worker.
- Keeps the Gemini API key in a Cloudflare Worker secret, not in the APK.
- Continues the current conversation using Gemini Interactions API IDs.
- Includes a New Conversation button.

See [worker/README.md](worker/README.md) for deployment steps.

**Before building:** Replace the placeholder Worker URL in `app/src/main/java/com/amarendra/ai/MainActivity.kt` with your deployed `/chat` endpoint.

Cloudflare Workers Builds connection check: trigger initial deployment from the configured feature branch.
