package com.calc.app;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Smart {

    private Smart() {}

    private static final String N = "(-?\\d+(?:\\.\\d+)?)";
    private static final String P = N + "\\s*(?:%|بالميه|بالمئه|في الميه|في المئه|percent)";

    private static final String[][] UNITS = {
            {"mm", "مم", "ملم", "مليمتر"}, {"cm", "سم", "سنتيمتر", "سنتي"}, {"m", "متر", "امتار", "meter", "meters"},
            {"km", "كم", "كيلومتر", "كيلو متر"}, {"in", "انش", "بوصه", "inch", "inches"}, {"ft", "قدم", "feet", "foot"},
            {"mi", "ميل", "اميال", "mile", "miles"}, {"mg", "ملغ"}, {"g", "غ", "غرام", "جرام", "gram", "grams"},
            {"kg", "كغ", "كغم", "كيلوغرام", "كيلو غرام", "كيلو"}, {"ton", "طن"}, {"lb", "رطل", "باوند", "pound", "pounds"},
            {"mL", "مل", "ml"}, {"L", "لتر", "ليتر", "l", "liter", "liters"}, {"gal", "غالون", "جالون"},
            {"km/h", "كم/س", "كم/ساعه"}, {"m/s", "م/ث"}, {"mph"},
            {"C", "مئويه", "سيلسيوس", "celsius"}, {"F", "فهرنهايت", "fahrenheit"}
    };

    public static String solve(String raw, boolean ar) {
        String t = CalcTool.normalizeDigits(raw).toLowerCase()
                .replaceAll("[أإآ]", "ا").replace('ة', 'ه').replace('ى', 'ي')
                .replaceAll("[؟?=]+\\s*$", "").trim();
        String r = percent(t, ar);
        return r != null ? r : convert(t, ar);
    }

    private static Matcher find(String t, String regex) {
        Matcher m = Pattern.compile(regex).matcher(t);
        return m.matches() ? m : null;
    }

    private static double d(Matcher m, int i) {
        return Double.parseDouble(m.group(i));
    }

    private static String f(double v) {
        return new BigDecimal(v).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private static String out(boolean ar, String law, String sub, String result) {
        return (ar ? "1) القانون: " : "1) Formula: ") + law
                + (ar ? "\n2) التعويض: " : "\n2) Substitute: ") + sub
                + (ar ? "\n3) الناتج: " : "\n3) Result: ") + result
                + (ar ? "\n\nالجواب: " : "\n\nAnswer: ") + result;
    }

    private static String percent(String t, boolean ar) {
        String lead = "(?:احسب |كم |ما هو |what is )?";
        Matcher m = find(t, lead + P + "\\s*(?:من|of)\\s*" + N);
        if (m != null) {
            double p = d(m, 1), v = d(m, 2);
            return out(ar, ar ? "القيمة × النسبة ÷ 100" : "value × rate ÷ 100",
                    f(v) + " × " + f(p) + " ÷ 100", f(v * p / 100));
        }
        m = find(t, lead + "(?:خصم|discount)\\s*" + P + "\\s*(?:علي|من|on|off)\\s*" + N);
        if (m != null) {
            double p = d(m, 1), v = d(m, 2);
            return out(ar, ar ? "السعر × (1 − الخصم ÷ 100)" : "price × (1 − discount ÷ 100)",
                    f(v) + " × (1 − " + f(p) + " ÷ 100)", f(v * (1 - p / 100)));
        }
        m = find(t, lead + N + "\\s*(?:مع|زائد|plus|with)\\s*(?:ضريبه|زياده|ربح|tax|tip)?\\s*" + P);
        if (m != null) {
            double v = d(m, 1), p = d(m, 2);
            return out(ar, ar ? "المبلغ × (1 + النسبة ÷ 100)" : "amount × (1 + rate ÷ 100)",
                    f(v) + " × (1 + " + f(p) + " ÷ 100)", f(v * (1 + p / 100)));
        }
        m = find(t, "(?:فائده مركبه|compound interest)\\D*?" + N + "\\D+?" + P + "\\D+?" + N + "\\D*");
        if (m != null) {
            double v = d(m, 1), p = d(m, 2), y = d(m, 3);
            return out(ar, ar ? "المبلغ × (1 + الفائدة)^السنوات" : "principal × (1 + rate)^years",
                    f(v) + " × (1 + " + f(p / 100) + ")^" + f(y), f(v * Math.pow(1 + p / 100, y)));
        }
        return null;
    }

    private static String unit(String s) {
        String u = s.trim().replaceAll("^(درجه |ال)", "");
        for (String[] names : UNITS) {
            for (String name : names) {
                if (u.equalsIgnoreCase(name)) return names[0];
            }
        }
        return null;
    }

    private static String convert(String t, boolean ar) {
        Matcher m = find(t, "(?:حول |كم |convert )?" + N + "\\s*(.+?)\\s+(?:الي|ل|بال|to|in)\\s*(.+)");
        if (m == null) return null;
        double v = d(m, 1);
        String from = unit(m.group(2)), to = unit(m.group(3));
        if (from == null || to == null) return null;
        if (from.equals("C") && to.equals("F")) {
            return out(ar, "F = C × 9 ÷ 5 + 32", f(v) + " × 9 ÷ 5 + 32", f(v * 9 / 5 + 32) + " F");
        }
        if (from.equals("F") && to.equals("C")) {
            return out(ar, "C = (F − 32) × 5 ÷ 9", "(" + f(v) + " − 32) × 5 ÷ 9", f((v - 32) * 5 / 9) + " C");
        }
        for (String category : Converter.CATEGORIES) {
            if (category.equals(Converter.TEMP)) continue;
            java.util.Map<String, Double> units = Converter.units(category);
            if (units.containsKey(from) && units.containsKey(to)) {
                double a = units.get(from), b = units.get(to);
                return out(ar, ar ? "القيمة × معامل (" + from + ") ÷ معامل (" + to + ")" : "value × factor(" + from + ") ÷ factor(" + to + ")",
                        f(v) + " × " + f(a) + " ÷ " + f(b), f(v * a / b) + " " + to);
            }
        }
        return null;
    }
}
