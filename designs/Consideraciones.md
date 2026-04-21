# Consideraciones

## Autenticación

El login es el mismo para los 3 actores diferentes, es decir, los roles los definen los administradores luego de ser creado el usuario.  
Register tiene una página aparte.

---

## Registro de Usuarios

Para determinar si es una entidad beneficiaria o persona decidimos:  
Las personas se registran y es el administrador quien las administra.  
El administrador también puede registrar personas.

---

## Medios de Contacto de una Persona Donante

### Opción 1 (descartada)
Dejar los medios separados en email y whatsapp siendo estos strings y por último un atributo de predeterminado en el cual repita el string del medio elegido como predeterminado.

### Opción 2 (usada)
Hacer una clase de Medio de Contacto en la cual se especifica:
- Su tipo (enum: mail o whatsapp)
- El medio (mail o teléfono)
- Un atributo booleano que indica si es predeterminado o no

---

## Modelado de Bienes

### Perecedero / Usado

### Opción 1
Perecedero y usado son atributos de la clase Bien.

### Opción 2
Se implementan clases (Perecedero y No Perecedero) que implementan una interfaz de caducidad.  
Esto permite que la responsabilidad de saber si es perecedero o no recaiga en estas clases y no directamente en Bien.

---

## Categorías y Subcategorías

### Opción 1
Un bien conoce a su categoría y la categoría tiene varias subcategorías.

### Opción 2
Un bien tiene una categoría y una subcategoría.

### Opción 3
El bien tiene una subcategoría y la subcategoría pertenece a una categoría.

---

## Donaciones

### Opción 1 (descartada)
Las donaciones tienen una propiedad de subcategoría.  
Esto generaría alto acoplamiento entre los bienes y su donación, ya que para conocer la subcategoría de un bien habría que referirse a su donación.

### Opción 2 (usada)
Las donaciones, una vez segmentadas por productos de la misma subcategoría, conocen esta información porque sus bienes pertenecen a la misma subcategoría.

---

## Categoría

### Opción 1
La categoría conoce si una subcategoría pertenece a ella y la subcategoría solo contiene su nombre.

### Opción 2
Cada subcategoría también conoce a su categoría.

---

## Caducidad

### Opción 1
Cada bien conoce si es perecedero o no y si está usado o no.

### Opción 2 (implementada)
Se crean clases Perecedero y No Perecedero que implementan una interfaz de caducidad.  
Esto permite delegar la responsabilidad fuera de la clase Bien.

---

## Necesidades

Cada necesidad material tiene un tipo de necesidad:
- Extraordinaria
- Recurrente

Ambas implementan una misma interfaz de necesidad.  
Esto permite que la responsabilidad de saber si está satisfecha o no dependa de estas clases y no de NecesidadMaterial.

---

## Donantes

Cada donante es una clase diferente.  
Todas implementan una interfaz de Donante, ya que cada una se notifica de manera diferente.

---

## Construcción de Donantes (CSV)

En las clases DonanteJuridico y PersonaDonante se implementa un constructor para construir la clase con los datos del CSV (parcial).

A futuro, se debería implementar un constructor completo que cree a ambas entidades y asigne todos los atributos internos.

Se buscó hacer el código lo más mantenible posible:

- No se creó únicamente un ImportadorCSV sino que también creamos una clase relacionada con la data que tiene el dontante dentro del csv (DonanteInput) y una clase FactoryDonante para construir el donante ya sea juridico o humano