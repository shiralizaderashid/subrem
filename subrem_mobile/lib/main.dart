import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:subrem_mobile/core/config/app_config.dart';
import 'package:subrem_mobile/core/api/api_client.dart';
import 'package:subrem_mobile/core/router/app_router.dart';
import 'package:subrem_mobile/core/theme/app_theme.dart';
import 'package:subrem_mobile/features/auth/data/auth_repository.dart';
import 'package:subrem_mobile/features/auth/data/token_storage.dart';
import 'package:subrem_mobile/features/auth/providers/auth_provider.dart';
import 'package:subrem_mobile/features/dashboard/data/analytics_repository.dart';
import 'package:subrem_mobile/features/dashboard/providers/analytics_provider.dart';
import 'package:subrem_mobile/features/subscriptions/data/subscriptions_repository.dart';
import 'package:subrem_mobile/features/subscriptions/providers/subscriptions_provider.dart';

void main() {
  runApp(const SubremApp());
}

class SubremApp extends StatelessWidget {
  const SubremApp({super.key});

  @override
  Widget build(BuildContext context) {
    final apiClient = ApiClient(baseUrl: AppConfig.baseUrl);
    final tokenStorage = TokenStorage();
    final authRepo = AuthRepository(apiClient, tokenStorage);
    final authProvider = AuthProvider(authRepo);
    final analyticsRepo = AnalyticsRepository(apiClient);
    final analyticsProvider = AnalyticsProvider(analyticsRepo);
    final subscriptionsRepo = SubscriptionsRepository(apiClient);
    final subscriptionsProvider = SubscriptionsProvider(subscriptionsRepo);

    return MultiProvider(
      providers: [
        ChangeNotifierProvider<AuthProvider>.value(value: authProvider),
        ChangeNotifierProvider<AnalyticsProvider>.value(value: analyticsProvider),
        ChangeNotifierProvider<SubscriptionsProvider>.value(value: subscriptionsProvider),
      ],
      child: MaterialApp.router(
        title: 'SubRem',
        theme: AppTheme.light,
        routerConfig: AppRouter.createRouter(),
      ),
    );
  }
}
