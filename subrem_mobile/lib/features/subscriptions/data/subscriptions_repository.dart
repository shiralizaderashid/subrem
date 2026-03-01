import 'package:subrem_mobile/core/api/api_client.dart';
import 'package:subrem_mobile/features/subscriptions/data/models/subscription_model.dart';

class SubscriptionsRepository {
  SubscriptionsRepository(this._api);

  final ApiClient _api;

  Future<List<SubscriptionModel>> getList() async {
    final res = await _api.dio.get<List<dynamic>>('/api/subscriptions');
    final data = res.data;
    if (data == null) return [];
    return data.map((e) => SubscriptionModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<SubscriptionModel> getById(String id) async {
    final res = await _api.dio.get<Map<String, dynamic>>('/api/subscriptions/$id');
    final data = res.data;
    if (data == null) throw Exception('Not found');
    return SubscriptionModel.fromJson(data);
  }

  Future<SubscriptionModel> create(Map<String, dynamic> body) async {
    final res = await _api.dio.post<Map<String, dynamic>>('/api/subscriptions', data: body);
    final data = res.data;
    if (data == null) throw Exception('Create failed');
    return SubscriptionModel.fromJson(data);
  }

  Future<SubscriptionModel> update(String id, Map<String, dynamic> body) async {
    final res = await _api.dio.put<Map<String, dynamic>>('/api/subscriptions/$id', data: body);
    final data = res.data;
    if (data == null) throw Exception('Update failed');
    return SubscriptionModel.fromJson(data);
  }

  Future<void> delete(String id) async {
    await _api.dio.delete('/api/subscriptions/$id');
  }
}
