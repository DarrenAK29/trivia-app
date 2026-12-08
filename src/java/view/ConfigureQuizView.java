package view;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.*;

import entity.QuizConfiguration;
import entity.TriviaCategory;
import interface_adapter.quiz.ConfigureQuizController;
import interface_adapter.quiz.ConfigureQuizViewModel;
import interface_adapter.quiz.ConfigureQuizViewState;
import interface_adapter.quiz.QuizController;
import interface_adapter.quiz.QuizViewModel;
import use_case.quiz.QuizConfigFileDataAccessInterface;

/**
 * Swing view for configuring a new quiz.
 */
public final class ConfigureQuizView {

    private final ConfigureQuizController configureController;
    private final QuizController quizController;
    private final QuizViewModel quizViewModel;
    private QuizConfiguration quizConfiguration;
    private final QuizConfigFileDataAccessInterface quizConfigFileDataAccessInterface;

    JFrame frame;

    private JSpinner questionCountSpinner;
    private JComboBox<CategoryOption> categoryBox;
    private JComboBox<String> difficultyBox;
    private JComboBox<String> questionTypeBox;
    private JComboBox<String> encodingBox;
    private JButton saveSettingsButton;
    private JLabel errorLabel;

    private boolean hasLaunchedQuiz;
    private final Map<String, Integer> numAndEncoding = Map.of("default", 0, "url3986", 1, "base64", 2);

    private final Map<String, Integer> numAndDifficulty = Map.of("", 0, "easy", 1, "medium", 2, "hard", 3);

    private final Map<String, Integer> numAndType = Map.of("", 0, "multiple", 1, "boolean", 2);


    private static void customizeButton(JButton button, Dimension dimensions, Font font) {
        button.setPreferredSize(dimensions);
        button.setMaximumSize(dimensions);
        button.setMinimumSize(dimensions);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(font);
    }

    public ConfigureQuizView(
            ConfigureQuizController configureController,
            ConfigureQuizViewModel configureViewModel,
            QuizController quizController,
            QuizViewModel quizViewModel,
            QuizConfigFileDataAccessInterface quizConfigFileDataAccessInterface) {

        this.configureController = Objects.requireNonNull(configureController);
        this.quizController = Objects.requireNonNull(quizController);
        this.quizViewModel = Objects.requireNonNull(quizViewModel);
        this.quizConfigFileDataAccessInterface = quizConfigFileDataAccessInterface;
        this.quizConfiguration = quizConfigFileDataAccessInterface.loadConfig();



        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("Configure Quiz");
            frame.setSize(550, 500);
            frame.setMinimumSize(new Dimension(450, 450));
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);

            buildView();

            configureViewModel.addPropertyChangeListener(
                    event -> render(
                            (ConfigureQuizViewState) event.getNewValue()
                    )
            );

            render(configureViewModel.getState());
        });
    }

    public void loadView() {
        this.quizConfiguration = quizConfigFileDataAccessInterface.loadConfig();
        questionCountSpinner.setValue(quizConfiguration.questionCount());
        selectCategory(quizConfiguration.categoryId());
        encodingBox.setSelectedIndex(numAndEncoding.get(quizConfiguration.encoding().getApiValue()));
        difficultyBox.setSelectedIndex(numAndDifficulty.get(quizConfiguration.difficulty().getApiValue()));
        questionTypeBox.setSelectedIndex(numAndType.get(quizConfiguration.questionType().getApiValue()));
        frame.setVisible(true);
    }

    private void buildView() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 45, 25, 45)
        );

        JLabel title = new JLabel("Configure Your Quiz");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Choose your preferred quiz settings");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(30));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();

        constraints.insets = new Insets(10, 5, 10, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridx = 0;
        constraints.weightx = 0.4;

        constraints.gridy = 0;
        addFormRow(
                formPanel, constraints,
                "Number of questions:",
                createQuestionCountSpinner()
        );

        constraints.gridy = 1;
        addFormRow(
                formPanel, constraints,
                "Category:",
                createCategoryBox()
        );

        constraints.gridy = 2;
        addFormRow(
                formPanel, constraints,
                "Difficulty:",
                createDifficultyBox()
        );

        constraints.gridy = 3;
        addFormRow(
                formPanel, constraints,
                "Question type:",
                createQuestionTypeBox()
        );

        constraints.gridy = 4;
        addFormRow(
                formPanel, constraints,
                "Answer encoding:",
                createEncodingBox()
        );

        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        saveSettingsButton = new JButton("Save Settings");
        saveSettingsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        customizeButton(saveSettingsButton, new Dimension(200, 45), new Font("Arial", Font.BOLD, 16));
        saveSettingsButton.setBackground(new Color(45, 130, 215));

        saveSettingsButton.addActionListener(event -> saveSettings());

        mainPanel.add(saveSettingsButton);
        mainPanel.add(Box.createVerticalStrut(15));

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(Color.RED);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(errorLabel);

        frame.add(mainPanel);
    }

    private JSpinner createQuestionCountSpinner() {
        questionCountSpinner = new JSpinner(
                new SpinnerNumberModel(quizConfiguration.questionCount(), 1, 50, 1)
        );
        return questionCountSpinner;
    }

    private JComboBox<CategoryOption> createCategoryBox() {
        List<CategoryOption> categories = new ArrayList<>();
        categories.add(new CategoryOption(TriviaCategory.ANY, null));
        for (Map.Entry<Integer, String> category : TriviaCategory.all().entrySet()) {
            categories.add(new CategoryOption(category.getValue(), category.getKey()));
        }

        categoryBox = new JComboBox<>(categories.toArray(new CategoryOption[0]));
        selectCategory(quizConfiguration.categoryId());
        return categoryBox;
    }

    private JComboBox<String> createDifficultyBox() {
        String[] difficulties = {
                "Any Difficulty",
                "Easy",
                "Medium",
                "Hard"
        };



        difficultyBox = new JComboBox<>(difficulties);
        difficultyBox.setSelectedIndex(numAndDifficulty.get(quizConfiguration.difficulty().getApiValue()));
        return difficultyBox;
    }

    private JComboBox<String> createQuestionTypeBox() {
        String[] types = {
                "Any Type",
                "Multiple Choice",
                "True / False"
        };


        questionTypeBox = new JComboBox<>(types);
        questionTypeBox.setSelectedIndex(numAndType.get(quizConfiguration.questionType().getApiValue()));
        return questionTypeBox;
    }

    private JComboBox<String> createEncodingBox() {
        String[] encodings = {
                "Default",
                "URL Safe",
                "Base64"
        };

        encodingBox = new JComboBox<>(encodings);
        encodingBox.setSelectedIndex(numAndEncoding.get(quizConfiguration.encoding().getApiValue()));
        return encodingBox;
    }

    private void addFormRow(
            JPanel panel,
            GridBagConstraints constraints,
            String labelText,
            JComponent input) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 14));

        constraints.gridx = 0;
        constraints.weightx = 0.4;
        panel.add(label, constraints);

        constraints.gridx = 1;
        constraints.weightx = 0.6;
        panel.add(input, constraints);
    }

    private void saveSettings() {
        errorLabel.setText(" ");

        int questionCount = (Integer) questionCountSpinner.getValue();

        CategoryOption selectedCategory =
                (CategoryOption) categoryBox.getSelectedItem();

        Integer categoryId = selectedCategory == null
                ? null
                : selectedCategory.getId();

        QuizConfiguration.Difficulty difficulty =
                QuizConfiguration.Difficulty.values()[
                        difficultyBox.getSelectedIndex()
                        ];

        QuizConfiguration.QuestionType questionType =
                QuizConfiguration.QuestionType.values()[
                        questionTypeBox.getSelectedIndex()
                        ];

        QuizConfiguration.Encoding encoding =
                QuizConfiguration.Encoding.values()[
                        encodingBox.getSelectedIndex()
                        ];

        QuizConfiguration config = new QuizConfiguration(
                questionCount,
                categoryId,
                difficulty,
                questionType,
                encoding
        );

        configureController.configureQuiz(config);
        frame.setVisible(false);
    }

    private void render(ConfigureQuizViewState state) {
        if (state.isSuccessful()) {
            if (!hasLaunchedQuiz) {
                hasLaunchedQuiz = true;

                frame.dispose();

                new QuizView(quizController, quizViewModel);
                quizController.startQuiz();
            }
        } else {
            saveSettingsButton.setEnabled(true);
            saveSettingsButton.setText("Save Settings");

            if (state.getError() != null) {
                errorLabel.setText(state.getError());
            }
        }
    }

    private void selectCategory(Integer categoryId) {
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            if (Objects.equals(categoryBox.getItemAt(i).getId(), categoryId)) {
                categoryBox.setSelectedIndex(i);
                return;
            }
        }
        categoryBox.setSelectedIndex(0);
    }

    /**
     * Represents a category shown in the category dropdown.
     */
    private static final class CategoryOption {

        private final String name;
        private final Integer id;

        private CategoryOption(String name, Integer id) {
            this.name = name;
            this.id = id;
        }

        public Integer getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
