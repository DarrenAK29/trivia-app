package view;

import javax.swing.*;
import java.awt.*;

public class UnfinishedQuizView {
    private static final int TEXT_MARGIN = 30;
    private final JLabel unfinishedLabel = new JLabel();
    public final JFrame frame = new JFrame();

    public UnfinishedQuizView() {
        JPanel panel = new JPanel();
        frame.setSize(550, 125);
        unfinishedLabel.setFont(new Font("Arial", Font.BOLD, 18));
        unfinishedLabel.setHorizontalAlignment(SwingConstants.CENTER);
        unfinishedLabel.setBorder(
                BorderFactory.createEmptyBorder(TEXT_MARGIN, 0, TEXT_MARGIN, 0)
        );
        panel.add(unfinishedLabel);
        frame.add(panel);
        frame.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
    }

    public void updateLabel(int unfinishedCount) {
        String labelText = "You have " + unfinishedCount + " questions left to answer!";
        unfinishedLabel.setText(labelText);
        frame.setVisible(true);
    }
}
