
package use_case.quiz;

import entity.*;

import java.util.*;




/** Coordinates the quiz; contains no Swing, printing, or database code. */
public final class QuizInteractor implements QuizInputBoundary {
    private final QuizSessionDataAccessInterface sessionDataAccess;
    private final QuestionDataAccessInterface questionDataAccess;
    private final QuizOutputBoundary presenter;
    private final ScoreSaveDataAccessInterface scores;

    public QuizInteractor(QuizSessionDataAccessInterface sessions, QuestionDataAccessInterface questionDataAccess, QuizOutputBoundary presenter,
                          ScoreSaveDataAccessInterface scores) {
        this.sessionDataAccess = Objects.requireNonNull(sessions);
        this.presenter = Objects.requireNonNull(presenter);
        this.scores = Objects.requireNonNull(scores);
        this.questionDataAccess = questionDataAccess;

    }

    public void startNewQuiz(QuizConfiguration quizConfiguration) {
        HashMap<String, String> typeApiToActual = new HashMap<>(Map.of("", "Any", "multiple", "Multiple Choice", "boolean", "True/False"));

        Objects.requireNonNull(quizConfiguration, "Quiz configuration cannot be null.");
        ArrayList<Question> questions =
                questionDataAccess.fetchQuestions(quizConfiguration);

        if (questions == null || questions.isEmpty()) {
            throw new IllegalStateException(
                    "No questions were returned. Please try another configuration."
            );
        }

        String difficulty = quizConfiguration.difficulty().getApiValue();
        String category = quizConfiguration.categoryId() != null ? String.valueOf(quizConfiguration.categoryId()) : "Any";
        String type = typeApiToActual.get(quizConfiguration.questionType().getApiValue());

        Quiz quiz = new Quiz(
                difficulty,
                questions,
                category,
                type
        );

        QuizSession session = new QuizSession(
                quiz,
                java.util.UUID.randomUUID().toString()
        );

        sessionDataAccess.saveSession(session);
        startQuiz();
    }

    @Override
    public void startQuiz() {
        present(sessionDataAccess.loadSession(), true, null, false);
    }

    @Override
    public List<SavedQuizSummary> listSavedQuizzes() {
        return sessionDataAccess.listSavedSessions();
    }

    @Override
    public void resumeQuiz(String id) {
        QuizSession saved = sessionDataAccess.loadSavedSession(id);
        sessionDataAccess.saveSession(saved);
        startQuiz();
    }

    @Override
    public void nextQuestion(QuizInputData input) {
        QuizSession session = saveAnswer(input);
        session.nextQuestion();
        sessionDataAccess.saveSession(session);
        present(session, true, null, false);
    }

    @Override
    public void previousQuestion(QuizInputData input) {
        QuizSession session = saveAnswer(input);
        session.prevQuestion();
        sessionDataAccess.saveSession(session);
        present(session, true, null, false);
    }

    @Override
    public void submitQuiz(QuizInputData input) {
        QuizSession session = saveAnswer(input);
        sessionDataAccess.saveSession(session);
        QuizResult result = session.submissionResult();
        int unanswered = result.getUnanswered().size();
        QuizSubmissionData submission;
        if (unanswered > 0) {
            submission = new QuizSubmissionData(unanswered, 0, result.getSize(), List.of(), List.of());
        } else {
            List<ReviewQuestionOutputData> reviewQuestions = new ArrayList<>();
            List<Question> questions = result.getQuestions();
            List<String> selectedChoices = result.getCorrectChoices();

            for (int i = 0; i < questions.size(); i++) {
                Question question = questions.get(i);
                int selected = Integer.parseInt(selectedChoices.get(i));

                reviewQuestions.add(new ReviewQuestionOutputData(
                        question.questionContent(),
                        question.choices(),
                        selected,
                        question.correctChoice()
                ));
            }

            submission = new QuizSubmissionData(0, result.getScore(), result.getSize(),
                    result.getCorrect(), result.getIncorrect(), reviewQuestions);
            scores.saveScore(new ScoreRecord(session.getQuiz().getCategory(),
                    session.getQuiz().getDifficultyLevel(), result.getScore(), result.getSize()));

            sessionDataAccess.deleteSavedSession(session.getId());
        }
        present(session, true, submission, false);
    }

    @Override
    public void exitQuiz(QuizInputData input) {
        QuizSession session = saveAnswer(input);
        sessionDataAccess.saveSession(session);
        sessionDataAccess.saveProgress(session);
        present(session, false, null, true);
    }

    private QuizSession saveAnswer(QuizInputData input) {
        Objects.requireNonNull(input, "input");
        QuizSession session = sessionDataAccess.loadSession();
        session.editSelectedChoices(session.getCurIndex(), input.selectedChoice());
        return session;
    }

    private void present(QuizSession session, boolean inQuiz,
                         QuizSubmissionData submission, boolean exiting) {
        List<QuestionOutputData> questions = new ArrayList<>();
        for (int i = 0; i < session.getQuiz().getQuestionCount(); i++) {
            Question question = session.getQuiz().getQuestion(i);
            questions.add(new QuestionOutputData(question.questionContent(),
                    question.choices(), session.getSelectedChoice(i)));
        }
        presenter.present(new QuizOutputData(inQuiz, session.getCurIndex(),
                questions, submission, exiting));
    }
}
