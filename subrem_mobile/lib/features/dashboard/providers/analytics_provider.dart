import 'package:flutter/foundation.dart';
import 'package:subrem_mobile/features/dashboard/data/analytics_repository.dart';
import 'package:subrem_mobile/features/dashboard/data/models/analytics_summary.dart';

class AnalyticsProvider extends ChangeNotifier {
  AnalyticsProvider(this._repository);

  final AnalyticsRepository _repository;
  AnalyticsSummary? _summary;
  bool _isLoading = false;
  String? _error;

  AnalyticsSummary? get summary => _summary;
  bool get isLoading => _isLoading;
  String? get error => _error;

  Future<void> loadSummary() async {
    _isLoading = true;
    _error = null;
    notifyListeners();
    try {
      _summary = await _repository.getSummary();
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }
}
