package com.example.habittracker.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "habit_table")
public class Habit
{
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String description;
    private int streak;
    private int bestStreak;
    private String lastCheckedDate;

    public Habit()
    {

    }

    public Habit(String name, String description, int streak)
    {
        this.name = name;
        this.description = description;
        this.streak = streak;
        this.bestStreak = streak;
        this.lastCheckedDate = "";
    }

    public int getId()
    {
        return id;
    }
    public void setId(int id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }
    public void setName(String name)
    {
        this.name = name;
    }

    public String getDescription()
    {
        return description;
    }
    public void setDescription(String description)
    {
        this.description = description;
    }

    public int getStreak()
    {
        return streak;
    }
    public void setStreak(int streak)
    {
        this.streak = streak;
    }

    public int getBestStreak()
    {
        return bestStreak;
    }
    public void setBestStreak(int bestStreak)
    {
        this.bestStreak = bestStreak;
    }

    public String getLastCheckedDate()
    {
        return lastCheckedDate;
    }
    public void setLastCheckedDate(String lastCheckedDate)
    {
        this.lastCheckedDate = lastCheckedDate;
    }
}