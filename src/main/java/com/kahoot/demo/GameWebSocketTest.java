package com.kahoot.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

import java.net.URI;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class GameWebSocketTest {

    private static final String WS_URI = "ws://localhost:8080/game"; // tu endpoint del socket

    @Test
    void testMultiplePlayersJoinAndAnswer() throws Exception {
        int numPlayers = 3;
        ExecutorService pool = Executors.newFixedThreadPool(numPlayers);
        CountDownLatch latch = new CountDownLatch(numPlayers);

        for (int i = 1; i <= numPlayers; i++) {
            int playerNum = i;
            pool.submit(() -> {
                try {
                    connectPlayer("player" + playerNum);
                    latch.countDown();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        boolean allJoined = latch.await(5, TimeUnit.SECONDS);
        assertThat(allJoined).isTrue();

        pool.shutdown();
    }

    private void connectPlayer(String name) throws Exception {
        StandardWebSocketClient client = new StandardWebSocketClient();
        WebSocketSession session = client.doHandshake(new AbstractWebSocketHandler() {
            @Override
            protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                System.out.println("[" + name + "] recibió: " + message.getPayload());
                // Simular respuesta rápida
                try {
                    session.sendMessage(new TextMessage("{\"type\":\"answer\",\"id\":1,\"selectedIndex\":0}"));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, new WebSocketHttpHeaders(), URI.create(WS_URI + "?name=" + name)).get();

        // Mantener la sesión un ratito
        Thread.sleep(3000);
        session.close();
    }
}
