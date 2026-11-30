# Firebase integration manifest

- Firebase project: `gen-lang-client-0422625744`
- Project number: `365675848704`
- Android app ID in supplied config: `1:365675848704:android:993dd59546ffa3128ea4e5`
- Android application ID: `com.tcprivatelimited.hitlerai`
- Firestore database ID: `ai-studio-android-hitlerai-d5ec51c2-7788-41d2-b4d7-7d248c648e62`
- Rules: `firestore.rules` (source copy also remains in `android-source/firestore.rules`)

## Clients

1. Original native Android Kotlin app: preserved, already includes Firebase Auth, Firestore, Remote Config, App Check and Firebase AI Logic dependencies and helpers.
2. Flutter companion: `flutter_companion/`; Android options use the provided Firebase app registration. Run FlutterFire configure locally for generated platform options and a local build.
3. React web: `src/lib/firebase.js` and `src/lib/cloudWorkspace.js`; register a Web app in the same Firebase project to obtain its web `appId` and API key, then configure Vercel environment variables.

The Google-services Android API key is client configuration, not a Gemini API key. Gemini remains configured only as the server-side `GEMINI_API_KEY` environment variable.
