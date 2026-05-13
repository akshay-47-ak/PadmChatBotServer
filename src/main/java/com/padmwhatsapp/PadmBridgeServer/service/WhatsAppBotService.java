package com.padmwhatsapp.PadmBridgeServer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppBotService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final WhatsAppSendMessageService whatsAppSendMessageService;
    private final PadmApiService padmApiService;

    public WhatsAppBotService(WhatsAppSendMessageService whatsAppSendMessageService,
                              PadmApiService padmApiService) {
        this.whatsAppSendMessageService = whatsAppSendMessageService;
        this.padmApiService = padmApiService;
    }

    public void processIncomingMessage(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);

            JsonNode entries = root.path("entry");
            if (!entries.isArray()) {
                return;
            }

            for (JsonNode entry : entries) {
                JsonNode changes = entry.path("changes");

                for (JsonNode change : changes) {
                    JsonNode value = change.path("value");
                    JsonNode messages = value.path("messages");

                    if (!messages.isArray()) {
                        continue;
                    }

                    for (JsonNode message : messages) {
                        String fromMobileNo = message.path("from").asText();
                        String messageType = message.path("type").asText();

                        if (!"text".equalsIgnoreCase(messageType)) {
                            whatsAppSendMessageService.sendTextMessage(
                                    fromMobileNo,
                                    "Currently only text messages are supported."
                            );
                            continue;
                        }

                        String userText = message.path("text").path("body").asText();
                        handleTextMessage(fromMobileNo, userText);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleTextMessage(String fromMobileNo, String userText) {

        String normalizedText = userText == null ? "" : userText.trim().toLowerCase();

        String reply;

        if (normalizedText.contains("today sale")
                || normalizedText.contains("sale today")
                || normalizedText.equals("1")) {

            reply = padmApiService.getTodaySale(fromMobileNo);

        } else if (normalizedText.contains("stock")
                || normalizedText.equals("2")) {

            reply = padmApiService.getStockInfo(normalizedText, fromMobileNo);

        } else if (normalizedText.contains("balance")
                || normalizedText.equals("3")) {

            reply = padmApiService.getCustomerBalance(normalizedText, fromMobileNo);

        } else {
            reply = """
                    Welcome to Padm Assistant.

                    Please choose:
                    1. Today Sale
                    2. Stock Information
                    3. Customer Balance
                    """;
        }

        whatsAppSendMessageService.sendTextMessage(fromMobileNo, reply);
    }
}