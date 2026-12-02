import 'package:flutter_test/flutter_test.dart';
import 'package:namgim_eopsi/core/korean.dart';
import 'package:namgim_eopsi/domain/dates.dart';

void main() {
  test('date picker bounds stay inside the range, including past food', () {
    final now = DateTime(2026, 12, 2, 15, 40);
    final ancient = expiryPickerBounds(
      initial: DateTime(2020, 1, 3, 23),
      now: now,
    );
    expect(ancient.initial.isBefore(ancient.first), isFalse);
    expect(ancient.initial.isAfter(ancient.last), isFalse);
    expect(ancient.first, DateTime(2024, 12, 2));
    expect(ancient.initial, ancient.first);
    expect(ancient.last, DateTime(2031, 12, 1));

    final soon = expiryPickerBounds(initial: DateTime(2026, 12, 5), now: now);
    expect(soon.initial, DateTime(2026, 12, 5));

    final distant = expiryPickerBounds(initial: DateTime(2040, 6, 1), now: now);
    expect(distant.initial, distant.last);

    final yesterday = expiryPickerBounds(
      initial: DateTime(2026, 12, 1),
      now: now,
    );
    expect(yesterday.initial, DateTime(2026, 12, 1));
    expect(daysUntil(yesterday.initial, now), -1);
  });

  test('object particles follow the last syllable', () {
    expect(withEul('두부'), '두부를');
    expect(withEun('두부'), '두부는');
    expect(withEul('우유'), '우유를');
    expect(withEun('우유'), '우유는');
    expect(withEul('김치'), '김치를');
    expect(withEun('김치'), '김치는');
    expect(withEul('식빵'), '식빵을');
    expect(withEun('식빵'), '식빵은');
    expect(withEul('계란'), '계란을');
    expect(withEun(' 대파 '), '대파는');
  });
}
