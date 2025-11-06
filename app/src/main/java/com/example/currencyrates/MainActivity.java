package com.example.currencyrates;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Async Processing & Web API
 * MainActivity
 * Displays a list of currency rates and allows filtering
 * by currency code (using EditText).
 */
public class MainActivity extends AppCompatActivity implements DataLoader.DataLoaderCallback {

    private EditText edtFilter;
    private ListView listViewRates;

    private final List<String> fullRatesList = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtFilter = findViewById(R.id.edtFilter);
        listViewRates = findViewById(R.id.listViewRates);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                new ArrayList<String>()
        );
        listViewRates.setAdapter(adapter);

        Toast.makeText(this, "Loading currency rates...", Toast.LENGTH_SHORT).show();
        new DataLoader(this).execute();

        edtFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onDataLoaded(List<String> ratesList) {
        fullRatesList.clear();
        fullRatesList.addAll(ratesList);

        applyFilter("");
        Toast.makeText(this,
                "Rates loaded (" + fullRatesList.size() + " items)",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onError(String errorMessage) {
        Toast.makeText(this,
                "Error: " + errorMessage,
                Toast.LENGTH_LONG).show();
    }

    private void applyFilter(String query) {
        String lowerQuery = query.toLowerCase().trim();
        List<String> filtered = new ArrayList<>();

        if (lowerQuery.isEmpty()) {
            filtered.addAll(fullRatesList);
        } else {
            for (String item : fullRatesList) {
                if (item.toLowerCase().contains(lowerQuery)) {
                    filtered.add(item);
                }
            }
        }

        adapter.clear();
        adapter.addAll(filtered);
        adapter.notifyDataSetChanged();
    }
}
