package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import entity.Question;
import entity.Quiz;
import entity.QuizSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import use_case.quiz.QuizSessionDataAccessInterface;
import use_case.quiz.SavedQuizSummary;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class FileQuizSessionDataAccessObject
        implements QuizSessionDataAccessInterface {

    private final Path directory;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private QuizSession active;

    public FileQuizSessionDataAccessObject(Path directory) {
        this.directory = Objects.requireNonNull(directory);
    }

    @Override
    public QuizSession loadSession() {
        if (active == null) {
            throw new IllegalStateException("Start or resume a quiz first.");
        }
        return active;
    }

    @Override
    public void saveSession(QuizSession session) {
        active = Objects.requireNonNull(session);
    }

    @Override
    public void saveProgress(QuizSession session) {
        Path target = fileFor(session.getId());
        Path temporary = null;

        try {
            Files.createDirectories(directory);
            temporary = Files.createTempFile(directory, "quiz-", ".tmp");

            Files.writeString(
                    temporary,
                    gson.toJson(Snapshot.from(session)),
                    StandardCharsets.UTF_8
            );

            try {
                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not save progress. Your quiz is still open.",
                    exception
            );
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // A leftover temporary file does not affect the saved quiz.
                }
            }
        }
    }

    @Override
    public QuizSession loadSavedSession(String id) {
        Path file = fileFor(id);

        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            Snapshot snapshot = gson.fromJson(json, Snapshot.class);

            if (snapshot == null
                    || snapshot.version() != 1
                    || !id.equals(snapshot.id())) {
                throw new IllegalArgumentException(
                        "Unsupported or mismatched snapshot."
                );
            }

            ArrayList<Question> questions = new ArrayList<>();

            for (QuestionSnapshot question : snapshot.questions()) {
                questions.add(new Question(
                        Objects.requireNonNull(question.text()),
                        new ArrayList<>(question.choices()),
                        question.correctChoice()
                ));
            }

            Quiz quiz = new Quiz(
                    snapshot.difficulty(),
                    questions,
                    snapshot.category(),
                    snapshot.type()
            );

            return new QuizSession(
                    quiz,
                    snapshot.answers(),
                    snapshot.currentIndex(),
                    snapshot.id()
            );
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Could not read saved quiz " + id + ".",
                    exception
            );
        }
    }

    @Override
    public List<SavedQuizSummary> listSavedSessions() {
        if (!Files.exists(directory)) {
            return List.of();
        }

        try (var files = Files.list(directory)) {
            List<SavedQuizSummary> summaries = new ArrayList<>();

            List<Path> savedFiles = files
                    .filter(path -> path.getFileName()
                            .toString().endsWith(".json"))
                    .sorted()
                    .toList();

            for (Path file : savedFiles) {
                String name = file.getFileName().toString();
                String id = name.substring(0, name.length() - 5);
                QuizSession session = loadSavedSession(id);

                int total = session.getQuiz().getQuestionCount();
                int answered = 0;

                for (int i = 0; i < total; i++) {
                    if (session.getSelectedChoice(i) >= 0) {
                        answered++;
                    }
                }

                String savedAt = DateTimeFormatter
                        .ofPattern("yyyy-MM-dd HH:mm:ss")
                        .withZone(ZoneId.systemDefault())
                        .format(Files.getLastModifiedTime(file).toInstant());

                summaries.add(new SavedQuizSummary(
                        session.getId(),
                        session.getQuiz().getCategory(),
                        session.getQuiz().getDifficultyLevel(),
                        answered,
                        total,
                        savedAt
                ));
            }

            return List.copyOf(summaries);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not list saved quizzes.",
                    exception
            );
        }
    }

    @Override
    public void deleteSavedSession(String id) {
        try {
            Files.deleteIfExists(fileFor(id));
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not remove the completed quiz's saved progress.",
                    exception
            );
        }
    }

    private Path fileFor(String id) {
        if (!UUID.fromString(id).toString().equals(id)) {
            throw new IllegalArgumentException("Invalid saved quiz ID.");
        }
        return directory.resolve(id + ".json");
    }

    private record QuestionSnapshot(
            String text,
            List<String> choices,
            int correctChoice) {
    }

    private record Snapshot(
            int version,
            String id,
            String difficulty,
            String category,
            String type,
            List<QuestionSnapshot> questions,
            int[] answers,
            int currentIndex) {

        private static Snapshot from(QuizSession session) {
            Quiz quiz = session.getQuiz();

            List<QuestionSnapshot> questions = quiz.getQuestions().stream()
                    .map(question -> new QuestionSnapshot(
                            question.questionContent(),
                            question.choices(),
                            question.correctChoice()
                    ))
                    .toList();

            int[] answers = new int[quiz.getQuestionCount()];

            for (int i = 0; i < answers.length; i++) {
                answers[i] = session.getSelectedChoice(i);
            }

            return new Snapshot(
                    1,
                    session.getId(),
                    quiz.getDifficultyLevel(),
                    quiz.getCategory(),
                    quiz.getType(),
                    questions,
                    answers,
                    session.getCurIndex()
            );
        }
    }
}