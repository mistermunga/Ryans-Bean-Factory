package xyz.ryansbeanfactory.gimmick.trivia;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/trivia")
@RequiredArgsConstructor
public class TriviaController {

    private final TriviaGameService triviaGameService;
    private final EventLoader eventLoader;

    private static final String SESSION_KEY = "TRIVIA_UNLOCKED";
    private static final String SCORE_KEY = "TRIVIA_SCORE";
    private static final String CURRENT_QUESTION_KEY = "CURRENT_QUESTION";
    private static final String ARRANGE_QUESTION_KEY = "ARRANGE_QUESTION";

    private static final int DAY = 27;
    private static final int MONTH = 11;
    private static final int YEAR = 1975;

    @GetMapping("/game")
    public String game(HttpSession session, Model model) {
        Boolean unlocked = (Boolean) session.getAttribute(SESSION_KEY);

        if (unlocked == null || !unlocked) {
            return "redirect:/trivia/login";
        }

        // Initialize score if not present
        if (session.getAttribute(SCORE_KEY) == null) {
            session.setAttribute(SCORE_KEY, 0);
        }

        model.addAttribute("score", session.getAttribute(SCORE_KEY));
        model.addAttribute("eventsLoaded", eventLoader.isReady());

        return "trivia/game";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "trivia/login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam int day,
            @RequestParam int month,
            @RequestParam int year,
            HttpSession session,
            Model model
    ) {
        if (day == DAY && month == MONTH && year == YEAR) {
            session.setAttribute(SESSION_KEY, true);
            session.setAttribute(SCORE_KEY, 0);
            return "redirect:/trivia/game";
        }

        model.addAttribute(
                "error",
                "Ooof, no trivia for you!"
        );
        return "trivia/login";
    }

    // === API Endpoints for Game Logic ===

    /**
     * GET /trivia/api/guess-the-year
     * Generate a new "Guess the Year" question
     */
    @GetMapping("/api/guess-the-year")
    @ResponseBody
    public ResponseEntity<?> getGuessTheYearQuestion(
            @RequestParam(required = false) String type,
            HttpSession session) {
        if (!isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        if (!eventLoader.isReady()) {
            return ResponseEntity.status(503).body(Map.of("error", "Events are still loading"));
        }

        try {
            EventNov.EventType filterType = null;
            if (type != null && !type.equalsIgnoreCase("ALL")) {
                filterType = EventNov.EventType.valueOf(type.toUpperCase());
            }

            TriviaGameService.GuessTheYearQuestion question =
                    triviaGameService.generateGuessTheYearQuestion(filterType);

            // Store correct answer in session
            session.setAttribute(CURRENT_QUESTION_KEY, question.getCorrectAnswer());

            Map<String, Object> response = new HashMap<>();
            response.put("question", question.getQuestion());
            response.put("options", question.getOptions());
            response.put("link", question.getLink());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /trivia/api/guess-the-year/check
     * Check the user's guess
     */
    @PostMapping("/api/guess-the-year/check")
    @ResponseBody
    public ResponseEntity<?> checkGuess(
            @RequestParam int guess,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Integer correctAnswer = (Integer) session.getAttribute(CURRENT_QUESTION_KEY);
        if (correctAnswer == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "No active question"));
        }

        boolean correct = triviaGameService.checkGuess(guess, correctAnswer);

        if (correct) {
            int currentScore = (int) session.getAttribute(SCORE_KEY);
            session.setAttribute(SCORE_KEY, currentScore + 1);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("correct", correct);
        response.put("message", correct ? "Correct!" : "Wrong! The correct year was " + correctAnswer + ".");
        response.put("score", session.getAttribute(SCORE_KEY));

        // Clear the current question
        session.removeAttribute(CURRENT_QUESTION_KEY);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /trivia/api/arrange-chronologically
     * Generate a chronological arrangement question
     */
    @GetMapping("/api/arrange-chronologically")
    @ResponseBody
    public ResponseEntity<?> getArrangeQuestion(
            @RequestParam(defaultValue = "4") int count,
            @RequestParam(required = false) String type,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        if (!eventLoader.isReady()) {
            return ResponseEntity.status(503).body(Map.of("error", "Events are still loading"));
        }

        if (count < 2 || count > 10) {
            return ResponseEntity.badRequest().body(Map.of("error", "Count must be between 2 and 10"));
        }

        try {
            EventNov.EventType filterType = null;
            if (type != null && !type.equalsIgnoreCase("ALL")) {
                filterType = EventNov.EventType.valueOf(type.toUpperCase());
            }

            TriviaGameService.ArrangeChronologicallyQuestion question =
                    triviaGameService.generateArrangeQuestion(count, filterType);

            // Store question in session for validation
            session.setAttribute(ARRANGE_QUESTION_KEY, question);

            Map<String, Object> response = new HashMap<>();
            response.put("events", question.getDisplayItems());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /trivia/api/arrange-chronologically/check
     * Check the user's arrangement
     */
    @PostMapping("/api/arrange-chronologically/check")
    @ResponseBody
    public ResponseEntity<?> checkArrangement(
            @RequestBody List<Integer> userSequence,
            HttpSession session) {

        if (!isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        TriviaGameService.ArrangeChronologicallyQuestion question =
                (TriviaGameService.ArrangeChronologicallyQuestion) session.getAttribute(ARRANGE_QUESTION_KEY);

        if (question == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "No active question"));
        }

        TriviaGameService.ArrangementResult result =
                triviaGameService.validateArrangement(userSequence, question);

        if (result.isCorrect()) {
            int currentScore = (int) session.getAttribute(SCORE_KEY);
            session.setAttribute(SCORE_KEY, currentScore + userSequence.size());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("correct", result.isCorrect());
        response.put("message", result.getMessage());
        response.put("score", session.getAttribute(SCORE_KEY));

        if (!result.isCorrect()) {
            response.put("correctEvents", result.getCorrectEvents());
        }

        // Clear the current question
        session.removeAttribute(ARRANGE_QUESTION_KEY);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /trivia/api/score
     * Get current score
     */
    @GetMapping("/api/score")
    @ResponseBody
    public ResponseEntity<?> getScore(HttpSession session) {
        if (!isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Integer score = (Integer) session.getAttribute(SCORE_KEY);
        return ResponseEntity.ok(Map.of("score", score != null ? score : 0));
    }

    /**
     * POST /trivia/api/reset-score
     * Reset the score
     */
    @PostMapping("/api/reset-score")
    @ResponseBody
    public ResponseEntity<?> resetScore(HttpSession session) {
        if (!isAuthenticated(session)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        session.setAttribute(SCORE_KEY, 0);
        return ResponseEntity.ok(Map.of("score", 0, "message", "Score reset"));
    }

    private boolean isAuthenticated(HttpSession session) {
        Boolean unlocked = (Boolean) session.getAttribute(SESSION_KEY);
        return unlocked != null && unlocked;
    }
}