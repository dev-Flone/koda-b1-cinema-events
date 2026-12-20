package com.koda.kodamovie.notification.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.koda.kodamovie.notification.dto.NotificationResponse;

public class BookingNotificationClientTest {

    private BookingNotificationClient client;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder();

        server = MockRestServiceServer.bindTo(builder).build();

        client = new BookingNotificationClient(
                builder.baseUrl("http://localhost:9098").build());
    }

    @Test
    void getNotificationStatusShouldReturnQueued() {

        server.expect(requestTo(
                "http://localhost:9098/notifications/EVT-42"))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {
                                    "status": "QUEUED"
                                }
                                """,
                        org.springframework.http.MediaType.APPLICATION_JSON));

        NotificationResponse response = client.getNotificationStatus("EVT-42");

        assertEquals("QUEUED", response.status());

        server.verify();
    }

    @Test
    void getNotificationStatusShouldReturnNullWhenStatusMissing() {

        server.expect(requestTo(
                "http://localhost:9098/notifications/EVT-42"))
                .andExpect(method(org.springframework.http.HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                {
                                    "eventId": "EVT-42"
                                }
                                """,
                        org.springframework.http.MediaType.APPLICATION_JSON));

        NotificationResponse response = client.getNotificationStatus("EVT-42");

        assertNull(response.status());

        server.verify();
    }
}
