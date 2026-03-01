import 'package:dio/dio.dart';

class ApiClient {
  ApiClient({required this.baseUrl, String? accessToken}) {
    _accessToken = accessToken;
    _dio = Dio(BaseOptions(
      baseUrl: baseUrl,
      connectTimeout: const Duration(seconds: 15),
      receiveTimeout: const Duration(seconds: 15),
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        if (accessToken != null) 'Authorization': 'Bearer $accessToken',
      },
    ));
    _dio.interceptors.add(InterceptorsWrapper(
      onRequest: (options, handler) {
        final token = _accessToken;
        if (token != null && token.isNotEmpty) {
          options.headers['Authorization'] = 'Bearer $token';
        }
        return handler.next(options);
      },
    ));
  }

  final String baseUrl;
  late final Dio _dio;
  String? _accessToken;

  set accessToken(String? value) => _accessToken = value;

  Dio get dio => _dio;
}
