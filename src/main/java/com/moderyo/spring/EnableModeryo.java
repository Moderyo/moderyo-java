package com.moderyo.spring;

import java.lang.annotation.*;

/**
 * Enables Moderyo auto-configuration.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnableModeryo {
}
