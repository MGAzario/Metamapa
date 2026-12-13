# MetaMapa

Plataforma para reunir, curar y visualizar "hechos" (desastres naturales, sanitarios, tecnológicos, etc.) que llegan desde distintas fuentes, organizarlos en colecciones y obtener estadísticas sobre ellos.

Trabajo práctico anual de **Diseño de Sistemas** (UTN FRBA, 2025).

## Arquitectura

Sistema de microservicios en **Java 17 + Spring Boot 3**, cada uno con su propio `Dockerfile`, desplegado en contenedores sobre Railway con MySQL.

| Servicio | Carpeta | Qué hace |
|---|---|---|
| Agregador | `MetaMapa/Agregador` | Consume las fuentes, normaliza los hechos, arma colecciones y aplica algoritmos de consenso (mayoría simple, mayoría absoluta, múltiples menciones). Expone API REST y GraphQL. |
| Fuente estática | `MetaMapa/FuenteEstatica` | Importa hechos desde archivos CSV. |
| Fuente dinámica | `MetaMapa/FuenteDinamica` | Hechos cargados por contribuyentes, con plazo de edición y moderación. |
| Fuente proxy | `MetaMapa/FuenteProxy`, `MetaMapa/FuenteProxyRefactor` | Integra APIs externas (API de la cátedra y otras instancias de MetaMapa). |
| Estadística | `MetaMapa/Estadistica` | Calcula estadísticas (provincia y categoría con más hechos, franja horaria, etc.) y las exporta a CSV. |
| Login | `MetaMapa/Login` | Usuarios, roles y autenticación con JWT (access + refresh token). |
| Cliente gráfico | `ClienteGrafico` | Front web con Thymeleaf y Spring Security: mapa de hechos, colecciones, carga de hechos y panel de administración. |

**Tecnologías:** Spring Web / WebFlux, Spring Data JPA, Spring Security + JWT, GraphQL, Thymeleaf, MySQL, Maven, Docker.

## Configuración

Ningún secreto está en el repositorio: todo se toma de variables de entorno.

| Variable | Uso |
|---|---|
| `JWT_SECRET`, `JWT_EXPIRATION` | Firma y duración de los tokens (compartido entre servicios). |
| `MYSQL_PUBLIC_URL`, `MYSQLUSER`, `MYSQLPASSWORD` | Conexión JDBC a MySQL de cada servicio. |
| `PORT` | Puerto HTTP (por defecto 8080). |
| `AGREGADOR_URL`, `ESTATICA_URL`, `DINAMICA_URL`, `PROXY_URL`, `ESTADISTICAS_URL`, `AUTH_SERVICE_URL`, `USUARIO_SERVICE_URL` | URLs de los servicios que usa el cliente gráfico. |
| `FUENTE_ESTATICA_URL`, `FUENTE_DINAMICA_URL`, `FUENTE_PROXY_URL` | URLs de las fuentes que consume el agregador. |
| `API_CATEDRA_URL`, `API_CATEDRA_USER`, `API_CATEDRA_PASSWORD`, `API_METAMAPA_URL` | APIs externas de la fuente proxy. |

## Ejecutar un servicio

```bash
cd MetaMapa/Agregador
docker build -t metamapa-agregador .
docker run -p 8080:8080 --env-file .env metamapa-agregador
```

O sin Docker: `mvn spring-boot:run` dentro de la carpeta del servicio.
