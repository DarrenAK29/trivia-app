package use_case.quiz;

import entity.QuizConfiguration;
import java.util.List;

/** Operations the UI may request; the UI knows nothing about their implementation. */
public interface QuizInputBoundary {
    void startNewQuiz(QuizConfiguration quizConfiguration);
    void startQuiz();
    void nextQuestion(QuizInputData input);
    void previousQuestion(QuizInputData input);
    void submitQuiz(QuizInputData input);
    void exitQuiz(QuizInputData input);
    List<SavedQuizSummary> listSavedQuizzes();
    void resumeQuiz(String id);
}
