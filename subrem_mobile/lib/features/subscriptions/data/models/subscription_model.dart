class SubscriptionModel {
  SubscriptionModel({
    this.id,
    this.name,
    this.amount,
    this.currency,
    this.billingCycleMonths,
    this.nextBillingDate,
    this.trial,
    this.trialEndDate,
    this.cardId,
    this.cardLastFour,
    this.status,
    this.createdAt,
    this.reminders,
    this.splitCosts,
  });

  final int? id;
  final String? name;
  final double? amount;
  final String? currency;
  final int? billingCycleMonths;
  final String? nextBillingDate;
  final bool? trial;
  final String? trialEndDate;
  final int? cardId;
  final String? cardLastFour;
  final String? status;
  final String? createdAt;
  final List<CustomReminderModel>? reminders;
  final List<SplitCostModel>? splitCosts;

  factory SubscriptionModel.fromJson(Map<String, dynamic> json) {
    return SubscriptionModel(
      id: json['id'] is int ? json['id'] as int : (json['id'] as num?)?.toInt(),
      name: json['name'] as String?,
      amount: (json['amount'] as num?)?.toDouble(),
      currency: json['currency'] as String?,
      billingCycleMonths: json['billingCycleMonths'] as int?,
      nextBillingDate: json['nextBillingDate'] as String?,
      trial: json['trial'] as bool?,
      trialEndDate: json['trialEndDate'] as String?,
      cardId: json['cardId'] is int ? json['cardId'] as int : (json['cardId'] as num?)?.toInt(),
      cardLastFour: json['cardLastFour'] as String?,
      status: json['status'] as String?,
      createdAt: json['createdAt'] as String?,
      reminders: (json['reminders'] as List<dynamic>?)
          ?.map((e) => CustomReminderModel.fromJson(e as Map<String, dynamic>))
          .toList(),
      splitCosts: (json['splitCosts'] as List<dynamic>?)
          ?.map((e) => SplitCostModel.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }
}

class CustomReminderModel {
  CustomReminderModel({this.id, this.daysBefore, this.type});
  final int? id;
  final int? daysBefore;
  final String? type;
  factory CustomReminderModel.fromJson(Map<String, dynamic> json) {
    return CustomReminderModel(
      id: json['id'] is int ? json['id'] as int : (json['id'] as num?)?.toInt(),
      daysBefore: json['daysBefore'] as int?,
      type: json['type'] as String?,
    );
  }
}

class SplitCostModel {
  SplitCostModel({this.id, this.friendName, this.splitAmount});
  final int? id;
  final String? friendName;
  final double? splitAmount;
  factory SplitCostModel.fromJson(Map<String, dynamic> json) {
    return SplitCostModel(
      id: json['id'] is int ? json['id'] as int : (json['id'] as num?)?.toInt(),
      friendName: json['friendName'] as String?,
      splitAmount: (json['splitAmount'] as num?)?.toDouble(),
    );
  }
}
