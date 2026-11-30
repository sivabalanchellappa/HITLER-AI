// Android Firebase options mapped from the supplied google-services.json.
// Run `flutterfire configure --project=gen-lang-client-0422625744` after creating
// any additional Firebase app registrations to regenerate platform options.
import 'package:firebase_core/firebase_core.dart' show FirebaseOptions;
import 'package:flutter/foundation.dart' show defaultTargetPlatform, TargetPlatform;

class DefaultFirebaseOptions {
  static FirebaseOptions get currentPlatform {
    switch (defaultTargetPlatform) {
      case TargetPlatform.android:
        return android;
      default:
        throw UnsupportedError(
          'Firebase options for this platform have not been generated. Run flutterfire configure.',
        );
    }
  }

  static const FirebaseOptions android = FirebaseOptions(
    apiKey: 'AIzaSyCzdio_jSE-mHvgEDhHsd_R7mnHlSlvWPE',
    appId: '1:365675848704:android:993dd59546ffa3128ea4e5',
    messagingSenderId: '365675848704',
    projectId: 'gen-lang-client-0422625744',
    storageBucket: 'gen-lang-client-0422625744.firebasestorage.app',
  );
}
