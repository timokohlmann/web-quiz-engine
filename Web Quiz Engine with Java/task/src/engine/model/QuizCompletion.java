package engine.model;

import jakarta.persistence.*;


import java.time.OffsetDateTime;

@Entity
public class QuizCompletion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int quizId;

    @ManyToOne
    private User user;

    private OffsetDateTime completedAt;

    public QuizCompletion() {

    }

    public QuizCompletion(int quizId, User user, OffsetDateTime completedAt){
        this.quizId = quizId;
        this.user = user;
        this.completedAt = completedAt;
    }

    public int getId() {
        return id;
    }

    public int getQuizId() {
        return quizId;
    }

    public User getUser() {
        return user;
    }

    public OffsetDateTime getCompletedAt() {
        return completedAt;
    }

}
