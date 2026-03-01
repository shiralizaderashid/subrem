import 'package:go_router/go_router.dart';
import 'package:subrem_mobile/features/auth/presentation/login_screen.dart';
import 'package:subrem_mobile/features/auth/presentation/register_screen.dart';
import 'package:subrem_mobile/features/auth/presentation/splash_screen.dart';
import 'package:subrem_mobile/features/dashboard/presentation/dashboard_screen.dart';
import 'package:subrem_mobile/features/subscriptions/presentation/subscription_detail_screen.dart';
import 'package:subrem_mobile/features/subscriptions/presentation/subscription_form_screen.dart';
import 'package:subrem_mobile/features/subscriptions/presentation/subscriptions_screen.dart';

class AppRouter {
  static const splash = '/';
  static const login = '/login';
  static const register = '/register';
  static const dashboard = '/dashboard';
  static const subscriptions = '/subscriptions';
  static const subscriptionNew = '/subscriptions/new';
  static const subscriptionDetail = '/subscriptions/:id';
  static String subscriptionDetailPath(String id) => '/subscriptions/$id';
  static String subscriptionEditPath(String id) => '/subscriptions/$id/edit';

  static GoRouter createRouter() {
    return GoRouter(
      initialLocation: splash,
      routes: [
        GoRoute(
          path: splash,
          builder: (context, state) => const SplashScreen(),
        ),
        GoRoute(
          path: login,
          builder: (context, state) => const LoginScreen(),
        ),
        GoRoute(
          path: register,
          builder: (context, state) => const RegisterScreen(),
        ),
        GoRoute(
          path: dashboard,
          builder: (context, state) => const DashboardScreen(),
        ),
        GoRoute(
          path: subscriptions,
          builder: (context, state) => const SubscriptionsScreen(),
        ),
        GoRoute(
          path: subscriptionNew,
          builder: (context, state) => const SubscriptionFormScreen(),
        ),
        GoRoute(
          path: '/subscriptions/:id',
          builder: (context, state) {
            final id = state.pathParameters['id'] ?? '';
            return SubscriptionDetailScreen(subscriptionId: id);
          },
        ),
        GoRoute(
          path: '/subscriptions/:id/edit',
          builder: (context, state) {
            final id = state.pathParameters['id'] ?? '';
            return SubscriptionFormScreen(subscriptionId: id);
          },
        ),
      ],
    );
  }
}
