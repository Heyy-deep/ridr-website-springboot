package com.ridr.website.repository;

import com.ridr.website.model.BetaSignup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BetaSignupRepository extends JpaRepository<BetaSignup, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
