package com.example.todo;

import com.google.gson.annotations.SerializedName;

public class Todo
{
    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("status")
    private String status;   // "pending" | "in_progress" | "completed"

    @SerializedName("priority")
    private String priority; // "low" | "medium" | "high"

    @SerializedName("due_date")
    private String dueDate;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // ─── Constructors ─────────────────────────────────────────
    public Todo() {}

    public Todo(String title, String description, String status, String priority, String dueDate) {
        this.title       = title;
        this.description = description;
        this.status      = status;
        this.priority    = priority;
        this.dueDate     = dueDate;
    }

    // ─── Getters & Setters ────────────────────────────────────
    public int    getId()          { return id; }
    public void   setId(int id)    { this.id = id; }

    public String getTitle()             { return title; }
    public void   setTitle(String title) { this.title = title; }

    public String getDescription()                   { return description; }
    public void   setDescription(String description) { this.description = description; }

    public String getStatus()               { return status; }
    public void   setStatus(String status)  { this.status = status; }

    public String getPriority()                 { return priority; }
    public void   setPriority(String priority)  { this.priority = priority; }

    public String getDueDate()                { return dueDate; }
    public void   setDueDate(String dueDate)  { this.dueDate = dueDate; }

    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

}
