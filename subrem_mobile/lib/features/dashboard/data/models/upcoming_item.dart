class UpcomingItem {
  UpcomingItem({
    this.subscriptionId,
    this.subscriptionName,
    this.date,
    this.trialEnd,
  });

  final int? subscriptionId;
  final String? subscriptionName;
  final String? date;
  final bool? trialEnd;

  factory UpcomingItem.fromJson(Map<String, dynamic> json) {
    return UpcomingItem(
      subscriptionId: json['subscriptionId'] as int?,
      subscriptionName: json['subscriptionName'] as String?,
      date: json['date'] as String?,
      trialEnd: json['trialEnd'] as bool?,
    );
  }
}
