package com.study.appa.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoController {

    @Value("${app.name}")
    private String appName;

    @GetMapping("/public/ping")
    public Map<String, String> ping() {
        return Map.of("app", appName, "status", "ok");
    }

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> body = new HashMap<>();
        body.put("app", appName);
        body.put("sub", jwt.getSubject());
        body.put("email", jwt.getClaimAsString("email"));
        body.put("realm_access", jwt.getClaims().get("realm_access"));
        return body;
    }

    @GetMapping("/admin/secret")
    public Map<String, String> secret() {
        return Map.of("app", appName, "secret", "42");
    }
}
