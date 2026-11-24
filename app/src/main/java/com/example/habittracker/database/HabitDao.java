package com.example.habittracker.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.habittracker.models.Habit;

import java.util.List;

@Dao
public interface HabitDao
{

    @Insert
    void insert(Habit habit);

    @Update
    void update(Habit habit);

    @Delete
    void delete(Habit habit);

    @Query("SELECT * FROM habit_table ORDER BY id ASC")
    List<Habit> getAllHabits();

    @Query("SELECT * FROM habit_table WHERE id = :id")
    Habit getHabitById(int id);
}