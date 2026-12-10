import javax.swing.*;
import java.awt.*;
import java.util.*;

public class AIChatbot extends JFrame {
    private JTextArea chatArea;
    private JTextField inputField;
    private final Map<Set<String>, String> knowledgeBase = new LinkedHashMap<>();

    public AIChatbot() {
        setTitle("AI FAQ Chatbot");
        setSize(500, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputField = new JTextField();
        JButton sendButton = new JButton("Send");

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        trainBot();

        appendMessage("Bot", "Hello! I'm your AI assistant. Ask me about hours, pricing, Java, or support.");

        sendButton.addActionListener(e -> handleUserInput());
        inputField.addActionListener(e -> handleUserInput());

        setVisible(true);
    }

    private void trainBot() {
        addTrainingPair("hello hi hey greetings good morning", "Hello! How can I help you today?");
        addTrainingPair("hours open close time schedule", "We are open Monday to Friday, 9:00 AM to 6:00 PM.");
        addTrainingPair("price cost pricing plan fee", "Our Basic plan is free, and the Pro plan is $19/month.");
        addTrainingPair("java programming language oop", "Java is an object-oriented, platform-independent programming language.");
        addTrainingPair("support help contact email phone", "You can reach our support team at support@example.com.");
        addTrainingPair("bye goodbye exit quit", "Goodbye! Have a great day.");
    }

    private void addTrainingPair(String keywords, String response) {
        knowledgeBase.put(tokenize(keywords), response);
    }

    // Basic NLP: normalize, strip punctuation, tokenize
    private Set<String> tokenize(String text) {
        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9\\s]", "");
        Set<String> tokens = new HashSet<>(Arrays.asList(cleaned.trim().split("\\s+")));
        tokens.remove("");
        return tokens;
    }

    // Match intent using token overlap score
    private String getResponse(String userInput) {
        Set<String> inputTokens = tokenize(userInput);
        String bestResponse = "I'm not sure I understand. Could you rephrase your question?";
        double bestScore = 0.0;

        for (Map.Entry<Set<String>, String> entry : knowledgeBase.entrySet()) {
            Set<String> keyTokens = entry.getKey();
            long matches = inputTokens.stream().filter(keyTokens::contains).count();
            double score = (double) matches / Math.sqrt(inputTokens.size() * keyTokens.size());

            if (score > bestScore && score >= 0.25) {
                bestScore = score;
                bestResponse = entry.getValue();
            }
        }
        return bestResponse;
    }

    private void handleUserInput() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        appendMessage("You", text);
        inputField.setText("");
        appendMessage("Bot", getResponse(text));
    }

    private void appendMessage(String sender, String message) {
        chatArea.append(sender + ": " + message + "\n\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AIChatbot::new);
    }
}