package com.koda.kodamovie.notification.client;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.koda.kodamovie.notification.dto.NotificationResponse;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class BookingNotificationClient {

    private final RestClient restClient;

    public NotificationResponse getNotificationStatus(String eventId) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/notifications/{eventId}")
                        .build(eventId))
                .retrieve()
                .body(NotificationResponse.class);
    }
}
