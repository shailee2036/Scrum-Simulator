package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import java.awt.Component;

import javax.swing.JOptionPane;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;

/**
 * Utility class to handle role-based permissions in the application.
 */
public class RolePermissionHelper {
    
    /**
     * Checks if the given player has Product Owner role
     * 
     * @param player The player to check
     * @return true if the player is a Product Owner, false otherwise
     */
    public static boolean isProductOwner(Player player) {
        if (player == null || player.getRole() == null) {
            return false;
        }
        
        String roleName = player.getRole().getName();
        return "Product Owner".equals(roleName);
    }
    
    /**
     * Checks if the given player has Scrum Master role
     * 
     * @param player The player to check
     * @return true if the player is a Scrum Master, false otherwise
     */
    public static boolean isScrumMaster(Player player) {  // New method added here
        if (player == null || player.getRole() == null) {
            return false;
        }
        
        String roleName = player.getRole().getName();
        return "Scrum Master".equals(roleName);
    }
    
    /**
     * Checks if the current player can manage user stories
     * Only Product Owners can manage user stories
     * 
     * @param player The current player
     * @param parentComponent The parent component for displaying warning messages
     * @return true if the player has permission, false otherwise
     */
    public static boolean canManageUserStories(Player player, Component parentComponent) {
        if (!isProductOwner(player)) {
            if (parentComponent != null) {
                JOptionPane.showMessageDialog(
                    parentComponent,
                    "Only the Product Owner can manage user stories.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
                );
            }
            return false;
        }
        return true;
    }
    
    /**
     * Checks if the current player can create sprints
     * Only Scrum Masters can create sprints
     * 
     * @param player The current player
     * @param parentComponent The parent component for displaying warning messages
     * @return true if the player has permission, false otherwise
     */
    public static boolean canCreateSprint(Player player, Component parentComponent) {
        if (!isScrumMaster(player)) {
            if (parentComponent != null) {
                JOptionPane.showMessageDialog(
                    parentComponent,
                    "Only the Scrum Master can create a new Sprint.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
                );
            }
            return false;
        }
        return true;
    }
}
