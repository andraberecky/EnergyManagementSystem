package org.example.customersupport.controller;

import org.example.customersupport.interceptor.ChatUserPrincipal;
import org.example.customersupport.model.AdminChatRequest;
import org.example.customersupport.model.ChatRequest;
import org.example.customersupport.model.ChatResponse;
import org.example.customersupport.service.ChatbotService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatController {

    private final ChatbotService chatbotService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(
            ChatbotService chatbotService,
            SimpMessagingTemplate messagingTemplate) {
        this.chatbotService = chatbotService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat")
    public void receiveBotMessage(ChatRequest request, Principal principal) {

        if (request == null || request.message() == null ||
                request.message().isBlank() ||
                !(principal instanceof ChatUserPrincipal user) ||
                !user.getRole().equals("CLIENT")) {
            return;
        }

        String response = chatbotService.generateResponse(request.message());

        ChatResponse botResponse = new ChatResponse(
                user.getName(),
                response,
                "BOT"
        );

        messagingTemplate.convertAndSendToUser(
                user.getName(),
                "/queue/chat",
                botResponse
        );
    }

    @MessageMapping("/admin/chat")
    public void sendClientMessageToAdmin(
            ChatRequest request,
            Principal principal) {

        if (request == null || request.message() == null ||
                request.message().isBlank() ||
                !(principal instanceof ChatUserPrincipal user) ||
                !user.getRole().equals("CLIENT")) {
            return;
        }

        ChatResponse clientMessage = new ChatResponse(
                user.getName(),
                request.message(),
                "CLIENT"
        );

        messagingTemplate.convertAndSend(
                "/topic/admin/messages",
                clientMessage
        );
    }

    @MessageMapping("/admin/reply")
    public void sendAdminReply(
            AdminChatRequest request,
            Principal principal) {

        if (request == null || request.username() == null ||
                request.username().isBlank() ||
                request.message() == null ||
                request.message().isBlank() ||
                !(principal instanceof ChatUserPrincipal admin) ||
                !admin.getRole().equals("ADMIN")) {
            return;
        }

        ChatResponse response = new ChatResponse(
                admin.getName(),
                request.message(),
                "ADMIN"
        );

        messagingTemplate.convertAndSendToUser(
                request.username(),
                "/queue/chat",
                response
        );
    }
}