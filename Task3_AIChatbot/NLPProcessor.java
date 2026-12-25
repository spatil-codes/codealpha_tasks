import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NLPProcessor {

    // Common words that do not help identify the user's question.
    private final Set<String> stopWords = new HashSet<>(Arrays.asList(
        "a", "an", "the", "is", "are", "was", "were",
        "what", "how", "when", "where", "why", "who",
        "do", "does", "did", "can", "could", "would",
        "should", "i", "me", "my", "we", "our", "you",
        "your", "it", "to", "of", "in", "on", "for",
        "and", "or", "with", "at", "about", "please",
        "tell", "be", "am", "this", "that", "have", "has"
    ));

    // Preprocesses a sentence and returns its meaningful words.
    public List<String> process(String text) {
        List<String> words = new ArrayList<>();

        if (text == null || text.trim().isEmpty()) {
            return words;
        }

        // Step 1: Convert the text to lowercase.
        String cleanedText = text.toLowerCase();

        // Step 2: Replace punctuation with spaces.
        cleanedText = cleanedText.replaceAll("[^a-z0-9\\s]", " ");

        // Step 3: Tokenize the text into individual words.
        String[] tokens = cleanedText.trim().split("\\s+");

        // Step 4: Remove stop words and apply stemming.
        for (String token : tokens) {
            if (token.isEmpty() || stopWords.contains(token)) {
                continue;
            }

            String stemmedWord = stem(token);

            if (!stemmedWord.isEmpty()
                    && !stopWords.contains(stemmedWord)) {
                words.add(stemmedWord);
            }
        }

        return words;
    }

    // Applies simple suffix removal, not a full linguistic stemmer.
    private String stem(String word) {
        if (word.length() > 4 && word.endsWith("ing")) {
            word = word.substring(0, word.length() - 3);
        } else if (word.length() > 3 && word.endsWith("ed")) {
            word = word.substring(0, word.length() - 2);
        } else if (word.length() > 3 && word.endsWith("s")) {
            word = word.substring(0, word.length() - 1);
        }

        return word;
    }
}