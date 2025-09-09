package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.Sprint;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.SprintStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.ui.widgets.BaseComponent;
import com.groupesan.project.java.scrumsimulator.mainpackage.utils.CustomConstraints;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SprintHistoryPane extends JFrame implements BaseComponent {
    private List<Sprint> completedSprints = new ArrayList<>();
    private JTable sprintHistoryTable;
    private DefaultTableModel tableModel;
    private Player currentPlayer;

    public SprintHistoryPane(Player player) {
        this.currentPlayer = player;
        this.init();
    }

    public void init() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setTitle("Sprint History");
        setSize(800, 500);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Get only completed sprints (with status "done")
        completedSprints = SprintStore.getInstance().getSprints().stream()
                .filter(sprint -> "done".equalsIgnoreCase(sprint.getStatus()))
                .collect(Collectors.toList());

        // Define columns for the history view (removed Completion Date)
        String[] columnNames = {"#", "Name", "Description", "Length (Days)", "Status", "Velocity"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sprintHistoryTable = new JTable(tableModel);
        sprintHistoryTable.setRowHeight(30);
        sprintHistoryTable.setShowGrid(true);
        sprintHistoryTable.setGridColor(Color.LIGHT_GRAY);
        sprintHistoryTable.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        // Configure column widths
        TableColumnModel columnModel = sprintHistoryTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(50);     // #
        columnModel.getColumn(1).setPreferredWidth(150);    // Name
        columnModel.getColumn(2).setPreferredWidth(300);    // Description
        columnModel.getColumn(3).setPreferredWidth(120);    // Length
        columnModel.getColumn(4).setPreferredWidth(100);    // Status
        columnModel.getColumn(5).setPreferredWidth(100);    // Velocity

        // Center-align specific columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        sprintHistoryTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        sprintHistoryTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        sprintHistoryTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        sprintHistoryTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        // Style the header
        JTableHeader header = sprintHistoryTable.getTableHeader();
        header.setFont(new Font("Dialog", Font.BOLD, 12));
        header.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        refreshSprintHistoryList();

        // Add table to a scroll pane
        JScrollPane scrollPane = new JScrollPane(sprintHistoryTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Add summary panel at the bottom
        JPanel summaryPanel = createSummaryPanel();
        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
        
        // Add restore button
        addRestoreButton(mainPanel);

        add(mainPanel);
        
        // Center the window on the screen
        setLocationRelativeTo(null);
    }
    
    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Sprint History Summary"));
        
        int totalSprints = completedSprints.size();
        double avgLength = completedSprints.stream()
                .mapToInt(Sprint::getLength)
                .average()
                .orElse(0.0);
                
        // In a real application, you would calculate these values from actual data
        double avgVelocity = 75.5; // Placeholder - would be calculated from actual sprint data
        
        panel.add(new JLabel("Total Completed Sprints: " + totalSprints));
        panel.add(new JLabel("Average Sprint Length: " + String.format("%.1f days", avgLength)));
        panel.add(new JLabel("Average Velocity: " + String.format("%.1f points", avgVelocity)));
        
        return panel;
    }
    
    private void refreshSprintHistoryList() {
        tableModel.setRowCount(0);

        for (Sprint sprint : completedSprints) {
            // In a real application, velocity would come from the Sprint object
            // Here we're adding mock data for demonstration
            int velocity = 70 + (sprint.getId() * 5) % 30; // Mock velocity between 70-100
            
            Object[] rowData = {
                sprint.getId(),
                sprint.getName(),
                sprint.getDescription(),
                sprint.getLength(),
                sprint.getStatus(),
                velocity
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void addRestoreButton(JPanel mainPanel) {
        // Create a panel for buttons at the bottom
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        // Create restore button
        JButton restoreButton = new JButton("Restore");
        restoreButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = sprintHistoryTable.getSelectedRow();
                if (selectedRow >= 0) {
                    // Get the selected sprint
                    Sprint selectedSprint = completedSprints.get(selectedRow);
                    
                    // Check if user is Scrum Master
                    if (!currentPlayer.getRole().getName().equalsIgnoreCase("Scrum Master")) {
                        JOptionPane.showMessageDialog(
                            SprintHistoryPane.this,
                            "Only Scrum Masters can restore sprints.",
                            "Permission Denied",
                            JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    // Open edit form
                    EditSprintForm editForm = new EditSprintForm(selectedSprint, currentPlayer);
                    editForm.setVisible(true);
                    
                    // Refresh list when form is closed
                    editForm.addWindowListener(
                        new java.awt.event.WindowAdapter() {
                            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                                if (editForm.wereChangesSaved()) {
                                    // Check if status is still "done" after editing
                                    if (editForm.getSprint().getStatus().equalsIgnoreCase("done")) {
                                        // Display error message when status remains "done"
                                        JOptionPane.showMessageDialog(
                                            SprintHistoryPane.this,
                                            "Unable to restore the selected simulation state. Please choose another or try again later.",
                                            "Restore Failed",
                                            JOptionPane.ERROR_MESSAGE);
                                    } else {
                                        // Status was changed successfully
                                        completedSprints = SprintStore.getInstance().getSprints().stream()
                                            .filter(sprint -> "done".equalsIgnoreCase(sprint.getStatus()))
                                            .collect(Collectors.toList());
                                        refreshSprintHistoryList();
                                        
                                        JOptionPane.showMessageDialog(
                                            SprintHistoryPane.this,
                                            "Sprint updated successfully!",
                                            "Success",
                                            JOptionPane.INFORMATION_MESSAGE);
                                    }
                                }
                            }
                        });
                } else {
                    JOptionPane.showMessageDialog(
                        SprintHistoryPane.this,
                        "Please select a sprint to restore.",
                        "No Selection",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        buttonPanel.add(restoreButton);
        
        // Get the existing summary panel
        Component[] components = mainPanel.getComponents();
        JPanel summaryPanel = null;
        for (Component component : components) {
            if (component instanceof JPanel && 
                    ((JPanel) component).getBorder() != null && 
                    ((JPanel) component).getBorder().toString().contains("Sprint History Summary")) {
                summaryPanel = (JPanel) component;
                break;
            }
        }
        
        // Remove the existing summary panel
        if (summaryPanel != null) {
            mainPanel.remove(summaryPanel);
        }
        
        // Create a new panel to hold both summary and button
        JPanel bottomPanel = new JPanel(new BorderLayout());
        if (summaryPanel != null) {
            bottomPanel.add(summaryPanel, BorderLayout.CENTER);
        }
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Add the combined panel back to main panel
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    }
}