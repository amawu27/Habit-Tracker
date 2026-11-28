package com.example.habittracker.adapters;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habittracker.R;
import com.example.habittracker.activities.HabitDetailsActivity;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitHistory;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder>
{
    private List<Habit> habitList;
    private OnHabitCheckInListener listener;

    public interface OnHabitCheckInListener
    {
        void onCheckIn(Habit habit, int position);
    }

    public HabitAdapter(List<Habit> habitList, OnHabitCheckInListener listener)
    {
        this.habitList = habitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position)
    {
        Habit currentHabit = habitList.get(position);

        // 1. Set the text
        holder.tvHabitName.setText(currentHabit.getName());
        holder.tvStreak.setText("Current Streak: " + currentHabit.getStreak() + " • Best Streak: " + currentHabit.getBestStreak());

        // 2. Check if it's done today
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        AppDatabase db = AppDatabase.getInstance(holder.itemView.getContext());
        HabitHistory todayHistory = db.habitHistoryDao().getHistoryForSpecificDay(currentHabit.getId(), today);

        boolean isDoneToday = (todayHistory != null);
        // 3. Update the UI based on the state
        if (isDoneToday)
        {
            // --- DONE STATE ---
            holder.tvStatus.setText("Done");
            holder.tvStatus.setTextColor(Color.parseColor("#D4E4CB"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_dark);
            holder.card.setCardBackgroundColor(Color.parseColor("#AFCDA5")); // Green Card

            // Solid Green Circle with White Check
            holder.ivCheck.setBackgroundResource(R.drawable.bg_circle_checked);
            holder.ivCheck.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#416B50")));
            holder.ivCheck.setImageTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        }
        else
        {
            // --- PENDING STATE ---
            holder.tvStatus.setText("Pending");
            holder.tvStatus.setTextColor(Color.parseColor("#FF000000"));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_medium);
            holder.card.setCardBackgroundColor(Color.parseColor("#D4E4CB")); // White Card

            // Empty Circle with Green Check
            holder.ivCheck.setBackgroundResource(R.drawable.bg_circle_unchecked);
            holder.ivCheck.setImageTintList(ColorStateList.valueOf(Color.parseColor("#416B50")));
        }

        // 4. Click Listeners
        holder.ivCheck.setOnClickListener(v ->
        {
            if (listener != null)
            {
                listener.onCheckIn(currentHabit, position);
            }
        });

        // 5. Open Details Screen
        holder.card.setOnClickListener(v ->
        {
            Intent intent = new Intent(v.getContext(), HabitDetailsActivity.class);
            intent.putExtra("HABIT_ID", currentHabit.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return habitList.size();
    }

    public static class HabitViewHolder extends RecyclerView.ViewHolder
    {
        TextView tvHabitName, tvStreak, tvStatus, tvClickDetails;
        ImageView ivCheck;
        MaterialCardView card;

        public HabitViewHolder(@NonNull View itemView)
        {
            super(itemView);
            tvHabitName = itemView.findViewById(R.id.tvHabitName);
            tvStreak = itemView.findViewById(R.id.tvStreak);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvClickDetails = itemView.findViewById(R.id.tvClickDetails);
            ivCheck = itemView.findViewById(R.id.ivCheck);
            card = itemView.findViewById(R.id.habitCard);
        }
    }
}