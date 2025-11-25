package com.sample.loginPage;

import com.sample.loginPage.model.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
        Optional<Otp> findByIdentifier(String identifier);
    }

