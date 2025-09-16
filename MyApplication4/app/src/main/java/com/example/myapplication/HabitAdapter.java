package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.List;

public class HabitAdapter extends ArrayAdapter<Habit> {
    private Context context;
    private List<Habit> habits;

    public HabitAdapter(Context context, List<Habit> habits) {
        super(context, 0, habits);
        this.context = context;
        this.habits = habits;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_habit, parent, false);
        }

        Habit habit = habits.get(position);

        TextView nameTextView = convertView.findViewById(R.id.habitName);
        TextView timeTextView = convertView.findViewById(R.id.habitTime);
        TextView streakTextView = convertView.findViewById(R.id.habitStreak);
        View colorView = convertView.findViewById(R.id.habitColor);

        nameTextView.setText(habit.getName());
        timeTextView.setText(habit.getTime());
        streakTextView.setText("Streak: " + habit.getStreak() + " days");
        colorView.setBackgroundColor(habit.getColor());

        return convertView;
    }
}