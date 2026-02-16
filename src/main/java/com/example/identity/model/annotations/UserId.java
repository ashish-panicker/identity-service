package com.example.identity.model.annotations;

import com.example.identity.model.generators.UserIdGenerator;
import org.hibernate.annotations.IdGeneratorType;

import java.lang.annotation.*;
@IdGeneratorType(UserIdGenerator.class)
@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface UserId {
}
