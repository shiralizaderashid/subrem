import 'package:subrem_mobile/features/dashboard/data/models/upcoming_item.dart';

class AnalyticsSummary {
  AnalyticsSummary({
    this.totalMonthlyInDefaultCurrency,
    this.defaultCurrency,
    this.bySubscription,
    this.upcoming,
  });

  final double? totalMonthlyInDefaultCurrency;
  final String? defaultCurrency;
  final List<SubscriptionSummaryItem>? bySubscription;
  final List<UpcomingItem>? upcoming;

  factory AnalyticsSummary.fromJson(Map<String, dynamic> json) {
    return AnalyticsSummary(
      totalMonthlyInDefaultCurrency: (json['totalMonthlyInDefaultCurrency'] as num?)?.toDouble(),
      defaultCurrency: json['defaultCurrency'] as String?,
      bySubscription: (json['bySubscription'] as List<dynamic>?)
          ?.map((e) => SubscriptionSummaryItem.fromJson(e as Map<String, dynamic>))
          .toList(),
      upcoming: (json['upcoming'] as List<dynamic>?)
          ?.map((e) => UpcomingItem.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }
}

class SubscriptionSummaryItem {
  SubscriptionSummaryItem({
    this.subscriptionId,
    this.name,
    this.amountInDefaultCurrency,
    this.originalCurrency,
    this.billingCycleMonths,
  });

  final int? subscriptionId;
  final String? name;
  final double? amountInDefaultCurrency;
  final String? originalCurrency;
  final int? billingCycleMonths;

  factory SubscriptionSummaryItem.fromJson(Map<String, dynamic> json) {
    return SubscriptionSummaryItem(
      subscriptionId: json['subscriptionId'] as int?,
      name: json['name'] as String?,
      amountInDefaultCurrency: (json['amountInDefaultCurrency'] as num?)?.toDouble(),
      originalCurrency: json['originalCurrency'] as String?,
      billingCycleMonths: json['billingCycleMonths'] as int?,
    );
  }
}
