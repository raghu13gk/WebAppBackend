// src/main/java/com/sample/loginPage/UserAuthController.java
package com.sample.loginPage;

import com.sample.loginPage.Dto.RequestOtpDto;
import com.sample.loginPage.Dto.UserRequest;
import com.sample.loginPage.Dto.VerifyOtpDto;
import com.sample.loginPage.model.User;
import com.sample.loginPage.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class UserAuthController {

    private final OtpService otpService;
    public UserAuthController(OtpService otpService, SessionService sessionService) {
        this.otpService = otpService;
        this.sessionService = sessionService;
    }

    private final SessionService sessionService;

    private UserRepository userRepository;

    @PostMapping("/request-otp")
    public ResponseEntity<?> requestOtp(@RequestBody RequestOtpDto dto) {
        otpService.generateAndSendOtp(dto.getIdentifier(), dto.getType());
        return ResponseEntity.ok().body("OTP sent if identifier exists or was accepted.");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpDto dto) {

        String msg = otpService.verifyOtp(dto.getIdentifier(), dto.getOtp());

        if (!msg.contains("successfully")) {
            return ResponseEntity.badRequest().body(msg);
        }

        String token = sessionService.createSession(dto.getIdentifier());

        return ResponseEntity.ok(Map.of(
                "message", "OTP verified",
                "token", token
        ));
    }


    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing or invalid authorization header");
        }

        String token = authHeader.substring(7);

        String identifier = sessionService.getIdentifierFromToken(token);

        if (identifier == null) {
            return ResponseEntity.status(401).body("Invalid or expired token");
        }

        Optional<User> userOpt = userRepository.findByIdentifier(identifier);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }

        User user = userOpt.get();

        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "phone", user.getPhone()
        ));
    }

}
