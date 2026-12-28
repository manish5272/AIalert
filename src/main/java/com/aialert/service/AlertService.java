package com.aialert.service;

import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Service
public class AlertService {
    private final RestClient client = RestClient.create();
    private final String token;
    private final String chatId;
    private long lastSent = 0;

    public AlertService(@Value("${telegram.token}") String token,
                        @Value("${telegram.chat-id}") String chatId) {
        this.token = token;
        this.chatId = chatId;
    }

    public synchronized void send(String snapshot) {
        long now = System.currentTimeMillis();
        if (token.isBlank() || now - lastSent < 60_000) return;
        lastSent = now;

        try {
            byte[] image = Base64.getDecoder()
                    .decode(snapshot.substring(snapshot.indexOf(',') + 1));

            var body = new LinkedMultiValueMap<String, Object>();
            body.add("chat_id", chatId);
            body.add("caption", "AIalert: unknown person detected");
            body.add("photo", new ByteArrayResource(image) {
                @Override
                public String getFilename() { return "stranger.jpg"; }
            });

            client.post()
                    .uri("https://api.telegram.org/bot" + token + "/sendPhoto")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            // the full message could contain your token, so print only the type
            System.out.println("Telegram failed: " + e.getClass().getSimpleName());
        }
    }
}