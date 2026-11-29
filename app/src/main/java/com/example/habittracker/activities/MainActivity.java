package com.example.habittracker.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habittracker.R;
import com.example.habittracker.adapters.HabitAdapter;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitHistory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements HabitAdapter.OnHabitCheckInListener
{

    private HabitAdapter adapter;
    private AppDatabase db;
    private List<Habit> allHabits;
    private List<Habit> displayedHabits;

    private TextView tvProgressCount, tvProgressPercentage, tvProgressMessage, tvEmptyState;
    private ProgressBar progressBarToday;
    private int currentFilter = 0; // 0 = All, 1 = Done, 2 = Pending

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Initialize Views
        tvProgressCount = findViewById(R.id.tvProgressCount);
        tvProgressPercentage = findViewById(R.id.tvProgressPercentage);
        tvProgressMessage = findViewById(R.id.tvProgressMessage);
        progressBarToday = findViewById(R.id.progressBarToday);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        setDynamicHeader();

        // Setup Floating Action Button
        com.google.android.material.floatingactionbutton.FloatingActionButton fab = findViewById(R.id.fabAddHabit);
        fab.setOnClickListener(v ->
        {
            android.content.Intent intent = new android.content.Intent(MainActivity.this, AddHabitActivity.class);
            startActivity(intent);
        });

        // TEMPORARY: Progress FAB
        com.google.android.material.floatingactionbutton.FloatingActionButton fabProgress = findViewById(R.id.fabProgress);
        fabProgress.setOnClickListener(v ->
        {
            android.content.Intent intent = new android.content.Intent(MainActivity.this, HabitProgressActivity.class);
            startActivity(intent);
        });


        // 2. Setup Database & Lists
        db = AppDatabase.getInstance(this);
        allHabits = db.habitDao().getAllHabits();
        // Check if any streaks need to be reset due to missed days
        resetMissedStreaks();
        displayedHabits = new ArrayList<>(allHabits);

        // 3. Setup RecyclerView
        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HabitAdapter(displayedHabits, this);
        rv.setAdapter(adapter);

        // 4. Setup Filter Tabs
        setupFilterTabs();

        updateTabUI(findViewById(R.id.tabAll), findViewById(R.id.tabDone), findViewById(R.id.tabPending));

        // 5. Update UI
        updateProgressCard();
        filterList();
    }

    private void updateProgressCard()
    {
        int total = allHabits.size();
        int done = 0;
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        for (Habit h : allHabits)
        {
            // CHECK THE HISTORY TABLE INSTEAD OF getLastCheckedDate()
            HabitHistory todayHistory = db.habitHistoryDao().getHistoryForSpecificDay(h.getId(), today);
            if (todayHistory != null)
            {
                done++;
            }
        }

        int pending = total - done;
        int percentage = total > 0 ? (int) (((float) done / total) * 100) : 0;

        tvProgressCount.setText(done + " / " + total);
        tvProgressPercentage.setText(percentage + "% Completed");
        progressBarToday.setProgress(percentage);

        if (percentage == 100 && total > 0)
        {
            tvProgressMessage.setText("Perfect day! You completed all your habits.");
        }
        else
        {
            tvProgressMessage.setText("Keep going! You're making progress!");
        }

        TextView tabAll = findViewById(R.id.tabAll);
        TextView tabDone = findViewById(R.id.tabDone);
        TextView tabPending = findViewById(R.id.tabPending);

        tabAll.setText("All (" + total + ")");
        tabDone.setText("Done (" + done + ")");
        tabPending.setText("Pending (" + pending + ")");
    }

    private void setupFilterTabs()
    {
        TextView tabAll = findViewById(R.id.tabAll);
        TextView tabDone = findViewById(R.id.tabDone);
        TextView tabPending = findViewById(R.id.tabPending);

        tabAll.setOnClickListener(v ->
        {
            currentFilter = 0;
            filterList();
            updateTabUI(tabAll, tabDone, tabPending);
        });

        tabDone.setOnClickListener(v ->
        {
            currentFilter = 1;
            filterList();
            updateTabUI(tabDone, tabAll, tabPending);
        });

        tabPending.setOnClickListener(v ->
        {
            currentFilter = 2;
            filterList();
            updateTabUI(tabPending, tabAll, tabDone);
        });
    }

    private void filterList()
    {
        displayedHabits.clear();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        for (Habit h : allHabits)
        {
            // CHECK THE HISTORY TABLE INSTEAD OF getLastCheckedDate()
            HabitHistory todayHistory = db.habitHistoryDao().getHistoryForSpecificDay(h.getId(), today);
            boolean isDone = (todayHistory != null);

            if (currentFilter == 0)
            {
                displayedHabits.add(h); // All
            }
            else if (currentFilter == 1 && isDone)
            {
                displayedHabits.add(h); // Done
            }
            else if (currentFilter == 2 && !isDone)
            {
                displayedHabits.add(h); // Pending
            }
        }
        adapter.notifyDataSetChanged();
        checkEmptyState();
    }

    private void checkEmptyState()
    {
        // Only show "No habits yet" if the ENTIRE database is empty
        if (allHabits.isEmpty())
        {
            tvEmptyState.setVisibility(View.VISIBLE);
        }
        else
        {
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCheckIn(Habit habit, int position)
    {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        HabitHistory todayHistory = db.habitHistoryDao().getHistoryForSpecificDay(habit.getId(), today);

        if (todayHistory != null)
        {
            // --- UNDO LOGIC ---
            habit.setStreak(Math.max(0, habit.getStreak() - 1));
            db.habitDao().update(habit);
            db.habitHistoryDao().deleteHistoryForToday(habit.getId(), today); // You will need this query
        }
        else
        {
            // --- CHECK-IN LOGIC ---
            habit.setStreak(habit.getStreak() + 1);
            if (habit.getStreak() > habit.getBestStreak())
            {
                habit.setBestStreak(habit.getStreak());
            }
            db.habitDao().update(habit);
            db.habitHistoryDao().insert(new HabitHistory(habit.getId(), today));
        }

        updateProgressCard();
        filterList();
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        // Reload the list from the database every time we come back to this screen
        allHabits = db.habitDao().getAllHabits();

        // Respect the current filter and refresh the UI
        filterList();
        updateProgressCard();
    }

    private void setDynamicHeader()
    {
        TextView tvDate = findViewById(R.id.tvDate);
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if (hour < 12)
        {
            tvGreeting.setText("Good Morning!");
        }
        else if (hour < 18)
        {
            tvGreeting.setText("Good Afternoon!");
        }
        else
        {
            tvGreeting.setText("Good Evening!");
        }
    }

    private void updateTabUI(TextView activeTab, TextView inactiveTab1, TextView inactiveTab2)
    {
        activeTab.setBackgroundResource(R.drawable.bg_pill_dark);
        activeTab.setTextColor(android.graphics.Color.parseColor("#D4E4CB"));

        inactiveTab1.setBackgroundResource(R.drawable.bg_pill_medium);
        inactiveTab1.setTextColor(android.graphics.Color.parseColor("#263629"));

        inactiveTab2.setBackgroundResource(R.drawable.bg_pill_medium);
        inactiveTab2.setTextColor(android.graphics.Color.parseColor("#263629"));
    }

    private void resetMissedStreaks()
    {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        String yesterday = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

        boolean dataChanged = false;

        for (Habit habit : allHabits)
        {
            // Ask the history table when the last check-in was
            HabitHistory latest = db.habitHistoryDao().getLatestHistory(habit.getId());

            if (latest != null)
            {
                String lastDate = latest.getDateChecked();
                // If it wasn't today or yesterday, they missed a day
                if (!lastDate.equals(today) && !lastDate.equals(yesterday))
                {
                    habit.setStreak(0);
                    db.habitDao().update(habit);
                    dataChanged = true;
                }
            }
        }

        if (dataChanged)
        {
            allHabits = db.habitDao().getAllHabits();
        }
    }
}