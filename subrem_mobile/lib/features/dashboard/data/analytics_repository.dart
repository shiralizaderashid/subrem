import 'package:subrem_mobile/core/api/api_client.dart';
import 'package:subrem_mobile/features/dashboard/data/models/analytics_summary.dart';

class AnalyticsRepository {
  AnalyticsRepository(this._api);

  final ApiClient _api;

  Future<AnalyticsSummary> getSummary() async {
    final res = await _api.dio.get<Map<String, dynamic>>('/api/analytics/summary');
    final data = res.data;
    if (data == null) throw Exception('Invalid response');
    return AnalyticsSummary.fromJson(data);
  }
}
