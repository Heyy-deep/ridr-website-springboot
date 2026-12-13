package com.ridr.website.controller;

import com.ridr.website.dto.BetaSignupRequest;
import com.ridr.website.dto.BetaSignupResponse;
import com.ridr.website.service.BetaService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/beta")
public class BetaController {

    private final BetaService betaService;

    public BetaController(BetaService betaService) {
        this.betaService = betaService;
    }

    @PostMapping
    public ResponseEntity<BetaSignupResponse> register(@Valid @RequestBody BetaSignupRequest request) {
        BetaSignupResponse response = betaService.register(request.email());
        HttpStatus status = response.alreadyRegistered() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/count")
    public Map<String, Long> count() {
        return Map.of("totalSignups", betaService.count());
    }
}
