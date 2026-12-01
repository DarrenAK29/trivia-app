package entity;

import java.util.ArrayList;

public record Question(String questionContent, ArrayList<String> choices, int correctChoice) {
    public Question(String questionContent, ArrayList<String> choices, int correctChoice) {
        if (choices.isEmpty()) {
            throw new IllegalArgumentException(
                    "Question must have at least one choice"
            );
        }

        if (correctChoice < 0 || correctChoice >= choices.size()) {
            throw new IllegalArgumentException(
                    "Correct choice index is out of bounds"
            );
        }

        this.questionContent = questionContent;
        this.choices = new ArrayList<>(choices);
        this.correctChoice = correctChoice;
    }

    @Override
    public ArrayList<String> choices() {
        return new ArrayList<>(this.choices);
    }

    public int getChoiceCount() {
        return choices.size();
    }

}
