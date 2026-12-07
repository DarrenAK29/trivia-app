package interface_adapter.quiz;

/** Display data for one reviewed question. */
public record ReviewQuestionState(
        String question,
        String selectedAnswer,
        String correctAnswer,
        boolean correct) {
}
