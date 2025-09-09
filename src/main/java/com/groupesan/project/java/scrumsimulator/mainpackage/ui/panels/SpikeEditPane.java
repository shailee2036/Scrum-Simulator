package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStoryStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.core.BlockerTask;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class SpikeEditPane extends JFrame {

    private JTextField spikeNameField;
    private JTextArea spikeDescriptionArea;
    private JComboBox<Integer> durationNumberComboBox;
    private JComboBox<String> durationUnitComboBox;
    private JComboBox<String> statusComboBox;
    private JList<UserStory> userStoryList;
    private JComboBox<String> blockerComboBox;
    
    private Spike originalSpike;

    public SpikeEditPane(Spike spike) {
        this.originalSpike = spike;
        
        setTitle("Edit Spike");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Name field
        JLabel spikeNameLabel = new JLabel("Spike Name:");
        spikeNameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(spikeNameLabel, gbc);

        spikeNameField = new JTextField(20);
        spikeNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        spikeNameField.setText(spike.getName());
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(spikeNameField, gbc);

        // Description area
        JLabel spikeDescriptionLabel = new JLabel("Spike Description:");
        spikeDescriptionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(spikeDescriptionLabel, gbc);

        spikeDescriptionArea = new JTextArea(5, 20);
        spikeDescriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        spikeDescriptionArea.setLineWrap(true);
        spikeDescriptionArea.setWrapStyleWord(true);
        spikeDescriptionArea.setText(spike.getDescription());
        JScrollPane scrollPane = new JScrollPane(spikeDescriptionArea);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(scrollPane, gbc);

        // Duration combo boxes
        JLabel durationLabel = new JLabel("Sprint Duration:");
        durationLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(durationLabel, gbc);

        JPanel durationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        Integer[] durationNumbers = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14};
        durationNumberComboBox = new JComboBox<>(durationNumbers);
        durationNumberComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        durationNumberComboBox.setSelectedItem(spike.getDuration());
        
        String[] durationUnits = {"Days", "Weeks"};
        durationUnitComboBox = new JComboBox<>(durationUnits);
        durationUnitComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        durationUnitComboBox.setSelectedItem(spike.getUnit());
        
        durationPanel.add(durationNumberComboBox);
        durationPanel.add(durationUnitComboBox);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(durationPanel, gbc);

        // Status combo box
        JLabel statusLabel = new JLabel("Spike Status:");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(statusLabel, gbc);

        String[] statuses = {"New", "In Progress", "Completed"};
        statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        statusComboBox.setSelectedItem(spike.getStatus());
        gbc.gridx = 1; gbc.gridy = 3;
        panel.add(statusComboBox, gbc);

        // User Story list
        JLabel userStoryLabel = new JLabel("Link User Stories:");
        userStoryLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(userStoryLabel, gbc);

        userStoryList = new JList<>(new DefaultListModel<>());
        refreshUserStoryList();
        
        // Preselect the linked user stories
        List<UserStory> linkedStories = SpikeCreationPane.spikeUserStoriesMap.get(spike);
        if (linkedStories != null && !linkedStories.isEmpty()) {
            List<Integer> selectedIndices = new ArrayList<>();
            DefaultListModel<UserStory> model = (DefaultListModel<UserStory>) userStoryList.getModel();
            
            for (int i = 0; i < model.getSize(); i++) {
                UserStory us = model.getElementAt(i);
                if (linkedStories.contains(us)) {
                    selectedIndices.add(i);
                }
            }
            
            int[] indices = selectedIndices.stream().mapToInt(i -> i).toArray();
            userStoryList.setSelectedIndices(indices);
        }
        
        userStoryList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane userStoryScrollPane = new JScrollPane(userStoryList);
        userStoryScrollPane.setPreferredSize(new Dimension(200, 100));
        gbc.gridx = 1; gbc.gridy = 4;
        panel.add(userStoryScrollPane, gbc);

        // Blocker combo box
        JLabel blockerLabel = new JLabel("Add Blocker:");
        blockerLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(blockerLabel, gbc);

        blockerComboBox = new JComboBox<>();
        refreshBlockerComboBox();
        
        // Preselect the linked blocker
        List<String> linkedBlockers = SpikeCreationPane.spikeBlockersMap.get(spike);
        if (linkedBlockers != null && !linkedBlockers.isEmpty()) {
            blockerComboBox.setSelectedItem(linkedBlockers.get(0));
        }
        
        blockerComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 5;
        panel.add(blockerComboBox, gbc);

        // Save button
        JButton saveButton = new JButton("Save Changes");
        saveButton.setFont(new Font("Arial", Font.PLAIN, 14));
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveChanges();
            }
        });
        gbc.gridx = 1; gbc.gridy = 6;
        panel.add(saveButton, gbc);

        add(panel);
    }
    
    private void saveChanges() {
        String spikeName = spikeNameField.getText();
        String spikeDescription = spikeDescriptionArea.getText();
        Integer duration = (Integer) durationNumberComboBox.getSelectedItem();
        String unit = (String) durationUnitComboBox.getSelectedItem();
        String status = (String) statusComboBox.getSelectedItem();

        // Validate duration
        if (unit.equals("Weeks") && duration > 2) {
            JOptionPane.showMessageDialog(this,
                    "Sprint duration cannot exceed 2 weeks",
                    "Invalid Duration", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (unit.equals("Days") && duration > 14) {
            JOptionPane.showMessageDialog(this,
                    "Sprint duration cannot exceed 14 days (2 weeks)",
                    "Invalid Duration", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create a new Spike with updated values
        Spike updatedSpike = new Spike(spikeName, spikeDescription, duration, unit, status);
        
        // Update the spike in the trackedSpikes list
        int index = SpikeDashboardPane.getTrackedSpikes().indexOf(originalSpike);
        if (index >= 0) {
            SpikeDashboardPane.getTrackedSpikes().set(index, updatedSpike);
        }
        
        // Update the user stories map
        List<UserStory> selectedUserStories = userStoryList.getSelectedValuesList();
        if (!selectedUserStories.isEmpty()) {
            // Remove old mapping and add new one
            SpikeCreationPane.spikeUserStoriesMap.remove(originalSpike);
            SpikeCreationPane.spikeUserStoriesMap.put(updatedSpike, new ArrayList<>(selectedUserStories));
        } else {
            // Remove the mapping if no stories are selected
            SpikeCreationPane.spikeUserStoriesMap.remove(originalSpike);
        }
        
        // Update the blockers map
        if (blockerComboBox.getSelectedItem() != null) {
            String selectedBlockerId = (String) blockerComboBox.getSelectedItem();
            if (selectedBlockerId != null && !selectedBlockerId.isEmpty()) {
                // Remove old mapping and add new one
                SpikeCreationPane.spikeBlockersMap.remove(originalSpike);
                List<String> blockers = new ArrayList<>();
                blockers.add(selectedBlockerId);
                SpikeCreationPane.spikeBlockersMap.put(updatedSpike, blockers);
            }
        } else {
            // Remove the mapping if no blocker is selected
            SpikeCreationPane.spikeBlockersMap.remove(originalSpike);
        }
        
        // Refresh the dashboard
        SpikeDashboardPane.getInstance().refreshTable();
        
        // Show confirmation message
        JOptionPane.showMessageDialog(this,
                "Spike updated successfully!",
                "Update Successful", JOptionPane.INFORMATION_MESSAGE);
                
        // Close this window
        dispose();
    }
    
    // Helper method to refresh the user story list - copied from SpikeCreationPane
    public void refreshUserStoryList() {
        DefaultListModel<UserStory> model = (DefaultListModel<UserStory>) userStoryList.getModel();
        model.clear();
        for (UserStory us : UserStoryStore.getInstance().getUserStories()) {
            model.addElement(us);
        }
    }
    
    // Helper method to refresh the blocker dropdown - copied from SpikeCreationPane
    public void refreshBlockerComboBox() {
        blockerComboBox.removeAllItems();
        
        // Get the list of blockers from BlockerListPane
        List<BlockerTask> blockers = BlockerListPane.getBlockers();
        
        // Add each blocker ID to the dropdown
        for (BlockerTask blocker : blockers) {
            blockerComboBox.addItem(blocker.getId());
        }
    }
}