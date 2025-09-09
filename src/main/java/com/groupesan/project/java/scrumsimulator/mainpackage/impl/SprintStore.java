package com.groupesan.project.java.scrumsimulator.mainpackage.impl;

import java.util.ArrayList;
import java.util.List;

public class SprintStore {
    private static SprintStore instance;
    private List<Sprint> sprints;

    private SprintStore() {
        sprints = new ArrayList<>();
    }

    public static synchronized SprintStore getInstance() {
        if (instance == null) {
            instance = new SprintStore();
        }
        return instance;
    }

    // Add a new sprint
    public void addSprint(Sprint sprint) {
        sprints.add(sprint);
    }

    // Update an existing sprint
    public void updateSprint(Sprint updatedSprint) {
        for (int i = 0; i < sprints.size(); i++) {
            Sprint existingSprint = sprints.get(i);
            if (existingSprint.getId() == updatedSprint.getId()) {
                // Replace the existing sprint with the updated sprint
                sprints.set(i, updatedSprint);
                break;
            }
        }
        // Optionally, add persistence logic here (e.g., save to file/database)
    }

    // Get all sprints
    public List<Sprint> getSprints() {
        return new ArrayList<>(sprints);
    }

    // Remove a sprint
    public void removeSprint(Sprint sprint) {
        sprints.remove(sprint);
    }

    // Find a sprint by ID
    public Sprint getSprintById(int id) {
        for (Sprint sprint : sprints) {
            if (sprint.getId() == id) {
                return sprint;
            }
        }
        return null;
    }
}