package com.groupesan.project.java.scrumsimulator.mainpackage.ui.widgets;

import com.groupesan.project.java.scrumsimulator.mainpackage.impl.UserStory;
import com.groupesan.project.java.scrumsimulator.mainpackage.ui.panels.EditUserStoryForm;
import com.groupesan.project.java.scrumsimulator.mainpackage.utils.CustomConstraints;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class UserStoryWidget extends JPanel implements BaseComponent {
    private JLabel id;
    private JLabel points;
    private JLabel name;
    private JLabel desc;
    private UserStory userStory;
    private ActionListener actionListener = e -> {};

    public UserStoryWidget(UserStory userStory) {
        this.userStory = userStory;
        this.init();
    }

    public void init() {
        removeAll();

        id = new JLabel(userStory.getId().toString());
        points = new JLabel(Double.toString(userStory.getPointValue()));
        name = new JLabel(userStory.getName());
        desc = new JLabel(userStory.getDescription());

        // Add mouse listener to each label
        MouseAdapter clickListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openEditDialog();
            }
        };

        id.addMouseListener(clickListener);
        points.addMouseListener(clickListener);
        name.addMouseListener(clickListener);
        desc.addMouseListener(clickListener);

        GridBagLayout myGridBagLayout = new GridBagLayout();
        setLayout(myGridBagLayout);

        add(id, new CustomConstraints(0, 0, GridBagConstraints.WEST, 0.1, 0.0, GridBagConstraints.HORIZONTAL));
        add(points, new CustomConstraints(1, 0, GridBagConstraints.WEST, 0.1, 0.0, GridBagConstraints.HORIZONTAL));
        add(name, new CustomConstraints(2, 0, GridBagConstraints.WEST, 0.2, 0.0, GridBagConstraints.HORIZONTAL));
        add(desc, new CustomConstraints(3, 0, GridBagConstraints.WEST, 0.7, 0.0, GridBagConstraints.HORIZONTAL));
    }

    private void openEditDialog() {
        EditUserStoryForm form = new EditUserStoryForm(userStory);
        form.setVisible(true);
        
        form.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                // Update the widget when the edit form is closed
                updateUserStoryDisplay();
            }
        });
    }

    private void updateUserStoryDisplay() {
        // Update all labels with current user story data
        id.setText(userStory.getId().toString());
        points.setText(Double.toString(userStory.getPointValue()));
        name.setText(userStory.getName());
        desc.setText(userStory.getDescription());
        
        // Ensure the layout is updated
        revalidate();
        repaint();
    }

    public UserStory getUserStory() {
        return this.userStory;
    }
}