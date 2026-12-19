# MyStadium

Plataforma de boletería digital para conciertos y eventos en estadios, construida con microservicios en Spring Boot. Cada servicio tiene su propia base de datos PostgreSQL y sigue arquitectura hexagonal (dominio, casos de uso y adaptadores).

## Servicios

| Servicio | Puerto | Qué hace |
| --- | --- | --- |
| Auth | 8081 | Registro e inicio de sesión de usuarios, contraseñas cifradas con Spring Security Crypto |
| Catálogo | 8082 | Conciertos y eventos disponibles |
| Mapa de calor | 8084 | Mapa de calor de las zonas del estadio |
| Notificaciones | 8083 | Avisos a los usuarios con datos del catálogo y el mapa de calor |
| Frontend | 80 | Interfaz web |

## Tecnologías

Java 21, Spring Boot 3.2, Spring Data JPA, PostgreSQL 16, Gradle, Docker Compose, JUnit.

## Cómo ejecutarlo

```bash
cp .env.example .env    # define DB_PASSWORD
docker compose --env-file .env up --build
```

Para correr Auth sin Docker, define la variable `DB_PASSWORD` y ejecuta:

```bash
./gradlew :Auth:bootRun
```

## Pruebas

```bash
./gradlew :Auth:test
```

Proyecto en equipo de la Universidad de Cundinamarca (2026). El documento `My Stadium.pdf` describe el problema, los objetivos y la arquitectura.
