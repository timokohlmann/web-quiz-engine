package engine.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.OffsetDateTime;

public class QuizCompletionDTO {

    private final int id;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private final OffsetDateTime completedAt;

    public QuizCompletionDTO(QuizCompletion completion) {
        this.id = completion.getQuizId();
        this.completedAt = completion.getCompletedAt();
    }

    public int getId() {
        return id;
    }

    public OffsetDateTime getCompletedAt() {
        return completedAt;
    }

}
