package com.example.myapplication;

import java.io.Serializable;

public class Habit implements Serializable {
    private int id;
    private String name;
    private String description;
    private String[] days;
    private String time;
    private int color;
    private boolean[] completedDays;
    private long createdDate;
    private int streak;

    public Habit() {
    }

    public Habit(int id, String name, String description, String[] days, String time, int color, long createdDate) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.days = days;
        this.time = time;
        this.color = color;
        this.createdDate = createdDate;
        this.completedDays = new boolean[7];
        this.streak = 0;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String[] getDays() { return days; }
    public void setDays(String[] days) { this.days = days; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }

    public boolean[] getCompletedDays() { return completedDays; }
    public void setCompletedDays(boolean[] completedDays) { this.completedDays = completedDays; }

    public long getCreatedDate() { return createdDate; }
    public void setCreatedDate(long createdDate) { this.createdDate = createdDate; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }
}