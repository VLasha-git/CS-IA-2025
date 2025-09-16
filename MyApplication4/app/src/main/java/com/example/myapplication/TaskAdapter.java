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

public class TaskAdapter extends ArrayAdapter<Task> {
    private Context context;
    private List<Task> tasks;

    public TaskAdapter(Context context, List<Task> tasks) {
        super(context, 0, tasks);
        this.context = context;
        this.tasks = tasks;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        }

        Task task = tasks.get(position);

        CheckBox completedCheckBox = convertView.findViewById(R.id.taskCompleted);
        TextView nameTextView = convertView.findViewById(R.id.taskName);
        TextView dateTextView = convertView.findViewById(R.id.taskDate);
        TextView priorityTextView = convertView.findViewById(R.id.taskPriority);

        completedCheckBox.setChecked(task.isCompleted());
        nameTextView.setText(task.getName());
        dateTextView.setText(task.getDate() + " at " + task.getTime());

        String priority;
        switch (task.getPriority()) {
            case 0: priority = "Low"; break;
            case 1: priority = "Medium"; break;
            case 2: priority = "High"; break;
            default: priority = "Medium";
        }
        priorityTextView.setText("Priority: " + priority);

        // Strikethrough text if task is completed
        if (task.isCompleted()) {
            nameTextView.setPaintFlags(nameTextView.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            dateTextView.setPaintFlags(dateTextView.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            priorityTextView.setPaintFlags(priorityTextView.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            nameTextView.setPaintFlags(0);
            dateTextView.setPaintFlags(0);
            priorityTextView.setPaintFlags(0);
        }

        completedCheckBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                task.setCompleted(completedCheckBox.isChecked());
                DatabaseHelper db = new DatabaseHelper(context);
                db.updateTask(task);
                notifyDataSetChanged();
            }
        });

        return convertView;
    }
}