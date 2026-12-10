package com.lespectrerouge.meloncheck;

import android.os.Build;

import androidx.annotation.RequiresApi;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lespectrerouge.obj.Person;

import org.jsoup.Jsoup;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MelonCheck {

    private static final String SHEET_ID = "1B9_YhTlhyEIiMEBQHGf8O9SvF5MR12ibgi8vFV17Urc";
    private static final String BASE_URL = "https://docs.google.com/spreadsheets/d/" + SHEET_ID + "/gviz/tq?tqx=out:json&tq=";
    private static final Gson GSON = new Gson();
    private static final Pattern RESPONSE_PATTERN = Pattern.compile("setResponse\\((.*)\\);?", Pattern.DOTALL);

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    public static List<Person> searchByName(String name) throws IOException {
        if (name == null || name.isBlank()) return List.of();

        final String query = "SELECT I,O,Q WHERE I CONTAINS '" + name.replace("'", "\\'") + "'";
        final String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        final String url = BASE_URL + encodedQuery;
        final String body = Jsoup.connect(url)
                .ignoreContentType(true)
                .timeout(15000)
                .execute()
                .body();

        final Matcher matcher = RESPONSE_PATTERN.matcher(body);

        if (!matcher.find())
            throw new IOException("Invalid Google Sheets response (setResponse wrapper not found)");

        final String jsonStr = matcher.group(1);
        final JsonObject root = GSON.fromJson(jsonStr, JsonObject.class);

        if (!root.get("status").getAsString().equals("ok"))
            throw new IOException("Google Sheets error: " + root);

        final JsonArray rows = root.getAsJsonObject("table").getAsJsonArray("rows");
        final List<Person> results = new ArrayList<>();

        for (JsonElement rowEl : rows) {
            JsonArray cells = rowEl.getAsJsonObject().getAsJsonArray("c");
            String personName = getString(cells, 0);
            String username   = getString(cells, 1);
            String campaign   = getString(cells, 2);
            results.add(new Person(personName, username, campaign));
        }

        return results;
    }

    private static String getString(JsonArray cells, int index) {
        if (index >= cells.size() || cells.get(index).isJsonNull()) return null;
        final JsonObject cell = cells.get(index).getAsJsonObject();
        return (cell.has("v") && !cell.get("v").isJsonNull() ? cell.get("v").getAsString() : null);
    }

}