package xyz.ryansbeanfactory.gimmick.trivia;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import xyz.ryansbeanfactory.gimmick.trivia.EventNov.EventType;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TriviaGameService {

    private final EventLoader eventLoader;

    /**
     * Generate a "Guess the Year" question
     */
    public GuessTheYearQuestion generateGuessTheYearQuestion(EventType filterType) {
        List<EventNov> events = eventLoader.getEventNovList();
        if (events.isEmpty()) {
            throw new IllegalStateException("No events loaded");
        }

        // Filter by type if specified
        if (filterType != null) {
            events = events.stream()
                    .filter(e -> e.getType() == filterType)
                    .toList();

            if (events.isEmpty()) {
                throw new IllegalStateException("No events of type " + filterType + " available");
            }
        }

        // Pick a random fact
        Random random = new Random();
        EventNov fact = events.get(random.nextInt(events.size()));
        int answer = fact.getYear();

        // Get all unique years sorted
        List<Integer> allYears = events.stream()
                .map(EventNov::getYear)
                .distinct()
                .sorted()
                .toList();

        int idx = allYears.indexOf(answer);

        // Find the nearest year (same logic as Python)
        Integer nearestYear = null;
        if (idx > 0 && (idx + 1 >= allYears.size() ||
                Math.abs(allYears.get(idx - 1) - answer) < Math.abs(allYears.get(idx + 1) - answer))) {
            nearestYear = allYears.get(idx - 1);
        } else if (idx + 1 < allYears.size()) {
            nearestYear = allYears.get(idx + 1);
        }

        // Get 2 random years (excluding answer and nearest)
        final Integer finalNearestYear = nearestYear;
        List<Integer> otherYears = allYears.stream()
                .filter(year -> !year.equals(answer) && !year.equals(finalNearestYear))
                .collect(Collectors.toList());

        Collections.shuffle(otherYears);
        List<Integer> randomYears = otherYears.subList(0, Math.min(2, otherYears.size()));

        // Combine options and shuffle
        List<Integer> options = new ArrayList<>();
        options.add(answer);
        if (nearestYear != null) {
            options.add(nearestYear);
        }
        options.addAll(randomYears);
        Collections.shuffle(options);

        // Format the question based on type
        String questionText = formatQuestion(fact);

        return new GuessTheYearQuestion(questionText, options, answer, fact.getLink());
    }

    /**
     * Check if the user's guess is correct
     */
    public boolean checkGuess(int guess, int correctAnswer) {
        return guess == correctAnswer;
    }

    /**
     * Generate an "Arrange Chronologically" question
     */
    public ArrangeChronologicallyQuestion generateArrangeQuestion(int numberOfEvents, EventType filterType) {
        List<EventNov> events = eventLoader.getEventNovList();
        if (events.isEmpty()) {
            throw new IllegalStateException("No events loaded");
        }

        // Filter by type if specified
        if (filterType != null) {
            events = events.stream()
                    .filter(e -> e.getType() == filterType)
                    .collect(Collectors.toList());

            if (events.isEmpty()) {
                throw new IllegalStateException("No events of type " + filterType + " available");
            }
        }

        if (numberOfEvents > events.size()) {
            numberOfEvents = events.size();
        }

        // Sample random facts and sort by year
        Collections.shuffle(events);
        List<EventNov> selectedFacts = events.stream()
                .limit(numberOfEvents)
                .sorted(Comparator.comparingInt(EventNov::getYear))
                .collect(Collectors.toList());

        // Create shuffled display list
        List<EventNov> shuffledFacts = new ArrayList<>(selectedFacts);
        Collections.shuffle(shuffledFacts);

        // Create display items
        List<EventDisplay> displayItems = new ArrayList<>();
        for (int i = 0; i < shuffledFacts.size(); i++) {
            EventNov event = shuffledFacts.get(i);
            displayItems.add(new EventDisplay(
                    i + 1,
                    event.getContent(),
                    event.getType().toString()
            ));
        }

        // Store the correct order (indices in the shuffled list)
        List<Integer> correctOrder = new ArrayList<>();
        for (EventNov correctEvent : selectedFacts) {
            correctOrder.add(shuffledFacts.indexOf(correctEvent) + 1);
        }

        return new ArrangeChronologicallyQuestion(displayItems, correctOrder, selectedFacts);
    }

    /**
     * Check if the user's arrangement is correct
     */
    public boolean checkArrangement(List<Integer> userSequence, List<Integer> correctOrder) {
        return userSequence.equals(correctOrder);
    }

    /**
     * Validate user's chronological arrangement
     */
    public ArrangementResult validateArrangement(List<Integer> userSequence,
                                                 ArrangeChronologicallyQuestion question) {
        List<EventDisplay> displayItems = question.getDisplayItems();

        // Validate input
        if (userSequence.size() != displayItems.size()) {
            return new ArrangementResult(false, "Invalid input length", null);
        }

        for (int idx : userSequence) {
            if (idx < 1 || idx > displayItems.size()) {
                return new ArrangementResult(false, "Invalid index in sequence", null);
            }
        }

        // Build a map from display index to the actual event
        Map<Integer, EventNov> indexToEvent = new HashMap<>();
        for (int i = 0; i < displayItems.size(); i++) {
            EventDisplay display = displayItems.get(i);
            indexToEvent.put(display.getIndex(), question.getCorrectEvents().get(i));
        }

        // Get years in user's order
        List<Integer> userYears = new ArrayList<>();
        for (int idx : userSequence) {
            userYears.add(indexToEvent.get(idx).getYear());
        }

        // Check if sorted (allow equal years)
        boolean isCorrect = true;
        for (int i = 0; i < userYears.size() - 1; i++) {
            if (userYears.get(i) > userYears.get(i + 1)) {
                isCorrect = false;
                break;
            }
        }

        return new ArrangementResult(isCorrect,
                isCorrect ? "Correct!" : "Wrong order!",
                question.getCorrectEvents());
    }

    private String formatQuestion(EventNov fact) {
        return switch (fact.getType()) {
            case BIRTH -> "When was " + fact.getContent() + " born?";
            case DEATH -> "When did " + fact.getContent() + " die?";
            default -> fact.getContent();
        };
    }

    // DTOs for responses
    public static class GuessTheYearQuestion {
        private final String question;
        private final List<Integer> options;
        private final int correctAnswer;
        private final String link;

        public GuessTheYearQuestion(String question, List<Integer> options,
                                    int correctAnswer, String link) {
            this.question = question;
            this.options = options;
            this.correctAnswer = correctAnswer;
            this.link = link;
        }

        public String getQuestion() { return question; }
        public List<Integer> getOptions() { return options; }
        public int getCorrectAnswer() { return correctAnswer; }
        public String getLink() { return link; }
    }

    public static class EventDisplay {
        private final int index;
        private final String content;
        private final String type;

        public EventDisplay(int index, String content, String type) {
            this.index = index;
            this.content = content;
            this.type = type;
        }

        public int getIndex() { return index; }
        public String getContent() { return content; }
        public String getType() { return type; }
    }

    public static class ArrangeChronologicallyQuestion {
        private final List<EventDisplay> displayItems;
        private final List<Integer> correctOrder;
        private final List<EventNov> correctEvents;

        public ArrangeChronologicallyQuestion(List<EventDisplay> displayItems,
                                              List<Integer> correctOrder,
                                              List<EventNov> correctEvents) {
            this.displayItems = displayItems;
            this.correctOrder = correctOrder;
            this.correctEvents = correctEvents;
        }

        public List<EventDisplay> getDisplayItems() { return displayItems; }
        public List<Integer> getCorrectOrder() { return correctOrder; }
        public List<EventNov> getCorrectEvents() { return correctEvents; }
    }

    public static class ArrangementResult {
        private final boolean correct;
        private final String message;
        private final List<EventNov> correctEvents;

        public ArrangementResult(boolean correct, String message, List<EventNov> correctEvents) {
            this.correct = correct;
            this.message = message;
            this.correctEvents = correctEvents;
        }

        public boolean isCorrect() { return correct; }
        public String getMessage() { return message; }
        public List<EventNov> getCorrectEvents() { return correctEvents; }
    }
}