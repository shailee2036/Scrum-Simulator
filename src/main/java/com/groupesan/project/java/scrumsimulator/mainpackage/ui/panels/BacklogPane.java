package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.groupesan.project.java.scrumsimulator.mainpackage.impl.BacklogUserStoryStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;
import com.groupesan.project.java.scrumsimulator.mainpackage.utils.CustomConstraints;


public class BacklogPane extends JFrame {
    private DefaultTableModel tableModel;
    private static BacklogPane instance;
    private List<UserStory> backlogItems = new ArrayList<>();
    
    public static BacklogPane getInstance() {
        if (instance == null) {
            instance = new BacklogPane();
        }
        return instance;
    }
    
    public BacklogPane() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setTitle("Product Backlog");
        setSize(800, 600);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Create a table model for backlog items
        String[] columnNames = {"ID", "Name", "Description", "Story Points"};

        tableModel = new DefaultTableModel(columnNames, 0);
        
        // Load data from BacklogUserStoryStore instead of UserStoryStore
        loadUserStoriesFromBacklogStore();
        
        JTable backlogTable = new JTable(tableModel);

        // Add this code to enable sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        backlogTable.setRowSorter(sorter);
                
        // Optional: Set initial sorting by first column (ID)
        List<RowSorter.SortKey> sortKeys = new ArrayList<>();
        sortKeys.add(new RowSorter.SortKey(0, SortOrder.ASCENDING));
        sorter.setSortKeys(sortKeys);

        JScrollPane scrollPane = new JScrollPane(backlogTable);
        
        mainPanel.add(scrollPane, 
            new CustomConstraints(0, 0, GridBagConstraints.CENTER, 1.0, 1.0, GridBagConstraints.BOTH));
        
        // Add buttons panel
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        //JButton addButton = new JButton("Add Item");
       // JButton editButton = new JButton("Edit Item");
        JButton deleteButton = new JButton("Delete Item");
        
        // addButton.addActionListener(new ActionListener() {
        //     @Override
        //     public void actionPerformed(ActionEvent e) {
        //         // Open dialog to add new item
        //     }
        // });
        
        // editButton.addActionListener(new ActionListener() {
        //     @Override
        //     public void actionPerformed(ActionEvent e) {
        //         int selectedRow = backlogTable.getSelectedRow();
        //         if (selectedRow >= 0) {
        //             // Open edit dialog for selected item
        //         }
        //     }
        // });
        
        deleteButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Simple permission check through dialog
int confirm = JOptionPane.showConfirmDialog(
    BacklogPane.this,
    "This operation requires Product Owner permissions.\nAre you the Product Owner?",
    "Permission Check",
    JOptionPane.YES_NO_OPTION
);

if (confirm != JOptionPane.YES_OPTION) {
    JOptionPane.showMessageDialog(BacklogPane.this,
        "Only the Product Owner can delete items from the backlog.",
        "Permission Denied",
        JOptionPane.WARNING_MESSAGE);
    return; // Exit the method early
}
            int[] selectedRows = backlogTable.getSelectedRows(); // Get selected rows
            if (selectedRows.length > 0) {
                // Sort in descending order to avoid index shifting issues
                Arrays.sort(selectedRows);
                for (int i = selectedRows.length - 1; i >= 0; i--) {
                    int modelRow = backlogTable.convertRowIndexToModel(selectedRows[i]);
                    // Get the user story before removing from table model
                    if (modelRow < backlogItems.size()) {
                        // Also remove from BacklogUserStoryStore
                        UserStory storyToRemove = backlogItems.get(modelRow);
                        BacklogUserStoryStore.getInstance().removeUserStory(storyToRemove);
                        backlogItems.remove(modelRow);
                    }
                    tableModel.removeRow(modelRow);
                }

                // Show confirmation message
                JOptionPane.showMessageDialog(backlogTable,
                    "The selected user stories have been successfully removed from the backlog.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(backlogTable,
                    "Please select at least one user story to remove from the backlog.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    });

        
        // buttonPanel.add(addButton, 
        //     new CustomConstraints(0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL));
        // buttonPanel.add(editButton, 
        //     new CustomConstraints(1, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL));
        buttonPanel.add(deleteButton, 
            new CustomConstraints(2, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL));
            
        mainPanel.add(buttonPanel, 
            new CustomConstraints(0, 1, GridBagConstraints.CENTER, 1.0, 0.1, GridBagConstraints.HORIZONTAL));
        
        add(mainPanel);
    }
    
    // Modified method to load user stories from BacklogUserStoryStore
    private void loadUserStoriesFromBacklogStore() {
        List<UserStory> userStories = BacklogUserStoryStore.getInstance().getBacklogUserStories();
        backlogItems.addAll(userStories);
        
        for (UserStory userStory : userStories) {
            tableModel.addRow(new Object[]{
                userStory.getId(),
                userStory.getName(),
                userStory.getDescription(),
                String.valueOf(userStory.getPointValue())
            });
        }
    }
    
    public void addUserStories(List<UserStory> stories) {
        for (UserStory story : stories) {
            // Check if story is already in backlog
            boolean alreadyExists = false;
            for (UserStory existingStory : backlogItems) {
                if (existingStory.getId().equals(story.getId())) {
                    alreadyExists = true;
                    break;
                }
            }
            
            if (!alreadyExists) {
                backlogItems.add(story);
                // Also add to BacklogUserStoryStore to ensure consistency
                BacklogUserStoryStore.getInstance().addUserStory(story);
                
                tableModel.addRow(new Object[]{
                    story.getId(),
                    story.getName(),
                    story.getDescription(),
                    String.valueOf(story.getPointValue())
                });
            }
        }
    }
}