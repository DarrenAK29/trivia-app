package data_access;

import entity.QuizSession;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import use_case.quiz.QuizSessionDataAccessInterface;
import use_case.quiz.SavedQuizSummary;

/** In-memory storage for the demo: no database is required. */
public final class InMemoryQuizSessionDataAccessObject
        implements QuizSessionDataAccessInterface {

    private QuizSession session;
    private final Map<String, QuizSession> saved = new LinkedHashMap<>();

    public InMemoryQuizSessionDataAccessObject(QuizSession initialSession) {
        this.session = Objects.requireNonNull(initialSession);
    }

    @Override
    public QuizSession loadSession() {
        return session;
    }

    @Override
    public void saveSession(QuizSession session) {
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public void saveProgress(QuizSession session) {
        saved.put(session.getId(), copy(session));
    }

    @Override
    public QuizSession loadSavedSession(String id) {
        QuizSession stored = saved.get(id);
        if (stored == null) {
            throw new IllegalStateException("Saved quiz no longer exists.");
        }
        return copy(stored);
    }

    @Override
    public List<SavedQuizSummary> listSavedSessions() {
        List<SavedQuizSummary> summaries = new ArrayList<>();

        for (QuizSession stored : saved.values()) {
            int total = stored.getQuiz().getQuestionCount();
            int answered = 0;

            for (int i = 0; i < total; i++) {
                if (stored.getSelectedChoice(i) >= 0) {
                    answered++;
                }
            }

            summaries.add(new SavedQuizSummary(
                    stored.getId(),
                    stored.getQuiz().getCategory(),
                    stored.getQuiz().getDifficultyLevel(),
                    answered,
                    total
            ));
        }

        return summaries;
    }

    @Override
    public void deleteSavedSession(String id) {
        saved.remove(id);
    }

    private static QuizSession copy(QuizSession source) {
        int total = source.getQuiz().getQuestionCount();
        int[] answers = new int[total];

        for (int i = 0; i < total; i++) {
            answers[i] = source.getSelectedChoice(i);
        }

        return new QuizSession(
                source.getQuiz(),
                answers,
                source.getCurIndex(),
                source.getId()
        );
    }
}