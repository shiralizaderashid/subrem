import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';
import 'package:subrem_mobile/core/router/app_router.dart';
import 'package:subrem_mobile/features/subscriptions/data/models/subscription_model.dart';
import 'package:subrem_mobile/features/subscriptions/providers/subscriptions_provider.dart';

class SubscriptionFormScreen extends StatefulWidget {
  const SubscriptionFormScreen({super.key, this.subscriptionId});

  /// Null = add new, non-null = edit existing
  final String? subscriptionId;

  @override
  State<SubscriptionFormScreen> createState() => _SubscriptionFormScreenState();
}

class _SubscriptionFormScreenState extends State<SubscriptionFormScreen> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _nameController;
  late final TextEditingController _amountController;
  late final TextEditingController _currencyController;
  late final TextEditingController _billingMonthsController;
  late final TextEditingController _nextBillingController;
  late final TextEditingController _trialEndController;
  bool _isTrial = false;
  String _status = 'ACTIVE';
  bool _hasFilledFromDetail = false;

  @override
  void initState() {
    super.initState();
    _nameController = TextEditingController();
    _amountController = TextEditingController();
    _currencyController = TextEditingController(text: 'USD');
    _billingMonthsController = TextEditingController(text: '1');
    _nextBillingController = TextEditingController();
    _trialEndController = TextEditingController();
    if (widget.subscriptionId != null) {
      WidgetsBinding.instance.addPostFrameCallback((_) {
        context.read<SubscriptionsProvider>().loadDetail(widget.subscriptionId!);
      });
    }
  }

  @override
  void dispose() {
    _nameController.dispose();
    _amountController.dispose();
    _currencyController.dispose();
    _billingMonthsController.dispose();
    _nextBillingController.dispose();
    _trialEndController.dispose();
    super.dispose();
  }

  void _fillFromDetail(SubscriptionModel? d) {
    if (d == null) return;
    _nameController.text = d.name ?? '';
    _amountController.text = d.amount?.toString() ?? '';
    _currencyController.text = d.currency ?? 'USD';
    _billingMonthsController.text = '${d.billingCycleMonths ?? 1}';
    _nextBillingController.text = d.nextBillingDate ?? '';
    _isTrial = d.trial ?? false;
    _trialEndController.text = d.trialEndDate ?? '';
    _status = d.status ?? 'ACTIVE';
  }

  Map<String, dynamic> _buildBody() {
    final amount = double.tryParse(_amountController.text.trim());
    final months = int.tryParse(_billingMonthsController.text.trim());
    return {
      'name': _nameController.text.trim(),
      'amount': amount ?? 0,
      'currency': _currencyController.text.trim().toUpperCase().isEmpty
          ? 'USD'
          : _currencyController.text.trim().toUpperCase(),
      'billingCycleMonths': months ?? 1,
      'nextBillingDate': _nextBillingController.text.trim().isEmpty
          ? null
          : _nextBillingController.text.trim(),
      'isTrial': _isTrial,
      'trialEndDate': _trialEndController.text.trim().isEmpty
          ? null
          : _trialEndController.text.trim(),
      'status': _status,
    };
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    final provider = context.read<SubscriptionsProvider>();
    final id = widget.subscriptionId;
    if (id == null) {
      final created = await provider.createSubscription(_buildBody());
      if (!mounted) return;
      if (created != null) {
        context.pop();
        context.push(AppRouter.subscriptionDetailPath('${created.id}'));
      }
    } else {
      final updated = await provider.updateSubscription(id, _buildBody());
      if (!mounted) return;
      if (updated != null) {
        context.pop();
      }
    }
  }

  Future<void> _confirmDelete() async {
    final ok = await showDialog<bool>(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Delete subscription?'),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx, false), child: const Text('Cancel')),
          FilledButton(
            style: FilledButton.styleFrom(backgroundColor: Theme.of(ctx).colorScheme.error),
            onPressed: () => Navigator.pop(ctx, true),
            child: const Text('Delete'),
          ),
        ],
      ),
    );
    if (ok != true || !mounted) return;
    final deleted = await context.read<SubscriptionsProvider>().deleteSubscription(widget.subscriptionId!);
    if (!mounted) return;
    if (deleted) {
      context.go(AppRouter.subscriptions);
    }
  }

  @override
  Widget build(BuildContext context) {
    final isEdit = widget.subscriptionId != null;
    final theme = Theme.of(context);
    return Scaffold(
      backgroundColor: const Color(0xFFF8FAFC),
      appBar: AppBar(
        backgroundColor: Colors.transparent,
        elevation: 0,
        leading: IconButton(
          icon: const Icon(Icons.close_rounded),
          onPressed: () => context.pop(),
        ),
        title: Text(
          isEdit ? 'Edit subscription' : 'Add subscription',
          style: theme.textTheme.titleLarge?.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        actions: [
          if (isEdit)
            IconButton(
              icon: Icon(Icons.delete_outline_rounded, color: theme.colorScheme.error),
              onPressed: _confirmDelete,
            ),
        ],
      ),
      body: Form(
        key: _formKey,
        child: Consumer<SubscriptionsProvider>(
          builder: (_, provider, child) {
            if (isEdit && provider.detail == null && provider.isLoading) {
              return Center(
                child: SizedBox(
                  width: 36,
                  height: 36,
                  child: CircularProgressIndicator(
                    strokeWidth: 2.5,
                    color: theme.colorScheme.primary,
                  ),
                ),
              );
            }
            if (isEdit && provider.detail != null && !_hasFilledFromDetail) {
              _hasFilledFromDetail = true;
              _fillFromDetail(provider.detail);
              WidgetsBinding.instance.addPostFrameCallback((_) => setState(() {}));
            }
            if (provider.error != null && isEdit && provider.detail == null) {
              return Center(
                child: Padding(
                  padding: const EdgeInsets.all(24),
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Text(
                        provider.error!,
                        textAlign: TextAlign.center,
                        style: theme.textTheme.bodyMedium?.copyWith(color: theme.colorScheme.error),
                      ),
                      const SizedBox(height: 16),
                      FilledButton(
                        onPressed: () => provider.loadDetail(widget.subscriptionId!),
                        child: const Text('Retry'),
                      ),
                    ],
                  ),
                ),
              );
            }
            return ListView(
              padding: const EdgeInsets.fromLTRB(20, 8, 20, 32),
              children: [
                Container(
                  padding: const EdgeInsets.all(20),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(20),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.04),
                        blurRadius: 16,
                        offset: const Offset(0, 4),
                      ),
                    ],
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      TextFormField(
                        controller: _nameController,
                        decoration: const InputDecoration(labelText: 'Name *'),
                        validator: (v) => (v == null || v.trim().isEmpty) ? 'Required' : null,
                      ),
                      const SizedBox(height: 16),
                      TextFormField(
                        controller: _amountController,
                        decoration: const InputDecoration(labelText: 'Amount *'),
                        keyboardType: const TextInputType.numberWithOptions(decimal: true),
                        validator: (v) {
                          if (v == null || v.trim().isEmpty) return 'Required';
                          if (double.tryParse(v) == null) return 'Invalid number';
                          return null;
                        },
                      ),
                      const SizedBox(height: 16),
                      TextFormField(
                        controller: _currencyController,
                        decoration: const InputDecoration(labelText: 'Currency (e.g. USD)'),
                        textCapitalization: TextCapitalization.characters,
                        maxLength: 3,
                      ),
                      const SizedBox(height: 16),
                      SwitchListTile(
                        title: const Text('Trial period'),
                        subtitle: Text(
                          _isTrial ? 'Only trial end date is required' : 'Billing cycle is required',
                          style: theme.textTheme.bodySmall,
                        ),
                        value: _isTrial,
                        onChanged: (v) => setState(() => _isTrial = v),
                        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                      ),
                      if (_isTrial) ...[
                        const SizedBox(height: 8),
                        TextFormField(
                          controller: _trialEndController,
                          decoration: const InputDecoration(
                            labelText: 'Trial end date (YYYY-MM-DD) *',
                            hintText: 'When the trial ends',
                          ),
                          validator: _isTrial
                              ? (v) => (v == null || v.trim().isEmpty) ? 'Required for trial' : null
                              : null,
                        ),
                        const SizedBox(height: 16),
                        TextFormField(
                          controller: _billingMonthsController,
                          decoration: const InputDecoration(
                            labelText: 'Billing cycle after trial (months)',
                            hintText: 'Optional – for after trial',
                          ),
                          keyboardType: TextInputType.number,
                        ),
                        const SizedBox(height: 16),
                        TextFormField(
                          controller: _nextBillingController,
                          decoration: const InputDecoration(
                            labelText: 'First billing date after trial (YYYY-MM-DD)',
                            hintText: 'Optional',
                          ),
                        ),
                      ] else ...[
                        const SizedBox(height: 8),
                        TextFormField(
                          controller: _billingMonthsController,
                          decoration: const InputDecoration(labelText: 'Billing cycle (months) *'),
                          keyboardType: TextInputType.number,
                          validator: (v) {
                            if (v == null || v.trim().isEmpty) return 'Required';
                            final n = int.tryParse(v);
                            if (n == null || n < 1) return 'Min 1';
                            return null;
                          },
                        ),
                        const SizedBox(height: 16),
                        TextFormField(
                          controller: _nextBillingController,
                          decoration: const InputDecoration(
                            labelText: 'Next billing date (YYYY-MM-DD)',
                          ),
                        ),
                      ],
                      const SizedBox(height: 16),
                      DropdownButtonFormField<String>(
                        value: _status,
                        decoration: const InputDecoration(labelText: 'Status'),
                        items: const [
                          DropdownMenuItem(value: 'ACTIVE', child: Text('Active')),
                          DropdownMenuItem(value: 'CANCELLED', child: Text('Cancelled')),
                        ],
                        onChanged: (v) => setState(() => _status = v ?? 'ACTIVE'),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 24),
                if (provider.error != null)
                  Padding(
                    padding: const EdgeInsets.only(bottom: 12),
                    child: Text(
                      provider.error!,
                      style: theme.textTheme.bodySmall?.copyWith(color: theme.colorScheme.error),
                    ),
                  ),
                FilledButton(
                  onPressed: provider.isSaving ? null : _submit,
                  style: FilledButton.styleFrom(
                    minimumSize: const Size(double.infinity, 52),
                  ),
                  child: provider.isSaving
                      ? SizedBox(
                          height: 24,
                          width: 24,
                          child: CircularProgressIndicator(
                            strokeWidth: 2,
                            color: theme.colorScheme.onPrimary,
                          ),
                        )
                      : Text(isEdit ? 'Save' : 'Create'),
                ),
              ],
            );
          },
        ),
      ),
    );
  }
}
