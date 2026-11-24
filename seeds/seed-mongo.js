/**
 * ====================================================================
 * DonaTrack - Script de Seed MongoDB para Servicio de Logística
 * Base de datos: ServicioLogisticaDB
 * Colecciones: camiones, entregas, entregas_diarias, coordenadas
 * ====================================================================
 */

db = db.getSiblingDB('ServicioLogisticaDB');

// Limpieza de colecciones existentes
db.camiones.drop();
db.entregas.drop();
db.entregas_diarias.drop();
db.coordenadas.drop();
db.inbox_rutas.drop();

// --------------------------------------------------------------------
// 1. CAMIONES (4 camiones según especificación del enunciado)
// --------------------------------------------------------------------
const camion1Id = ObjectId("6520a0000000000000000001");
const camion2Id = ObjectId("6520a0000000000000000002");
const camion3Id = ObjectId("6520a0000000000000000003");
const camion4Id = ObjectId("6520a0000000000000000004");

db.camiones.insertMany([
  {
    _id: camion1Id,
    patente: "AB 123 CD",
    volumen: 20.5,
    altura: 3.2,
    capacidadCarga: 5000.0,
    className: "com.donatrack.serviciologistica.domain.transportes.Camion"
  },
  {
    _id: camion2Id,
    patente: "EF 456 GH",
    volumen: 15.0,
    altura: 2.8,
    capacidadCarga: 3500.0,
    className: "com.donatrack.serviciologistica.domain.transportes.Camion"
  },
  {
    _id: camion3Id,
    patente: "IJ 789 KL",
    volumen: 30.0,
    altura: 4.0,
    capacidadCarga: 8000.0,
    className: "com.donatrack.serviciologistica.domain.transportes.Camion"
  },
  {
    _id: camion4Id,
    patente: "MN 012 OP",
    volumen: 10.0,
    altura: 2.5,
    capacidadCarga: 2000.0,
    className: "com.donatrack.serviciologistica.domain.transportes.Camion"
  }
]);

// --------------------------------------------------------------------
// 2. ENTREGAS (Correlacionadas con donacion_segmentada.id de MySQL)
// --------------------------------------------------------------------
db.entregas.insertMany([
  // Donación #4 (LISTA_PARA_ENTREGAR -> Comedor Escobar Sonrisas)
  {
    _id: NumberLong("4"),
    donanteId: NumberLong("14"),
    entidadBeneficiariaId: NumberLong("17"),
    destino: "Calle Asborno 840, Belén de Escobar",
    latitud: -34.35115,
    longitud: -58.78980,
    pesoKg: 40.0,
    volumenM3: 0.8,
    codigo: "ENT-004-ESCOBAR",
    estado: {
      tipoEstado: "PENDIENTE",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Paquetes de fideos spaghetti 500g",
        foto: "https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=800",
        magnitud: "paquetes",
        cantidad: 80
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #5 (EN_TRASLADO -> Escuela Rural N° 10, Luján)
  {
    _id: NumberLong("5"),
    donanteId: NumberLong("15"),
    entidadBeneficiariaId: NumberLong("18"),
    destino: "Ruta Provincial 47 Km 12, Luján",
    latitud: -34.57030,
    longitud: -59.10500,
    pesoKg: 240.0,
    volumenM3: 4.5,
    codigo: "ENT-005-LUJAN",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Pupitres dobles de madera reforzada",
        foto: "https://images.unsplash.com/photo-1524758631624-e2822e304c36?q=80&w=800",
        magnitud: "unidades",
        cantidad: 12
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #6 (ENTREGADA -> Comedor Escobar Sonrisas)
  {
    _id: NumberLong("6"),
    donanteId: NumberLong("14"),
    entidadBeneficiariaId: NumberLong("17"),
    destino: "Calle Asborno 840, Belén de Escobar",
    latitud: -34.35115,
    longitud: -58.78980,
    pesoKg: 50.0,
    volumenM3: 1.0,
    codigo: "ENT-006-ESCOBAR",
    estado: {
      tipoEstado: "ENTREGADA",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Cajas de fideos secos guiseros",
        foto: "https://images.unsplash.com/photo-1612927601601-6638404737ce?q=80&w=800",
        magnitud: "paquetes",
        cantidad: 100
      }
    ],
    fotos: [
      "https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=800",
      "https://images.unsplash.com/photo-1612927601601-6638404737ce?q=80&w=800"
    ],
    fechaEntregada: new Date(Date.now() - 1 * 24 * 60 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #7 (ENTREGADA -> Escuela Rural N° 10, Donante: Martín Rodríguez)
  {
    _id: NumberLong("7"),
    donanteId: NumberLong("4"),
    entidadBeneficiariaId: NumberLong("18"),
    destino: "Ruta Provincial 47 Km 12, Luján",
    latitud: -34.57030,
    longitud: -59.10500,
    pesoKg: 100.0,
    volumenM3: 3.0,
    codigo: "ENT-007-LUJAN",
    estado: {
      tipoEstado: "ENTREGADA",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Juego de sillas de aula apilables reforzadas",
        foto: "https://images.unsplash.com/photo-1503602642458-232111445657?q=80&w=800",
        magnitud: "unidades",
        cantidad: 20
      }
    ],
    fotos: [
      "https://images.unsplash.com/photo-1503602642458-232111445657?q=80&w=800"
    ],
    fechaEntregada: new Date(Date.now() - 2 * 24 * 60 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #8 (ENTREGADA -> Hospital Gandulfo, Donante: TechCorp S.A.)
  {
    _id: NumberLong("8"),
    donanteId: NumberLong("13"),
    entidadBeneficiariaId: NumberLong("19"),
    destino: "Balcarce 351, Lomas de Zamora",
    latitud: -34.76030,
    longitud: -58.40640,
    pesoKg: 75.0,
    volumenM3: 2.2,
    codigo: "ENT-008-GANDULFO",
    estado: {
      tipoEstado: "ENTREGADA",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Lote de camperas térmicas invernales de abrigo",
        foto: "https://images.unsplash.com/photo-1539533018447-63fcce2678e3?q=80&w=800",
        magnitud: "unidades",
        cantidad: 50
      }
    ],
    fotos: [
      "https://images.unsplash.com/photo-1539533018447-63fcce2678e3?q=80&w=800"
    ],
    fechaEntregada: new Date(Date.now() - 3 * 24 * 60 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #10 (NO_RECIBIDA -> Hogar de Niños San Martín, Donante: Lucas Fernández)
  {
    _id: NumberLong("10"),
    donanteId: NumberLong("6"),
    entidadBeneficiariaId: NumberLong("20"),
    destino: "Calle 54 (Mitre) 3420, San Martín",
    latitud: -34.57070,
    longitud: -58.53700,
    pesoKg: 35.0,
    volumenM3: 1.5,
    codigo: "ENT-010-SANMARTIN",
    motivoFalla: "El móvil se presentó en el horario pactado (14:30 hs) pero la institución se encontraba cerrada",
    estado: {
      tipoEstado: "NO_RECIBIDA",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Frazadas polares de 1 plaza y media",
        foto: "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?q=80&w=800",
        magnitud: "unidades",
        cantidad: 25
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #11 (EN_TRASLADO -> Comedor Escobar Sonrisas, Donante: Laura Gómez ID 3)
  {
    _id: NumberLong("11"),
    donanteId: NumberLong("3"),
    entidadBeneficiariaId: NumberLong("17"),
    destino: "Calle Asborno 840, Belén de Escobar",
    latitud: -34.35115,
    longitud: -58.78980,
    pesoKg: 30.0,
    volumenM3: 0.6,
    codigo: "ENT-011-ESCOBAR",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Hormas de queso cremoso y panes de manteca",
        foto: "https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?q=80&w=800",
        magnitud: "unidades",
        cantidad: 20
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #12 (ENTREGADA -> Hogar de Niños San Martín, Donante: Laura Gómez ID 3)
  {
    _id: NumberLong("12"),
    donanteId: NumberLong("3"),
    entidadBeneficiariaId: NumberLong("20"),
    destino: "Calle 54 (Mitre) 3420, San Martín",
    latitud: -34.57070,
    longitud: -58.53700,
    pesoKg: 45.0,
    volumenM3: 1.2,
    codigo: "ENT-012-SANMARTIN",
    estado: {
      tipoEstado: "ENTREGADA",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Kits familiares de higiene y desinfección completa",
        foto: "https://images.unsplash.com/photo-1583947215259-38e31be8751f?q=80&w=800",
        magnitud: "unidades",
        cantidad: 40
      }
    ],
    fotos: [
      "https://images.unsplash.com/photo-1583947215259-38e31be8751f?q=80&w=800"
    ],
    fechaEntregada: new Date(Date.now() - 4 * 24 * 60 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #13 (EN_TRASLADO -> Escuela Rural N° 10, Donante: Martín Rodríguez ID 4)
  {
    _id: NumberLong("13"),
    donanteId: NumberLong("4"),
    entidadBeneficiariaId: NumberLong("18"),
    destino: "Ruta Provincial 47 Km 12, Luján",
    latitud: -34.57030,
    longitud: -59.10500,
    pesoKg: 120.0,
    volumenM3: 2.8,
    codigo: "ENT-013-LUJAN",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Bancos individuales de estudio escolar de madera",
        foto: "https://images.unsplash.com/photo-1503602642458-232111445657?q=80&w=800",
        magnitud: "unidades",
        cantidad: 15
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #14 (ENTREGADA -> Centro Los Piletones, Donante: Sofía López ID 5)
  {
    _id: NumberLong("14"),
    donanteId: NumberLong("5"),
    entidadBeneficiariaId: NumberLong("21"),
    entidadUsuarioId: NumberLong("23"),
    destino: "Plumerillo 3995, CABA",
    latitud: -34.66480,
    longitud: -58.44220,
    pesoKg: 60.0,
    volumenM3: 1.0,
    codigo: "ENT-014-PILETONES",
    estado: {
      tipoEstado: "ENTREGADA",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Bolsas de legumbres secas: lentejas y garbanzos 1kg",
        foto: "https://images.unsplash.com/photo-1515543237350-b3eea1ec8082?q=80&w=800",
        magnitud: "unidades",
        cantidad: 60
      }
    ],
    fotos: [
      "https://images.unsplash.com/photo-1515543237350-b3eea1ec8082?q=80&w=800"
    ],
    fechaEntregada: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #15 (ENTREGADA -> Escuela Rural N° 10, Donante: Valentina García ID 7)
  {
    _id: NumberLong("15"),
    donanteId: NumberLong("7"),
    entidadBeneficiariaId: NumberLong("18"),
    destino: "Ruta Provincial 47 Km 12, Luján",
    latitud: -34.57030,
    longitud: -59.10500,
    pesoKg: 40.0,
    volumenM3: 1.2,
    codigo: "ENT-015-LUJAN",
    estado: {
      tipoEstado: "ENTREGADA",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Mochilas escolares con kits de útiles y cuadernos",
        foto: "https://images.unsplash.com/photo-1546776310-eef45dd6d63c?q=80&w=800",
        magnitud: "unidades",
        cantidad: 35
      }
    ],
    fotos: [
      "https://images.unsplash.com/photo-1546776310-eef45dd6d63c?q=80&w=800"
    ],
    fechaEntregada: new Date(Date.now() - 6 * 24 * 60 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #16 (EN_TRASLADO -> Comedor Escobar Sonrisas, Donante: Sofía López ID 5)
  {
    _id: NumberLong("16"),
    donanteId: NumberLong("5"),
    entidadBeneficiariaId: NumberLong("17"),
    destino: "Calle Asborno 840, Belén de Escobar",
    latitud: -34.35115,
    longitud: -58.78980,
    pesoKg: 35.0,
    volumenM3: 0.9,
    codigo: "ENT-016-ESCOBAR",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Lote de camperas y buzos infantiles de algodón",
        foto: "https://images.unsplash.com/photo-1519238263530-99bdd11df2ea?q=80&w=800",
        magnitud: "unidades",
        cantidad: 25
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #17 (EN_TRASLADO -> Hospital Gandulfo, Donante: Diego Ramírez ID 9, Camión 4 MN 012 OP)
  {
    _id: NumberLong("17"),
    donanteId: NumberLong("9"),
    entidadBeneficiariaId: NumberLong("19"),
    destino: "Balcarce 351, Lomas de Zamora",
    latitud: -34.76030,
    longitud: -58.40640,
    pesoKg: 40.0,
    volumenM3: 1.0,
    codigo: "ENT-017-GANDULFO",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Kits de insumos médicos e higiene hospitalaria",
        foto: "https://images.unsplash.com/photo-1583947215259-38e31be8751f?q=80&w=800",
        magnitud: "unidades",
        cantidad: 30
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #18 (EN_TRASLADO -> Hogar de Niños San Martín, Donante: Diego Ramírez ID 9, Camión 4 MN 012 OP)
  {
    _id: NumberLong("18"),
    donanteId: NumberLong("9"),
    entidadBeneficiariaId: NumberLong("20"),
    destino: "Calle 54 (Mitre) 3420, San Martín",
    latitud: -34.57070,
    longitud: -58.53700,
    pesoKg: 25.0,
    volumenM3: 0.7,
    codigo: "ENT-018-SANMARTIN",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Jabones y productos de cuidado personal para abuelos",
        foto: "https://images.unsplash.com/photo-1607611004199-6d9ff68ba973?q=80&w=800",
        magnitud: "unidades",
        cantidad: 20
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #19 (EN_TRASLADO -> Hospital Gandulfo, Donante: Valentina García ID 7, Camión 3 IJ 789 KL)
  {
    _id: NumberLong("19"),
    donanteId: NumberLong("7"),
    entidadBeneficiariaId: NumberLong("19"),
    destino: "Balcarce 351, Lomas de Zamora",
    latitud: -34.76030,
    longitud: -58.40640,
    pesoKg: 35.0,
    volumenM3: 1.4,
    codigo: "ENT-019-GANDULFO",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Frazadas térmicas y camperas para guardia hospitalaria",
        foto: "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?q=80&w=800",
        magnitud: "unidades",
        cantidad: 25
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  },

  // Donación #20 (EN_TRASLADO -> Hogar de Niños San Martín, Donante: Diego Ramírez ID 8, Camión 3 IJ 789 KL)
  {
    _id: NumberLong("20"),
    donanteId: NumberLong("8"),
    entidadBeneficiariaId: NumberLong("20"),
    destino: "Calle 54 (Mitre) 3420, San Martín",
    latitud: -34.57070,
    longitud: -58.53700,
    pesoKg: 20.0,
    volumenM3: 0.8,
    codigo: "ENT-020-SANMARTIN",
    estado: {
      tipoEstado: "EN_TRASLADO",
      className: "com.donatrack.serviciologistica.domain.entregas.estados.Estado"
    },
    bienes: [
      {
        descripcion: "Zapatillas deportivas escolares talles 28 al 36",
        foto: "https://images.unsplash.com/photo-1542291026-7eec264c27ff?q=80&w=800",
        magnitud: "pares",
        cantidad: 18
      }
    ],
    fotos: [],
    fechaEntregada: null,
    className: "com.donatrack.serviciologistica.domain.entregas.Entrega"
  }
]);

// --------------------------------------------------------------------
// 3. ENTREGAS DIARIAS (Rutas planificadas de los camiones)
// Incluye 'entregas._id' para que getEntregaDiariaByEntregaId() encuentre
// las entregas de Laura Gómez (#11) y Martín Rodríguez (#13) para telemetría.
// --------------------------------------------------------------------
db.entregas_diarias.insertMany([
  // Ruta activa del camión 1 (AB 123 CD): Entrega #11 (Laura Gómez) y Entrega #5 (Arcos Plateados)
  {
    _id: ObjectId("6520b0000000000000000001"),
    fechaEntrega: new Date(),
    camion: {
      $ref: "camiones",
      $id: camion1Id
    },
    entregas: [
      { _id: NumberLong("11"), $ref: "entregas", $id: NumberLong("11") },
      { _id: NumberLong("5"), $ref: "entregas", $id: NumberLong("5") }
    ],
    paradas: [
      {
        numero: 1,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("11")
        },
        tiempoArribo: new Date(Date.now() + 45 * 60 * 1000)
      },
      {
        numero: 2,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("5")
        },
        tiempoArribo: new Date(Date.now() + 120 * 60 * 1000)
      }
    ],
    tiempoInicio: new Date(Date.now() - 2 * 60 * 60 * 1000),
    tiempoFinal: new Date(Date.now() + 4 * 60 * 60 * 1000),
    duracion: 360,
    distancia: 95,
    className: "com.donatrack.serviciologistica.domain.entregas.EntregaDiaria"
  },

  // Ruta activa del camión 2 (EF 456 GH): Entrega #13 (Martín Rodríguez) y Entrega #4 (El Ahorro)
  {
    _id: ObjectId("6520b0000000000000000002"),
    fechaEntrega: new Date(),
    camion: {
      $ref: "camiones",
      $id: camion2Id
    },
    entregas: [
      { _id: NumberLong("13"), $ref: "entregas", $id: NumberLong("13") },
      { _id: NumberLong("4"), $ref: "entregas", $id: NumberLong("4") }
    ],
    paradas: [
      {
        numero: 1,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("13")
        },
        tiempoArribo: new Date(Date.now() + 60 * 60 * 1000)
      },
      {
        numero: 2,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("4")
        },
        tiempoArribo: new Date(Date.now() + 150 * 60 * 1000)
      }
    ],
    tiempoInicio: new Date(Date.now() - 1 * 60 * 60 * 1000),
    tiempoFinal: new Date(Date.now() + 5 * 60 * 60 * 1000),
    duracion: 360,
    distancia: 80,
    className: "com.donatrack.serviciologistica.domain.entregas.EntregaDiaria"
  },

  // Ruta activa del camión 3 (IJ 789 KL): Entregas #16 (Comedor Escobar), #19 (Hospital Gandulfo) y #20 (Hogar San Martín)
  {
    _id: ObjectId("6520b0000000000000000003"),
    fechaEntrega: new Date(),
    camion: {
      $ref: "camiones",
      $id: camion3Id
    },
    entregas: [
      { _id: NumberLong("16"), $ref: "entregas", $id: NumberLong("16") },
      { _id: NumberLong("19"), $ref: "entregas", $id: NumberLong("19") },
      { _id: NumberLong("20"), $ref: "entregas", $id: NumberLong("20") }
    ],
    paradas: [
      {
        numero: 1,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("16")
        },
        tiempoArribo: new Date(Date.now() + 50 * 60 * 1000)
      },
      {
        numero: 2,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("19")
        },
        tiempoArribo: new Date(Date.now() + 95 * 60 * 1000)
      },
      {
        numero: 3,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("20")
        },
        tiempoArribo: new Date(Date.now() + 140 * 60 * 1000)
      }
    ],
    tiempoInicio: new Date(Date.now() - 45 * 60 * 1000),
    tiempoFinal: new Date(Date.now() + 3 * 60 * 60 * 1000),
    duracion: 240,
    distancia: 45,
    className: "com.donatrack.serviciologistica.domain.entregas.EntregaDiaria"
  },

  // Ruta activa del camión 4 (MN 012 OP): Entregas #17 (Hospital Gandulfo) y #18 (Hogar San Martín)
  {
    _id: ObjectId("6520b0000000000000000004"),
    fechaEntrega: new Date(),
    camion: {
      $ref: "camiones",
      $id: camion4Id
    },
    entregas: [
      { _id: NumberLong("17"), $ref: "entregas", $id: NumberLong("17") },
      { _id: NumberLong("18"), $ref: "entregas", $id: NumberLong("18") }
    ],
    paradas: [
      {
        numero: 1,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("17")
        },
        tiempoArribo: new Date(Date.now() + 30 * 60 * 1000)
      },
      {
        numero: 2,
        entrega: {
          $ref: "entregas",
          $id: NumberLong("18")
        },
        tiempoArribo: new Date(Date.now() + 90 * 60 * 1000)
      }
    ],
    tiempoInicio: new Date(Date.now() - 3 * 60 * 60 * 1000),
    tiempoFinal: new Date(Date.now() + 2 * 60 * 60 * 1000),
    duracion: 300,
    distancia: 55,
    className: "com.donatrack.serviciologistica.domain.entregas.EntregaDiaria"
  }
]);

// --------------------------------------------------------------------
// 4. COORDENADAS (Telemetría GPS en tiempo real para mapa interactivo)
// Coordenadas con timestamp reciente (Date actual) para que
// getUltimaCoordenada() siempre devuelva la posición en vivo.
// --------------------------------------------------------------------
db.coordenadas.insertMany([
  // Camión 1 (AB 123 CD) - Trayecto Panamericana rumbo a Escobar / Luján
  {
    camionId: camion1Id,
    latitud: -34.6037,
    longitud: -58.3816,
    timestamp: new Date(Date.now() - 120 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },
  {
    camionId: camion1Id,
    latitud: -34.5400,
    longitud: -58.4800,
    timestamp: new Date(Date.now() - 80 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },
  {
    camionId: camion1Id,
    latitud: -34.4900,
    longitud: -58.5800,
    timestamp: new Date(Date.now() - 40 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },
  // Posición actual en vivo del Camión 1 (Ruta Panamericana Km 35, Garín)
  {
    camionId: camion1Id,
    latitud: -34.4500,
    longitud: -58.6500,
    timestamp: new Date(),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },

  // Camión 2 (EF 456 GH) - Trayecto Acceso Oeste rumbo a Luján
  {
    camionId: camion2Id,
    latitud: -34.6300,
    longitud: -58.5500,
    timestamp: new Date(Date.now() - 60 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },
  {
    camionId: camion2Id,
    latitud: -34.6250,
    longitud: -58.6900,
    timestamp: new Date(Date.now() - 30 * 60 * 1000),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },
  // Posición actual en vivo del Camión 2 (Acceso Oeste Km 40, General Rodríguez)
  {
    camionId: camion2Id,
    latitud: -34.6100,
    longitud: -58.8200,
    timestamp: new Date(),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },

  // Camión 3 (IJ 789 KL) - Posición actual en Vicente López / Olivos
  {
    camionId: camion3Id,
    latitud: -34.5300,
    longitud: -58.4800,
    timestamp: new Date(),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  },

  // Camión 4 (MN 012 OP) - Posición actual en Lanús / Lomas de Zamora
  {
    camionId: camion4Id,
    latitud: -34.7200,
    longitud: -58.4000,
    timestamp: new Date(),
    className: "com.donatrack.serviciologistica.domain.transportes.Coordenada"
  }
]);

// --------------------------------------------------------------------
// 5. INBOX DE RUTAS (Transactional Inbox)
// --------------------------------------------------------------------
db.inbox_rutas.createIndex({ requestId: 1 }, { unique: true });
db.inbox_rutas.createIndex({ estado: 1, proximoIntento: 1 });

print(">>> Seed de MongoDB completado exitosamente para ServicioLogisticaDB <<<");

