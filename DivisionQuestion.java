public class DivisionQuestion extends Question {

    public DivisionQuestion(int level) {
        super(level);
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
            min = 3;
            max = 15;
        } else {
            min = 5;
            max = 20 + (level - 3) * 5;
        }

        int quotient = min + RNG.nextInt(max - min + 1);
        int divisor = min + RNG.nextInt(max - min + 1);
        int dividend = quotient * divisor;

        topic = "Division";
        prompt = dividend + " \u00F7 " + divisor; // Displays ÷
        correctAnswer = String.valueOf(quotient);
    }
}
