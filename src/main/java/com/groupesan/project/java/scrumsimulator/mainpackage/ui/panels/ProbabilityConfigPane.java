package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.ProbabilityRange;
import com.groupesan.project.java.scrumsimulator.mainpackage.state.SimulationStateManager;
import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

public class ProbabilityConfigPane extends JFrame {
    private final SimulationStateManager stateManager;
    private final JSlider blockerMinSlider, blockerMaxSlider;
    private final JSlider solutionMinSlider, solutionMaxSlider;
    private final JLabel blockerRangeLabel, solutionRangeLabel;
    
    public ProbabilityConfigPane(SimulationStateManager stateManager) {
        this.stateManager = stateManager;
        
        // Basic frame setup
        setTitle("Sprint Probability Configuration");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Initialize current values
        ProbabilityRange currentBlockerRange = stateManager.getBlockerProbabilityRange();
        ProbabilityRange currentSolutionRange = stateManager.getSolutionProbabilityRange();
        
        // Create main panel with padding
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Initialize sliders with current values
        blockerMinSlider = new JSlider(0, 100, (int)currentBlockerRange.getMinValue());
        blockerMaxSlider = new JSlider(0, 100, (int)currentBlockerRange.getMaxValue());
        blockerRangeLabel = new JLabel(String.format("%.0f%% - %.0f%%", 
            currentBlockerRange.getMinValue(), currentBlockerRange.getMaxValue()));
            
        solutionMinSlider = new JSlider(0, 100, (int)currentSolutionRange.getMinValue());
        solutionMaxSlider = new JSlider(0, 100, (int)currentSolutionRange.getMaxValue());
        solutionRangeLabel = new JLabel(String.format("%.0f%% - %.0f%%", 
            currentSolutionRange.getMinValue(), currentSolutionRange.getMaxValue()));
        
        // Create panels for each probability range
        JPanel blockerPanel = createRangePanel(
            "Blocker Occurrence Probability Range",
            blockerMinSlider,
            blockerMaxSlider,
            blockerRangeLabel
        );
        
        JPanel solutionPanel = createRangePanel(
            "Solution Success Probability Range",
            solutionMinSlider,
            solutionMaxSlider,
            solutionRangeLabel
        );
        
        // Add components to main panel
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        mainPanel.add(blockerPanel, gbc);
        
        gbc.gridy = 1;
        mainPanel.add(solutionPanel, gbc);
        
        // Add button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        
        // Add save button
        JButton saveButton = new JButton("Save Configuration");
        saveButton.addActionListener(e -> saveConfiguration());
        buttonPanel.add(saveButton);
        
        // Add show statistics button
        JButton showStatsButton = new JButton("Show Statistics");
        showStatsButton.addActionListener(e -> showStatistics());
        buttonPanel.add(showStatsButton);
        
        gbc.gridy = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);
        
        // Add panel to frame
        add(mainPanel);
        setLocationRelativeTo(null);
        
        // Setup slider listeners
        setupSliderListeners();
    }
    
    private JPanel createRangePanel(String title, JSlider minSlider, JSlider maxSlider, JLabel rangeLabel) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Add minimum slider with label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        panel.add(new JLabel("Minimum:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(minSlider, gbc);
        
        // Add maximum slider with label
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panel.add(new JLabel("Maximum:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(maxSlider, gbc);
        
        // Add range display label
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(rangeLabel, gbc);
        
        return panel;
    }
    
    private void setupSliderListeners() {
        // Blocker probability sliders
        blockerMinSlider.addChangeListener(e -> {
            // Check if simulation is running
            if (stateManager.isRunning()) {
                JOptionPane.showMessageDialog(this,
                    "Error: Cannot modify probability settings during simulation.",
                    "Simulation in Progress",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (blockerMinSlider.getValue() > blockerMaxSlider.getValue()) {
                blockerMaxSlider.setValue(blockerMinSlider.getValue());
            }
            updateRangeLabels();
        });
        
        blockerMaxSlider.addChangeListener(e -> {
            // Check if simulation is running
            if (stateManager.isRunning()) {
                JOptionPane.showMessageDialog(this,
                    "Error: Cannot modify probability settings during simulation.",
                    "Simulation in Progress",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (blockerMaxSlider.getValue() < blockerMinSlider.getValue()) {
                blockerMinSlider.setValue(blockerMaxSlider.getValue());
            }
            updateRangeLabels();
        });
        
        // Solution probability sliders
        solutionMinSlider.addChangeListener(e -> {
            // Check if simulation is running
            if (stateManager.isRunning()) {
                JOptionPane.showMessageDialog(this,
                    "Error: Cannot modify probability settings during simulation.",
                    "Simulation in Progress",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (solutionMinSlider.getValue() > solutionMaxSlider.getValue()) {
                solutionMaxSlider.setValue(solutionMinSlider.getValue());
            }
            updateRangeLabels();
        });
        
        solutionMaxSlider.addChangeListener(e -> {
            // Check if simulation is running
            if (stateManager.isRunning()) {
                JOptionPane.showMessageDialog(this,
                    "Error: Cannot modify probability settings during simulation.",
                    "Simulation in Progress",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (solutionMaxSlider.getValue() < solutionMinSlider.getValue()) {
                solutionMinSlider.setValue(solutionMaxSlider.getValue());
            }
            updateRangeLabels();
        });
    }
    
    private void updateRangeLabels() {
        blockerRangeLabel.setText(String.format("%d%% - %d%%", 
            blockerMinSlider.getValue(), 
            blockerMaxSlider.getValue()));
        solutionRangeLabel.setText(String.format("%d%% - %d%%", 
            solutionMinSlider.getValue(), 
            solutionMaxSlider.getValue()));
    }
    
    private void saveConfiguration() {
        // Check if simulation is running
        if (stateManager.isRunning()) {
            JOptionPane.showMessageDialog(this,
                "Error: Cannot save probability settings during simulation.",
                "Simulation in Progress",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Create new probability ranges from current slider values
            ProbabilityRange blockerRange = new ProbabilityRange(
                blockerMinSlider.getValue(),
                blockerMaxSlider.getValue()
            );
            
            ProbabilityRange solutionRange = new ProbabilityRange(
                solutionMinSlider.getValue(),
                solutionMaxSlider.getValue()
            );
            
            // Save to state manager
            stateManager.saveProbabilityConfigs(blockerRange, solutionRange);
            
            // Show success message
            JOptionPane.showMessageDialog(this,
                "Probability configurations saved successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Close the window
            dispose();
            
        } catch (IllegalArgumentException ex) {
            // Show error message if validation fails
            JOptionPane.showMessageDialog(this,
                "Error saving configuration: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Show a simple statistics dashboard based on current probability settings
     */
    private void showStatistics() {
        // Check if simulation is running
        if (stateManager.isRunning()) {
            JOptionPane.showMessageDialog(this,
                "Error: Cannot view statistics during simulation.",
                "Simulation in Progress",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get current probability settings
        double blockerMin = blockerMinSlider.getValue();
        double blockerMax = blockerMaxSlider.getValue();
        double solutionMin = solutionMinSlider.getValue();
        double solutionMax = solutionMaxSlider.getValue();
        
        // Calculate statistics based on current settings
        double avgBlockerProb = (blockerMin + blockerMax) / 2;
        double avgSolutionProb = (solutionMin + solutionMax) / 2;
        
        // Calculate metrics for 30-day month
        int daysInMonth = 30;
        double expectedBlockersPerMonth = daysInMonth * (avgBlockerProb / 100);
        double resolutionSuccessRate = avgSolutionProb;
        double blockerFrequency = avgBlockerProb;
        double expectedResolutionDays = 100 / avgSolutionProb;
        
        // Format for display
        DecimalFormat df = new DecimalFormat("#.##");
        
        // Create dashboard dialog
        JDialog dashboard = new JDialog(this, "Sprint Statistics Dashboard", true);
        dashboard.setSize(450, 300);
        dashboard.setLocationRelativeTo(this);
        
        // Create dashboard panel
        JPanel statsPanel = new JPanel(new BorderLayout());
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Title panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Simulation Preview (10-day Sprint)");
        titleLabel.setFont(new Font(titleLabel.getFont().getName(), Font.BOLD, 16));
        titlePanel.add(titleLabel);
        
        // Grid panel for metrics
        JPanel metricsPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        metricsPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        
        // Add metrics
        metricsPanel.add(createMetricLabel("Expected blockers per month:"));
        metricsPanel.add(createValueLabel(df.format(expectedBlockersPerMonth)));
        
        metricsPanel.add(createMetricLabel("Predicted resolution success rate:"));
        metricsPanel.add(createValueLabel(df.format(resolutionSuccessRate) + "%"));
        
        metricsPanel.add(createMetricLabel("Average blocker occurrence frequency:"));
        metricsPanel.add(createValueLabel(df.format(blockerFrequency) + "%"));
        
        metricsPanel.add(createMetricLabel("Expected resolution time:"));
        metricsPanel.add(createValueLabel(df.format(expectedResolutionDays) + " days"));
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dashboard.dispose());
        buttonPanel.add(closeButton);
        
        // Assemble dashboard
        statsPanel.add(titlePanel, BorderLayout.NORTH);
        statsPanel.add(metricsPanel, BorderLayout.CENTER);
        statsPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dashboard.add(statsPanel);
        dashboard.setVisible(true);
    }
    
    /**
     * Helper method to create a metric label with consistent styling
     */
    private JLabel createMetricLabel(String text) {
        JLabel label = new JLabel(text);
        label.setHorizontalAlignment(JLabel.RIGHT);
        label.setFont(new Font(label.getFont().getName(), Font.PLAIN, 12));
        return label;
    }
    
    /**
     * Helper method to create a value label with consistent styling
     */
    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setHorizontalAlignment(JLabel.LEFT);
        label.setFont(new Font(label.getFont().getName(), Font.BOLD, 12));
        return label;
    }
}