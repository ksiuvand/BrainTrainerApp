package com.example.braintrainer;

import static android.view.View.INVISIBLE;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "BrainTrainerPrefs";
    private static final String KEY_RECORD = "high_score";

    private TextView textViewCount, textViewTimer, textViewTask, textViewOne,
            textViewTwo, textViewThree, textViewFour;

    private ImageView imageViewHeart3, imageViewHeart2, imageViewHeart1;

    private int liveCount = 3;

    private int currentRightCount = 0;
    private int currentTaskCount = 1;
    private int recordCount = 0;
    private String task;
    private int rightAnswerPosition;
    private int rightAnswer;
    private CountDownTimer countDownTimer;
    private SharedPreferences sharedPreferences;

    private ArrayList<TextView> options = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();
        options.add(textViewOne);
        options.add(textViewTwo);
        options.add(textViewThree);
        options.add(textViewFour);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        recordCount = sharedPreferences.getInt(KEY_RECORD, 0);

        textViewTask.setText(createTask());


        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onFinish() {
                if (currentRightCount > recordCount){
                    recordCount = currentRightCount;
                    editor.putInt(KEY_RECORD, recordCount);
                    editor.apply();
                }
                Intent intent = ResultActivity.newIntent(MainActivity.this, currentRightCount, recordCount);
                startActivity(intent);
                finish();
            }

            @Override
            public void onTick(long l) {
                textViewTimer.setText(String.format("%02d:%02d", l/1000/60, l/1000%60));
                if (l / 1000 <= 10){
                    textViewTimer.setTextColor(ContextCompat.getColor(MainActivity.this, android.R.color.holo_red_light));
                }
            }
        };
        countDownTimer.start();
        setUpClickListeners();

    }

    private void onOptionClick(View view){
        TextView textViewOption = (TextView) view;
        if (Integer.parseInt(textViewOption.getText().toString()) == rightAnswer){
            currentRightCount += 1;
        }else{
            liveCount -=1;
            if (liveCount == 2){
                imageViewHeart1.setVisibility(INVISIBLE);
            }else if(liveCount == 1){
                imageViewHeart2.setVisibility(INVISIBLE);
            }else{
                imageViewHeart3.setVisibility(INVISIBLE);
                Toast.makeText(MainActivity.this, "Game over", Toast.LENGTH_SHORT).show();
                Intent intent = ResultActivity.newIntent(MainActivity.this, currentRightCount, recordCount);
                startActivity(intent);
                finish();
            }
        }
        currentTaskCount += 1;
        textViewCount.setText(String.format("%s / %s", currentRightCount, currentTaskCount));
        task = createTask();
        textViewTask.setText(task);
    }

    private void setUpClickListeners(){
        textViewOne.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onOptionClick(view);
            }
        });

        textViewTwo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onOptionClick(view);
            }
        });

        textViewThree.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onOptionClick(view);
            }
        });

        textViewFour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onOptionClick(view);
            }
        });
    }

    private String createTask(){
        Random random = new Random();
        int signNum = random.nextInt(2);
        String task = "";
        int a = random.nextInt(50);
        int b = random.nextInt(50);
        rightAnswerPosition = random.nextInt(4) + 1;
        if (signNum == 1){
            rightAnswer = a + b;
            task = String.format("%s + %s =", a, b);
        }else{
            rightAnswer = a - b;
            task = String.format("%s - %s =", a, b);
        }

        for (int i = 0; i < options.size(); i++){
            TextView textView = options.get(i);
            if (i == rightAnswerPosition-1){
                textView.setText(String.valueOf(rightAnswer));
            }else{
                int randomOption = rightAnswer + random.nextInt(20)-10;
                while (randomOption == rightAnswer){
                    randomOption = rightAnswer + random.nextInt(100)-50;
                }
                textView.setText(String.valueOf(randomOption));
            }
        }

        return task;
    }

    private void initViews(){
        textViewCount = findViewById(R.id.textViewCount);
        textViewTimer = findViewById(R.id.textViewTimer);
        textViewTask = findViewById(R.id.textViewTask);
        textViewOne = findViewById(R.id.textViewOne);
        textViewTwo = findViewById(R.id.textViewTwo);
        textViewThree = findViewById(R.id.textViewThree);
        textViewFour = findViewById(R.id.textViewFour);
        imageViewHeart3 = findViewById(R.id.imageViewHeart3);
        imageViewHeart2 = findViewById(R.id.imageViewHeart2);
        imageViewHeart1 = findViewById(R.id.imageViewHeart1);
    }

    @Override
    protected void onResume() {
        currentRightCount = 0;
        currentTaskCount = 0;
        super.onResume();
    }

    public static Intent newIntent(Context context){
        Intent intent = new Intent(context, MainActivity.class);
        return intent;
    }
}