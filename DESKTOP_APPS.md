# Desktop apps (Windows, macOS, Linux)

This repository now includes an Electron desktop shell. It opens the deployed Hitler AI web workspace in a native desktop window and uses the same Firebase Authentication, Firestore and Cloud Run backend as the browser app. It does not bundle private API keys or a local copy of the AI backend.

## Before packaging

1. Deploy the web app to Firebase Hosting or Google Cloud Run.
2. Confirm the deployed URL works in a browser and Firebase Authentication has that hostname in Authorized domains.
3. In `desktop/main.cjs`, update `DEFAULT_APP_URL` to the real production URL. The default currently points at the configured Firebase Hosting site; verify that hosting has been deployed before distributing installers.
4. Run `npm install` to install Electron and electron-builder.

## Build installers

Build on the target operating system for best reliability:

```bash
npm run desktop:mac    # macOS .dmg and .zip
npm run desktop:win    # Windows NSIS .exe installer
npm run desktop:linux  # Linux .AppImage
```

Artifacts are written to `release/`.

Cross-building all three platforms from one OS is not guaranteed. macOS signing/notarization requires an Apple Developer account for trusted distribution; Windows signing is recommended to reduce SmartScreen warnings. Linux AppImages should be tested on the target distributions.

## Local development of the shell

```bash
npm install
npx electron .
```

To point at a staging deployment:

```bash
# macOS/Linux
HITLER_AI_CLOUD_URL=https://YOUR-STAGING-URL npm run desktop:dir

# PowerShell
$env:HITLER_AI_CLOUD_URL='https://YOUR-STAGING-URL'; npm run desktop:dir
```

The desktop shell requires network access to the configured cloud URL. It is not an offline application. Google sign-in behavior is governed by Firebase's authorized domains and OAuth configuration.
