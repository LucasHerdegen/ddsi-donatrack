package com.donatrack.serviciologistica.config;

import static org.assertj.core.api.Assertions.assertThat;

import dev.morphia.mapping.DateStorage;
import org.junit.jupiter.api.Test;

class MorphiaConfigClassTest {

  @Test
  void crearMorphiaConfigUsaSystemDefaultParaEvitarDesfaseUtcConLocalDateTime() {
    var config = MorphiaConfigClass.crearMorphiaConfig("ServicioLogisticaDB");

    assertThat(config.database()).isEqualTo("ServicioLogisticaDB");
    assertThat(config.dateStorage()).isEqualTo(DateStorage.SYSTEM_DEFAULT);
  }
}
