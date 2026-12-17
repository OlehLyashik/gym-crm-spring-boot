package com.epam.gym.security;

import io.swagger.v3.oas.annotations.Parameter;

import java.lang.annotation.*;

/** Injects the credentials of the Basic Authorization header into a controller method parameter. */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Parameter(hidden = true)
public @interface Authenticated {
}
