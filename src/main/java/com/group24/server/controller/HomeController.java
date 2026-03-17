package com.group24.server.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
            "status", "ok",
            "service", "Group24 Server",
            "routes", Map.of(
                "register", "POST /api/auth/register",
                "login", "POST /api/auth/login",
                "h2Console", "/h2-console"
            )
        );
    }
}
