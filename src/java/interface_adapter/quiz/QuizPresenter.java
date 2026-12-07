
package interface_adapter.quiz;

import use_case.quiz.QuestionOutputData;
import use_case.quiz.QuizOutputBoundary;
import use_case.quiz.QuizOutputData;
import use_case.quiz.ReviewQuestionOutputData;
import view.UnfinishedQuizView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Adapts application output to UI state, including its text formatting. */
public final class QuizPresenter implements QuizOutputBoundary {
    private final QuizViewModel viewModel;

    public QuizPresenter(QuizViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void present(QuizOutputData output) {
        List<QuizQuestionState> questions = new ArrayList<>();
        for (QuestionOutputData question : output.questions()) {
            questions.add(new QuizQuestionState(question.text(),
                    question.choices(), question.selectedChoice()));
        }

        String message = null;
        QuizReviewState review = null;

        if (output.submission() != null) {
            message = QuizResultTextFormatter.format(output.submission());

            if (output.submission().unansweredCount() == 0) {
                List<ReviewQuestionState> reviewQuestions = new ArrayList<>();

                for (ReviewQuestionOutputData question :
                        output.submission().reviewQuestions()) {

                    String selectedAnswer =
                            question.choices().get(question.selectedChoice());

                    String correctAnswer =
                            question.choices().get(question.correctChoice());

                    reviewQuestions.add(new ReviewQuestionState(
                            question.question(),
                            selectedAnswer,
                            correctAnswer,
                            question.selectedChoice() == question.correctChoice()
                    ));
                }

                review = new QuizReviewState(
                        output.submission().score(),
                        output.submission().questionCount(),
                        reviewQuestions
                );
            }
        } else if (output.exiting()) {
            int[] selections = questions.stream()
                    .mapToInt(QuizQuestionState::selectedChoice).toArray();
            message = "Selected choices are " + Arrays.toString(selections)
                    + ". Currently on index " + output.currentIndex();
        }

        viewModel.setState(new QuizViewState(output.inQuiz(),
                output.currentIndex(), questions, message, review, output.submission()));
    }

}
