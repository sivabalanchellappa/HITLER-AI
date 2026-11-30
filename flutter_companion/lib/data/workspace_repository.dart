import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:firebase_auth/firebase_auth.dart';
import 'package:firebase_core/firebase_core.dart';

/// Uses the same named Firestore database and user-scoped schema as the Android app.
class WorkspaceRepository {
  WorkspaceRepository({FirebaseAuth? auth, FirebaseFirestore? firestore})
      : _auth = auth ?? FirebaseAuth.instance,
        _db = firestore ?? FirebaseFirestore.instanceFor(
          app: Firebase.app(),
          databaseId: 'ai-studio-android-hitlerai-d5ec51c2-7788-41d2-b4d7-7d248c648e62',
        );

  final FirebaseAuth _auth;
  final FirebaseFirestore _db;

  String get _uid {
    final uid = _auth.currentUser?.uid;
    if (uid == null || uid.isEmpty) {
      throw StateError('Sign in before accessing the cloud workspace.');
    }
    return uid;
  }

  CollectionReference<Map<String, dynamic>> get _conversations =>
      _db.collection('users').doc(_uid).collection('conversations');

  Future<List<Map<String, dynamic>>> listConversations() async {
    final snapshot = await _conversations.orderBy('updatedAt', descending: true).get();
    return snapshot.docs.map((doc) => {'id': doc.id, ...doc.data()}).toList();
  }

  Future<void> saveConversation({
    required String id,
    required String title,
    required String activeAgent,
    required List<Map<String, dynamic>> messages,
  }) async {
    final ref = _conversations.doc(id);
    final prior = await ref.get();
    final now = FieldValue.serverTimestamp();
    final data = <String, dynamic>{
      'userId': _uid,
      'title': title.substring(0, title.length > 120 ? 120 : title.length),
      'activeAgent': activeAgent,
      'lastMessagePreview': (messages.isEmpty ? '' : '${messages.last['content'] ?? ''}').substring(
        0,
        ((messages.isEmpty ? '' : '${messages.last['content'] ?? ''}').length).clamp(0, 300).toInt(),
      ),
      'messageCount': messages.length.clamp(0, 10000).toInt(),
      'updatedAt': now,
    };
    if (prior.exists) {
      await ref.update(data);
    } else {
      await ref.set({...data, 'createdAt': now});
    }

    final oldMessages = await ref.collection('messages').get();
    for (var offset = 0; offset < oldMessages.docs.length; offset += 450) {
      final deleteBatch = _db.batch();
      for (final old in oldMessages.docs.skip(offset).take(450)) {
        deleteBatch.delete(old.reference);
      }
      await deleteBatch.commit();
    }
    for (var offset = 0; offset < messages.length && offset < 200; offset += 450) {
      final writeBatch = _db.batch();
      for (var i = offset; i < messages.length && i < 200 && i < offset + 450; i++) {
        final message = messages[i];
        final messageRef = ref.collection('messages').doc('m_${i.toString().padLeft(4, '0')}');
        final content = '${message['content'] ?? ''}';
        writeBatch.set(messageRef, {
          'userId': _uid,
          'role': message['role'] == 'assistant' ? 'assistant' : 'user',
          'senderLabel': '${message['agent'] ?? (message['role'] == 'assistant' ? activeAgent : 'You')}',
          'content': content.substring(0, content.length.clamp(0, 16000).toInt()),
          'createdAt': FieldValue.serverTimestamp(),
        });
      }
      await writeBatch.commit();
    }
  }

  Future<void> deleteConversation(String id) async {
    final ref = _conversations.doc(id);
    final messages = await ref.collection('messages').get();
    final batch = _db.batch();
    for (final message in messages.docs) { batch.delete(message.reference); }
    batch.delete(ref);
    await batch.commit();
  }
}
