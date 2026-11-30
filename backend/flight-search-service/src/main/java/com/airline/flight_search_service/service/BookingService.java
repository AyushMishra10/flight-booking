package com.airline.flight_search_service.service;

import com.airline.flight_search_service.dto.SeatLockResponse;
import com.airline.flight_search_service.dto.SeatReleaseResponse;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;

@Service
@NullMarked
public class BookingService {

    private final StringRedisTemplate redisTemplate;

    public BookingService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public SeatLockResponse lockSeat(String flightId, String seatNumber, String userId) {
        String lockKey = "seat_lock:" + flightId + ":" + seatNumber;
        Duration ttl = Duration.ofMinutes(5);

        Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(lockKey, userId, ttl);

        if (Boolean.TRUE.equals(isLocked)) {
            return new SeatLockResponse(true, "Seat locked successfully. You have 5 minutes to pay.", ttl.getSeconds());
        } else {
            return new SeatLockResponse(false, "Sorry, this seat was just booked by someone else. Please choose another.", 0);
        }
    }

    public SeatReleaseResponse releaseSeat(String flightId, String seatNumber, String userId) {
        String lockKey = "seat_lock:" + flightId + ":" + seatNumber;

        String currentOwner = redisTemplate.opsForValue().get(lockKey);

        if (currentOwner == null) {
            return new SeatReleaseResponse(true, "Seat was already free.");
        }

        if (!currentOwner.equals(userId)) {
            return new SeatReleaseResponse(false, "You cannot release a seat held by another passenger.");
        }

        Long removed = redisTemplate.delete(Collections.singleton(lockKey));

        if (removed == null || removed == 0L) {
            return new SeatReleaseResponse(true, "Seat was already free.");
        }

        return new SeatReleaseResponse(true, "Seat released. You can pick a new one now.");
    }
}
