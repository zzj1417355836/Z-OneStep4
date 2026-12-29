package com.sangluo.onestep.feature.search;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/** Search keys stay paired with the original entries, including distinct user profiles. */
public final class AppSearchIndex<T> {
    private final List<Entry<T>> entries = new ArrayList<>();

    public AppSearchIndex(List<T> apps, Function<T, String> label) {
        this(apps, label, null);
    }

    public AppSearchIndex(List<T> apps, Function<T, String> label, UnaryOperator<String> romanize) {
        for (T app : apps) {
            entries.add(new Entry<>(app, label.apply(app), romanize));
        }
    }

    public List<T> search(String query) {
        String key = normalize(query);
        List<T> exact = new ArrayList<>();
        List<T> prefix = new ArrayList<>();
        List<T> partial = new ArrayList<>();
        for (Entry<T> entry : entries) {
            if (key.isEmpty() || entry.name.equals(key) || entry.pinyin.equals(key)
                    || entry.initials.equals(key)) {
                exact.add(entry.app);
            } else if (entry.name.startsWith(key) || entry.pinyin.startsWith(key)
                    || entry.initials.startsWith(key)) {
                prefix.add(entry.app);
            } else if (entry.name.contains(key) || entry.pinyin.contains(key)
                    || entry.initials.contains(key)) {
                partial.add(entry.app);
            }
        }
        exact.addAll(prefix);
        exact.addAll(partial);
        return exact;
    }

    private static String normalize(String value) {
        StringBuilder result = new StringBuilder();
        Normalizer.normalize(value, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT)
                .codePoints().filter(c -> !Character.isWhitespace(c)).forEach(result::appendCodePoint);
        return result.toString();
    }

    // ICU reads isolated polyphonic characters without the context of the app name.
    private static String syllableAt(String name, int offset, int c, UnaryOperator<String> romanize) {
        if (name.startsWith("音乐", offset - 1)) return "yue";
        if (name.startsWith("银行", offset - 1)) return "hang";
        if (name.startsWith("重庆", offset)) return "chong";
        if (name.startsWith("长安", offset) || name.startsWith("长沙", offset)) return "chang";
        return normalize(romanize.apply(new String(Character.toChars(c))));
    }

    private static final class Entry<T> {
        final T app;
        final String name;
        final String pinyin;
        final String initials;

        Entry(T app, String label, UnaryOperator<String> romanize) {
            this.app = app;
            name = normalize(label);
            if (romanize == null) {
                pinyin = "";
                initials = "";
                return;
            }
            StringBuilder full = new StringBuilder();
            StringBuilder shortName = new StringBuilder();
            // Per-character conversion keeps syllable boundaries and Latin runs (e.g. QQ音乐).
            for (int offset = 0; offset < name.length();) {
                int c = name.codePointAt(offset);
                if (Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN) {
                    String syllable = syllableAt(name, offset, c, romanize);
                    full.append(syllable);
                    if (!syllable.isEmpty()) {
                        shortName.appendCodePoint(syllable.codePointAt(0));
                    }
                } else {
                    full.appendCodePoint(c);
                    shortName.appendCodePoint(c);
                }
                offset += Character.charCount(c);
            }
            pinyin = full.toString();
            initials = shortName.toString();
        }
    }
}
