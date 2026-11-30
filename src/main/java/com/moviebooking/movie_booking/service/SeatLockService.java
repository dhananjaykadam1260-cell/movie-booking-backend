package com.moviebooking.movie_booking.service;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class SeatLockService {

    private final StringRedisTemplate redisTemplate;

    private static final Duration LOCK_DURATION =
            Duration.ofMinutes(1);

    public SeatLockService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String getLockKey(Long showId, Long seatId) {
        return "seat-lock:" + showId + ":" + seatId;
    }

    public boolean lockSeat(
            Long showId,
            Long seatId,
            String userEmail) {

        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(
                        getLockKey(showId, seatId),
                        userEmail,
                        LOCK_DURATION
                );

        return Boolean.TRUE.equals(locked);
    }

    public boolean unlockSeat(
            Long showId,
            Long seatId,
            String userEmail) {

        String key = getLockKey(showId, seatId);

        // Release only if the current user owns the lock.
        return Boolean.TRUE.equals(
                redisTemplate.execute(
                        (org.springframework.data.redis.core.RedisCallback<Boolean>) connection -> {
                            byte[] keyBytes =
                                    redisTemplate.getStringSerializer()
                                            .serialize(key);

                            byte[] valueBytes =
                                    redisTemplate.getStringSerializer()
                                            .serialize(userEmail);

                            String script =
                                    "if redis.call('get', KEYS[1]) == ARGV[1] "
                                    + "then return redis.call('del', KEYS[1]) "
                                    + "else return 0 end";

                            Long result = (Long) connection.scriptingCommands()
                                    .eval(
                                            script.getBytes(),
                                            org.springframework.data.redis.connection.ReturnType.INTEGER,
                                            1,
                                            keyBytes,
                                            valueBytes
                                    );

                            return result != null && result == 1;
                        }
                )
        );
    }

    public boolean isLockedByUser(
            Long showId,
            Long seatId,
            String userEmail) {

        String owner = redisTemplate.opsForValue()
                .get(getLockKey(showId, seatId));

        return userEmail.equals(owner);
    }
}