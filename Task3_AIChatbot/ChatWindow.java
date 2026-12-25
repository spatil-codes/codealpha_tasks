import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class ChatWindow extends JFrame {

    private final ChatBot chatBot;

    private final JTextArea chatArea;
    private final JTextField inputField;
    private final JButton sendButton;
    private final JButton clearButton;

    public ChatWindow() {
        chatBot = new ChatBot();

        // Configure the main application window.
        setTitle("FAQ Chatbot - Student Help Desk");
        setSize(650, 550);
        setMinimumSize(new Dimension(450, 400));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Create a non-editable area for displaying messages.
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        chatArea.setBackground(new Color(248, 249, 252));
        chatArea.setForeground(new Color(35, 35, 35));
        chatArea.setMargin(new java.awt.Insets(12, 12, 12, 12));

        // Add scrolling so older messages remain accessible.
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10));

        add(scrollPane, BorderLayout.CENTER);

        // Create the message input field and buttons.
        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 15));

        sendButton = new JButton("Send");
        clearButton = new JButton("Clear");

        sendButton.setFocusPainted(false);
        clearButton.setFocusPainted(false);

        // Arrange the input controls along the bottom.
        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 5, 0));

        buttonPanel.add(sendButton);
        buttonPanel.add(clearButton);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        add(inputPanel, BorderLayout.SOUTH);

        // Both clicking Send and pressing Enter send the message.
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        // Clear the chat and display the welcome message again.
        clearButton.addActionListener(e -> {
            chatArea.setText("");
            showWelcomeMessage();
        });

        // Display a welcome message when the application opens.
        showWelcomeMessage();
    }

    // Displays the initial greeting and supported topics.
    private void showWelcomeMessage() {
        appendMessage("Bot",
                "Welcome to the Student Help Desk!\n"
                + "I'm your FAQ Chatbot. You can ask me about "
                + "admissions, fees, courses, scholarships, timings, "
                + "hostel, exams, results, placements, and more.\n"
                + "How can I help you today?");
    }

    // Reads, validates, and sends the user's message to the chatbot.
    private void sendMessage() {
        String message = inputField.getText().trim();

        // Do not process empty messages.
        if (message.isEmpty()) {
            return;
        }

        appendMessage("You", message);
        inputField.setText("");

        String response = chatBot.getResponse(message);
        appendMessage("Bot", response);

        // Return the cursor to the input field for the next message.
        inputField.requestFocusInWindow();
    }

    // Adds a clearly labelled message and scrolls to the latest one.
    private void appendMessage(String sender, String message) {
        chatArea.append(sender + ": " + message + "\n\n");

        // Move the caret to the end so the newest message is visible.
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    // Launches the GUI on Swing's Event Dispatch Thread.
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            ChatWindow window = new ChatWindow();
            window.setVisible(true);
        });
    }
}