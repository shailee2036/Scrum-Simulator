package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.BlockerTask;
import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;

public class BlockerEditForm extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final Color BEIGE_COLOR = new Color(245, 245, 220);
    
    private final JTextField idField;
    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JTextArea solutionArea; // New field for solution
    private final JRadioButton unresolvedRadio;
    private final JRadioButton resolvedRadio;
    private final JButton saveButton;
    private final JButton cancelButton;
    
    private final BlockerListPane parentPane;
    private final BlockerTask blockerTask;
    private final int selectedRow;
    private boolean isSaved = false;
    private final Player player;
    
    public BlockerEditForm(JFrame parent, BlockerListPane parentPane, BlockerTask blockerTask, int selectedRow) {
        super(parent, "Edit Blocker", true);
        this.parentPane = parentPane;
        this.blockerTask = blockerTask;
        this.selectedRow = selectedRow;
        
        // Get the player from the parent pane
        Player tempPlayer = null;
        if (parentPane != null) {
            tempPlayer = parentPane.getPlayer();
        }
        this.player = tempPlayer;
        
        // Initialize components first to avoid null fields
        idField = new JTextField(10);
        titleField = new JTextField(20);
        descriptionArea = new JTextArea(5, 20);
        solutionArea = new JTextArea(5, 20); // Initialize solution area
        unresolvedRadio = new JRadioButton("Unresolved");
        resolvedRadio = new JRadioButton("Resolved");
        saveButton = new JButton("Save Changes");
        cancelButton = new JButton("Cancel");
        
        initComponents();
        populateFields();
        configureFieldAccess();
    }
    
    private void initComponents() {
        setSize(500, 400);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(BEIGE_COLOR);
        
        // Create the form panel with GridBagLayout for better control
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BEIGE_COLOR);
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Blocker ID
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Blocker ID:"), gbc);
        
        idField.setEditable(false); // Make ID field read-only
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(idField, gbc);
        
        // Title
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Title:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Description:"), gbc);
        
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(descriptionArea, gbc);
        
        // Solution - new field
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Solution:"), gbc);
        
        solutionArea.setLineWrap(true);
        solutionArea.setWrapStyleWord(true);
        solutionArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(solutionArea, gbc);
        
        // Status
        gbc.gridx = 0;
        gbc.gridy = 4; // Moved down to accommodate Solution field
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Status:"), gbc);
        
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioPanel.setBackground(BEIGE_COLOR);
        
        unresolvedRadio.setBackground(BEIGE_COLOR);
        resolvedRadio.setBackground(BEIGE_COLOR);
        
        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(unresolvedRadio);
        statusGroup.add(resolvedRadio);
        
        radioPanel.add(unresolvedRadio);
        radioPanel.add(resolvedRadio);
        
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(radioPanel, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BEIGE_COLOR);
        
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveBlocker();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        // Add components to the main layout
        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void configureFieldAccess() {
        if (player != null) {
            String roleName = player.getRole().getName();
            
            // ID field is always read-only
            idField.setEditable(false);
            
            if ("Scrum Master".equalsIgnoreCase(roleName)) {
                // Scrum Master can only edit status
                titleField.setEditable(false);
                descriptionArea.setEditable(false);
                solutionArea.setEditable(false); // Scrum Master can't edit solution
                unresolvedRadio.setEnabled(true);
                resolvedRadio.setEnabled(true);
            } else if ("Developer".equalsIgnoreCase(roleName)) {
                // Developer can edit title and description but not status
                titleField.setEditable(true);
                descriptionArea.setEditable(true);
                solutionArea.setEditable(true); // Developer can edit solution
                unresolvedRadio.setEnabled(false);
                resolvedRadio.setEnabled(false);
            } else {
                // Other roles can't edit anything
                titleField.setEditable(false);
                descriptionArea.setEditable(false);
                solutionArea.setEditable(false); // Other roles can't edit solution
                unresolvedRadio.setEnabled(false);
                resolvedRadio.setEnabled(false);
            }
        }
    }
    
    private void populateFields() {
        if (blockerTask != null) {
            idField.setText(blockerTask.getId());
            titleField.setText(blockerTask.getTitle());
            descriptionArea.setText(blockerTask.getDescription());
            solutionArea.setText(blockerTask.getSolution()); // Set the solution text
            
            String status = blockerTask.getStatus();
            unresolvedRadio.setSelected("Unresolved".equals(status));
            resolvedRadio.setSelected(!"Unresolved".equals(status));
        }
    }
    
    private void saveBlocker() {
        // Update the fields based on user role
        if (player != null && blockerTask != null) {
            String roleName = player.getRole().getName();
            
            if ("Scrum Master".equalsIgnoreCase(roleName)) {
                // Scrum Master can only update status
                String status = unresolvedRadio.isSelected() ? "Unresolved" : "Resolved";
                blockerTask.setStatus(status);
            } else if ("Developer".equalsIgnoreCase(roleName)) {
                // Developer can update title, description and solution
                blockerTask.setTitle(titleField.getText());
                blockerTask.setDescription(descriptionArea.getText());
                blockerTask.setSolution(solutionArea.getText()); // Save the solution
            }
        }
        
        // Notify the parent pane to update the table
        if (parentPane != null) {
            parentPane.updateBlocker(selectedRow);
        }
        
        isSaved = true;
        dispose();
    }
    
    public boolean isSaved() {
        return isSaved;
    }
}