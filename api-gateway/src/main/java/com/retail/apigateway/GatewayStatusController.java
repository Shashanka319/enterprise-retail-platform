package com.retail.apigateway;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayStatusController {

    @GetMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public String status() {
        return "{\"service\":\"api-gateway\",\"status\":\"UP\"}";
    }
}