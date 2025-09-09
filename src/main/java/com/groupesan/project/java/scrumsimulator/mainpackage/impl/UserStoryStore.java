package com.groupesan.project.java.scrumsimulator.mainpackage.impl;

import java.util.ArrayList;
import java.util.List;

public class UserStoryStore {

    private static UserStoryStore userStoryStore;

    /**
     * returns the shared instance of the UserStoryStore which contains all user stories in the
     * system.
     *
     * @return
     */
    public static UserStoryStore getInstance() {
        if (userStoryStore == null) {
            userStoryStore = new UserStoryStore();
        }
        return userStoryStore;
    }

    private List<UserStory> userStories;

    private UserStoryStore() {
        userStories = new ArrayList<>();
    }

    public void addUserStory(UserStory userStory) {
        userStories.add(userStory);
    }

    public List<UserStory> getUserStories() {
        return new ArrayList<>(userStories);
    }
    /**
 * Removes a user story from the store
 * 
 * @param userStory The user story to remove
 * @return true if removed successfully, false otherwise
 */
public boolean removeUserStory(UserStory userStory) {
    if (userStory == null) {
        return false;
    }
    
    return userStories.remove(userStory);
}
}
