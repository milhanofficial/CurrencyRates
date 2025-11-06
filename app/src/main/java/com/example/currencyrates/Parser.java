package com.example.currencyrates;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Async Processing & Web API
 * Parser class
 * Created by: Md Milhan, Vilnius University Kaunas Faculty
 */
public class Parser {

    /**
     * Parses JSON from https://open.er-api.com/v6/latest/USD
     * and returns a list of formatted currency strings.
     *
     * @param jsonString raw JSON received from the API
     * @return list of strings, each in format "CODE - RATE"
     * @throws JSONException if JSON cannot be parsed
     */
    public static List<String> parseRatesJson(String jsonString) throws JSONException {
        List<String> result = new ArrayList<>();

        JSONObject root = new JSONObject(jsonString);
        JSONObject ratesObject = root.getJSONObject("rates");

        Iterator<String> keys = ratesObject.keys();
        while (keys.hasNext()) {
            String currencyCode = keys.next();
            double rate = ratesObject.getDouble(currencyCode);

            String formatted = String.format(
                    Locale.getDefault(),
                    "%s - %.4f",
                    currencyCode,
                    rate
            );
            result.add(formatted);
        }

        return result;
    }
}
