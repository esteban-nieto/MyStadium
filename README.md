<h1 align="center">MyStadium</h1>
<p align="center"><strong>Boletería digital para eventos en estadios con microservicios</strong></p>

<p align="center">
  <img src="https://img.shields.io/badge/Java%2021-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot%203.5-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 3.5">
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white" alt="Docker">
  <img src="https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle">
</p>

---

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

Java 21, Spring Boot 3.5, Spring Data JPA, PostgreSQL 16, Gradle, Docker Compose, JUnit.

## Cómo ejecutarlo

```bash
cp .env.example .env    # define DB_PASSWORD y JWT_SECRET
docker compose --env-file .env up --build
```

Para correr Auth sin Docker, define las variables `DB_PASSWORD` y `JWT_SECRET` y ejecuta:

```bash
cd Auth
./gradlew bootRun
```

## Pruebas

```bash
cd Auth
./gradlew test
```

## Equipo

Proyecto en equipo de la Universidad de Cundinamarca (2026). El documento `My Stadium.pdf` lista a los integrantes y describe el problema, los objetivos y la arquitectura.

## Contacto

**Esteban Nieto** · [GitHub](https://github.com/esteban-nieto) · [LinkedIn](https://www.linkedin.com/in/esteban-nieto-84853234a)
