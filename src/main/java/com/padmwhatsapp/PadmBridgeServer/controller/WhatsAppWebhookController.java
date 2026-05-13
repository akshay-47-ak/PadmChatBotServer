package com.padmwhatsapp.PadmBridgeServer.controller;


import com.padmwhatsapp.PadmBridgeServer.service.WhatsAppBotService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/whatsapp")
public class WhatsAppWebhookController {

    @Value("${whatsapp.verify.token}")
    private String verifyToken;

    private final WhatsAppBotService whatsAppBotService;

    public WhatsAppWebhookController(WhatsAppBotService whatsAppBotService) {
        this.whatsAppBotService = whatsAppBotService;
    }

    @GetMapping("/webhook")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {

        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            System.out.println("WhatsApp webhook verified successfully.");
            return ResponseEntity.ok(challenge);
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid verify token");
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> receiveWebhook(@RequestBody String payload) {

        System.out.println("Incoming WhatsApp Payload:");
        System.out.println(payload);

        whatsAppBotService.processIncomingMessage(payload);

        return ResponseEntity.ok("EVENT_RECEIVED");
    }
}