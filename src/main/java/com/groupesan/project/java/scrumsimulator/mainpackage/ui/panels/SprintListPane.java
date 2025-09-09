package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.Sprint;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.SprintFactory;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class SprintListPane extends JFrame implements BaseComponent {
    private List<Sprint> sprints = new ArrayList<>();
    private JTable sprintTable;
    private DefaultTableModel tableModel;
    private Player currentPlayer;  // Added Player object reference

    public SprintListPane(Player player) {  // Updated to accept Player object
        this.currentPlayer = player;
        this.init();
    }

    public void init() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setTitle("Sprints list");
        setSize(600, 400);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        for (Sprint sprint : SprintStore.getInstance().getSprints()) {
            sprints.add(sprint);
        }

        // Added Status column
        String[] columnNames = {"#", "Name", "Description", "Length (Days)", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sprintTable = new JTable(tableModel);
        sprintTable.setRowHeight(30);
        sprintTable.setShowGrid(true);
        sprintTable.setGridColor(Color.LIGHT_GRAY);
        sprintTable.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        TableColumnModel columnModel = sprintTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(50);
        columnModel.getColumn(1).setPreferredWidth(150);
        columnModel.getColumn(2).setPreferredWidth(300);
        columnModel.getColumn(3).setPreferredWidth(100);
        columnModel.getColumn(4).setPreferredWidth(100); // Width for Status column

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        sprintTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        sprintTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        sprintTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer); // Center align Status column

        JTableHeader header = sprintTable.getTableHeader();
        header.setFont(new Font("Dialog", Font.BOLD, 12));
        header.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        sprintTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = sprintTable.rowAtPoint(e.getPoint());
                if (row >= 0 && e.getClickCount() == 2) {
                    openEditForm(row);
                }
            }
        });

        refreshSprintList();

        JScrollPane scrollPane = new JScrollPane(sprintTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton newSprintButton = new JButton("New Sprint");
        newSprintButton.setPreferredSize(new Dimension(0, 40));
        newSprintButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                NewSprintForm form = new NewSprintForm(currentPlayer);  // Pass the Player object
                form.setVisible(true);

                form.addWindowListener(
                        new java.awt.event.WindowAdapter() {
                            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                                Sprint newSprint = form.getSprintObject();
                                if (newSprint != null) {
                                    sprints.add(newSprint);
                                    refreshSprintList();
                                }
                            }
                        });
            }
        });
        mainPanel.add(newSprintButton, BorderLayout.SOUTH);

        add(mainPanel);
    }
    
    private void refreshSprintList() {
        tableModel.setRowCount(0);

        for (Sprint sprint : sprints) {
            Object[] rowData = {
                sprint.getId(),
                sprint.getName(),
                sprint.getDescription(),
                sprint.getLength(),
                sprint.getStatus() != null ? sprint.getStatus() : "new" // Add status column data
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void openEditForm(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < sprints.size()) {
            Sprint sprintToEdit = sprints.get(rowIndex);

            if (sprintToEdit != null) {
                EditSprintForm editForm = new EditSprintForm(sprintToEdit, currentPlayer);  // Pass the currentPlayer
                editForm.setVisible(true);

                editForm.addWindowListener(
                        new java.awt.event.WindowAdapter() {
                            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                                if (editForm.wereChangesSaved()) {
                                    refreshSprintList();
                                    JOptionPane.showMessageDialog(
                                        SprintListPane.this,
                                        "Sprint updated successfully!",
                                        "Success",
                                        JOptionPane.INFORMATION_MESSAGE);
                                }
                            }
                        });
            }
        }
    }
}