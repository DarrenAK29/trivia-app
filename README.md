# Trivia App

A CSC207 (Fall 2026) team project: a desktop trivia game built in Java Swing.

## Team Information

### Team Members

| Name | GitHub | MVP use case lead |
|------|--------|-------------------|
| Mia Li | [@miyayap](https://github.com/miyayap) | Use Case 1: Configure a Quiz |
| Muyuan Liu | [@muyuan2007](https://github.com/muyuan2007) | Use Case 2: Take a quiz |
| Qirun Chen | [@XinyuXueren](https://github.com/XinyuXueren) | Use Case 3: Review Quiz Results |
| Darren Kosasih | [@DarrenAK29](https://github.com/DarrenAK29) | Use Case 4: View Performance Statistics |

---

## Project Description

### Domain

**Education / Entertainment: trivia quizzes**

The Trivia App lets a player test their general knowledge with quizzes made from a large public bank of trivia questions. The player chooses what kind of quiz they want: how many questions, which topic (for example Science & Nature, History, or Video Games), how difficult, and whether questions are multiple choice or true/false. The app remembers these choices for next time.

During a quiz the player answers one question at a time and can go back to change an answer before submitting. When they submit, the app grades the quiz, shows the score, and walks through every question with the player's answer next to the correct one. Each finished quiz is recorded, so the player can look back at their best results, their overall average, and how well they do in each topic.

---

## User Stories

### User Story 1: Configure a quiz (lead: Mia Li)
As a player, I want to choose how many questions I get, the topic, the difficulty and the question type, and have the app remember my choices, so that every quiz matches what I want to practise without setting it up each time.

### User Story 2: Take a quiz (lead: Muyuan Liu)
As a trivia fan, I want to answer questions one at a time, move back and forth between them and change my answers before I submit, so that I can take a quiz at my own pace.

### User Story 3: Review my answers (lead: Qirun Chen)
As a player who has just finished a quiz, I want to see each question with my answer and the correct answer, so that I can learn from my mistakes.

### User Story 4: Track my performance (lead: Darren Kosasih)
As a returning player, I want to see my best scores, my overall average and my average in each topic across all the quizzes I have played, so that I can tell whether I am improving and which topics I should practise.

---

## Use Cases

### Use Case 1: Configure a Quiz

- **Primary actor:** Player
- **Preconditions:** The app is open on the home screen.
- **Trigger:** The player chooses **Configure Settings**.
- **Main success scenario:**
  1. The system shows the player's current quiz settings. If none have been saved yet, it shows the defaults: 10 questions, any topic, any difficulty, any question type.
  2. The player chooses the number of questions (1 to 50).
  3. The player chooses a topic from the list of available topics, or "Any Category".
  4. The player chooses a difficulty: Any, Easy, Medium or Hard.
  5. The player chooses a question type: Any, Multiple Choice or True/False.
  6. The player chooses **Save Settings**.
  7. The system stores the settings and returns the player to the home screen.
- **Extensions:**
  - 6a. The player closes the settings window without saving: the previously saved settings stay unchanged.
- **Success outcome:** The saved settings are used for the next quiz the player starts, including after the app is closed and reopened.

### Use Case 2: Take a Quiz

- **Primary actor:** Player
- **Preconditions:** The device is connected to the internet.
- **Trigger:** The player chooses **Start Quiz** on the home screen.
- **Main success scenario:**
  1. The system gets a new set of questions that matches the player's saved settings.
  2. The system shows the first question and its answer choices.
  3. The player selects an answer.
  4. The player moves to the next or previous question. The system remembers every answer selected so far and shows it again when the player returns to that question.
  5. Steps 3 and 4 repeat until the player reaches the last question.
  6. On the last question, the player chooses **Submit**.
  7. The system confirms every question has been answered, grades the quiz, and records the result (topic, difficulty, score and number of questions).
  8. The system continues with *Review Quiz Results* (Use Case 3).
- **Extensions:**
  - 1a. No questions are available for the chosen settings (for example, more questions are requested than the topic has), or the question service cannot be reached: the system tells the player and no quiz starts.
  - 6a. One or more questions are unanswered: the system tells the player how many questions are still unanswered and keeps them in the quiz. Nothing is recorded.
  - 3–6a. The player chooses **Exit**: the system closes the quiz and returns to the home screen. Nothing is recorded.
- **Success outcome:** The quiz is graded and its result is recorded for statistics.

### Use Case 3: Review Quiz Results

- **Primary actor:** Player
- **Preconditions:** The player has just submitted a quiz with every question answered.
- **Trigger:** The quiz is submitted (Use Case 2, step 8).
- **Main success scenario:**
  1. The system shows the player's score (for example, "Score: 7/10").
  2. For every question, the system shows the question, the player's answer, the correct answer, and whether the player was correct.
  3. The player scrolls through the review.
  4. The player chooses **Back to Home**.
  5. The system closes the review.
- **Success outcome:** The player has seen which questions they got right and wrong, and the correct answer to each one.

### Use Case 4: View Performance Statistics

- **Primary actor:** Player
- **Preconditions:** The app is open on the home screen.
- **Trigger:** The player chooses **View Stats**.
- **Main success scenario:**
  1. The system loads the results of every quiz the player has completed, including quizzes from earlier sessions.
  2. The system shows how many quizzes have been played and the player's overall average score as a percentage.
  3. The system shows the player's 10 best results, highest percentage first, with the topic, difficulty and score of each.
  4. The system shows the player's average score in each topic they have played.
  5. The player may choose **Refresh** to update the statistics after playing more quizzes.
- **Extensions:**
  - 1a. The player has not completed any quizzes: the system shows "No quizzes played yet."
- **Success outcome:** The player can see their best results and their average overall and by topic.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case | Status |
|-------------|--------------|--------|
| Mia Li | Use Case 1: Configure a Quiz (and the Open Trivia DB integration) | Implemented on `main` |
| Muyuan Liu | Use Case 2: Take a Quiz | Implemented on `main` |
| Qirun Chen | Use Case 3: Review Quiz Results | Implemented on the `review-results` branch; merge into `main` pending |
| Darren Kosasih | Use Case 4: View Performance Statistics | Implemented on `main` |

Each lead wrote most of their use case's interactor and its interfaces, its controller and presenter, the part of the UI that triggers it, and the UI update afterwards. The leads coordinated on shared code: the `Question`, `Quiz` and `QuizSession` entities, and the quiz screen, which Use Cases 2 and 3 share.

**Possible additions after the MVP:** continue an unfinished quiz after closing the app, and timed quizzes.

---

## Entities

All entities live in the `entity` package and depend on nothing outside it.

### Question
A single trivia question. Immutable (Java record).
- **Instance variables:** `questionContent: String`, `choices: ArrayList<String>`, `correctChoice: int` (index into `choices`)
- **Methods:** `questionContent()`, `choices()` (defensive copy), `correctChoice()`, `getChoiceCount()`
- **Rules:** must have at least one choice; `correctChoice` must be a valid index.

### Quiz
A fixed set of questions, plus how they were chosen.
- **Instance variables:** `questions: ArrayList<Question>`, `category: String`, `difficultyLevel: String`, `type: String`, `questionCount: int`
- **Methods:** `getQuestions()`, `getQuestion(int index)`, `getQuestionCount()`, `getCategory()`, `getDifficultyLevel()`, `getType()`
- **Rules:** must contain at least one question.

### QuizSession
A player's progress through one `Quiz`.
- **Instance variables:** `quiz: Quiz`, `curIndex: int`, `selectedChoices: int[]` (`-1` = unanswered), `id: int`
- **Methods:** `getQuiz()`, `getCurIndex()`, `nextQuestion()`, `prevQuestion()`, `getSelectedChoice(int index)`, `editSelectedChoices(int questionIndex, int choice)`, `submissionResult(): QuizResult`
- **Rules:** one selected choice per question; every selection must be `-1` or a valid choice index.

### QuizResult
The graded outcome of a `QuizSession`.
- **Instance variables:** `score: int`, `size: int`, `questions: ArrayList<Question>`, `correct`, `incorrect`, `unanswered: ArrayList<String>` (question numbers), plus the selected and correct choice for each question
- **Methods:** `getScore()`, `getSize()`, `getCorrect()`, `getIncorrect()`, `getUnanswered()`, `getQuestions()`

### QuizConfiguration
The player's quiz settings. Immutable (Java record).
- **Instance variables:** `questionCount: int` (1 to 50), `categoryId: Integer` (`null` = any), `difficulty: Difficulty` (`ANY`, `EASY`, `MEDIUM`, `HARD`), `questionType: QuestionType` (`ANY`, `MULTIPLE_CHOICE`, `TRUE_FALSE`), `encoding: Encoding`
- **Rules:** rejects question counts outside 1 to 50 and non-positive category IDs.

### ScoreRecord
One completed quiz, as stored for statistics. Immutable (Java record).
- **Instance variables:** `category: String`, `difficulty: String`, `score: int`, `total: int`
- **Methods:** `getPercent(): double`
- **Rules:** `total` must be positive, and `0 ≤ score ≤ total`.

```mermaid
classDiagram
    class Question {
        +String questionContent
        +ArrayList~String~ choices
        +int correctChoice
        +getChoiceCount() int
    }
    class Quiz {
        -ArrayList~Question~ questions
        -String category
        -String difficultyLevel
        -String type
        +getQuestion(int) Question
        +getQuestionCount() int
    }
    class QuizSession {
        -Quiz quiz
        -int curIndex
        -int[] selectedChoices
        +nextQuestion()
        +prevQuestion()
        +editSelectedChoices(int, int)
        +submissionResult() QuizResult
    }
    class QuizResult {
        -int score
        -int size
        +getScore() int
        +getCorrect() ArrayList~String~
        +getIncorrect() ArrayList~String~
        +getUnanswered() ArrayList~String~
    }
    class QuizConfiguration {
        +int questionCount
        +Integer categoryId
        +Difficulty difficulty
        +QuestionType questionType
    }
    class ScoreRecord {
        +String category
        +String difficulty
        +int score
        +int total
        +getPercent() double
    }
    Quiz "1" o-- "1..*" Question
    QuizSession --> Quiz
    QuizSession ..> QuizResult : creates
    QuizResult --> "1..*" Question
```

---

## API Usage

**API Name:** Open Trivia Database (Open Trivia DB)

**Documentation:** <https://opentdb.com/api_config.php>

**How it is used in the program:**
- Every quiz is built from questions fetched live from `https://opentdb.com/api.php`. The player's saved settings become request parameters: `amount` (number of questions), `category`, `difficulty` and `type`.
- Each response is converted into `Question` entities: HTML entities in the text (such as `&quot;`) are decoded, and the correct answer is shuffled in among the incorrect ones.
- The `response_code` field is checked. Any non-zero code (for example `1` = not enough questions for the request, `5` = rate limited) is treated as an error.
- The API is reached only through `OpenTriviaApiDataAccessObject`, which implements the use-case interface `QuestionDataAccessInterface`. The interactor never knows the questions come from a web API.
- JSON is parsed with [Gson](https://github.com/google/gson).

**Status:** Successfully called and fully integrated.

**Note:** Open Trivia DB allows about one request every 5 seconds from the same IP address. Starting two quizzes in quick succession returns response code 5.

---

## Data Persistence

| File | What is stored | Written when | Read when |
|------|----------------|--------------|-----------|
| `scores.txt` | One line per completed quiz: category, difficulty, score, total (tab-separated) | A quiz is submitted with all questions answered | The app starts (statistics include all earlier sessions) |
| `quizsettings.txt` | The player's saved quiz settings | The player saves settings | The app starts, the settings screen opens, and a quiz starts |

Both files are created in the working directory. `scores.txt` and `quizsettings.txt` are listed in `.gitignore`.

---

## Design Diagrams

### Clean Architecture layers

| Layer | Package(s) |
|-------|-----------|
| Enterprise business rules | `entity` |
| Application business rules | `use_case.quiz`, `use_case.stats` |
| Interface adapters | `interface_adapter.quiz`, `interface_adapter.stats` |
| Frameworks & drivers | `view` (Swing), `data_access` (files, Open Trivia DB) |
| Composition root | `app.Main` (the only class that wires every layer together) |

```mermaid
flowchart LR
    subgraph FD[Frameworks & Drivers]
        V[view<br/>HomeView, QuizView,<br/>ConfigureQuizView, StatsView]
        D[data_access<br/>OpenTriviaApiDataAccessObject,<br/>FileScoreDataAccessObject,<br/>QuizConfigFileDataAccessObject,<br/>InMemoryQuizSessionDataAccessObject]
    end
    subgraph IA[Interface Adapters]
        C[Controllers]
        P[Presenters]
        VM[ViewModels]
    end
    subgraph UC[Use Cases]
        I[Interactors]
        B[Input / Output boundaries<br/>Data access interfaces]
    end
    E[entity]

    V --> C
    V --> VM
    P --> VM
    C --> B
    P --> B
    I --> B
    I --> E
    D --> B
    D --> E
```

Dependencies point inward. Interactors depend only on entities and on interfaces they own (input/output boundaries and data access interfaces). The data access classes and presenters implement those interfaces.

### Sequence diagram: Take a Quiz (start)

```mermaid
sequenceDiagram
    actor Player
    participant HV as HomeView
    participant QC as QuizController
    participant QI as QuizInteractor
    participant QDA as QuestionDataAccessInterface<br/>(OpenTriviaApiDataAccessObject)
    participant SDA as QuizSessionDataAccessInterface
    participant QP as QuizPresenter
    participant VM as QuizViewModel
    participant QV as QuizView

    Player->>HV: click "Start Quiz"
    HV->>QC: newQuiz(savedConfiguration)
    QC->>QI: startNewQuiz(configuration)
    QI->>QDA: fetchQuestions(configuration)
    QDA-->>QI: List<Question>
    QI->>SDA: saveSession(new QuizSession)
    QI->>QP: present(QuizOutputData)
    QP->>VM: setState(QuizViewState)
    VM-->>QV: propertyChange("state")
    QV->>Player: show question 1
```

### Design notes (SOLID and design patterns)

- **Interface Segregation:** `FileScoreDataAccessObject` implements two narrow interfaces. `ScoreSaveDataAccessInterface` (used by the quiz interactor) only saves, and `StatsDataAccessInterface` (used by the stats interactor) only reads. Neither use case can call the other's methods.
- **Dependency Inversion:** `QuizInteractor` and `StatsInteractor` depend on interfaces in the `use_case` package, never on the file, API or Swing classes.
- **Extensibility:** Because the question source is behind `QuestionDataAccessInterface`, the app could switch to another trivia API, or to offline questions for testing, by adding one class and changing one line in `Main`.
- **Adapter pattern:** `OpenTriviaApiDataAccessObject` adapts the Open Trivia DB's JSON format to the `Question` entities the rest of the app uses.
- **Observer pattern:** Views listen to their ViewModel through `PropertyChangeSupport` and redraw when a presenter updates the state.

---

## How to Run

**Requirements:** Java 17 or newer, Maven, and an internet connection (questions come from Open Trivia DB).

**From IntelliJ IDEA**
1. Open the project folder. IntelliJ detects `pom.xml` and imports it as a Maven project.
2. Run `app.Main` (in `src/java/app/Main.java`).

**From the command line**
```bash
mvn compile
mvn dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp "target/classes:$(cat cp.txt)" app.Main     # on Windows, use ; instead of :
```

**Tests**
```bash
mvn test
```
Unit tests are in `src/test`. `StatsInteractorTest` covers the statistics use case with a fake presenter and in-memory data.

---

## Notes

### Project structure
```
src/java/
├── app/                 Main (composition root)
├── entity/              Question, Quiz, QuizSession, QuizResult, QuizConfiguration, ScoreRecord
├── use_case/quiz/       Configure-quiz and take-quiz interactors, boundaries, data access interfaces
├── use_case/stats/      Statistics interactor and boundaries
├── interface_adapter/   Controllers, presenters, view models, view states
├── data_access/         Open Trivia DB client, score file, settings file, in-memory session store
└── view/                Swing screens
src/test/                JUnit 5 tests
```

### Development workflow
Features are built on branches and merged into `main` through pull requests. Each pull request should update this README when it changes a user story, use case, entity or API detail.

### Known limitations
- The current quiz session is kept only in memory, so an unfinished quiz cannot be resumed after the app closes. The **Continue Past Session** button is a placeholder for this.
- Statistics label topics by their Open Trivia DB category number rather than the topic name.
