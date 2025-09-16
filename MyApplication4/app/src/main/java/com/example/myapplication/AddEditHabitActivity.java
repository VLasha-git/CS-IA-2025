package com.example.myapplication;

import android.annotation.SuppressLint;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.ColorUtils;
import java.util.Calendar;
import com.example.myapplication.R;

public class AddEditHabitActivity extends AppCompatActivity {
    private EditText nameEditText, descriptionEditText;
    private TextView timeTextView;
    private Button saveButton, deleteButton, timeButton;
    private View color1, color2, color3, color4, color5;

    private DatabaseHelper db;
    private Habit habit;
    private int selectedColor = Color.parseColor("#6200EE");
    private String selectedTime = "08:00";
    // Define these as constants at the class level
    private static final int COLOR_1 = Color.parseColor("#6200EE");
    private static final int COLOR_2 = Color.parseColor("#03DAC5");
    private static final int COLOR_3 = Color.parseColor("#FF5252");
    private static final int COLOR_4 = Color.parseColor("#FFB300");
    private static final int COLOR_5 = Color.parseColor("#4CAF50");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_habit);

        db = new DatabaseHelper(this);

        nameEditText = findViewById(R.id.habitNameEditText);
        descriptionEditText = findViewById(R.id.habitDescriptionEditText);
        timeTextView = findViewById(R.id.habitTimeTextView);
        saveButton = findViewById(R.id.saveHabitButton);
        deleteButton = findViewById(R.id.deleteHabitButton);
        timeButton = findViewById(R.id.selectTimeButton);

        color1 = findViewById(R.id.color1);
        color2 = findViewById(R.id.color2);
        color3 = findViewById(R.id.color3);
        color4 = findViewById(R.id.color4);
        color5 = findViewById(R.id.color5);

        // Check if we're editing an existing habit
        habit = (Habit) getIntent().getSerializableExtra("HABIT");
        if (habit != null) {
            nameEditText.setText(habit.getName());
            descriptionEditText.setText(habit.getDescription());
            timeTextView.setText(habit.getTime());
            selectedTime = habit.getTime();
            selectedColor = habit.getColor();
            deleteButton.setVisibility(View.VISIBLE);
        } else {
            deleteButton.setVisibility(View.GONE);
        }

        updateColorSelection();

        timeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        View.OnClickListener colorClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int id = v.getId();
                if (id == R.id.color1) {
                    selectedColor = COLOR_1;
                } else if (id == R.id.color2) {
                    selectedColor = COLOR_2;
                } else if (id == R.id.color3) {
                    selectedColor = COLOR_3;
                } else if (id == R.id.color4) {
                    selectedColor = COLOR_4;
                } else if (id == R.id.color5) {
                    selectedColor = COLOR_5;
                }
                updateColorSelection();
            }
        };

        color1.setOnClickListener(colorClickListener);
        color2.setOnClickListener(colorClickListener);
        color3.setOnClickListener(colorClickListener);
        color4.setOnClickListener(colorClickListener);
        color5.setOnClickListener(colorClickListener);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveHabit();
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteHabit();
            }
        });
    }

    private void updateColorSelection() {
        color1.setAlpha(selectedColor == Color.parseColor("#6200EE") ? 1.0f : 0.3f);
        color2.setAlpha(selectedColor == Color.parseColor("#03DAC5") ? 1.0f : 0.3f);
        color3.setAlpha(selectedColor == Color.parseColor("#FF5252") ? 1.0f : 0.3f);
        color4.setAlpha(selectedColor == Color.parseColor("#FFB300") ? 1.0f : 0.3f);
        color5.setAlpha(selectedColor == Color.parseColor("#4CAF50") ? 1.0f : 0.3f);
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                        timeTextView.setText(selectedTime);
                    }
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void saveHabit() {
        String name = nameEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a habit name", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}; // Default days

        if (habit == null) {
            // Add new habit
            Habit newHabit = new Habit(0, name, description, days, selectedTime, selectedColor, System.currentTimeMillis());
            long id = db.addHabit(newHabit);
            if (id > 0) {
                Toast.makeText(this, "Habit saved", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error saving habit", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Update existing habit
            habit.setName(name);
            habit.setDescription(description);
            habit.setTime(selectedTime);
            habit.setColor(selectedColor);
            int result = db.updateHabit(habit);
            if (result > 0) {
                Toast.makeText(this, "Habit updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating habit", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteHabit() {
        if (habit != null) {
            db.deleteHabit(habit.getId());
            Toast.makeText(this, "Habit deleted", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}