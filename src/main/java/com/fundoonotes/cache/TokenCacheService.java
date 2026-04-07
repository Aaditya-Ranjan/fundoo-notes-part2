package com.fundoonotes.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * TokenCacheService - manages all short-lived token/OTP data in Redis
 *
 * Study note from doc:
 * "Registration verification token -> store in Redis with expiry.
 *  Reset-password OTP -> store in Redis with expiry.
 *  Blacklist token on logout -> store token id until expiry.
 *  Cache user authority details for faster repeated access."
 *
 * Why Redis for this?
 * - TTL (Time To Live) built-in: tokens auto-expire without cron jobs
 * - Fast O(1) lookup: much faster than DB query for token validation
 * - Database remains source of truth for user data
 *
 * Key prefixes used:
 * - "otp:<email>"       : OTP for registration/reset (10 min TTL)
 * - "reset:<email>"     : reset password code (10 min TTL)
 * - "blacklist:<token>" : invalidated tokens on logout (24h TTL)
 * - "verify:<email>"    : email verification token (30 min TTL)
 */
@Service
public class TokenCacheService {

    private static final Logger log = LoggerFactory.getLogger(TokenCacheService.class);

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.expiration.ms}")
    private long jwtExpirationMs;

    // Key prefix constants
    private static final String OTP_PREFIX      = "otp:";
    private static final String RESET_PREFIX    = "reset:";
    private static final String BLACKLIST_PREFIX = "blacklist:";
    private static final String VERIFY_PREFIX   = "verify:";

    public TokenCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ─── OTP Operations ──────────────────────────────────────────────────────

    /**
     * Store an OTP for email verification (10 min expiry)
     * Called after user registration
     */
    public void storeOtp(String email, String otp) {
        String key = OTP_PREFIX + email;
        redisTemplate.opsForValue().set(key, otp, Duration.ofMinutes(10));
        log.debug("OTP stored in Redis for email: {} | TTL: 10 minutes", email);
    }

    /**
     * Get stored OTP for an email
     * Returns null if expired or not found (cache miss)
     */
    public String getOtp(String email) {
        String key = OTP_PREFIX + email;
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            log.debug("OTP cache miss for email: {}", email);
            return null;
        }
        log.debug("OTP cache hit for email: {}", email);
        return value.toString();
    }

    /**
     * Delete OTP after successful verification
     */
    public void deleteOtp(String email) {
        redisTemplate.delete(OTP_PREFIX + email);
        log.debug("OTP deleted from Redis for email: {}", email);
    }

    // ─── Password Reset Operations ────────────────────────────────────────────

    /**
     * Store a reset password code (10 min TTL)
     * Called when user requests forgot password
     */
    public void storeResetCode(String email, String resetCode) {
        String key = RESET_PREFIX + email;
        redisTemplate.opsForValue().set(key, resetCode, Duration.ofMinutes(10));
        log.info("Reset code stored in Redis for email: {} | TTL: 10 minutes", email);
    }

    /**
     * Validate a reset code from Redis
     * Returns true if code matches; false if expired or wrong
     */
    public boolean validateResetCode(String email, String code) {
        Object stored = redisTemplate.opsForValue().get(RESET_PREFIX + email);
        if (stored == null) {
            log.warn("Reset code expired or not found for email: {}", email);
            return false;
        }
        boolean valid = stored.toString().equals(code);
        log.debug("Reset code validation for email: {} -> {}", email, valid);
        return valid;
    }

    /**
     * Delete reset code after successful password reset
     */
    public void deleteResetCode(String email) {
        redisTemplate.delete(RESET_PREFIX + email);
        log.debug("Reset code deleted from Redis for email: {}", email);
    }

    // ─── Token Blacklist (Logout) ─────────────────────────────────────────────

    /**
     * Blacklist a JWT token on logout.
     * Token stays blacklisted until its original expiry (24h by default).
     * Any request with a blacklisted token is rejected in the filter.
     */
    public void blacklistToken(String token) {
        String key = BLACKLIST_PREFIX + token;
        // TTL matches jwt.expiration.ms so it auto-cleans after token would expire anyway
        long ttlSeconds = jwtExpirationMs / 1000;
        redisTemplate.opsForValue().set(key, "blacklisted", Duration.ofSeconds(ttlSeconds));
        log.info("Token blacklisted in Redis | TTL: {} seconds", ttlSeconds);
    }

    /**
     * Check if a token is blacklisted.
     * Called before processing any secured request.
     */
    public boolean isTokenBlacklisted(String token) {
        boolean blacklisted = Boolean.TRUE.equals(
                redisTemplate.hasKey(BLACKLIST_PREFIX + token));
        if (blacklisted) {
            log.warn("Blacklisted token attempted access");
        }
        return blacklisted;
    }

    // ─── Email Verification Token ─────────────────────────────────────────────

    /**
     * Store email verification token (30 min TTL)
     */
    public void storeVerificationToken(String email, String verifyToken) {
        String key = VERIFY_PREFIX + email;
        redisTemplate.opsForValue().set(key, verifyToken, Duration.ofMinutes(30));
        log.debug("Verification token stored for email: {} | TTL: 30 minutes", email);
    }

    /**
     * Get email verification token from Redis
     */
    public String getVerificationToken(String email) {
        Object value = redisTemplate.opsForValue().get(VERIFY_PREFIX + email);
        return value != null ? value.toString() : null;
    }

    /**
     * Delete verification token after successful email verification
     */
    public void deleteVerificationToken(String email) {
        redisTemplate.delete(VERIFY_PREFIX + email);
        log.debug("Verification token deleted for email: {}", email);
    }
}
