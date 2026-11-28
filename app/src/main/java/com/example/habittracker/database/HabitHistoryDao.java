package com.example.habittracker.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.example.habittracker.models.HabitHistory;

import java.util.List;

@Dao
public interface HabitHistoryDao
{

    @Insert
    void insert(HabitHistory history);

    // 1. For the Calendar (Screen 3)
    @Query("SELECT * FROM habit_history WHERE habitId = :habitId AND dateChecked LIKE :monthPrefix")
    List<HabitHistory> getHistoryForMonth(int habitId, String monthPrefix);

    // 2. For the Progress Chart (Screen 4) - Weekly Overview
    @Query("SELECT COUNT(*) FROM habit_history WHERE dateChecked >= :sevenDaysAgo")
    int getTotalCheckInsLast7Days(String sevenDaysAgo);

    // 3. For the Progress Chart (Screen 4) - Monthly Habit Progress
    @Query("SELECT COUNT(*) FROM habit_history WHERE habitId = :habitId AND dateChecked LIKE :monthPrefix")
    int getCheckInsForHabitThisMonth(int habitId, String monthPrefix);

    // 4. For the Toggle Logic (Deleting a check-in if they tap it again)
    @Query("DELETE FROM habit_history WHERE habitId = :habitId AND dateChecked = :date")
    void deleteHistoryForToday(int habitId, String date);

    @Query("SELECT * FROM habit_history WHERE habitId = :habitId AND dateChecked = :date")
    HabitHistory getHistoryForSpecificDay(int habitId, String date);

    @Query("SELECT * FROM habit_history WHERE habitId = :habitId ORDER BY dateChecked DESC LIMIT 1")
    HabitHistory getLatestHistory(int habitId);
}