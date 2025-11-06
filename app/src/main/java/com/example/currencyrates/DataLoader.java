package com.example.currencyrates;

import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Async Processing & Web API
 * DataLoader – downloads JSON data in the background.
 *
 * Created by: Md Milhan, Vilnius University Kaunas Faculty
 */
public class DataLoader extends AsyncTask<Void, Void, List<String>> {

    public interface DataLoaderCallback {
        void onDataLoaded(List<String> ratesList);
        void onError(String errorMessage);
    }

    private static final String API_URL = "https://open.er-api.com/v6/latest/USD";

    private final DataLoaderCallback callback;
    private String errorMessage = null;

    public DataLoader(DataLoaderCallback callback) {
        this.callback = callback;
    }

    @Override
    protected List<String> doInBackground(Void... voids) {
        HttpURLConnection connection = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(API_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.connect();

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                errorMessage = "HTTP error: " + responseCode;
                return null;
            }

            InputStream inputStream = connection.getInputStream();
            reader = new BufferedReader(new InputStreamReader(inputStream));

            StringBuilder builder = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }

            String jsonString = builder.toString();

            return Parser.parseRatesJson(jsonString);

        } catch (Exception e) {
            errorMessage = e.getMessage();
            e.printStackTrace();
            return null;

        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {}
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @Override
    protected void onPostExecute(List<String> result) {
        super.onPostExecute(result);

        if (callback == null) return;

        if (result != null) {
            callback.onDataLoaded(result);
        } else {
            if (errorMessage == null) {
                errorMessage = "Unknown error while loading data";
            }
            callback.onError(errorMessage);
        }
    }
}
