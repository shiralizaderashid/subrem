import 'package:dio/dio.dart';
import 'package:subrem_mobile/core/api/api_client.dart';
import 'package:subrem_mobile/features/auth/data/token_storage.dart';

class AuthRepository {
  AuthRepository(this._api, this._storage);

  final ApiClient _api;
  final TokenStorage _storage;

  Future<bool> restoreSession() async {
    final accessToken = await _storage.getAccessToken();
    final refreshToken = await _storage.getRefreshToken();
    if (accessToken == null || accessToken.isEmpty) {
      if (refreshToken != null && refreshToken.isNotEmpty) {
        return _refreshTokens(refreshToken);
      }
      return false;
    }
    _api.accessToken = accessToken;
    return true; // valid access token restored
  }

  Future<void> login({required String email, required String password}) async {
    try {
      final res = await _api.dio.post<Map<String, dynamic>>(
        '/api/auth/login',
        data: {'email': email, 'password': password},
      );
      _handleAuthResponse(res);
    } on DioException catch (e) {
      final status = e.response?.statusCode;
      final msg = _extractMessage(e);
      if (status == 401 || status == 403) {
        throw Exception(msg.isNotEmpty ? msg : 'Invalid email or password');
      }
      throw Exception(msg.isNotEmpty ? msg : e.message ?? 'Login failed');
    }
  }

  Future<void> register({required String email, required String password}) async {
    try {
      final res = await _api.dio.post<Map<String, dynamic>>(
        '/api/auth/register',
        data: {'email': email, 'password': password},
      );
      _handleAuthResponse(res);
    } on DioException catch (e) {
      final msg = _extractMessage(e);
      throw Exception(msg.isNotEmpty ? msg : e.message ?? 'Registration failed');
    }
  }

  Future<void> loginWithGoogle(String idToken) async {
    try {
      final res = await _api.dio.post<Map<String, dynamic>>(
        '/api/auth/google',
        data: {'idToken': idToken},
      );
      _handleAuthResponse(res);
    } on DioException catch (e) {
      final msg = _extractMessage(e);
      throw Exception(msg.isNotEmpty ? msg : e.message ?? 'Google sign-in failed');
    }
  }

  Future<void> loginWithApple({
    required String identityToken,
    String? email,
    String? fullName,
  }) async {
    try {
      final res = await _api.dio.post<Map<String, dynamic>>(
        '/api/auth/apple',
        data: {
          'identityToken': identityToken,
          if (email != null && email.isNotEmpty) 'email': email,
          if (fullName != null && fullName.isNotEmpty) 'fullName': fullName,
        },
      );
      _handleAuthResponse(res);
    } on DioException catch (e) {
      final msg = _extractMessage(e);
      throw Exception(msg.isNotEmpty ? msg : e.message ?? 'Apple sign-in failed');
    }
  }

  String _extractMessage(DioException e) {
    final data = e.response?.data;
    if (data is Map && data.containsKey('message')) {
      return data['message']?.toString() ?? '';
    }
    return '';
  }

  void _handleAuthResponse(Response<Map<String, dynamic>> res) {
    final data = res.data;
    if (data == null) throw Exception('Invalid response');
    final token = data['token'] as String?;
    final refreshToken = data['refreshToken'] as String?;
    if (token == null || token.isEmpty) throw Exception('No token received');
    _api.accessToken = token;
    _storage.saveTokens(accessToken: token, refreshToken: refreshToken);
  }

  Future<bool> _refreshTokens(String refreshToken) async {
    try {
      final res = await _api.dio.post<Map<String, dynamic>>(
        '/api/auth/refresh',
        data: {'refreshToken': refreshToken},
      );
      _handleAuthResponse(res);
      return true;
    } catch (_) {
      await _storage.clear();
      return false;
    }
  }

  Future<void> logout() async {
    final refreshToken = await _storage.getRefreshToken();
    if (refreshToken != null && refreshToken.isNotEmpty) {
      try {
        await _api.dio.post('/api/auth/logout', data: {'refreshToken': refreshToken});
      } catch (_) {}
    }
    _api.accessToken = null;
    await _storage.clear();
  }
}
