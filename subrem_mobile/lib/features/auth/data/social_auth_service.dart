import 'package:flutter/foundation.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:sign_in_with_apple/sign_in_with_apple.dart';

/// Returns Google ID token or null if cancelled/failed.
Future<String?> getGoogleIdToken() async {
  try {
    final googleSignIn = GoogleSignIn(
      scopes: ['email'],
    );
    final account = await googleSignIn.signIn();
    if (account == null) return null;
    final auth = await account.authentication;
    return auth.idToken;
  } catch (e) {
    debugPrint('Google sign-in error: $e');
    rethrow;
  }
}

/// Returns (identityToken, email?, fullName?) or null if cancelled/failed.
Future<({String identityToken, String? email, String? fullName})?> getAppleCredential() async {
  try {
    final credential = await SignInWithApple.getAppleIDCredential(
      scopes: [
        AppleIDAuthorizationScopes.email,
        AppleIDAuthorizationScopes.fullName,
      ],
    );
    final token = credential.identityToken;
    if (token == null || token.isEmpty) return null;
    final email = credential.email;
    final fullName = credential.givenName != null || credential.familyName != null
        ? '${credential.givenName ?? ''} ${credential.familyName ?? ''}'.trim()
        : null;
    return (identityToken: token, email: email, fullName: fullName);
  } on SignInWithAppleAuthorizationException catch (e) {
    if (e.code == AuthorizationErrorCode.canceled) return null;
    debugPrint('Apple sign-in error: $e');
    rethrow;
  } catch (e) {
    debugPrint('Apple sign-in error: $e');
    rethrow;
  }
}

/// Call to check if Apple Sign-In is available (e.g. iOS 13+, macOS).
Future<bool> isAppleSignInAvailable() async {
  return await SignInWithApple.isAvailable();
}
