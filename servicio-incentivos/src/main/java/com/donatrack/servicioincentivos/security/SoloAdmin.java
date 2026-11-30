package com.donatrack.servicioincentivos.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación para restringir la ejecución de endpoints exclusivamente
 * a usuarios autenticados con rol de administrador (ADMIN o ADMINISTRADOR).
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SoloAdmin {
}
