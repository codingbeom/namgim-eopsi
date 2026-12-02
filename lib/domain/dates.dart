DateTime dateOnly(DateTime value) =>
    DateTime(value.year, value.month, value.day);

DateTime addDays(DateTime from, int days) =>
    dateOnly(from).add(Duration(days: days));

int daysUntil(DateTime expiry, DateTime now) =>
    dateOnly(expiry).difference(dateOnly(now)).inDays;

/// How far the date picker reaches. Scanned dates outside this window can
/// still be saved; the picker only needs a finite range that does not crash.
const expiryPickerPastDays = 365 * 2;
const expiryPickerFutureDays = 365 * 5;

class ExpiryPickerBounds {
  const ExpiryPickerBounds({
    required this.first,
    required this.last,
    required this.initial,
  });

  final DateTime first;
  final DateTime last;
  final DateTime initial;
}

/// `showDatePicker` throws when [initial] is outside `firstDate`/`lastDate`.
///
/// Past food and a GS1 date years away both land here. The returned dates are
/// midnight, so a clock time on "now" cannot push the initial day out of range.
ExpiryPickerBounds expiryPickerBounds({
  required DateTime initial,
  required DateTime now,
}) {
  final first = addDays(now, -expiryPickerPastDays);
  final last = addDays(now, expiryPickerFutureDays);
  var day = dateOnly(initial);
  if (day.isBefore(first)) day = first;
  if (day.isAfter(last)) day = last;
  return ExpiryPickerBounds(first: first, last: last, initial: day);
}
