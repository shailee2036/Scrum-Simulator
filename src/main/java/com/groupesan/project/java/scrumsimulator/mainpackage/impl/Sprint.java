// package com.groupesan.project.java.scrumsimulator.mainpackage.impl;

// import java.util.ArrayList;
// import java.util.List;

// public class Sprint {
//     private ArrayList<UserStory> userStories = new ArrayList<>();
//     private String name;
//     private String description;
//     private int length;
//     private int remainingDays;
//     private int id;

//     public Sprint(String name, String description, int length, int id) {
//         this.name = name;
//         this.description = description;
//         this.length = length;
//         this.remainingDays = length;
//         this.id = id;
//     }

//     public void addUserStory(UserStory us) {
//         userStories.add(us);
//     }
    
//     // Add method to remove a user story
//     public void removeUserStory(UserStory us) {
//         userStories.remove(us);
//     }
    
//     // Add method to clear all user stories
//     public void clearUserStories() {
//         userStories.clear();
//     }

//     public List<UserStory> getUserStories() {
//         return new ArrayList<>(userStories);
//     }

//     public String getName() {
//         return name;
//     }
    
//     // Add setter for name
//     public void setName(String name) {
//         this.name = name;
//     }

//     public String getDescription() {
//         return description;
//     }
    
//     // Add setter for description
//     public void setDescription(String description) {
//         this.description = description;
//     }

//     public int getLength() {
//         return length;
//     }
    
//     // Add setter for length
//     public void setLength(int length) {
//         this.length = length;
//         // Optionally adjust remaining days based on the new length
//         if (this.remainingDays > length) {
//             this.remainingDays = length;
//         }
//     }

//     public int getDaysRemaining() {
//         return remainingDays;
//     }

//     public void decrementRemainingDays() {
//         if (remainingDays > 0) remainingDays--;
//     }

//     public int getId() {
//         return id;
//     }

//     public String toString() {
//         String header = "Sprint " + this.id + ": " + this.name + "\n";
//         StringBuilder USes = new StringBuilder();

//         for (UserStory us : userStories) {
//             USes.append(us.toString()).append("\n");
//         }
//         return header + USes;
//     }
// }





// package com.groupesan.project.java.scrumsimulator.mainpackage.impl;

// import java.util.ArrayList;
// import java.util.List;

// public class Sprint {
//     private int id;
//     private String name;
//     private String description;
//     private int length;
//     private String status = "new"; // Default status
//     private List<UserStory> userStories = new ArrayList<>();

//     public Sprint() {
//     }

//     public Sprint(int id, String name, String description, int length) {
//         this.id = id;
//         this.name = name;
//         this.description = description;
//         this.length = length;
//     }

//     public int getId() {
//         return id;
//     }

//     public void setId(int id) {
//         this.id = id;
//     }

//     public String getName() {
//         return name;
//     }

//     public void setName(String name) {
//         this.name = name;
//     }

//     public String getDescription() {
//         return description;
//     }

//     public void setDescription(String description) {
//         this.description = description;
//     }

//     public int getLength() {
//         return length;
//     }

//     public void setLength(int length) {
//         this.length = length;
//     }

//     public String getStatus() {
//         return status;
//     }

//     public void setStatus(String status) {
//         this.status = status;
//     }

//     public List<UserStory> getUserStories() {
//         return userStories;
//     }

//     public void setUserStories(List<UserStory> userStories) {
//         this.userStories = userStories;
//     }

//     public void addUserStory(UserStory userStory) {
//         this.userStories.add(userStory);
//     }

//     public void clearUserStories() {
//         this.userStories.clear();
//     }
// }


package com.groupesan.project.java.scrumsimulator.mainpackage.impl;

import java.util.ArrayList;
import java.util.List;

public class Sprint {
    private int id;
    private String name;
    private String description;
    private int length;
    private String status = "new"; // Default status
    private List<UserStory> userStories = new ArrayList<>();

    public Sprint() {
    }

    public Sprint(int id, String name, String description, int length) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.length = length;
    }
    
    // Add this constructor to match the order in SprintFactory
    public Sprint(String name, String description, int length, int id) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.length = length;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<UserStory> getUserStories() {
        return userStories;
    }

    public void setUserStories(List<UserStory> userStories) {
        this.userStories = userStories;
    }

    public void addUserStory(UserStory userStory) {
        this.userStories.add(userStory);
    }

    public void clearUserStories() {
        this.userStories.clear();
    }
    
    // Add the missing getDaysRemaining method
    public int getDaysRemaining() {
        // This is a simple implementation - you might want to enhance it
        // to calculate days based on start date and current date
        return length;
    }
}