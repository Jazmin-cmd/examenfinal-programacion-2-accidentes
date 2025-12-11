package com.example.exaccapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.exaccapp.model.Accident;
import com.example.exaccapp.ui.AccidentListAdapter;
import com.example.exaccapp.ui.AddEditAccidentActivity;
import com.example.exaccapp.viewmodel.AccidentViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_ACCIDENT = "com.example.exaccapp.EXTRA_ACCIDENT";
    private AccidentViewModel mAccidentViewModel;
    private View mEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mEmptyState = findViewById(R.id.empty_state);
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        final AccidentListAdapter adapter = new AccidentListAdapter(new AccidentListAdapter.AccidentDiff());
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter.setOnItemClickListener(new AccidentListAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Accident accident) {
                Intent intent = new Intent(MainActivity.this, AddEditAccidentActivity.class);
                intent.putExtra(EXTRA_ACCIDENT, accident);
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Accident accident) {
                mAccidentViewModel.delete(accident);
                Snackbar.make(recyclerView, getString(R.string.accident_deleted), Snackbar.LENGTH_LONG)
                        .setAction(getString(R.string.undo), v -> mAccidentViewModel.insert(accident))
                        .show();
            }
        });

        mAccidentViewModel = new ViewModelProvider(this).get(AccidentViewModel.class);
        mAccidentViewModel.getAllAccidents().observe(this, accidents -> {
            adapter.submitList(accidents);
            if (accidents == null || accidents.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                mEmptyState.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                mEmptyState.setVisibility(View.GONE);
            }
        });

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddEditAccidentActivity.class);
            startActivity(intent);
        });

        MaterialButton addAccidentButton = findViewById(R.id.add_accident_button);
        addAccidentButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditAccidentActivity.class);
            startActivity(intent);
        });
    }
}
