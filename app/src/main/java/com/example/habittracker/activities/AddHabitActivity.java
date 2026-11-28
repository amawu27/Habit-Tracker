package com.example.habittracker.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.habittracker.R;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;

public class AddHabitActivity extends AppCompatActivity
{

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        EditText etHabitName = findViewById(R.id.etHabitName);
        EditText etHabitDescription = findViewById(R.id.etHabitDescription); // NEW
        Button btnSaveHabit = findViewById(R.id.btnSaveHabit);

        btnSaveHabit.setOnClickListener(v ->
        {
            String name = etHabitName.getText().toString().trim();
            String description = etHabitDescription.getText().toString().trim(); // NEW

            if (!name.isEmpty())
            {
                // Save both name and description to the database
                AppDatabase db = AppDatabase.getInstance(this);
                db.habitDao().insert(new Habit(name, description, 0));

                finish(); // Go back to MainActivity
            }
            else
            {
                Toast.makeText(this, "Please enter a habit name", Toast.LENGTH_SHORT).show();
            }
        });
    }
}