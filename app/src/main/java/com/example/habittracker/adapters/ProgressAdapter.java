package com.example.habittracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habittracker.R;

import java.util.List;

public class ProgressAdapter extends RecyclerView.Adapter<ProgressAdapter.ProgressViewHolder>
{

    // A simple class to hold the data for one row
    public static class ProgressItem
    {
        String name;
        int completed;
        int total;
        int percentage;

        public ProgressItem(String name, int completed, int total)
        {
            this.name = name;
            this.completed = completed;
            this.total = total;
            this.percentage = total > 0 ? (int) (((float) completed / total) * 100) : 0;
        }
    }

    private List<ProgressItem> progressList;

    public ProgressAdapter(List<ProgressItem> progressList)
    {
        this.progressList = progressList;
    }

    @NonNull
    @Override
    public ProgressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_progress, parent, false);
        return new ProgressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProgressViewHolder holder, int position)
    {
        ProgressItem item = progressList.get(position);

        holder.tvName.setText(item.name);
        holder.tvDates.setText(item.completed + " / " + item.total + " days");
        holder.tvPercentage.setText(item.percentage + "%");
        holder.progressBar.setProgress(item.percentage);
    }

    @Override
    public int getItemCount()
    {
        return progressList.size();
    }

    public static class ProgressViewHolder extends RecyclerView.ViewHolder
    {
        TextView tvName, tvDates, tvPercentage;
        ProgressBar progressBar;

        public ProgressViewHolder(@NonNull View itemView)
        {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvProgressHabitName);
            tvDates = itemView.findViewById(R.id.tvProgressDates);
            tvPercentage = itemView.findViewById(R.id.tvProgressPercentage);
            progressBar = itemView.findViewById(R.id.progressBarHabit);
        }
    }
}