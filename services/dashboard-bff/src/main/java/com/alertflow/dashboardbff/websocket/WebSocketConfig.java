package com.alertflow.dashboardbff.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * STOMP endpoint for the React dashboard's real-time updates.
 * Frontend connects to /ws (SockJS fallback enabled for environments where raw
 * WebSocket is blocked) and subscribes to /topic/alerts to receive push notifications
 * whenever a new decision is produced on the "routed-notifications" Kafka topic
 * (see NewAlertKafkaListener).
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*") // tighten to the dashboard's real origin before any real deployment
                .withSockJS();
    }
}
