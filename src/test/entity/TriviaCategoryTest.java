package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TriviaCategoryTest {

    @Test
    void categoryNumbersHaveTopicNames() {
        assertEquals("General Knowledge", TriviaCategory.nameOf(9));
        assertEquals("Mathematics", TriviaCategory.nameOf(19));
        assertEquals("Cartoon & Animations", TriviaCategory.nameOf(32));
    }

    @Test
    void noCategoryMeansAnyCategory() {
        assertEquals("Any Category", TriviaCategory.nameOf(null));
    }

    @Test
    void unknownNumberStillGetsAReadableName() {
        assertEquals("Category 99", TriviaCategory.nameOf(99));
    }

    @Test
    void listsAllTwentyFourTopicsInOrder() {
        assertEquals(24, TriviaCategory.all().size());
        assertEquals(9, TriviaCategory.all().keySet().iterator().next());
    }

    @Test
    void olderStoredCategoriesAreShownAsNames() {
        assertEquals("Mathematics", TriviaCategory.displayName("19"));
        assertEquals("Japanese Anime & Manga", TriviaCategory.displayName("31"));
        assertEquals("Any Category", TriviaCategory.displayName("Any"));
        assertEquals("Any Category", TriviaCategory.displayName(""));
    }

    @Test
    void namesAreLeftAsTheyAre() {
        assertEquals("Mathematics", TriviaCategory.displayName("Mathematics"));
        assertEquals("Music", TriviaCategory.displayName("Music"));
    }
}
