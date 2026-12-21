package dev.foundation.userservice.infrastructure.otp;

import dev.foundation.userservice.application.Usecase;

public interface OTP<I, R> {
    R execute(Usecase<I, R> usecase, String token);
}