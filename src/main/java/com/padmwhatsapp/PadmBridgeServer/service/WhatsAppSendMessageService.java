package com.padmwhatsapp.PadmBridgeServer.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class WhatsAppSendMessageService {

    @Value("${whatsapp.access.token}")
    private String accessToken;

    @Value("${whatsapp.phone.number.id}")
    private String phoneNumberId;

    private final RestTemplate restTemplate = new RestTemplate();

    // Manual ObjectMapper - no Spring injection
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void sendTextMessage(String toMobileNo, String messageText) {
        try {
            String url = "https://graph.facebook.com/v19.0/"
                    + phoneNumberId
                    + "/messages";

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("to", toMobileNo);
            body.put("type", "text");

            Map<String, Object> text = new LinkedHashMap<>();
            text.put("body", messageText);

            body.put("text", text);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            String jsonBody = objectMapper.writeValueAsString(body);

            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);

            System.out.println("WhatsApp Send Response:");
            System.out.println(response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}