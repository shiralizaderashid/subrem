import 'package:flutter/foundation.dart';
import 'package:subrem_mobile/features/subscriptions/data/models/subscription_model.dart';
import 'package:subrem_mobile/features/subscriptions/data/subscriptions_repository.dart';

class SubscriptionsProvider extends ChangeNotifier {
  SubscriptionsProvider(this._repository);

  final SubscriptionsRepository _repository;
  List<SubscriptionModel> _list = [];
  SubscriptionModel? _detail;
  bool _isLoading = false;
  String? _error;

  List<SubscriptionModel> get list => _list;
  SubscriptionModel? get detail => _detail;
  bool get isLoading => _isLoading;
  String? get error => _error;

  Future<void> loadList() async {
    _isLoading = true;
    _error = null;
    notifyListeners();
    try {
      _list = await _repository.getList();
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> loadDetail(String id) async {
    _isLoading = true;
    _error = null;
    _detail = null;
    notifyListeners();
    try {
      _detail = await _repository.getById(id);
    } catch (e) {
      _error = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  bool _saving = false;
  bool get isSaving => _saving;

  Future<SubscriptionModel?> createSubscription(Map<String, dynamic> body) async {
    _saving = true;
    _error = null;
    notifyListeners();
    try {
      final created = await _repository.create(body);
      _list = [created, ..._list];
      notifyListeners();
      return created;
    } catch (e) {
      _error = e.toString();
      notifyListeners();
      return null;
    } finally {
      _saving = false;
    }
  }

  Future<SubscriptionModel?> updateSubscription(String id, Map<String, dynamic> body) async {
    _saving = true;
    _error = null;
    notifyListeners();
    try {
      final updated = await _repository.update(id, body);
      final idx = _list.indexWhere((s) => '${s.id}' == id);
      if (idx >= 0) _list[idx] = updated;
      _detail = updated;
      notifyListeners();
      return updated;
    } catch (e) {
      _error = e.toString();
      notifyListeners();
      return null;
    } finally {
      _saving = false;
    }
  }

  Future<bool> deleteSubscription(String id) async {
    _saving = true;
    _error = null;
    notifyListeners();
    try {
      await _repository.delete(id);
      _list = _list.where((s) => '${s.id}' != id).toList();
      if (_detail != null && '${_detail!.id}' == id) _detail = null;
      notifyListeners();
      return true;
    } catch (e) {
      _error = e.toString();
      notifyListeners();
      return false;
    } finally {
      _saving = false;
    }
  }
}
