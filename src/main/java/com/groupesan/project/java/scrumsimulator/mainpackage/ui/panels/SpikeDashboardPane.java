package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class SpikeDashboardPane extends JFrame {
    private static List<Spike> trackedSpikes = new ArrayList<>();
    private JTable spikeTable;
    private DefaultTableModel tableModel;
    private static SpikeDashboardPane instance;

    public static SpikeDashboardPane getInstance() {
        if (instance == null) {
            instance = new SpikeDashboardPane();
        }
        return instance;
    }

    private SpikeDashboardPane() {
        setTitle("Spike Tracking Dashboard");
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columnNames = {
            "Spike Name",
            "Description",
            "Duration",
            "Tracking Status",
            "Linked User Stories",
            "Linked Blockers"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        spikeTable = new JTable(tableModel);
        spikeTable.setRowHeight(30);
        spikeTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        spikeTable.setFont(new Font("Arial", Font.PLAIN, 12));

        // Adjust column widths
        spikeTable.getColumnModel().getColumn(0).setPreferredWidth(150); // Spike Name
        spikeTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Description
        spikeTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Duration
        spikeTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Tracking Status
        spikeTable.getColumnModel().getColumn(4).setPreferredWidth(200); // Linked User Stories
        spikeTable.getColumnModel().getColumn(5).setPreferredWidth(200); // Linked Blockers

        JScrollPane scrollPane = new JScrollPane(spikeTable);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        actionPanel.add(refreshButton);

        String[] statusOptions = {"All", "Active", "Completed", "Pending"};
        JComboBox<String> statusFilter = new JComboBox<>(statusOptions);
        statusFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filterSpikes((String) statusFilter.getSelectedItem());
            }
        });
        actionPanel.add(statusFilter);

        JButton addSpikeButton = new JButton("Create New Spike");
        addSpikeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SpikeCreationPane spikeCreationPane = new SpikeCreationPane();
                spikeCreationPane.setVisible(true);
            }
        });
        actionPanel.add(addSpikeButton);

        JButton editSpikeButton = new JButton("Edit Spike");
        editSpikeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = spikeTable.getSelectedRow();
                if (selectedRow >= 0) {
                    // Get the spike from the tracked spikes list
                    Spike selectedSpike = trackedSpikes.get(selectedRow);
                    SpikeEditPane spikeEditPane = new SpikeEditPane(selectedSpike);
                    spikeEditPane.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(SpikeDashboardPane.this,
                            "Please select a spike to edit.",
                            "No Selection", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        actionPanel.add(editSpikeButton);

        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public static void addSpike(Spike spike) {
        trackedSpikes.add(spike);
    }

    public static void trackSpike(Spike spike) {
        trackedSpikes.add(spike);
        // Refresh the dashboard if it's already open
        if (instance != null) {
            instance.refreshTable();
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (Spike spike : trackedSpikes) {
            List<UserStory> linkedUserStories = SpikeCreationPane.spikeUserStoriesMap.getOrDefault(spike, new ArrayList<>());
            List<String> linkedBlockers = SpikeCreationPane.spikeBlockersMap.getOrDefault(spike, new ArrayList<>());

            String userStories = linkedUserStories.isEmpty() ? "None" : 
                String.join(", ", linkedUserStories.stream().map(UserStory::toString).toList());
            String blockers = linkedBlockers.isEmpty() ? "None" : String.join(", ", linkedBlockers);

            tableModel.addRow(new Object[]{
                spike.getName(),
                spike.getDescription(),
                spike.getDuration() + " " + spike.getUnit(),
                determineTrackingStatus(spike),
                userStories,
                blockers
            });
        }
    }

    private String determineTrackingStatus(Spike spike) {
        // Check if the Spike has a status and use it
        if (spike.getStatus() != null && !spike.getStatus().isEmpty()) {
            return spike.getStatus();
        }
        
        // Fall back to the original logic if the spike status is not available
        if (spike.getDuration() <= 3) {
            return "Completed";
        } else if (spike.getDuration() > 3 && spike.getDuration() <= 7) {
            return "Active";
        } else {
            return "Pending";
        }
    }

    private void filterSpikes(String status) {
        tableModel.setRowCount(0);
        for (Spike spike : trackedSpikes) {
            String spikeStatus = determineTrackingStatus(spike);
            if (status.equals("All") || status.equalsIgnoreCase(spikeStatus)) {
                List<UserStory> linkedUserStories = SpikeCreationPane.spikeUserStoriesMap.getOrDefault(spike, new ArrayList<>());
                List<String> linkedBlockers = SpikeCreationPane.spikeBlockersMap.getOrDefault(spike, new ArrayList<>());

                String userStories = linkedUserStories.isEmpty() ? "None" : 
                    String.join(", ", linkedUserStories.stream().map(UserStory::toString).toList());
                String blockers = linkedBlockers.isEmpty() ? "None" : String.join(", ", linkedBlockers);

                tableModel.addRow(new Object[]{
                    spike.getName(),
                    spike.getDescription(),
                    spike.getDuration() + " " + spike.getUnit(),
                    spikeStatus,
                    userStories,
                    blockers
                });
            }
        }
    }

    public static List<Spike> getTrackedSpikes() {
        return trackedSpikes;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                SpikeDashboardPane dashboard = SpikeDashboardPane.getInstance();
                dashboard.setVisible(true);
            }
        });
    }
}