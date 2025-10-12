package com.mycompany.PROGpoe1;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;


public class Message {
    
  private final String messageID;
    private final int messageNumber;
    private final String recipient;
    private final String message;
    private String messageHash;
    private boolean sent = false;

    
    private static int totalMessages = 0;
    private static final List<Message> sentMessages = new ArrayList<>();
    private static final List<Message> storedMessages = new ArrayList<>();
    private static final List<Message> disregardedMessages = new ArrayList<>();
    private static final List<String> messageHashes = new ArrayList<>();
    private static final List<String> messageIDs = new ArrayList<>();

    
    public Message(String recipient, String message) {
        this.messageID = generateMessageID();
        this.messageNumber = totalMessages + 1;
        this.recipient = recipient;
        this.message = message;
        this.messageHash = createMessageHash(); 
    }

    private String generateMessageID() {
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(rnd.nextInt(10));
        }
        return sb.toString();
    }

   
    public boolean checkMessageID() {
        return this.messageID != null && this.messageID.length() <= 10;
    }

   
    public int checkRecipientCell() {
        String regex = "^\\+[0-9]{10,12}$";
        if (recipient != null && Pattern.matches(regex, recipient)) {
            return recipient.length();
        } else {
            return -1;
        }
    }

   
    public String createMessageHash() {
        String idPart = messageID.length() >= 2 ? messageID.substring(0, 2) : messageID;
        String firstLast = "";
        if (message != null && !message.trim().isEmpty()) {
            String[] words = message.trim().split("\\s+");
            String first = words[0].replaceAll("[^A-Za-z0-9]", "");
            String last = words[words.length - 1].replaceAll("[^A-Za-z0-9]", "");
            firstLast = (first + last).toUpperCase();
        }
        String hash = idPart + ":" + messageNumber + ":" + firstLast;
        this.messageHash = hash;

        // Add to static lists for tracking
        messageHashes.add(hash);
        messageIDs.add(messageID);

        return hash;
    }


    public String SentMessage() {
        String input = JOptionPane.showInputDialog(
                null,
                "Choose option:\n1 - Send Message\n2 - Disregard Message\n3 - Store Message",
                "Send / Store / Disregard",
                JOptionPane.QUESTION_MESSAGE
        );
        try {
            int option = Integer.parseInt(input);
            return SentMessage(option);
        } catch (Exception ex) {
            return "Invalid selection.";
        }
    }

   
    public String SentMessage(int option) {
        // Message length check (POE expects 250 chars max)
        int maxLen = 250;
        if (message != null && message.length() > maxLen) {
            int over = message.length() - maxLen;
            return String.format("Message exceeds 250 characters by %d, please reduce size.", over);
        }

        switch (option) {
            case 1:
                // Send
                sentMessages.add(this);
                totalMessages++;
                this.sent = true;
                return "Message successfully sent.";
            case 2:
                // Disregard
                disregardedMessages.add(this);
                return "Press 0 to delete message.";
            case 3:
                // Store
                storedMessages.add(this);
                try {
                    storeMessage(); // persist to file (NDJSON)
                } catch (IOException ioe) {
                    return "Failed to store message: " + ioe.getMessage();
                }
                return "Message successfully stored.";
            default:
                return "Invalid option.";
        }
    }

   
    public String printMessages() {
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            sb.append("MessageID: ").append(m.messageID)
              .append(", MessageHash: ").append(m.messageHash)
              .append(", Recipient: ").append(m.recipient)
              .append(", Message: ").append(m.message)
              .append(System.lineSeparator());
        }
        return sb.toString();
    }

   
    public int returnTotalMessagess() {
        return totalMessages;
    }

   
    public void storeMessage() throws IOException {
        String json = String.format(
                "{\"messageID\":\"%s\",\"messageHash\":\"%s\",\"recipient\":\"%s\",\"message\":\"%s\"}",
                escapeForJson(messageID),
                escapeForJson(messageHash),
                escapeForJson(recipient),
                escapeForJson(message)
        );
        try (FileWriter fw = new FileWriter("stored_messages.json", true)) {
            fw.write(json);
            fw.write(System.lineSeparator());
        }
    }

    private String escapeForJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

   
    public String getMessageID() { return messageID; }
    public String getRecipient() { return recipient; }
    public String getMessage() { return message; }
    public String getMessageHash() { return messageHash; }

    public static List<Message> getSentMessages() { return sentMessages; }
    public static List<Message> getStoredMessages() { return storedMessages; }
    public static List<Message> getDisregardedMessages() { return disregardedMessages; }
    public static List<String> getMessageHashes() { return messageHashes; }
    public static List<String> getMessageIDs() { return messageIDs; }

}
