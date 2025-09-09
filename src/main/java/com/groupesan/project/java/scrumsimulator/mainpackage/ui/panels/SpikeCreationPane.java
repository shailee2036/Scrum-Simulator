package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStoryStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.core.BlockerTask;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Spike Class to Store Data
class Spike {
    private String name;
    private String description;
    private int duration;
    private String unit;
    private String status;

    public Spike(String name, String description, int duration, String unit, String status) {
        this.name = name;
        this.description = description;
        this.duration = duration;
        this.unit = unit;
        this.status = status;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getDuration() { return duration; }
    public String getUnit() { return unit; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return "Spike Name: " + name + "\nDescription: " + description +
                "\nDuration: " + duration + " " + unit +
                "\nStatus: " + status;
    }
}

public class SpikeCreationPane extends JFrame {

    private JTextField spikeNameField;
    private JTextArea spikeDescriptionArea;
    private JComboBox<Integer> durationNumberComboBox;
    private JComboBox<String> durationUnitComboBox;
    private JComboBox<String> statusComboBox;

    private JList<UserStory> userStoryList; // For selecting user stories
    private JComboBox<String> blockerComboBox; // Changed from JTextField to JComboBox

    private List<Spike> spikeList = new ArrayList<>(); // List to Store Spikes

    // Static maps to store relationships (shared across instances)
    static Map<Spike, List<UserStory>> spikeUserStoriesMap = new HashMap<>();
    static Map<Spike, List<String>> spikeBlockersMap = new HashMap<>();

    public SpikeCreationPane() {
        setTitle("Spike Creation");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel spikeNameLabel = new JLabel("Spike Name:");
        spikeNameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(spikeNameLabel, gbc);

        spikeNameField = new JTextField(20);
        spikeNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(spikeNameField, gbc);

        JLabel spikeDescriptionLabel = new JLabel("Spike Description:");
        spikeDescriptionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(spikeDescriptionLabel, gbc);

        spikeDescriptionArea = new JTextArea(5, 20);
        spikeDescriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        spikeDescriptionArea.setLineWrap(true);
        spikeDescriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(spikeDescriptionArea);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(scrollPane, gbc);

        JLabel durationLabel = new JLabel("Sprint Duration:");
        durationLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(durationLabel, gbc);

        JPanel durationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        Integer[] durationNumbers = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14};
        durationNumberComboBox = new JComboBox<>(durationNumbers);
        durationNumberComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        String[] durationUnits = {"Days", "Weeks"};
        durationUnitComboBox = new JComboBox<>(durationUnits);
        durationUnitComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        durationPanel.add(durationNumberComboBox);
        durationPanel.add(durationUnitComboBox);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(durationPanel, gbc);

        JLabel statusLabel = new JLabel("Spike Status:");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(statusLabel, gbc);

        String[] statuses = {"New", "In Progress", "Completed"};
        statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(statusComboBox, gbc);

        // Add UI for linking user stories
        JLabel userStoryLabel = new JLabel("Link User Stories:");
        userStoryLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(userStoryLabel, gbc);

        userStoryList = new JList<>(new DefaultListModel<>());
        refreshUserStoryList(); // Populate the list with user stories
        userStoryList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane userStoryScrollPane = new JScrollPane(userStoryList);
        userStoryScrollPane.setPreferredSize(new Dimension(200, 100));
        gbc.gridx = 1; gbc.gridy = 4;
        panel.add(userStoryScrollPane, gbc);

        // Add UI for selecting blockers - CHANGED TO DROPDOWN
        JLabel blockerLabel = new JLabel("Add Blocker:");
        blockerLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(blockerLabel, gbc);

        // Initialize the blocker combo box with available blockers
        blockerComboBox = new JComboBox<>();
        refreshBlockerComboBox(); // New method to populate dropdown
        blockerComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 5;
        panel.add(blockerComboBox, gbc);

        JButton createSpikeButton = new JButton("Create Spike");
        createSpikeButton.setFont(new Font("Arial", Font.PLAIN, 14));
        createSpikeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String spikeName = spikeNameField.getText();
                String spikeDescription = spikeDescriptionArea.getText();
                Integer duration = (Integer) durationNumberComboBox.getSelectedItem();
                String unit = (String) durationUnitComboBox.getSelectedItem();
                String status = (String) statusComboBox.getSelectedItem();

                if (unit.equals("Weeks") && duration > 2) {
                    JOptionPane.showMessageDialog(SpikeCreationPane.this,
                            "Sprint duration cannot exceed 2 weeks",
                            "Invalid Duration", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (unit.equals("Days") && duration > 14) {
                    JOptionPane.showMessageDialog(SpikeCreationPane.this,
                            "Sprint duration cannot exceed 14 days (2 weeks)",
                            "Invalid Duration", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Spike newSpike = new Spike(spikeName, spikeDescription, duration, unit, status);

                // Store linked user stories
                List<UserStory> selectedUserStories = userStoryList.getSelectedValuesList();
                if (!selectedUserStories.isEmpty()) {
                    spikeUserStoriesMap.put(newSpike, new ArrayList<>(selectedUserStories));
                }

                // Store selected blocker
                if (blockerComboBox.getSelectedItem() != null) {
                    String selectedBlockerId = (String) blockerComboBox.getSelectedItem();
                    if (selectedBlockerId != null && !selectedBlockerId.isEmpty()) {
                        List<String> blockers = new ArrayList<>();
                        blockers.add(selectedBlockerId);
                        spikeBlockersMap.put(newSpike, blockers);
                    }
                }

                spikeList.add(newSpike);
                SpikeDashboardPane.trackSpike(newSpike);

                // Enhanced confirmation message
                StringBuilder confirmationMessage = new StringBuilder("Spike Created Successfully!\n" + newSpike.toString());
                if (spikeUserStoriesMap.containsKey(newSpike)) {
                    confirmationMessage.append("\nLinked User Stories: ").append(spikeUserStoriesMap.get(newSpike));
                }
                if (spikeBlockersMap.containsKey(newSpike)) {
                    confirmationMessage.append("\nBlockers: ").append(spikeBlockersMap.get(newSpike));
                }
                JOptionPane.showMessageDialog(SpikeCreationPane.this,
                        confirmationMessage.toString(),
                        "Spike Created", JOptionPane.INFORMATION_MESSAGE);

                // Clear inputs
                spikeNameField.setText("");
                spikeDescriptionArea.setText("");
                durationNumberComboBox.setSelectedIndex(0);
                durationUnitComboBox.setSelectedIndex(0);
                statusComboBox.setSelectedIndex(0);
                userStoryList.clearSelection();
                blockerComboBox.setSelectedIndex(-1); // Clear selection
                refreshBlockerComboBox(); // Refresh the blocker list
                refreshUserStoryList();
            }
        });

        gbc.gridx = 1; gbc.gridy = 6;
        panel.add(createSpikeButton, gbc);

        add(panel);
    }

    // Helper method to refresh the user story list
    public void refreshUserStoryList() {
        DefaultListModel<UserStory> model = (DefaultListModel<UserStory>) userStoryList.getModel();
        model.clear();
        for (UserStory us : UserStoryStore.getInstance().getUserStories()) {
            model.addElement(us);
        }
    }
    
    // New helper method to refresh the blocker dropdown
    public void refreshBlockerComboBox() {
        blockerComboBox.removeAllItems();
        
        // Get the list of blockers from BlockerListPane
        List<BlockerTask> blockers = BlockerListPane.getBlockers();
        
        // Add each blocker ID to the dropdown
        for (BlockerTask blocker : blockers) {
            blockerComboBox.addItem(blocker.getId());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SpikeCreationPane().setVisible(true));
    }
}