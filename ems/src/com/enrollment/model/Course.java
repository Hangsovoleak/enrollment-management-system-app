package com.enrollment.model;

public class Course {
    private int id;
    private String courseName;
    private String description;
    private String scheduleTime;
    private String room;
    private int teacherId;

    public Course() {}

    public Course(int id, String courseName, String description, String scheduleTime, String room, int teacherId) {
        this.id = id;
        this.courseName = courseName;
        this.description = description;
        this.scheduleTime = scheduleTime;
        this.room = room;
        this.teacherId = teacherId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getScheduleTime() { return scheduleTime; }
    public void setScheduleTime(String scheduleTime) { this.scheduleTime = scheduleTime; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    @Override
    public String toString() {
        return courseName;
    }
}
