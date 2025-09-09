package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

/**
 * Callback interface for role selection.
 * Used to notify parent components when a role is selected.
 */
public interface RoleSelectionCallback {
    /**
     * Called when a role is selected.
     * 
     * @param roleName The name of the selected role
     */
    void onRoleSelected(String roleName);
}

