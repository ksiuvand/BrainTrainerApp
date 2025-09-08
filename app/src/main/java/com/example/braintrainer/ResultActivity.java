package com.example.braintrainer;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ResultActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "BrainTrainerPrefs";
    private static final String KEY_RECORD = "high_score";

    private static final String EXTRA_CURRENT_COUNT = "current_count";
    private static final String EXTRA_RECORD_COUNT = "record_count";

    private TextView textViewCurrentResult, textViewRecord;
    private Button buttonRestart;

    private int currentCount, recordCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        SharedPreferences preferences = getApplication().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        initViews();
        currentCount = getIntent().getIntExtra(EXTRA_CURRENT_COUNT, 0);
        recordCount = preferences.getInt(KEY_RECORD, 0);
        textViewCurrentResult.setText(String.format("Your result: %s", currentCount));
        textViewRecord.setText(String.format("Your record: %s", recordCount));
        buttonRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = MainActivity.newIntent(ResultActivity.this);
                startActivity(intent);
            }
        });

    }

    private void initViews(){
        textViewCurrentResult = findViewById(R.id.textViewCurrentResult);
        textViewRecord = findViewById(R.id.textViewRecord);
        buttonRestart = findViewById(R.id.buttonRestart);
    }

    public static Intent newIntent(Context context, int currentCount, int recordCount){
        Intent intent = new Intent(context, ResultActivity.class);
        intent.putExtra(EXTRA_CURRENT_COUNT, currentCount);
        intent.putExtra(EXTRA_RECORD_COUNT, recordCount);
        return intent;
    }
}