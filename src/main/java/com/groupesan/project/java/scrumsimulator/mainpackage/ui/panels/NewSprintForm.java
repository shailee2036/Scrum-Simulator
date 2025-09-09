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
import javax.swing.JOptionPane;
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
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.SprintFactory;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.SprintStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;
import com.groupesan.project.java.scrumsimulator.mainpackage.ui.widgets.BaseComponent;
import com.groupesan.project.java.scrumsimulator.mainpackage.utils.CustomConstraints;

public class NewSprintForm extends JFrame implements BaseComponent {
    private JTextField nameField = new JTextField();
    private JTextArea descArea = new JTextArea();
    private SpinnerNumberModel spinnerNumberModel = new SpinnerNumberModel(5, 1, 999999, 1);
    private JSpinner sprintDays = new JSpinner(spinnerNumberModel);

    private DefaultListModel<String> listModel;
    private JList<String> usList;

    private Sprint sprintObject = null;
    private Player currentPlayer;

    // Add status field
    private JComboBox<String> statusField;

    public NewSprintForm(Player player) {
        this.currentPlayer = player;
        this.init();
    }

    @Override
    public void init() {
        setTitle("New Sprint");
        setSize(400, 400);

        GridBagLayout myGridbagLayout = new GridBagLayout();
        JPanel myJpanel = new JPanel();
        myJpanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        myJpanel.setLayout(myGridbagLayout);

        BorderLayout myBorderLayout = new BorderLayout();
        setLayout(myBorderLayout);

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

        // Add status dropdown
        JLabel statusLabel = new JLabel("Status:");
        statusField = new JComboBox<>(new String[]{"new", "in progress", "ready to test", "done"});
        statusField.setSelectedItem("new"); // Default selection
        
        myJpanel.add(
                statusLabel,
                new CustomConstraints(
                        0, 3, GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL));
        myJpanel.add(
                statusField,
                new CustomConstraints(
                        1, 3, GridBagConstraints.EAST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));

        listModel = new DefaultListModel<>();
        for (UserStory userStory : BacklogUserStoryStore.getInstance().getBacklogUserStories()) {
            listModel.addElement(userStory.toString());
        }

        usList = new JList<>(listModel);
        usList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollPane = new JScrollPane(usList);
        scrollPane.setPreferredSize(new Dimension(300, 100));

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

        JButton submitButton = new JButton("Submit");
        
        // Instead of disabling the button, we'll show a popup when non-Scrum Masters try to use it
        submitButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (currentPlayer.getRole().getName().equalsIgnoreCase("Scrum Master")) {
                            createSprint();
                            dispose();
                        } else {
                            // Show popup message for non-Scrum Masters
                            JOptionPane.showMessageDialog(
                                NewSprintForm.this,
                                "Only Scrum Masters can create sprints.",
                                "Access Restricted",
                                JOptionPane.WARNING_MESSAGE);
                        }
                    }
                });

        myJpanel.add(
                cancelButton,
                new CustomConstraints(0, 5, GridBagConstraints.EAST, GridBagConstraints.NONE));
        myJpanel.add(
                submitButton,
                new CustomConstraints(1, 5, GridBagConstraints.WEST, GridBagConstraints.NONE));

        add(myJpanel);
    }

    private void createSprint() {
        String name = nameField.getText();
        String description = descArea.getText();
        int length = (Integer) sprintDays.getValue();
        String status = (String) statusField.getSelectedItem();

        Sprint sprint = SprintFactory.getInstance().createSprint(name, description, length);
        sprint.setStatus(status); // Set the status

        int[] selectedIndices = usList.getSelectedIndices();
        for (int idx : selectedIndices) {
            String stringIdentifier = listModel.getElementAt(idx);
            for (UserStory userStory : BacklogUserStoryStore.getInstance().getBacklogUserStories()) {
                if (stringIdentifier.equals(userStory.toString())) {
                    sprint.addUserStory(userStory);
                    break;
                }
            }
        }

        SprintStore.getInstance().addSprint(sprint);
        sprintObject = sprint;
    }

    /**
     * Get the sprint object if it was created
     * @return Sprint object or null
     */
    public Sprint getSprintObject() {
        return sprintObject;
    }
}