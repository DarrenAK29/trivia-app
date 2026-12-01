package data_access;

import entity.QuizConfiguration;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import use_case.quiz.QuizConfigFileDataAccessInterface;

public final class QuizConfigFileDataAccessObject implements QuizConfigFileDataAccessInterface {
    private static final String SEP = "\t";
    Map<String, Integer> numAndDifficulty = Map.of(
            "", 0,
            "easy", 1,
            "medium", 2,
            "hard", 3
    );

    Map<String, Integer> numAndType = Map.of(
            "", 0,
            "multiple", 1,
            "boolean", 2
    );

    Map<String, Integer> numAndEncoding = Map.of(
            "default", 0,
            "url3986", 1,
            "base64", 2
    );

    private final Path file;
    private QuizConfiguration config;

    private static Integer stringToInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public QuizConfigFileDataAccessObject(String filePath) {
        this.file = Path.of(filePath);
    }

    @Override
    public void saveConfig(QuizConfiguration config) {
        String questionCount = String.valueOf(config.questionCount());
        String category = String.valueOf(config.categoryId());
        String difficultyId = String.valueOf(numAndDifficulty.get(config.difficulty().getApiValue()));
        String typeId = String.valueOf(numAndType.get(config.questionType().getApiValue()));
        String encodingId = String.valueOf(numAndEncoding.get(config.encoding().getApiValue()));

        String[] contents = {questionCount, category, difficultyId, typeId, encodingId};


        String line = String.join(SEP, contents);
        try {
            Files.writeString(file, line + System.lineSeparator());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public QuizConfiguration loadConfig() {
        QuizConfiguration defaultConfig = new QuizConfiguration(
                10,
                null,
                QuizConfiguration.Difficulty.ANY,
                QuizConfiguration.QuestionType.ANY,
                QuizConfiguration.Encoding.DEFAULT
        );
        if (Files.exists(file)) {
            try {
                List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
                if (!lines.isEmpty() && !lines.get(0).isBlank() && !lines.get(0).isEmpty()) {
                    String line = lines.get(0);
                    String[] parts = line.split(SEP);
                    Integer questionCount = stringToInt(parts[0]);
                    Integer categoryId = stringToInt(parts[1]);
                    Integer difficultyValue = stringToInt(parts[2]);
                    Integer typeValue = stringToInt(parts[3]);
                    Integer encodingValue = stringToInt(parts[4]);

                    return new QuizConfiguration(questionCount,
                            categoryId,
                            QuizConfiguration.Difficulty.values()[difficultyValue],
                            QuizConfiguration.QuestionType.values()[typeValue],
                            QuizConfiguration.Encoding.values()[encodingValue]
                    );
                } else {
                    return defaultConfig;
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        } else {
            return defaultConfig;
        }
    }
}
