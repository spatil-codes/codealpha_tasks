import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatBot {

    private final NLPProcessor nlpProcessor;
    private final KnowledgeBase knowledgeBase;

    public ChatBot() {
        nlpProcessor = new NLPProcessor();
        knowledgeBase = new KnowledgeBase();
    }

    // Processes a message and returns the most relevant response.
    public String getResponse(String input) {

        if (input == null || input.trim().isEmpty()) {
            return "Please type a question so I can help you.";
        }

        String message = input.trim().toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .trim()
                .replaceAll("\\s+", " ");

        // Handle common conversation messages first.
        if (isGreeting(message)) {
            return "Hello! Welcome to the Student Help Desk. "
                    + "How can I help you today?";
        }

        if (isThanks(message)) {
            return "You're welcome! I'm happy to help. "
                    + "Feel free to ask another question.";
        }

        if (isGoodbye(message)) {
            return "Goodbye! Best wishes for your studies. "
                    + "Have a great day!";
        }

        // Process the user's message into meaningful words.
        List<String> userWords = nlpProcessor.process(input);

        if (userWords.isEmpty()) {
            return getFallbackMessage();
        }

        Set<String> userWordSet = new HashSet<>(userWords);

        KnowledgeBase.FAQ bestFAQ = null;
        int highestScore = 0;

        // Score each FAQ by counting matching processed keywords.
        for (KnowledgeBase.FAQ faq : knowledgeBase.getFAQs()) {

            List<String> processedKeywords =
                    nlpProcessor.process(String.join(" ", faq.getKeywords()));

            Set<String> keywordSet = new HashSet<>(processedKeywords);

            int score = 0;

            for (String word : userWordSet) {
                if (keywordSet.contains(word)) {
                    score++;
                }
            }

            // Keep the FAQ with the highest score.
            if (score > highestScore) {
                highestScore = score;
                bestFAQ = faq;
            }
        }

        if (bestFAQ != null) {
            return bestFAQ.getAnswer();
        }

        return getFallbackMessage();
    }

    private boolean isGreeting(String message) {
        return message.matches(
            "^(hi|hello|hey|good morning|good afternoon|good evening)$"
        );
    }

    private boolean isThanks(String message) {
        return message.matches(
            "^(thanks|thank you|thank you very much|thanks a lot)$"
        );
    }

    private boolean isGoodbye(String message) {
        return message.matches(
            "^(bye|goodbye|see you|see you later|take care)$"
        );
    }

    // Suggests topics when no FAQ keyword matches.
    private String getFallbackMessage() {
        return "Sorry, I couldn't find a matching answer. "
                + "You can ask me about admissions, fees, courses, "
                + "scholarships, timings, hostel, exams, results, "
                + "placements, internships, library, attendance, "
                + "transport, events, faculty, or contact details.";
    }
}