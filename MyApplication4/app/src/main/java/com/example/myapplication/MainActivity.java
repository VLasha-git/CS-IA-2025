package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TabLayout tabLayout;
    private ListView listView;
    private FloatingActionButton fab;

    private DatabaseHelper db;
    private List<Habit> habits;
    private List<Task> tasks;
    private HabitAdapter habitAdapter;
    private TaskAdapter taskAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        tabLayout = findViewById(R.id.tabLayout);
        listView = findViewById(R.id.listView);
        fab = findViewById(R.id.fab);

        // Setup tabs
        tabLayout.addTab(tabLayout.newTab().setText("Habits"));
        tabLayout.addTab(tabLayout.newTab().setText("Tasks"));

        // Load habits by default
        loadHabits();

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    loadHabits();
                } else {
                    loadTasks();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tabLayout.getSelectedTabPosition() == 0) {
                    // Add new habit
                    Intent intent = new Intent(MainActivity.this, AddEditHabitActivity.class);
                    startActivity(intent);
                } else {
                    // Add new task
                    Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                    startActivity(intent);
                }
            }
        });

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (tabLayout.getSelectedTabPosition() == 0) {
                    // Edit habit
                    Habit habit = habits.get(position);
                    Intent intent = new Intent(MainActivity.this, AddEditHabitActivity.class);
                    intent.putExtra("HABIT", habit);
                    startActivity(intent);
                } else {
                    // Edit task
                    Task task = tasks.get(position);
                    Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                    intent.putExtra("TASK", task);
                    startActivity(intent);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tabLayout.getSelectedTabPosition() == 0) {
            loadHabits();
        } else {
            loadTasks();
        }
    }

    private void loadHabits() {
        habits = db.getAllHabits();
        habitAdapter = new HabitAdapter(this, habits);
        listView.setAdapter(habitAdapter);
    }

    private void loadTasks() {
        tasks = db.getAllTasks();
        taskAdapter = new TaskAdapter(this, tasks);
        listView.setAdapter(taskAdapter);
    }
}