package com.calc.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Learn {

    private static final Pattern NUMBER = Pattern.compile("\\d+(?:\\.\\d+)?");
    private static final int LIMIT = 500;

    private Learn() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("learned", Context.MODE_PRIVATE);
    }

    public static JSONArray all(Context c) {
        try {
            return new JSONArray(prefs(c).getString("items", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    public static void write(Context c, JSONArray items) {
        prefs(c).edit().putString("items", items.toString()).apply();
    }

    public static synchronized void add(Context c, String question, String answer, String command) {
        if (answer == null || answer.trim().isEmpty()) return;
        JSONArray old = all(c);
        JSONArray items = new JSONArray();
        String key = normalize(question);
        for (int i = Math.max(0, old.length() - LIMIT + 1); i < old.length(); i++) {
            JSONObject o = old.optJSONObject(i);
            if (o != null && !normalize(o.optString("q")).equals(key)) items.put(o);
        }
        try {
            items.put(new JSONObject().put("q", question).put("a", answer).put("c", command == null ? "" : command));
        } catch (JSONException e) {
            return;
        }
        write(c, items);
    }

    private static String normalize(String s) {
        return CalcTool.normalizeDigits(s).toLowerCase()
                .replaceAll("[\\u064b-\\u0652]", "")
                .replaceAll("[أإآ]", "ا").replace('ة', 'ه').replace('ى', 'ي')
                .replaceAll("[؟?!،,]", " ").replaceAll("\\s+", " ").trim();
    }

    private static List<String> numbers(String s) {
        List<String> out = new ArrayList<>();
        Matcher m = NUMBER.matcher(s);
        while (m.find()) out.add(m.group());
        return out;
    }

    private static Set<String> words(String s) {
        Set<String> out = new HashSet<>();
        for (String w : NUMBER.matcher(s).replaceAll(" # ").split("\\s+")) {
            if (w.startsWith("ال") && w.length() > 3) w = w.substring(2);
            if (!w.isEmpty()) out.add(w);
        }
        return out;
    }

    private static double similarity(Set<String> a, Set<String> b) {
        Set<String> both = new HashSet<>(a);
        both.retainAll(b);
        int union = a.size() + b.size() - both.size();
        return union == 0 ? 0 : (double) both.size() / union;
    }

    public static final class Match {
        public JSONObject item;
        public String command;
        public boolean exact;
    }

    public static Match find(Context c, String question) {
        String q = normalize(question);
        Set<String> mine = words(q);
        List<String> now = numbers(q);
        JSONArray items = all(c);
        JSONObject best = null;
        double score = 0.6;
        for (int i = items.length() - 1; i >= 0; i--) {
            JSONObject o = items.optJSONObject(i);
            if (o == null) continue;
            String other = normalize(o.optString("q"));
            if (numbers(other).size() != now.size()) continue;
            double s = other.equals(q) ? 2 : similarity(mine, words(other));
            if (s > score) {
                score = s;
                best = o;
            }
        }
        if (best == null) return null;
        Match match = new Match();
        match.item = best;
        List<String> before = numbers(normalize(best.optString("q")));
        match.exact = before.equals(now);
        if (!match.exact) match.command = adapt(best.optString("c"), before, now);
        return match;
    }

    private static String adapt(String command, List<String> before, List<String> now) {
        if (command.isEmpty() || new HashSet<>(before).size() != before.size()) return null;
        List<String> inside = numbers(command);
        for (String n : before) {
            if (inside.indexOf(n) < 0 || inside.indexOf(n) != inside.lastIndexOf(n)) return null;
        }
        Matcher m = NUMBER.matcher(command);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            int i = before.indexOf(m.group());
            m.appendReplacement(out, i < 0 ? m.group() : now.get(i));
        }
        m.appendTail(out);
        return out.toString();
    }
}
