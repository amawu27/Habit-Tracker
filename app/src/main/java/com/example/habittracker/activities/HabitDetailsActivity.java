package com.example.habittracker.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.habittracker.R;
import com.example.habittracker.database.AppDatabase;
import com.example.habittracker.models.Habit;
import com.example.habittracker.models.HabitHistory;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HabitDetailsActivity extends AppCompatActivity
{

    private Habit currentHabit;
    private AppDatabase db;

    private TextView tvName, tvDesc, tvCurrentStreak, tvBestStreak, tvCalendarMonth, tvEditText;
    private Button btnDelete;
    private ImageView ivEditIcon;
    private GridLayout calendarGrid;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        controller.setAppearanceLightStatusBars(true);

        getWindow().setStatusBarColor(Color.TRANSPARENT);

        setContentView(R.layout.activity_habit_details);

        View root = findViewById(R.id.details_root);

        int initialTopPadding = root.getPaddingTop();

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) ->
        {
            int statusBarHeight = insets.getInsets(
                    WindowInsetsCompat.Type.statusBars()
            ).top;

            view.setPadding(
                    view.getPaddingLeft(),
                    initialTopPadding + statusBarHeight,
                    view.getPaddingRight(),
                    view.getPaddingBottom()
            );

            return insets;
        });

        db = AppDatabase.getInstance(this);
        int habitId = getIntent().getIntExtra("HABIT_ID", -1);

        if (habitId != -1)
        {
            currentHabit = db.habitDao().getHabitById(habitId);
            if (currentHabit == null)
            {
                finish();
                return;
            }
            setupUI();
            loadHabitData();
            drawCalendar();
        }
    }

    private void setupUI()
    {
        tvName = findViewById(R.id.tvDetailsName);
        tvDesc = findViewById(R.id.tvDetailsDescription);
        tvCurrentStreak = findViewById(R.id.tvDetailsCurrentStreak);
        tvBestStreak = findViewById(R.id.tvDetailsBestStreak);
        tvCalendarMonth = findViewById(R.id.tvCalendarMonth);
        calendarGrid = findViewById(R.id.calendarGrid);
        btnDelete = findViewById(R.id.btnDeleteHabit);
        ivEditIcon = findViewById(R.id.ivEditIcon);
        tvEditText = findViewById(R.id.tvEditHabit);
        ImageView ivBack = findViewById(R.id.ivBack);

        // Show Edit Dialog
        View.OnClickListener showEditDialog = v -> showEditDialog();
        tvEditText.setOnClickListener(showEditDialog);
        ivEditIcon.setOnClickListener(showEditDialog);

        // Delete Habit
        btnDelete.setOnClickListener(v ->
        {
            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setTitle("Delete Habit")
                    .setMessage("Are you sure? This will delete all history too.")
                    .setPositiveButton("Delete", (dialogInterface, which) ->
                    {
                        db.habitDao().delete(currentHabit);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .create();

            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(getResources().getColor(R.color.dark_green));

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                    .setTextColor(getResources().getColor(R.color.dark_green));
        });

        ivBack.setOnClickListener(v -> finish()); // This closes the screen and goes back to Home
    }

    private void showEditDialog()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_habit, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etDialogName);
        EditText etDesc = dialogView.findViewById(R.id.etDialogDescription);

        etName.setText(currentHabit.getName());
        etDesc.setText(currentHabit.getDescription());

        builder.setPositiveButton("Save", (dialog, which) ->
        {
            String newName = etName.getText().toString().trim();
            String newDesc = etDesc.getText().toString().trim();

            if (!newName.isEmpty())
            {
                currentHabit.setName(newName);
                currentHabit.setDescription(newDesc);
                db.habitDao().update(currentHabit);
                loadHabitData();
                Toast.makeText(this, "Habit updated!", Toast.LENGTH_SHORT).show();
            }
            else
            {
                Toast.makeText(this, "Habit name cannot be empty!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Discard", (dialog, which) -> dialog.cancel());
        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(getResources().getColor(R.color.dark_green));

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(getResources().getColor(R.color.dark_green));
    }

    private void loadHabitData()
    {
        tvName.setText(currentHabit.getName());
        tvDesc.setText(currentHabit.getDescription());
        tvCurrentStreak.setText(String.valueOf(currentHabit.getStreak()));
        tvBestStreak.setText(String.valueOf(currentHabit.getBestStreak()));
    }

    private void drawCalendar()
    {
        calendarGrid.removeAllViews();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvCalendarMonth.setText(monthFormat.format(calendar.getTime()));

        calendar.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Add empty spaces for days before the 1st
        for (int i = 1; i < firstDayOfWeek; i++)
        {
            TextView empty = new TextView(this);
            GridLayout.LayoutParams emptyParams = new GridLayout.LayoutParams();
            emptyParams.width = 0;
            emptyParams.height = 0;
            emptyParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            emptyParams.setMargins(8, 8, 8, 8); // Increased margins
            empty.setLayoutParams(emptyParams);
            calendarGrid.addView(empty);
        }

        String monthPrefix = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.getTime());
        List<HabitHistory> history = db.habitHistoryDao().getHistoryForMonth(currentHabit.getId(), monthPrefix + "%");

        for (int day = 1; day <= daysInMonth; day++)
        {
            TextView dayView = new TextView(this);
            dayView.setText(String.valueOf(day));
            dayView.setGravity(Gravity.CENTER);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8); // Increased margins
            dayView.setLayoutParams(params);

            String dateToCheck = String.format(Locale.getDefault(), "%s-%02d", monthPrefix, day);
            boolean isDone = false;
            for (HabitHistory h : history)
            {
                if (h.getDateChecked().equals(dateToCheck))
                {
                    isDone = true;
                    break;
                }
            }

            if (isDone)
            {
                dayView.setBackgroundResource(R.drawable.bg_circle_checked);
                dayView.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#416B50")));
                dayView.setTextColor(Color.WHITE);
            }
            else
            {
                dayView.setTextColor(Color.parseColor("#263629"));
            }
            calendarGrid.addView(dayView);
        }
    }
}