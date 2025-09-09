package com.groupesan.project.java.scrumsimulator.mainpackage.impl;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton class that manages user stories in the backlog.
 * Provides methods for adding, removing, and retrieving user stories.
 */
public class BacklogUserStoryStore {
    private static BacklogUserStoryStore instance;
    private final List<UserStory> backlogUserStories;
    
    /**
     * Private constructor to enforce singleton pattern.
     */
    private BacklogUserStoryStore() {
        backlogUserStories = new ArrayList<>();
    }
    
    /**
     * Gets the singleton instance of the BacklogUserStoryStore.
     * 
     * @return The singleton instance
     */
    public static synchronized BacklogUserStoryStore getInstance() {
        if (instance == null) {
            instance = new BacklogUserStoryStore();
        }
        return instance;
    }
    
    /**
     * Adds a user story to the backlog.
     * 
     * @param userStory The user story to add
     */
    public void addUserStory(UserStory userStory) {
        if (userStory != null && !backlogUserStories.contains(userStory)) {
            backlogUserStories.add(userStory);
        }
    }
    
    /**
     * Adds multiple user stories to the backlog.
     * 
     * @param userStories List of user stories to add
     */
    public void addUserStories(List<UserStory> userStories) {
        if (userStories != null) {
            for (UserStory story : userStories) {
                addUserStory(story);
            }
        }
    }
    
    /**
     * Removes a user story from the backlog.
     * 
     * @param userStory The user story to remove
     * @return true if the user story was removed, false otherwise
     */
    public boolean removeUserStory(UserStory userStory) {
        if (userStory != null) {
            return backlogUserStories.remove(userStory);
        }
        return false;
    }
    
    /**
     * Gets all user stories in the backlog.
     * 
     * @return List of all user stories in the backlog
     */
    public List<UserStory> getBacklogUserStories() {
        return new ArrayList<>(backlogUserStories);
    }
    
    /**
     * Checks if a user story is in the backlog.
     * 
     * @param userStory The user story to check
     * @return true if the user story is in the backlog, false otherwise
     */
    public boolean containsUserStory(UserStory userStory) {
        return backlogUserStories.contains(userStory);
    }
    
    /**
     * Gets the number of user stories in the backlog.
     * 
     * @return The number of user stories
     */
    public int getBacklogSize() {
        return backlogUserStories.size();
    }
    
    /**
     * Clears all user stories from the backlog.
     */
    public void clearBacklog() {
        backlogUserStories.clear();
    }
}