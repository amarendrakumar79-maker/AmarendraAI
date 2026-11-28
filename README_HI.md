# Amarendra AI – Android Starter (v0.1)

यह शुरुआती Android prototype है, पूरा AI agent नहीं।

## अभी क्या काम करता है
- Android app screen
- Hindi speech recognition (फोन की उपलब्ध speech service पर निर्भर)
- Hindi text-to-speech response
- YouTube खोलना और बोले गए शब्दों से YouTube search करना
- YouTube Music खोलना और search करना
- समय बताने की basic command

## अभी क्या शामिल नहीं है
- "Hey Amarendra" हमेशा सुनने वाला wake word
- Background microphone service
- Gmail / WhatsApp integration
- फोन के सभी music players का universal play/pause/stop
- Cloud AI brain / multi-step agent

YouTube पर search और playback app/browser में होता है। दूसरे ऐप्स के playback controls Android media-session support पर निर्भर करेंगे।

## APK कैसे बनाएँ (मोबाइल से)
1. GitHub पर नया repository बनाएँ: `AmarendraAI`.
2. इस ZIP की files repository में upload करें।
3. GitHub में Actions tab खोलें।
4. `Build Amarendra AI APK` workflow चलाएँ।
5. Build पूरा होने पर Artifacts से `AmarendraAI-debug-apk` डाउनलोड करें।
6. APK install करते समय Android की अनुमति दें।

Build के लिए GitHub account और internet चाहिए। GitHub Actions की free usage limits लागू होती हैं।
