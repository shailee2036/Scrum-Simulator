package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;
import com.groupesan.project.java.scrumsimulator.mainpackage.core.ScrumRole;
import com.groupesan.project.java.scrumsimulator.mainpackage.state.SimulationManager;
import com.groupesan.project.java.scrumsimulator.mainpackage.state.SimulationStateManager;
import com.groupesan.project.java.scrumsimulator.mainpackage.ui.widgets.BaseComponent;
import com.groupesan.project.java.scrumsimulator.mainpackage.utils.CustomConstraints;

public class DemoPane extends JFrame implements BaseComponent {
    private Player player = new Player("bob", new ScrumRole("demo"));
    private RoleNotificationPanel roleNotificationPanel;

    // Define beige color
    private static final Color BEIGE_COLOR = new Color(245, 245, 220);

    public DemoPane() {
        this.init();
        player.doRegister();
        updateRoleNotification();
    }

    public void updateRoleNotification() {
        if (roleNotificationPanel != null) {
            roleNotificationPanel.updateRoleNotification(player.getRole());
        }
    }

    public void init() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Demo");
        setSize(1200, 300);
        setLayout(new BorderLayout());

        // Create role notification panel
        roleNotificationPanel = new RoleNotificationPanel();
        add(roleNotificationPanel, BorderLayout.NORTH);

        GridBagLayout myGridbagLayout = new GridBagLayout();
        JPanel myJpanel = new JPanel();
        myJpanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        myJpanel.setLayout(myGridbagLayout);
        myJpanel.setBackground(BEIGE_COLOR);
        getContentPane().setBackground(BEIGE_COLOR);
        roleNotificationPanel.setBackground(BEIGE_COLOR);

        // First row buttons
        addButton(myJpanel, "Sprints", 0, 0, e -> new SprintListPane(player).setVisible(true));  // Player object passed here
       // addButton(myJpanel, "User Stories", 1, 0, e ->  UserStoryListPane(player).setVisible(true));
       addButton(myJpanel, "User Stories", 1, 0, e -> UserStoryListPane.getInstance(player).setVisible(true));
       addButton(myJpanel, "Blocker List", 11, 0, e -> new BlockerListPane(player).setVisible(true));

        
        // Simulation Panel (Start Simulation)
        SimulationStateManager simulationStateManager = new SimulationStateManager();
        SimulationPanel simulationPanel = new SimulationPanel(simulationStateManager);
        CustomConstraints simPanelConstraints = new CustomConstraints(
            2, 0, GridBagConstraints.WEST, 0.1, 1.0, GridBagConstraints.NONE);
        simPanelConstraints.insets = new Insets(2, 2, 2, 2);
        myJpanel.add(simulationPanel, simPanelConstraints);
        
        addButton(myJpanel, "Update Story", 3, 0, e -> new UpdateUserStoryPanel().setVisible(true));
        addButton(myJpanel, "Modify Sim", 4, 0, e -> new ModifySimulationPane(new SimulationManager()).setVisible(true));
        addButton(myJpanel, "Join Sim", 5, 0, e -> new SimulationUI().setVisible(true));
        addButton(myJpanel, "Add User", 6, 0, e -> new SimulationPane().setVisible(true));
        addButton(myJpanel, "US Select", 7, 0, e -> new SprintUIPane(player).setVisible(true));
        addButton(myJpanel, "Backlog", 8, 0, e -> new BacklogPane().setVisible(true));
        //addButton(myJpanel, "Create Spike", 9, 0, e -> new SpikeCreationPane().setVisible(true));
        addButton(myJpanel, "Spike Dashboard", 10, 0, e -> SpikeDashboardPane.getInstance().setVisible(true));

        // Second row buttons
        addButton(myJpanel, "Switch Role", 0, 1, e -> {
            new SimulationSwitchRolePane(roleSelected -> {
                player.setRole(new ScrumRole(roleSelected));
                updateRoleNotification();
            }).setVisible(true);
        });
        
        addButton(myJpanel, "Config Prob", 1, 1, e -> {
            if (player.getRole().getName().equalsIgnoreCase("Scrum Master")) {
                new ProbabilityConfigPane(simulationStateManager).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Only Scrum Master can configure probabilities",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
        
        addButton(myJpanel, "Sprint History", 2, 1, e -> {
            if (player.getRole().getName().equalsIgnoreCase("Scrum Master")) {
                new SprintHistoryPane(player).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Only Scrum Master can access history",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE);
            }
        });

        add(myJpanel, BorderLayout.CENTER);
    }

    private void addButton(JPanel panel, String text, int gridx, int gridy, ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        CustomConstraints constraints = new CustomConstraints(
            gridx, gridy, GridBagConstraints.WEST, 0.1, 1.0, GridBagConstraints.NONE);
        constraints.insets = new Insets(2, 2, 2, 2);
        panel.add(button, constraints);
    }
}