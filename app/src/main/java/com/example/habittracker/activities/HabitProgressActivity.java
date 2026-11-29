package com.example.habittracker.activities;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habittracker.R;
import com.example.habittracker.adapters.ProgressAdapter;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HabitProgressActivity extends AppCompatActivity
{

    private AppDatabase db;
    private List<Habit> allHabits;
    private ProgressAdapter adapter;
    private List<ProgressAdapter.ProgressItem> progressItems;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_progress);

        db = AppDatabase.getInstance(this);
        allHabits = db.habitDao().getAllHabits();
        progressItems = new ArrayList<>();

        // Setup RecyclerView
        RecyclerView rv = findViewById(R.id.recyclerViewProgress);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProgressAdapter(progressItems);
        rv.setAdapter(adapter);

        calculateStats();
    }

    private void calculateStats()
    {
        Calendar calendar = Calendar.getInstance();
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        String monthPrefix = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        // 1. Calculate Monthly Summary
        int totalCheckInsThisMonth = 0;
        int totalPossibleThisMonth = allHabits.size() * daysInMonth;

        for (Habit habit : allHabits)
        {
            // Get check-ins for this habit this month
            int completed = db.habitHistoryDao().getCheckInsForHabitThisMonth(habit.getId(), monthPrefix + "%");
            totalCheckInsThisMonth += completed;

            // Add to the RecyclerView list
            progressItems.add(new ProgressAdapter.ProgressItem(habit.getName(), completed, daysInMonth));
        }

        adapter.notifyDataSetChanged();

        // Update Monthly Summary UI
        TextView tvCompleted = findViewById(R.id.tvMonthlyCompleted);
        TextView tvProgress = findViewById(R.id.tvMonthlyProgress);

        tvCompleted.setText(totalCheckInsThisMonth + "/" + totalPossibleThisMonth);
        int overallPercentage = totalPossibleThisMonth > 0 ? (int) (((float) totalCheckInsThisMonth / totalPossibleThisMonth) * 100) : 0;
        tvProgress.setText(overallPercentage + "%");

        // 2. Calculate Weekly Overview (Sunday - Saturday)
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        String weekStart = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());

        int totalCheckInsThisWeek = db.habitHistoryDao().getTotalCheckInsLast7Days(weekStart);
        int totalPossibleThisWeek = allHabits.size() * 7;

        TextView tvWeeklyPercentage = findViewById(R.id.tvWeeklyPercentage);
        TextView tvWeeklyDetails = findViewById(R.id.tvWeeklyDetails);
        ProgressBar progressBarWeekly = findViewById(R.id.progressBarWeekly);

        int weeklyPercentage = totalPossibleThisWeek > 0 ? (int) (((float) totalCheckInsThisWeek / totalPossibleThisWeek) * 100) : 0;

        tvWeeklyPercentage.setText(weeklyPercentage + "%");
        tvWeeklyDetails.setText("This Week's Completion " + totalCheckInsThisWeek + " out of " + totalPossibleThisWeek);
        progressBarWeekly.setProgress(weeklyPercentage);
    }
}