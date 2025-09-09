package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.BacklogUserStoryStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.Sprint;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.SprintStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;
import com.groupesan.project.java.scrumsimulator.mainpackage.ui.widgets.BaseComponent;
import com.groupesan.project.java.scrumsimulator.mainpackage.utils.CustomConstraints;

public class EditSprintForm extends JFrame implements BaseComponent {
    private JTextField nameField = new JTextField();
    private JTextArea descArea = new JTextArea();
    private SpinnerNumberModel spinnerNumberModel;
    private JSpinner sprintDays;

    private DefaultListModel<String> listModel;
    private JList<String> usList;
    
    private Sprint sprint;
    private boolean changesSaved = false;

    private Player currentPlayer;
    
    // Status field
    private JComboBox<String> statusField;

    public EditSprintForm(Sprint sprint, Player currentPlayer) {
        this.sprint = sprint;
        this.currentPlayer = currentPlayer;
        init();
    }

    @Override
    public void init() {
        setTitle("Edit Sprint");
        setSize(400, 400); // Increased height to accommodate all components

        GridBagLayout myGridbagLayout = new GridBagLayout();
        JPanel myJpanel = new JPanel();
        myJpanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        myJpanel.setLayout(myGridbagLayout);

        BorderLayout myBorderLayout = new BorderLayout();
        setLayout(myBorderLayout);

        // Populate fields with existing sprint data
        nameField.setText(sprint.getName());
        descArea.setText(sprint.getDescription());
        spinnerNumberModel = new SpinnerNumberModel(sprint.getLength(), 1, 999999, 1);
        sprintDays = new JSpinner(spinnerNumberModel);

        JLabel nameLabel = new JLabel("Name:");
        myJpanel.add(
                nameLabel,
                new CustomConstraints(
                        0, 0, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL));
        myJpanel.add(
                nameField,
                new CustomConstraints(
                        1, 0, GridBagConstraints.EAST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));

        JLabel descLabel = new JLabel("Description:");
        myJpanel.add(
                descLabel,
                new CustomConstraints(
                        0, 1, GridBagConstraints.NORTHWEST, GridBagConstraints.HORIZONTAL));
        myJpanel.add(
                new JScrollPane(descArea),
                new CustomConstraints(
                        1, 1, GridBagConstraints.EAST, 1.0, 0.3, GridBagConstraints.BOTH));

        JLabel pointsLabel = new JLabel("Length (Days):");
        myJpanel.add(
                pointsLabel,
                new CustomConstraints(
                        0, 2, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL));
        myJpanel.add(
                sprintDays,
                new CustomConstraints(
                        1, 2, GridBagConstraints.EAST, 1.0, 0.0, GridBagConstraints.WEST));

        // Set up status dropdown with current sprint status
        JLabel statusLabel = new JLabel("Status:");
        statusField = new JComboBox<>(new String[]{"new", "in progress", "ready to test", "done"});
        
        // Set the current status if available
        if (sprint.getStatus() != null && !sprint.getStatus().isEmpty()) {
            statusField.setSelectedItem(sprint.getStatus());
        } else {
            statusField.setSelectedItem("new"); // Default selection
        }
        
        myJpanel.add(
                statusLabel,
                new CustomConstraints(
                        0, 3, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL));
        myJpanel.add(
                statusField,
                new CustomConstraints(
                        1, 3, GridBagConstraints.EAST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));

        listModel = new DefaultListModel<>();
        
        //Add all user stories to the list model
        for (UserStory userStory : BacklogUserStoryStore.getInstance().getBacklogUserStories()) {
            listModel.addElement(userStory.toString());
        }

        usList = new JList<>(listModel);
        usList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollPane = new JScrollPane(usList);
        scrollPane.setPreferredSize(new Dimension(300, 100));
        
        // Preselect the user stories that are already in the sprint
        int[] selectedIndices = new int[sprint.getUserStories().size()];
        int index = 0;
        for (UserStory sprintStory : sprint.getUserStories()) {
            for (int i = 0; i < listModel.getSize(); i++) {
                String item = listModel.getElementAt(i);
                for (UserStory allStory : BacklogUserStoryStore.getInstance().getBacklogUserStories()) {
                    if (item.equals(allStory.toString()) && allStory.toString().equals(sprintStory.toString())) {
                        selectedIndices[index++] = i;
                        break;
                    }
                }
            }
        }
        usList.setSelectedIndices(selectedIndices);

        JLabel userStoriesLabel = new JLabel("User Stories:");
        myJpanel.add(
                userStoriesLabel,
                new CustomConstraints(
                        0, 4, GridBagConstraints.NORTHWEST, GridBagConstraints.HORIZONTAL));
        myJpanel.add(
                scrollPane,
                new CustomConstraints(
                        1, 4, GridBagConstraints.WEST, 1.0, 0.4, GridBagConstraints.BOTH));

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        dispose();
                    }
                });

        JButton saveButton = new JButton("Save Changes");

        // Disable save button for non-Scrum Master roles
        if (!currentPlayer.getRole().getName().equalsIgnoreCase("Scrum Master")) {
            saveButton.setEnabled(false); // Disable the button
            saveButton.setToolTipText("Only Scrum Masters can save changes.");
        }

        saveButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        saveChanges();
                        dispose();
                    }
                });

        myJpanel.add(
                cancelButton,
                new CustomConstraints(0, 5, GridBagConstraints.EAST, GridBagConstraints.NONE));
        myJpanel.add(
                saveButton,
                new CustomConstraints(1, 5, GridBagConstraints.WEST, GridBagConstraints.NONE));

        add(myJpanel);
    }

    private void saveChanges() {
        // Update sprint properties
        sprint.setName(nameField.getText());
        sprint.setDescription(descArea.getText());
        sprint.setLength((Integer) sprintDays.getValue());
        
        // Save the status value
        sprint.setStatus((String) statusField.getSelectedItem());
        
        // Clear existing user stories
        sprint.clearUserStories();
        
        // Add selected user stories
        int[] selectedIdx = usList.getSelectedIndices();
        for (int idx : selectedIdx) {
            String stringIdentifier = listModel.getElementAt(idx);
            for (UserStory userStory : BacklogUserStoryStore.getInstance().getBacklogUserStories()) {
                if (stringIdentifier.equals(userStory.toString())) {
                    sprint.addUserStory(userStory);
                    break;
                }
            }
        }
        
        // Update the sprint in SprintStore
        SprintStore.getInstance().updateSprint(sprint);
        
        System.out.println("Sprint updated and saved: " + sprint.getId() + " - " + sprint.getName() + " - Status: " + sprint.getStatus());
        
        // Mark changes as saved
        changesSaved = true;
    }
    
    /**
     * Check if changes were saved
     * @return true if changes were saved, false otherwise
     */
    public boolean wereChangesSaved() {
        return changesSaved;
    }
    
    /**
     * Get the current sprint object
     * @return the Sprint object
     */
    public Sprint getSprint() {
        return sprint;
    }
}