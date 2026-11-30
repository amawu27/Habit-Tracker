package com.example.habittracker.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.habittracker.R;
import com.example.habittracker.fragments.HomeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.habittracker.fragments.AddFragment;
import com.example.habittracker.fragments.ProgressFragment;

import android.graphics.Color;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends AppCompatActivity
{

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        controller.setAppearanceLightStatusBars(true);

        getWindow().setStatusBarColor(Color.TRANSPARENT);

        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        // Load HomeFragment by default
        if (savedInstanceState == null)
        {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }

        // Handle tab clicks
        bottomNav.setOnItemSelectedListener(item ->
        {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home)
            {
                selectedFragment = new HomeFragment();
            }
            else if (itemId == R.id.nav_add)
            {
                selectedFragment = new AddFragment();
            }
            else if (itemId == R.id.nav_progress)
            {
                selectedFragment = new ProgressFragment();
            }

            if (selectedFragment != null)
            {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
    }
}