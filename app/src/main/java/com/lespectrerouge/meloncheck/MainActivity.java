package com.lespectrerouge.meloncheck;

import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lespectrerouge.obj.Person;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText searchEditText;
    private Button searchButton;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private TextView statusTextView;
    private PersonAdapter adapter;
    private List<Person> personList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        progressBar = findViewById(R.id.progressBar);
        recyclerView = findViewById(R.id.recyclerView);
        statusTextView = findViewById(R.id.statusTextView);

        adapter = new PersonAdapter(personList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        searchButton.setOnClickListener(v -> performSearch());

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        final String query = searchEditText.getText().toString().trim();

        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        statusTextView.setText("Searching...");
        personList.clear();
        adapter.notifyDataSetChanged();

        new SearchTask().execute(query);
    }

    private class SearchTask extends AsyncTask<String, Void, List<Person>> {
        private Exception exception;

        @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
        @Override
        protected List<Person> doInBackground(String... params) {
            try {
                return MelonCheck.searchByName(params[0]);
            } catch (IOException e) {
                exception = e;
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<Person> results) {
            progressBar.setVisibility(View.GONE);

            if (exception != null) {
                statusTextView.setText("Error: " + exception.getMessage());
                Toast.makeText(MainActivity.this, "Network error", Toast.LENGTH_LONG).show();
                return;
            }

            if (results == null || results.isEmpty()) {
                statusTextView.setText("No results found");
            } else {
                statusTextView.setText(results.size() + " result(s) found");
                personList.clear();
                personList.addAll(results);
                adapter.notifyDataSetChanged();
            }
        }
    }
}