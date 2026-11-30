package com.moviebooking.movie_booking.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.moviebooking.movie_booking.repository.UserRepository;

@Service
public class EmailVerificationService {

    private static final Duration OTP_TTL = Duration.ofMinutes(5);
    private static final Duration TOKEN_TTL = Duration.ofMinutes(10);
    private static final int MAX_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final StringRedisTemplate redis;

    private final SecureRandom random = new SecureRandom();

    public EmailVerificationService(
            UserRepository userRepository,
            EmailService emailService,
            StringRedisTemplate redis) {

        this.userRepository = userRepository;
        this.emailService = emailService;
        this.redis = redis;
    }

    public void sendOtp(String inputEmail) {

        String email = normalizeEmail(inputEmail);

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please enter a valid email address."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This email is already registered."
            );
        }

        String otp = String.format(
                Locale.ROOT,
                "%06d",
                random.nextInt(1_000_000)
        );

        // Store the OTP and reset the attempt counter. Both expire after 5 minutes.
        redis.opsForValue().set(otpKey(email), otp, OTP_TTL);
        redis.delete(attemptsKey(email));

        try {
            emailService.sendVerificationOtp(email, otp);
        } catch (Exception e) {
            redis.delete(otpKey(email));
            e.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to send OTP. Please check your email configuration.",
                    e
            );
        }
    }

    public String verifyOtp(String inputEmail, String inputOtp) {

        String email = normalizeEmail(inputEmail);

        if (inputOtp == null || inputOtp.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please enter the OTP."
            );
        }

        String storedOtp = redis.opsForValue().get(otpKey(email));

        if (storedOtp == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OTP expired or not found. Please request a new OTP."
            );
        }

        if (currentAttempts(email) >= MAX_ATTEMPTS) {
            clearOtp(email);
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many incorrect attempts. Request a new OTP."
            );
        }

        if (!storedOtp.equals(inputOtp.trim())) {

            Long count = redis.opsForValue().increment(attemptsKey(email));
            redis.expire(attemptsKey(email), OTP_TTL);

            long attempts = count == null ? 1 : count;

            if (attempts >= MAX_ATTEMPTS) {
                clearOtp(email);
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Too many incorrect attempts. Request a new OTP."
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Incorrect OTP. Please try again."
            );
        }

        clearOtp(email);

        String verificationToken = UUID.randomUUID().toString();

        redis.opsForValue().set(tokenKey(verificationToken), email, TOKEN_TTL);

        return verificationToken;
    }

    public boolean consumeVerificationToken(
            String inputEmail,
            String verificationToken) {

        if (verificationToken == null ||
                verificationToken.isBlank()) {
            return false;
        }

        String email = normalizeEmail(inputEmail);

        String storedEmail = redis.opsForValue().get(tokenKey(verificationToken));

        if (storedEmail == null || !storedEmail.equals(email)) {
            return false;
        }

        // Token can only be used once.
        return Boolean.TRUE.equals(redis.delete(tokenKey(verificationToken)));
    }

    private long currentAttempts(String email) {
        String value = redis.opsForValue().get(attemptsKey(email));
        return value == null ? 0 : Long.parseLong(value);
    }

    private void clearOtp(String email) {
        redis.delete(otpKey(email));
        redis.delete(attemptsKey(email));
    }

    private String otpKey(String email) {
        return "otp:" + email;
    }

    private String attemptsKey(String email) {
        return "otp:attempts:" + email;
    }

    private String tokenKey(String token) {
        return "verify:" + token;
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email address is required."
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}