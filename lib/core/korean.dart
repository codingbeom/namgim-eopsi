/// Last Hangul syllable has a final consonant (받침).
///
/// Non-Hangul tails are treated as having none, which picks 를/는.
bool hasBatchim(String word) {
  final trimmed = word.trim();
  if (trimmed.isEmpty) return false;
  final code = trimmed.runes.last;
  if (code < 0xAC00 || code > 0xD7A3) return false;
  return (code - 0xAC00) % 28 != 0;
}

/// `두부` → `두부를`, `식빵` → `식빵을`.
String withEul(String word) {
  final name = word.trim();
  return '$name${hasBatchim(name) ? '을' : '를'}';
}

/// `두부` → `두부는`, `식빵` → `식빵은`.
String withEun(String word) {
  final name = word.trim();
  return '$name${hasBatchim(name) ? '은' : '는'}';
}
