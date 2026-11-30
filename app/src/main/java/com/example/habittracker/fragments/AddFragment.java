package com.example.habittracker.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.habittracker.R;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AddFragment extends Fragment
{

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_add, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        EditText etHabitName = view.findViewById(R.id.etHabitName);
        EditText etHabitDescription = view.findViewById(R.id.etHabitDescription);
        Button btnSaveHabit = view.findViewById(R.id.btnSaveHabit);

        btnSaveHabit.setOnClickListener(v ->
        {
            String name = etHabitName.getText().toString().trim();
            String description = etHabitDescription.getText().toString().trim();

            if (!name.isEmpty())
            {
                AppDatabase db = AppDatabase.getInstance(requireContext());
                db.habitDao().insert(new Habit(name, description, 0));

                Toast.makeText(requireContext(), "Habit added!", Toast.LENGTH_SHORT).show();

                // Clear the fields for next time
                etHabitName.setText("");
                etHabitDescription.setText("");

                // Switch back to the Home tab
                BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
                bottomNav.setSelectedItemId(R.id.nav_home);

            }
            else
            {
                Toast.makeText(requireContext(), "Please enter a habit name", Toast.LENGTH_SHORT).show();
            }
        });
    }
}