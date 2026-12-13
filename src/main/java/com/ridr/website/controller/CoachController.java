package com.ridr.website.controller;

import com.ridr.website.dto.CoachRequest;
import com.ridr.website.dto.CoachResponse;
import com.ridr.website.service.CoachService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coach")
public class CoachController {

    private final CoachService coachService;

    public CoachController(CoachService coachService) {
        this.coachService = coachService;
    }

    @PostMapping("/ask")
    public CoachResponse ask(@Valid @RequestBody CoachRequest request) {
        return coachService.ask(request.question());
    }
}
