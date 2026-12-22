public class EasyQuestion extends Question {
    private final String operation;

    public EasyQuestion(String operation, int level) {
        super(level);
        this.operation = operation.trim().toLowerCase();
        generate();
    }

    @Override
    public void generate() {
        int min;
        int max;

        if (level == 1) {
            min = 1;
            max = 10;
        } else if (level == 2) {
            min = 5;
            max = 20;
        } else {
            // Level 3 and above keep scaling gently
            min = 10;
            max = 35 + (level - 3) * 10;
        }

        int num1 = min + RNG.nextInt(max - min + 1);
        int num2 = min + RNG.nextInt(max - min + 1);

        switch (operation) {
            case "addition":
                topic = "Addition";
                prompt = num1 + " + " + num2;
                correctAnswer = String.valueOf(num1 + num2);
                break;
            case "subtraction":
                topic = "Subtraction";
                prompt = num1 + " - " + num2;
                correctAnswer = String.valueOf(num1 - num2);
                break;
            case "multiplication":
                topic = "Multiplication";
                prompt = num1 + " \u00D7 " + num2; // Displays ×
                correctAnswer = String.valueOf(num1 * num2);
                break;
            default:
                throw new IllegalArgumentException("Unknown operation: " + operation);
        }
    }
}