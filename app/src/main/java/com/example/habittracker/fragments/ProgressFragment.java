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
import com.example.habittracker.adapters.ProgressAdapter;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressFragment extends Fragment
{

    private AppDatabase db;
    private List<Habit> allHabits;
    private ProgressAdapter adapter;
    private List<ProgressAdapter.ProgressItem> progressItems;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        db = AppDatabase.getInstance(requireContext());
        allHabits = db.habitDao().getAllHabits();
        progressItems = new ArrayList<>();

        RecyclerView rv = view.findViewById(R.id.recyclerViewProgress);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProgressAdapter(progressItems);
        rv.setAdapter(adapter);

        calculateStats(view);
    }

    private void calculateStats(View view)
    {
        Calendar calendar = Calendar.getInstance();
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        String monthPrefix = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());

        int totalCheckInsThisMonth = 0;
        int totalPossibleThisMonth = allHabits.size() * daysInMonth;

        for (Habit habit : allHabits)
        {
            int completed = db.habitHistoryDao().getCheckInsForHabitThisMonth(habit.getId(), monthPrefix + "%");
            totalCheckInsThisMonth += completed;
            progressItems.add(new ProgressAdapter.ProgressItem(habit.getName(), completed, daysInMonth));
        }
        adapter.notifyDataSetChanged();

        TextView tvCompleted = view.findViewById(R.id.tvMonthlyCompleted);
        TextView tvProgress = view.findViewById(R.id.tvMonthlyProgress);
        tvCompleted.setText(totalCheckInsThisMonth + "/" + totalPossibleThisMonth);
        int overallPercentage = totalPossibleThisMonth > 0 ? (int) (((float) totalCheckInsThisMonth / totalPossibleThisMonth) * 100) : 0;
        tvProgress.setText(overallPercentage + "%");

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        String weekStart = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());

        int totalCheckInsThisWeek = db.habitHistoryDao().getTotalCheckInsLast7Days(weekStart);
        int totalPossibleThisWeek = allHabits.size() * 7;

        TextView tvWeeklyPercentage = view.findViewById(R.id.tvWeeklyPercentage);
        TextView tvWeeklyDetails = view.findViewById(R.id.tvWeeklyDetails);
        ProgressBar progressBarWeekly = view.findViewById(R.id.progressBarWeekly);

        int weeklyPercentage = totalPossibleThisWeek > 0 ? (int) (((float) totalCheckInsThisWeek / totalPossibleThisWeek) * 100) : 0;
        tvWeeklyPercentage.setText(weeklyPercentage + "%");
        tvWeeklyDetails.setText("This Week's Completion " + totalCheckInsThisWeek + " out of " + totalPossibleThisWeek);
        progressBarWeekly.setProgress(weeklyPercentage);
    }
}