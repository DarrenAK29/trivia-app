package use_case.quiz;

import java.util.List;

public record ReviewQuestionOutputData(
        String question,
        List<String> choices,
        int selectedChoice,
        int correctChoice) {

    public ReviewQuestionOutputData {
        choices = List.copyOf(choices);
    }
}
