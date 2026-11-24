package com.example.habittracker.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "habit_history",
        foreignKeys = @ForeignKey(
                entity = Habit.class,
                parentColumns = "id",
                childColumns = "habitId",
                onDelete = ForeignKey.CASCADE
        )
)
public class HabitHistory
{

    @PrimaryKey(autoGenerate = true)
    private int historyId;

    private int habitId;
    private String dateChecked;

    public HabitHistory(int habitId, String dateChecked)
    {
        this.habitId = habitId;
        this.dateChecked = dateChecked;
    }

    public int getHistoryId()
    {
        return historyId;
    }
    public void setHistoryId(int historyId)
    {
        this.historyId = historyId;
    }

    public int getHabitId()
    {
        return habitId;
    }
    public void setHabitId(int habitId)
    {
        this.habitId = habitId;
    }

    public String getDateChecked()
    {
        return dateChecked;
    }
    public void setDateChecked(String dateChecked)
    {
        this.dateChecked = dateChecked;
    }
}