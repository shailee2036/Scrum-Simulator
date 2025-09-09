package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.ScrumRole;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;

/**
 * Panel that displays role notification for Product Owner.
 * Will only display a message when the user has the Product Owner role.
 */
public class RoleNotificationPanel extends JPanel {
    private JLabel roleLabel;
    private static final String PRODUCT_OWNER = "Product Owner";
    private static final String SCRUM_MASTER = "Scrum Master";
    private static final String DEVELOPER = "Developer";
    
    /**
     * Creates a new notification panel.
     */
    public RoleNotificationPanel() {
        setLayout(new BorderLayout());
        
        // Make sure background color is visible
        setOpaque(true);
        setBackground(new Color(240, 240, 240));
        
        // Add a subtle border for better visibility
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        roleLabel = new JLabel();
        roleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        roleLabel.setHorizontalAlignment(JLabel.CENTER);
        roleLabel.setOpaque(false); // Let the panel background show through
        
        add(roleLabel, BorderLayout.CENTER);
        setVisible(false); // Initially invisible
    }
    
    /**
     * Updates the notification based on the current role.
     * 
     * @param role The ScrumRole of the current user
     */
    public void updateRoleNotification(ScrumRole role) {
        if (role != null) {
            String roleName = role.getName();
            
            // Only show for specific roles
            if (PRODUCT_OWNER.equals(roleName)) {
                roleLabel.setText("Logged in as Product Owner");
                setOpaque(true);
                setBackground(new Color(230, 247, 255)); // Light blue
                setVisible(true);
            } else if (SCRUM_MASTER.equals(roleName)) {
                roleLabel.setText("Logged in as Scrum Master");
                setOpaque(true);
                setBackground(new Color(255, 245, 230)); // Light orange
                setVisible(true);
            } else if (DEVELOPER.equals(roleName)) {
                roleLabel.setText("Logged in as Developer");
                setOpaque(true);
                setBackground(new Color(240, 255, 240)); // Light green
                setVisible(true);
            } else {
                // Hide for all other roles (including "demo")
                setVisible(false);
            }
            
            // Force a repaint to ensure colors are displayed
            revalidate();
            repaint();
        } else {
            setVisible(false);
        }
    }
}

