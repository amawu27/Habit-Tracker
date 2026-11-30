package com.example.habittracker.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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

public class HomeFragment extends Fragment implements HabitAdapter.OnHabitCheckInListener
{

    private HabitAdapter adapter;
    private AppDatabase db;
    private List<Habit> allHabits;
    private List<Habit> displayedHabits;
    private View rootView;

    private TextView tvProgressCount, tvProgressPercentage, tvProgressMessage, tvEmptyState, tvGreeting, tvDate;
    private ProgressBar progressBarToday;
    private int currentFilter = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        rootView = inflater.inflate(R.layout.fragment_home, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        // 1. Initialize Views
        tvProgressCount = view.findViewById(R.id.tvProgressCount);
        tvProgressPercentage = view.findViewById(R.id.tvProgressPercentage);
        tvProgressMessage = view.findViewById(R.id.tvProgressMessage);
        progressBarToday = view.findViewById(R.id.progressBarToday);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvDate = view.findViewById(R.id.tvDate);

        setDynamicHeader();

        // 2. Setup Database & Lists
        db = AppDatabase.getInstance(requireContext());
        allHabits = db.habitDao().getAllHabits();
        resetMissedStreaks();
        displayedHabits = new ArrayList<>(allHabits);

        // 3. Setup RecyclerView
        RecyclerView rv = view.findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HabitAdapter(displayedHabits, this);
        rv.setAdapter(adapter);

        // 4. Setup Filter Tabs
        setupFilterTabs(view);

        updateTabUI(view.findViewById(R.id.tabAll), view.findViewById(R.id.tabDone), view.findViewById(R.id.tabPending));

        // 5. Update UI
        updateProgressCard();
        filterList();
    }

    private void setDynamicHeader()
    {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));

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

    private void setupFilterTabs(View view)
    {
        TextView tabAll = view.findViewById(R.id.tabAll);
        TextView tabDone = view.findViewById(R.id.tabDone);
        TextView tabPending = view.findViewById(R.id.tabPending);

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

    private void updateTabUI(TextView activeTab, TextView inactiveTab1, TextView inactiveTab2)
    {
        activeTab.setBackgroundResource(R.drawable.bg_pill_dark);
        activeTab.setTextColor(android.graphics.Color.parseColor("#D4E4CB"));

        inactiveTab1.setBackgroundResource(R.drawable.bg_pill_medium);
        inactiveTab1.setTextColor(android.graphics.Color.parseColor("#263629"));

        inactiveTab2.setBackgroundResource(R.drawable.bg_pill_medium);
        inactiveTab2.setTextColor(android.graphics.Color.parseColor("#263629"));
    }

    private void filterList()
    {
        displayedHabits.clear();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        for (Habit h : allHabits)
        {
            HabitHistory todayHistory = db.habitHistoryDao().getHistoryForSpecificDay(h.getId(), today);
            boolean isDone = (todayHistory != null);

            if (currentFilter == 0)
            {
                displayedHabits.add(h);
            }
            else if (currentFilter == 1 && isDone)
            {
                displayedHabits.add(h);
            }
            else if (currentFilter == 2 && !isDone)
            {
                displayedHabits.add(h);
            }
        }
        adapter.notifyDataSetChanged();
        checkEmptyState();
    }

    private void checkEmptyState()
    {
        if (allHabits.isEmpty())
        {
            tvEmptyState.setVisibility(View.VISIBLE);
        }
        else
        {
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void updateProgressCard()
    {
        int total = allHabits.size();
        int done = 0;
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        for (Habit h : allHabits)
        {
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

        if (getView() != null)
        {
            TextView tabAll = getView().findViewById(R.id.tabAll);
            TextView tabDone = getView().findViewById(R.id.tabDone);
            TextView tabPending = getView().findViewById(R.id.tabPending);

            tabAll.setText("All (" + total + ")");
            tabDone.setText("Done (" + done + ")");
            tabPending.setText("Pending (" + pending + ")");
        }
    }

    @Override
    public void onCheckIn(Habit habit, int position)
    {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        HabitHistory todayHistory = db.habitHistoryDao().getHistoryForSpecificDay(habit.getId(), today);

        if (todayHistory != null)
        {
            habit.setStreak(Math.max(0, habit.getStreak() - 1));
            db.habitDao().update(habit);
            db.habitHistoryDao().deleteHistoryForToday(habit.getId(), today);
        }
        else
        {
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

    private void resetMissedStreaks()
    {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        String yesterday = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

        boolean dataChanged = false;

        for (Habit habit : allHabits)
        {
            HabitHistory latest = db.habitHistoryDao().getLatestHistory(habit.getId());
            if (latest != null)
            {
                String lastDate = latest.getDateChecked();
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

    @Override
    public void onResume()
    {
        super.onResume();
        // Refresh the data when returning to the Home tab
        if (db != null) {
            allHabits = db.habitDao().getAllHabits();
            updateProgressCard();
            filterList();
        }
    }
}