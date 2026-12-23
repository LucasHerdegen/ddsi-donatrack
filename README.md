# Sweet Medical

Aplicación web para reservar turnos médicos. Los pacientes buscan y reservan turnos, con la cobertura de su obra social aplicada, y los médicos administran su agenda y los servicios que ofrecen.

Trabajo práctico grupal de **Desarrollo de Software** (UTN FRBA, primer cuatrimestre de 2026).

## Qué hace

**Pacientes**

- Buscan turnos con distintos criterios y reservan varios juntos desde un carrito.
- Cancelan un turno o proponen otra fecha.
- Consultan sus turnos y el historial de cada uno.

**Médicos**

- Definen su disponibilidad por día, horario y sede, con control de superposiciones.
- Administran las especialidades y prácticas que ofrecen.
- Confirman, cancelan y marcan turnos como realizados.

Los dos reciben notificaciones dentro de la aplicación, con textos en español o inglés.

## Tecnologías

- **Frontend:** Next.js 16, React 19, TypeScript, Tailwind
- **Backend:** Node.js, Express 5, Mongoose, Zod, JWT
- **Base de datos:** MongoDB
- **Tests y calidad:** Jest, Supertest, Cypress, ESLint, GitHub Actions

## Estructura

Es un monorepo con npm workspaces:

```text
packages/
├── backend/     API REST: rutas → controladores → servicios → repositorios
│   ├── models/              dominio
│   ├── mongoose-schemas/    persistencia
│   ├── zod-schemas/         validación de entrada
│   └── diagrams/            clases, casos de uso y secuencias
└── frontend/    aplicación Next.js
cypress/         tests de punta a punta
```

## Cómo levantarlo

Necesitás Node.js 20 o superior y Docker.

**1. Instalá las dependencias y levantá MongoDB**

```bash
git clone https://github.com/LucasHerdegen/dds-sweet-medical.git
cd dds-sweet-medical
npm install
docker compose up -d
```

**2. Creá `packages/backend/.env`**

```env
SERVER_PORT=8000
HOST=localhost
DB_PORT=27017
DB_USER=usuario_admin
DB_PASSWORD=password_secreto
DB_NAME=sweet_medical
JWT_SECRET=cambiar_por_una_clave_larga
ALLOWED_ORIGINS=http://localhost:3000
IDIOMA=es
```

El usuario y la contraseña son los de `docker-compose.yml`, solo para desarrollo.

**3. Creá `packages/frontend/.env.local`**

```env
NEXT_PUBLIC_API_URL=http://localhost:8000/api
```

**4. Cargá los datos iniciales y arrancá**

```bash
cd packages/backend && node scripts/seed.js && cd ../..
npm run dev
```

El script carga especialidades, prácticas, sedes y obras sociales. Los usuarios se crean desde la pantalla de registro.

- **Aplicación:** <http://localhost:3000>
- **Documentación de la API (Swagger):** <http://localhost:8000/swagger>

## Tests

```bash
npm run test:backend   # unitarios y de integración
npm run cypress:run    # punta a punta, con la aplicación levantada
```

El backend tiene 122 tests. Los de integración descargan una versión de MongoDB en memoria la primera vez.
