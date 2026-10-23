package com.donatrack.frontend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StringToLongConverterTest {

  private StringToLongConverter converter;

  @BeforeEach
  void setUp() {
    converter = new StringToLongConverter();
  }

  @Test
  @DisplayName("Convierte string numérico a Long")
  void convierteStringNumericoALong() {
    assertEquals(123L, converter.convert("123"));
  }

  @Test
  @DisplayName("Elimina caracteres '__' y espacios antes de convertir")
  void eliminaMarcadoresYEspacios() {
    assertEquals(42L, converter.convert("__42__"));
    assertEquals(10L, converter.convert("  10  "));
    assertEquals(99L, converter.convert(" __99__ "));
  }

  @Test
  @DisplayName("Retorna null para null, vacío o espacios en blanco")
  void retornaNullParaValoresVacios() {
    assertNull(converter.convert(null));
    assertNull(converter.convert(""));
    assertNull(converter.convert("   "));
  }

  @Test
  @DisplayName("Retorna null para strings que no son números válidos")
  void retornaNullParaStringsNoNumericos() {
    assertNull(converter.convert("abc"));
    assertNull(converter.convert("__PAGE__"));
    assertNull(converter.convert("12.34"));
  }

  @Test
  @DisplayName("Convierte números negativos a Long")
  void convierteNumerosNegativos() {
    assertEquals(-5L, converter.convert("-5"));
  }
}
