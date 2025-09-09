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

public class AddBlockerForm extends JDialog {
    private static final Color BEIGE_COLOR = new Color(245, 245, 220);
    
    private JTextField idField;
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JRadioButton unresolvedRadio;
    private JRadioButton resolvedRadio;
    private JButton saveButton;
    private JButton cancelButton;
    
    private BlockerListPane parentPane;
    private boolean isSaved = false;
    
    public AddBlockerForm(JFrame parent, BlockerListPane parentPane) {
        super(parent, "Add Blocker", true);
        this.parentPane = parentPane;
        initComponents();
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
        
        idField = new JTextField(10);
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(idField, gbc);
        
        // Title
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Title:"), gbc);
        
        titleField = new JTextField(20);
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Description:"), gbc);
        
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(descriptionArea, gbc);
        
        // Status
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Status:"), gbc);
        
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioPanel.setBackground(BEIGE_COLOR);
        
        unresolvedRadio = new JRadioButton("Unresolved");
        resolvedRadio = new JRadioButton("Resolved");
        unresolvedRadio.setBackground(BEIGE_COLOR);
        resolvedRadio.setBackground(BEIGE_COLOR);
        
        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(unresolvedRadio);
        statusGroup.add(resolvedRadio);
        unresolvedRadio.setSelected(true); // Default to unresolved
        
        radioPanel.add(unresolvedRadio);
        radioPanel.add(resolvedRadio);
        
        gbc.gridx = 1;
        gbc.weightx = 0.8;
        formPanel.add(radioPanel, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BEIGE_COLOR);
        
        saveButton = new JButton("Save Changes");
        cancelButton = new JButton("Cancel");
        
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
    
    private void saveBlocker() {
        if (idField.getText().isEmpty() || titleField.getText().isEmpty()) {
            // Simple validation - you might want to add more comprehensive validation
            return;
        }
        
        String id = idField.getText();
        String title = titleField.getText();
        String description = descriptionArea.getText();
        String status = unresolvedRadio.isSelected() ? "Unresolved" : "Resolved";
        
        BlockerTask newBlocker = new BlockerTask(id, title, description, status);
        parentPane.addBlocker(newBlocker);
        
        isSaved = true;
        dispose();
    }
    
    public boolean isSaved() {
        return isSaved;
    }
}