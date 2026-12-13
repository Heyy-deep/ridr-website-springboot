package com.ridr.website.service;

import com.ridr.website.dto.BetaSignupResponse;
import com.ridr.website.model.BetaSignup;
import com.ridr.website.repository.BetaSignupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BetaService {

    private final BetaSignupRepository signupRepo;

    public BetaService(BetaSignupRepository signupRepo) {
        this.signupRepo = signupRepo;
    }

    @Transactional
    public BetaSignupResponse register(String rawEmail) {
        String email = rawEmail.trim().toLowerCase();
        if (signupRepo.existsByEmailIgnoreCase(email)) {
            return new BetaSignupResponse(
                    null, email, signupRepo.count(), true,
                    "You're already on the RIDR beta waitlist."
            );
        }

        BetaSignup saved = signupRepo.save(new BetaSignup(email));
        return new BetaSignupResponse(
                saved.getId(), saved.getEmail(), signupRepo.count(), false,
                "Awesome! You've been added to the waitlist."
        );
    }

    public long count() {
        return signupRepo.count();
    }
}
