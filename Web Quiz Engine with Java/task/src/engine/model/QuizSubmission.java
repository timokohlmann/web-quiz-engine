package engine.model;

public class QuizSubmission {
    private int[] answer = new int[0];

    public int[] getAnswer() {
        return answer;
    }

    public void setAnswer(int[] answer) {
        this.answer = answer == null ? new int[0] : answer;
    }
}