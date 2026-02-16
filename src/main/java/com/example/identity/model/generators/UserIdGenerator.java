package com.example.identity.model.generators;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.util.concurrent.atomic.AtomicLong;

public class UserIdGenerator implements IdentifierGenerator {

    private final AtomicLong counter = new AtomicLong(0);

    @Override
    public Object generate(SharedSessionContractImplementor session, Object object) {
        long timestamp = System.currentTimeMillis();
        long currentCount = counter.incrementAndGet() % 1000;
        return String.format("USR-%d-%03d", timestamp, currentCount);
    }
}
