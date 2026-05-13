package com.padmwhatsapp.PadmBridgeServer.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PadmApiService {

    @Value("${padm.api.base.url}")
    private String padmApiBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String getTodaySale(String fromMobileNo) {
        try {
            // Later real API call:
            // String url = padmApiBaseUrl + "/api/sales/today?mobileNo=" + fromMobileNo;
            // return restTemplate.getForObject(url, String.class);

            return """
                    Today's Sale Summary

                    Branch: Satara
                    Bills: 42
                    Sale Amount: ₹8,75,000
                    Cash: ₹2,10,000
                    UPI/Card: ₹6,65,000
                    """;

        } catch (Exception e) {
            e.printStackTrace();
            return "Unable to fetch today's sale. Please try again later.";
        }
    }

    public String getStockInfo(String userText, String fromMobileNo) {
        try {
            return """
                    Stock Information

                    Item: Gold Chain
                    Available Qty: 12
                    Net Wt: 156.450 gm
                    Branch: Satara
                    """;

        } catch (Exception e) {
            e.printStackTrace();
            return "Unable to fetch stock information.";
        }
    }

    public String getCustomerBalance(String userText, String fromMobileNo) {
        try {
            return """
                    Customer Balance

                    Customer: Raj Jewellers
                    Balance: ₹1,25,000 Dr
                    Last Bill Date: 28/04/2026
                    """;

        } catch (Exception e) {
            e.printStackTrace();
            return "Unable to fetch customer balance.";
        }
    }
}
