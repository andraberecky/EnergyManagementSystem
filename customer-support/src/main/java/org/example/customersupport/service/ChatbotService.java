package org.example.customersupport.service;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class ChatbotService {

    private final GeminiService geminiService;

    public ChatbotService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public String generateResponse(String message) {
        String input = message.toLowerCase(Locale.ROOT).trim();

        if (input.matches(".*\\b(hello|hi|hey)\\b.*")) {
            return "Hello! Welcome to Energy Management System. How can I help you?";
        }

        if (input.contains("devices")) {
            return "You have a button in the top right corner in order to see your devices.";
        }

        if (input.contains("consumption")) {
            return "You can check your energy consumption by pressing the Consumption button.";
        }

        if (input.contains("overconsumption")) {
            return "Overconsumption occurs when the maximum consumption is smaller than the measured consumption. " +
                    "When this happens, you will receive a notification.";
        }

        if (input.contains("notifications")) {
            return "You can view your notifications in real time by pressing the Notifications button.";
        }

        if (input.contains("admin")) {
            return "If you need more help, you can contact the administrator.";
        }

        if (input.contains("device status") || input.contains("status")) {
            return "You can check your device information and status in the Devices section.";
        }

        if (input.contains("energy saving") || input.contains("save energy")) {
            return "You can save energy by turning off devices when you don't need them and keeping an eye on their consumption.";
        }

        if (input.contains("history")) {
            return "You can check your previous energy consumption in the Consumption section.";
        }

        if (input.matches(".*\\b(thanks|thank you)\\b.*")) {
            return "You're welcome! I'm happy to help.";
        }

        try {
            return geminiService.generateResponse(message);
        } catch (Exception e) {
            return "Sorry, the AI assistant is temporarily unavailable. Please contact the system administrator.";
        }
    }
}
