
package com.example.seatreservation;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReservationConcurrencyTest {

    @Value("${local.server.port}")
    private int port;

    @Test
    void shouldAllowOnlyOneUserToReserveSameSeat()
            throws Exception {

        Long eventId = 2L; // Change to your event ID
        Long seatId = 5L; // Change to an AVAILABLE seat ID

        int numberOfUsers = 20;

        HttpClient client = HttpClient.newHttpClient();

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfUsers);

        CountDownLatch ready =
                new CountDownLatch(numberOfUsers);

        CountDownLatch start =
                new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger conflictCount = new AtomicInteger();
        AtomicInteger otherCount = new AtomicInteger();

        String runId = UUID.randomUUID().toString();

        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < numberOfUsers; i++) {

            final int userNumber = i + 1;

            Future<?> future = executor.submit(() -> {

                ready.countDown();

                try {
                    start.await();

                    String url = "http://localhost:" + port
                            + "/api/events/" + eventId
                            + "/reservations";

                    String body = """
                            {
                              "userId": %d,
                              "seatId": %d
                            }
                            """.formatted(1000 + userNumber, seatId);

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .header("Content-Type", "application/json")
                            .header("Idempotency-Key",
                                    "concurrency-" + runId + "-" + userNumber)
                            .POST(HttpRequest.BodyPublishers.ofString(body))
                            .build();

                    HttpResponse<String> response =
                            client.send(
                                    request,
                                    HttpResponse.BodyHandlers.ofString()
                            );

                    int status = response.statusCode();

                    System.out.println(
                            "User: " + userNumber
                                    + " | Status: " + status
                                    + " | Response: " + response.body()
                    );

                    if (status >= 200 && status < 300) {
                        successCount.incrementAndGet();

                    } else if (status == 409) {
                        conflictCount.incrementAndGet();

                    } else {
                        otherCount.incrementAndGet();
                    }

                } catch (Exception ex) {
                    otherCount.incrementAndGet();
                    ex.printStackTrace();
                }
            });

            futures.add(future);
        }

        // Wait until all threads are ready.
        ready.await();

        // Start all requests together.
        start.countDown();

        for (Future<?> future : futures) {
            future.get();
        }

        executor.shutdown();

        System.out.println("Successful bookings: "
                + successCount.get());

        System.out.println("Conflict responses: "
                + conflictCount.get());

        System.out.println("Other errors: "
                + otherCount.get());

        assertEquals(1, successCount.get());

        assertEquals(19, conflictCount.get());

        assertEquals(0, otherCount.get());
    }
}
