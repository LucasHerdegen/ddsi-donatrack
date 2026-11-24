package com.donatrack.servicionotificaciones.Security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Restringe el acceso a endpoints o controladores al rol {@code ADMIN} o {@code ADMINISTRADOR}.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SoloAdmin {
}
