package use_case.quiz;

import entity.QuizSession;
import java.util.List;

public interface QuizSessionDataAccessInterface {

    QuizSession loadSession();

    void saveSession(QuizSession session);

    void saveProgress(QuizSession session);

    QuizSession loadSavedSession(String id);

    List<SavedQuizSummary> listSavedSessions();

    void deleteSavedSession(String id);
}