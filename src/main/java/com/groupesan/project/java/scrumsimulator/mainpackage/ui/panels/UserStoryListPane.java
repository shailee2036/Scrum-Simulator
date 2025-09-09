package com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels;

import com.groupesan.project.java.scrumsimulator.mainpackage.impl.BacklogUserStoryStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;
import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStoryStore;
import com.groupesan.project.java.scrumsimulator.mainpackage.ui.widgets.BaseComponent;
import com.groupesan.project.java.scrumsimulator.mainpackage.ui.widgets.UserStoryWidget;
import com.groupesan.project.java.scrumsimulator.mainpackage.utils.CustomConstraints;
import com.groupesan.project.java.scrumsimulator.mainpackage.core.Player;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class UserStoryListPane extends JFrame implements BaseComponent {
    private static UserStoryListPane instance;

    private List<UserStoryWidget> widgets = new ArrayList<>();
    private List<JCheckBox> checkboxes = new ArrayList<>();
    private JPanel subPanel;
    private Player currentPlayer;

    private UserStoryListPane(Player player) {
        this.currentPlayer = player;
        this.init();
    }

    public static synchronized UserStoryListPane getInstance(Player player) {
        if (instance == null) {
            instance = new UserStoryListPane(player);
        }
        return instance;
    }

    public static UserStoryListPane getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserStoryListPane has not been initialized yet.");
        }
        return instance;
    }

    public static void resetInstance() {
        instance = null;
    }

    public void init() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setTitle("User Story list");
        setSize(400, 300);

        GridBagLayout myGridbagLayout = new GridBagLayout();
        JPanel myJpanel = new JPanel();
        myJpanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        myJpanel.setLayout(myGridbagLayout);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridBagLayout());
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> handleDeleteUserStories());

        JButton addToBacklogButton = new JButton("Add to Backlog");
        addToBacklogButton.addActionListener(e -> handleAddToBacklog());

        topPanel.add(deleteButton,
            new CustomConstraints(0, 0, GridBagConstraints.WEST, 0.0, 0.0, GridBagConstraints.NONE));
        topPanel.add(Box.createHorizontalGlue(),
            new CustomConstraints(1, 0, GridBagConstraints.WEST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));
        topPanel.add(addToBacklogButton,
            new CustomConstraints(2, 0, GridBagConstraints.EAST, 0.0, 0.0, GridBagConstraints.NONE));

        myJpanel.add(topPanel,
            new CustomConstraints(0, 0, GridBagConstraints.NORTH, 1.0, 0.1, GridBagConstraints.HORIZONTAL));

        subPanel = new JPanel();
        subPanel.setLayout(new GridBagLayout());

        for (UserStory userStory : UserStoryStore.getInstance().getUserStories()) {
            addUserStoryRow(userStory);
        }

        myJpanel.add(
            new JScrollPane(subPanel),
            new CustomConstraints(0, 1, GridBagConstraints.WEST, 1.0, 0.8, GridBagConstraints.BOTH));

        JButton newSprintButton = new JButton("New User Story");
        newSprintButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!RolePermissionHelper.canManageUserStories(currentPlayer, UserStoryListPane.this)) {
                    return;
                }

                NewUserStoryForm form = new NewUserStoryForm();
                form.setVisible(true);

                form.addWindowListener(new WindowAdapter() {
                    public void windowClosed(WindowEvent windowEvent) {
                        UserStory userStory = form.getUserStoryObject();
                        if (userStory != null) {
                            UserStoryStore.getInstance().addUserStory(userStory);
                            addUserStoryRow(userStory);
                            subPanel.revalidate();
                            subPanel.repaint();
                            notifyRelatedPanes();
                        }
                    }
                });
            }
        });

        myJpanel.add(
            newSprintButton,
            new CustomConstraints(0, 2, GridBagConstraints.WEST, 1.0, 0.1, GridBagConstraints.HORIZONTAL));

        add(myJpanel);
    }

    private void addUserStoryRow(UserStory userStory) {
        JCheckBox checkbox = new JCheckBox();
        checkboxes.add(checkbox);

        UserStoryWidget widget = new UserStoryWidget(userStory);
        widgets.add(widget);

        JPanel rowPanel = new JPanel(new GridBagLayout());

        rowPanel.add(checkbox,
            new CustomConstraints(0, 0, GridBagConstraints.WEST, 0.0, 0.0, GridBagConstraints.NONE));
        rowPanel.add(widget,
            new CustomConstraints(1, 0, GridBagConstraints.WEST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));

        subPanel.add(rowPanel,
            new CustomConstraints(0, widgets.size() - 1, GridBagConstraints.WEST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));
    }

    private void handleAddToBacklog() {
        if (!RolePermissionHelper.canManageUserStories(currentPlayer, this)) {
            return;
        }

        List<UserStory> selectedStories = new ArrayList<>();

        for (int i = 0; i < checkboxes.size(); i++) {
            if (checkboxes.get(i).isSelected()) {
                UserStoryWidget widget = widgets.get(i);
                selectedStories.add(widget.getUserStory());
            }
        }

        if (!selectedStories.isEmpty()) {
            BacklogUserStoryStore backlogStore = BacklogUserStoryStore.getInstance();
            backlogStore.addUserStories(selectedStories);

            BacklogPane backlogPane = BacklogPane.getInstance();
            backlogPane.addUserStories(selectedStories);

            if (!backlogPane.isVisible()) {
                backlogPane.setVisible(true);
            } else {
                backlogPane.toFront();
                backlogPane.requestFocus();
            }

            for (JCheckBox checkbox : checkboxes) {
                if (checkbox.isSelected()) {
                    checkbox.setSelected(false);
                }
            }

            JOptionPane.showMessageDialog(this,
                selectedStories.size() + " user stories added to the backlog.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select at least one user story to add to the backlog.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleDeleteUserStories() {
        if (!RolePermissionHelper.canManageUserStories(currentPlayer, this)) {
            return;
        }

        List<Integer> selectedIndices = new ArrayList<>();
        for (int i = 0; i < checkboxes.size(); i++) {
            if (checkboxes.get(i).isSelected()) {
                selectedIndices.add(i);
            }
        }

        if (selectedIndices.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select at least one user story to delete.",
                "No Selection",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete " + selectedIndices.size() + " user stories?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            List<UserStory> removedStories = new ArrayList<>();
            for (int i = selectedIndices.size() - 1; i >= 0; i--) {
                int index = selectedIndices.get(i);
                UserStory storyToRemove = widgets.get(index).getUserStory();

                UserStoryStore.getInstance().removeUserStory(storyToRemove);
                removedStories.add(storyToRemove);
                widgets.remove(index);
                checkboxes.remove(index);
            }

            subPanel.removeAll();

            for (int i = 0; i < widgets.size(); i++) {
                JPanel rowPanel = new JPanel(new GridBagLayout());
                rowPanel.add(checkboxes.get(i),
                    new CustomConstraints(0, 0, GridBagConstraints.WEST, 0.0, 0.0, GridBagConstraints.NONE));
                rowPanel.add(widgets.get(i),
                    new CustomConstraints(1, 0, GridBagConstraints.WEST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));

                subPanel.add(rowPanel,
                    new CustomConstraints(0, i, GridBagConstraints.WEST, 1.0, 0.0, GridBagConstraints.HORIZONTAL));
            }

            subPanel.revalidate();
            subPanel.repaint();

            notifyRelatedPanes(removedStories);

            JOptionPane.showMessageDialog(this,
                selectedIndices.size() + " user stories deleted successfully.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void notifyRelatedPanes() {
        // Refresh SpikeCreationPane user story list
        SpikeCreationPane creationPane = new SpikeCreationPane();
        creationPane.refreshUserStoryList();

        // Refresh SpikeDashboardPane
        SpikeDashboardPane dashboard = SpikeDashboardPane.getInstance();
        if (dashboard.isVisible()) {
            dashboard.refreshTable();
        }
    }

    private void notifyRelatedPanes(List<UserStory> removedStories) {
        // Clean up relationships in spike-user story map
        for (UserStory removedStory : removedStories) {
            SpikeCreationPane.spikeUserStoriesMap.entrySet().removeIf(entry ->
                entry.getValue().remove(removedStory));
        }

        // Notify related panes
        notifyRelatedPanes();
    }
}
