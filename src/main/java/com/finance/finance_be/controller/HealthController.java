package com.finance.finance_be.controller;

import com.finance.finance_be.auth.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {
    @GetMapping("/api/hello")
    public Map<String,String> hello(){
        return Map.of("status","ok","service","finance-be");
    }


    @GetMapping("/me")
    public String me(@AuthenticationPrincipal UserPrincipal me) {
        Long userId = me.getId();
        String email = me.getUsername();
        return "Hello " + email + " (id=" + userId + ")";
    }
}