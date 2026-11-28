# Amarendra AI Cloudflare Worker

## 1. Create a Gemini API key
Create a key in Google AI Studio: https://aistudio.google.com/app/apikey

Do not paste the key into Android source code or commit it to GitHub.

## 2. Create a Cloudflare account
Open https://dash.cloudflare.com/ and sign in. The free Workers plan is sufficient for initial low-volume testing, subject to Cloudflare and Gemini quotas/terms.

## 3. Deploy this Worker
From this directory, with Node.js and npm installed:

```bash
npm install
npx wrangler login
npx wrangler secret put GEMINI_API_KEY
npm run deploy
```

When prompted by the secret command, paste the Gemini API key into the terminal prompt. Do not put it in a command, source file, screenshot, or chat.

## 4. Configure the Android app
Copy the deployed Worker URL and append `/chat`. Replace the placeholder value of `AI_WORKER_URL` in:
`app/src/main/java/com/amarendra/ai/MainActivity.kt`

Then build the Android APK with GitHub Actions.

## Endpoints
- `GET /health` - health check
- `POST /chat` - JSON body: `{"message":"Namaste"}`

The Worker keeps the Gemini key server-side. The app stores the latest Gemini interaction ID locally to continue the conversation. The Android app does not receive the Gemini key.

## Security and cost notes
This initial prototype endpoint is publicly reachable. Before sharing the APK with other people, add per-user authentication and rate limiting. Do not treat an API URL or an embedded mobile token as a secret. Gemini and Cloudflare free-tier quotas and model availability can change; usage beyond free quotas may incur charges.

Cloudflare build trigger: dependency manifest no longer requires the unavailable workers-types package.
