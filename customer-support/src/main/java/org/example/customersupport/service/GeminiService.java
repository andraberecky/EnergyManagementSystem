package org.example.customersupport.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final Client client;

    public GeminiService(@Value("${GOOGLE_API_KEY}") String apiKey) {
        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public String generateResponse(String message) {

        String prompt = """
                You are a helpful customer support assistant
                for an Energy Management System (EMS).

                Help users with questions about:
                - Their devices
                - Energy consumption
                - Device problems
                - Notifications
                - The application

                Answer in the same language as the user.
                Keep your answers clear, friendly and concise.
                Do not invent device measurements or system information.
                If you do not know the answer, recommend contacting the administrator.

                User message: 
                """ + message;

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-3.8-flash",
                        prompt,
                        null
                );

        String answer = response.text();

        if (answer == null || answer.isBlank()) {
            return "Sorry, I could not generate a response. Please contact the administrator.";
        }

        return answer.trim();
    }
}
