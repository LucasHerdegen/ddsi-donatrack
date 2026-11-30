package com.donatrack.serviciodonaciones.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Restringe la ejecución de un controlador o método a usuarios autenticados
 * cuyo claim {@code rol} pertenezca al conjunto indicado.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RolesPermitidos {
  String[] value();
}
