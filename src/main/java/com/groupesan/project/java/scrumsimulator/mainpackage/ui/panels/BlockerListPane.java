package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.BlockerTask;
import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;

public class BlockerListPane extends JFrame {
    private static final Color BEIGE_COLOR = new Color(245, 245, 220);
    private Player player;
    private DefaultTableModel tableModel;
    private JTable blockerTable;
    private static List<BlockerTask> blockers = new ArrayList<>();

    public BlockerListPane(Player player) {
        this.player = player;
        initComponents();
    }

    private void initComponents() {
        setTitle("Blocker List");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BEIGE_COLOR);
        
        // Create the table model with column names
        String[] columnNames = {"Blocker ID", "Title", "Description", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make cells non-editable
            }
        };
        
        // Create the table and scroll pane
        blockerTable = new JTable(tableModel);
        blockerTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        blockerTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        blockerTable.getColumnModel().getColumn(2).setPreferredWidth(400);
        blockerTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        
        // Add double-click listener to open the edit form
        blockerTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = blockerTable.getSelectedRow();
                    if (selectedRow != -1) {
                        BlockerTask selectedBlocker = blockers.get(selectedRow);
                        BlockerEditForm editForm = new BlockerEditForm(BlockerListPane.this, BlockerListPane.this, selectedBlocker, selectedRow);
                        editForm.setVisible(true);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(blockerTable);
        
        // Create the header panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(BEIGE_COLOR);
        JLabel titleLabel = new JLabel("Project Blockers");
        titleLabel.setFont(titleLabel.getFont().deriveFont(16.0f));
        headerPanel.add(titleLabel);
        
        // Create the button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BEIGE_COLOR);
        JButton addButton = new JButton("Add Blocker");
        
        // Update the action listener to check for Scrum Master role
        addButton.addActionListener(e -> {
            if (player.getRole().getName().equalsIgnoreCase("Developer")) {
                AddBlockerForm addBlockerForm = new AddBlockerForm(this, this);
                addBlockerForm.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Only Developer can add blockers",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
        
        buttonPanel.add(addButton);
        
        // Add all components to the frame
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Load any existing blockers
        loadBlockers();
    }
    
    private void loadBlockers() {
        // Clear the table
        tableModel.setRowCount(0);
        
        // Add all blockers to the table
        for (BlockerTask blocker : blockers) {
            Object[] row = {
                blocker.getId(),
                blocker.getTitle(),
                blocker.getDescription(),
                blocker.getStatus()
            };
            tableModel.addRow(row);
        }
    }
    
    // Method to add a blocker to the list
    public void addBlocker(BlockerTask blocker) {
        blockers.add(blocker);
        loadBlockers();
    }
    
    // Method to update a blocker in the list
    public void updateBlocker(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < blockers.size()) {
            BlockerTask blocker = blockers.get(rowIndex);
            tableModel.setValueAt(blocker.getId(), rowIndex, 0);
            tableModel.setValueAt(blocker.getTitle(), rowIndex, 1);
            tableModel.setValueAt(blocker.getDescription(), rowIndex, 2);
            tableModel.setValueAt(blocker.getStatus(), rowIndex, 3);
        }
    }
    
    // Static getter for the blockers list
    public static List<BlockerTask> getBlockers() {
        return blockers;
    }
    
    // Getter for the player
    public Player getPlayer() {
        return player;
    }
}