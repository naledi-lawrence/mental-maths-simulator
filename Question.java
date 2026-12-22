import java.util.Random;

public abstract class Question {
    protected static final Random RNG = new Random();

    protected String prompt;
    protected String correctAnswer;
    protected String topic;
    protected int level;

    public Question(int level) {
        this.level = Math.max(1, level); // Safety: level is always at least 1
    }

    public abstract void generate();

    public String getPrompt() {
        return prompt;
    }

    public String getTopic() {
        return topic;
    }

    public int getLevel() {
        return level;
    }

    public boolean checkAnswer(String userInput) {
        return correctAnswer.equals(userInput.trim());
    }
}