package com.donatrack.serviciodonaciones.security;

import io.jsonwebtoken.Claims;
import org.jspecify.annotations.NonNull;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class JwtUserArgumentResolver implements HandlerMethodArgumentResolver
{

  @Override
  public boolean supportsParameter(MethodParameter parameter)
  {
    return parameter.getParameterAnnotation(JwtUser.class) != null &&
        parameter.getParameterType().equals(JwtUserDto.class);
  }

  @Override
  public Object resolveArgument(@NonNull MethodParameter parameter, ModelAndViewContainer mavContainer,
                                NativeWebRequest webRequest, WebDataBinderFactory binderFactory)
  {

    Claims claims = (Claims) webRequest.getAttribute("jwtClaims", RequestAttributes.SCOPE_REQUEST);
    if (claims == null)
      return null;

    return JwtUserDto.builder()
        .id(claims.get("id", Long.class))
        .username(claims.get("username", String.class))
        .email(claims.get("email", String.class))
        .rol(claims.get("rol", String.class))
        .build();
  }
}
