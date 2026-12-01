package entity;

public record ScoreRecord(String category, String difficulty, int score, int total) {
    public ScoreRecord {
        if (total <= 0) {
            throw new IllegalArgumentException("Total must be positive");
        }
        if (score < 0 || score > total) {
            throw new IllegalArgumentException("Score must be between 0 and total");
        }
    }

    public double getPercent() {
        return 100.0 * score / total;
    }
}
