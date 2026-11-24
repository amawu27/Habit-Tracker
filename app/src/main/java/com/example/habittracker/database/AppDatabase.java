package com.example.habittracker.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitHistory;

@Database(entities = {Habit.class, HabitHistory.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase
{

    public abstract HabitDao habitDao();
    public abstract HabitHistoryDao habitHistoryDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context)
    {
        if (INSTANCE == null)
        {
            synchronized (AppDatabase.class)
            {
                if (INSTANCE == null)
                {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "habit_database"
                            )
                            .fallbackToDestructiveMigration()
                            .allowMainThreadQueries()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}