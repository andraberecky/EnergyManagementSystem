package org.example.customersupport.interceptor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final RestClient restClient;

    public JwtChannelInterceptor(@Value("${auth.service.url}") String authServiceUrl) {
        this.restClient = RestClient.create(authServiceUrl);
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String authorization =
                    accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION);

            if (authorization == null || !authorization.startsWith("Bearer ")) {
                throw new IllegalArgumentException("Missing JWT token");
            }

            AuthenticatedUser user = restClient.get()
                    .uri("/auth/ws/validate")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(AuthenticatedUser.class);

            if (user == null || user.username() == null ||
                    user.role() == null ||
                    !(user.role().equals("ADMIN") || user.role().equals("CLIENT"))) {
                throw new IllegalArgumentException("Invalid user");
            }

            accessor.setUser(
                    new ChatUserPrincipal(user.username(), user.role())
            );
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand()) &&
                "/topic/admin/messages".equals(accessor.getDestination())) {

            if (!(accessor.getUser() instanceof ChatUserPrincipal user) ||
                    !user.getRole().equals("ADMIN")) {
                throw new IllegalArgumentException(
                        "Only administrators can access admin messages"
                );
            }
        }

        if (StompCommand.SEND.equals(accessor.getCommand()) &&
                ("/app/chat".equals(accessor.getDestination()) ||
                        "/app/admin/chat".equals(accessor.getDestination()))) {

            if (!(accessor.getUser() instanceof ChatUserPrincipal user) ||
                    !user.getRole().equals("CLIENT")) {
                throw new IllegalArgumentException(
                        "Only clients can send chat messages"
                );
            }
        }

        if (StompCommand.SEND.equals(accessor.getCommand()) &&
                "/app/admin/reply".equals(accessor.getDestination())) {

            if (!(accessor.getUser() instanceof ChatUserPrincipal user) ||
                    !user.getRole().equals("ADMIN")) {
                throw new IllegalArgumentException(
                        "Only administrators can send replies"
                );
            }
        }

        return message;
    }

    public record AuthenticatedUser(String username, String role) {
    }
}
