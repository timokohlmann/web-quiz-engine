package engine.controller;


import engine.model.*;
import engine.repository.QuizCompletionRepository;
import engine.repository.QuizRepository;
import engine.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;


@RestController
@RequestMapping
public class QuizController {

    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final QuizCompletionRepository quizCompletionRepository;

    public QuizController(
            QuizRepository quizRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            QuizCompletionRepository quizCompletionRepository) {
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.quizCompletionRepository = quizCompletionRepository;
    }

    @GetMapping(value = "/api/quizzes")
    public Page<Quiz> getAllQuizzes(@RequestParam(defaultValue = "0") int page) {

        return quizRepository.findAll(
                PageRequest.of(page,10, Sort.by("id").ascending())
        );
    }


    @GetMapping(value = "/api/quizzes/{id}")
    public Quiz getQuizByID(@PathVariable int id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quiz not found"
                ));
    }

    @GetMapping("/api/quizzes/completed")
    public Page<QuizCompletionDTO> getCompletedQuizzes(@RequestParam(defaultValue = "0") int page,
                                                       Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new  ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        return quizCompletionRepository
                .findByUserOrderByCompletedAtDesc(
                        user, PageRequest.of(page,10))
                .map(QuizCompletionDTO::new);

    }


    @PostMapping(value = {"/api/quizzes"})
    public Quiz createQuiz(@Valid @RequestBody Quiz quiz, Authentication authentication) {
        User author = userRepository.findByEmail(authentication.getName()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found")
        );
        quiz.setAuthor(author);
        return quizRepository.save(quiz);
    }

    @PostMapping("/api/quizzes/{id}/solve")
    public Answer postAnswer(
            @PathVariable("id") int id,
            @RequestBody QuizSubmission submission,
            Authentication authentication) {
        Quiz quiz = getQuizByID(id);
        int[] selectedAnswer = submission.getAnswer();

        int[] selectedCopy = selectedAnswer.clone();
        int[] correctCopy = quiz.getAnswer().stream()
                .mapToInt(Integer::intValue)
                .toArray();

        Arrays.sort(selectedCopy);
        Arrays.sort(correctCopy);

        boolean correct = Arrays.equals(selectedCopy, correctCopy);
        if (correct) {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED, "User not found"));

            QuizCompletion completion = new  QuizCompletion(
                    quiz.getId(),
                    user,
                    OffsetDateTime.now(ZoneOffset.UTC)
            );

            quizCompletionRepository.save(completion);
            return new Answer(true, "Congratulations, you're right!");
        } else {
            return new Answer(false, "Wrong answer! Please, try again.");

        }
    }

    @PostMapping("/api/register")
    public void registerUser(@Valid @RequestBody User user) {

       if (userRepository.existsByEmail(user.getEmail()))
        throw new ResponseStatusException(
               HttpStatus.BAD_REQUEST,
               "Email already registered."
       );

       user.setPassword(passwordEncoder.encode(user.getPassword()));
       userRepository.save(user);

    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/api/quizzes/{id}")
    public void deleteQuiz(@PathVariable int id, Authentication authentication) {
        Quiz quiz = getQuizByID(id);
        if (quiz.getAuthor() == null ||
                !quiz.getAuthor().getEmail().equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not the author of this quiz"
            );
        }
        quizRepository.deleteById(id);
    }
}
