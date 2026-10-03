package com.donatrack.servicioautenticacion.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class RequestUtils
{
  public HttpServletRequest obtenerRequestActual()
  {
    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    return (attributes != null) ? attributes.getRequest() : null;
  }

  public String extraerIp(HttpServletRequest request)
  {
    String xfHeader = request.getHeader("X-Forwarded-For");
    if (xfHeader != null && !xfHeader.isEmpty())
      return xfHeader.split(",")[0].trim();

    return request.getRemoteAddr();
  }
}
