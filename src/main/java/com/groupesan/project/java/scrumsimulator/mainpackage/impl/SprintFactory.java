package com.groupesan.project.java.scrumsimulator.mainpackage.impl;

public class SprintFactory {
    private static SprintFactory sprintFactory;

    // Renamed method to match the singleton pattern
    public static SprintFactory getInstance() {
        if (sprintFactory == null) {
            sprintFactory = new SprintFactory();
        }
        return sprintFactory;
    }

    private int numSprints;

    private SprintFactory() {
        numSprints = 0;
    }

    // Changed method name to match what's called in NewSprintForm
    public Sprint createSprint(String name, String description, int length) {
        Sprint newSprint = new Sprint(name, description, length, ++numSprints);
        return newSprint;
    }
}