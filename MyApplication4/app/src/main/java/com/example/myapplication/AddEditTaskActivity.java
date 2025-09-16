package com.example.myapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {
    private EditText nameEditText, descriptionEditText;
    private TextView dateTextView, timeTextView;
    private RadioGroup priorityRadioGroup;
    private Button saveButton, deleteButton, dateButton, timeButton;

    private DatabaseHelper db;
    private Task task;
    private Calendar calendar;
    private int selectedPriority = 1; // Medium by default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        db = new DatabaseHelper(this);
        calendar = Calendar.getInstance();

        nameEditText = findViewById(R.id.taskNameEditText);
        descriptionEditText = findViewById(R.id.taskDescriptionEditText);
        dateTextView = findViewById(R.id.taskDateTextView);
        timeTextView = findViewById(R.id.taskTimeTextView);
        priorityRadioGroup = findViewById(R.id.priorityRadioGroup);
        saveButton = findViewById(R.id.saveTaskButton);
        deleteButton = findViewById(R.id.deleteTaskButton);
        dateButton = findViewById(R.id.selectDateButton);
        timeButton = findViewById(R.id.selectTimeButton);

        // Set current date and time
        updateDateAndTimeViews();

        // Check if we're editing an existing task
        task = (Task) getIntent().getSerializableExtra("TASK");
        if (task != null) {
            nameEditText.setText(task.getName());
            descriptionEditText.setText(task.getDescription());

            // Parse date and time
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
                Calendar taskCalendar = Calendar.getInstance();
                taskCalendar.setTime(dateFormat.parse(task.getDate() + " " + task.getTime()));
                calendar = taskCalendar;
                updateDateAndTimeViews();
            } catch (Exception e) {
                e.printStackTrace();
            }

            selectedPriority = task.getPriority();
            switch (selectedPriority) {
                case 0: priorityRadioGroup.check(R.id.lowPriorityRadio); break;
                case 1: priorityRadioGroup.check(R.id.mediumPriorityRadio); break;
                case 2: priorityRadioGroup.check(R.id.highPriorityRadio); break;
            }

            deleteButton.setVisibility(View.VISIBLE);
        } else {
            deleteButton.setVisibility(View.GONE);
        }

        priorityRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.lowPriorityRadio) {
                    selectedPriority = 0;
                } else if (checkedId == R.id.mediumPriorityRadio) {
                    selectedPriority = 1;
                } else if (checkedId == R.id.highPriorityRadio) {
                    selectedPriority = 2;
                }
            }
        });

        dateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        timeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteTask();
            }
        });
    }

    private void updateDateAndTimeViews() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        dateTextView.setText(dateFormat.format(calendar.getTime()));
        timeTextView.setText(timeFormat.format(calendar.getTime()));
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        calendar.set(Calendar.YEAR, year);
                        calendar.set(Calendar.MONTH, month);
                        calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        updateDateAndTimeViews();
                    }
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        calendar.set(Calendar.MINUTE, minute);
                        updateDateAndTimeViews();
                    }
                }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
        timePickerDialog.show();
    }

    private void saveTask() {
        String name = nameEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a task name", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        String date = dateFormat.format(calendar.getTime());
        String time = timeFormat.format(calendar.getTime());

        if (task == null) {
            // Add new task
            Task newTask = new Task(0, name, description, date, time, selectedPriority, System.currentTimeMillis());
            long id = db.addTask(newTask);
            if (id > 0) {
                Toast.makeText(this, "Task saved", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error saving task", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Update existing task
            task.setName(name);
            task.setDescription(description);
            task.setDate(date);
            task.setTime(time);
            task.setPriority(selectedPriority);
            int result = db.updateTask(task);
            if (result > 0) {
                Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating task", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteTask() {
        if (task != null) {
            db.deleteTask(task.getId());
            Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
