# Desplegar Alivio en Render

Esta guía configura la versión académica como una aplicación web Spring Boot más una instancia PostgreSQL. Thymeleaf, HTML, CSS y JavaScript viajan dentro de la aplicación; no existe todavía un frontend separado.

## 1. Crear PostgreSQL

1. En Render, crea una base **PostgreSQL** y elige una región.
2. Guarda el nombre de usuario, la contraseña, el nombre de la base y el hostname de la URL **Internal**. Mantén el servicio web en la misma región para que se conecte por la red privada de Render.
3. No uses la URL pública de PostgreSQL para conectar la aplicación alojada en Render.

Render documenta las conexiones internas y la necesidad de que servicio y base estén en la misma región: [PostgreSQL en Render](https://render.com/docs/postgresql-creating-connecting) y [red privada](https://render.com/docs/private-network).

## 2. Crear el servicio web

1. En Render, crea un **Web Service** conectado al repositorio `J-Saturno/Alivio-Proyecto`.
2. Selecciona la rama que contiene esta versión y el runtime **Docker**. Render construirá el `Dockerfile` del proyecto.
3. El servidor escucha la variable `PORT` que Render entrega. En ejecución local conserva el puerto `8081`.

## 3. Configurar variables privadas

En **Environment** del servicio web, crea estas variables. No las guardes en GitHub ni las compartas en el chat.

| Variable | Valor |
|---|---|
| `ALIVIO_DB_URL` | `jdbc:postgresql://HOST_INTERNO:5432/NOMBRE_BASE` usando el host y nombre de la base de la URL interna |
| `ALIVIO_DB_USERNAME` | Usuario de PostgreSQL |
| `ALIVIO_DB_PASSWORD` | Contraseña de PostgreSQL |
| `ALIVIO_ADMIN_USERNAME` | Nombre nuevo para la cuenta administrativa |
| `ALIVIO_ADMIN_PASSWORD` | Contraseña larga y única para la cuenta administrativa |
| `ALIVIO_JWT_SECRET` | Secreto aleatorio de al menos 32 caracteres |
| `ALIVIO_JWT_COOKIE_SECURE` | `true` |
| `ALIVIO_DEMO_ENABLED` | `false` para no crear registros ficticios |

Marca como secretos las contraseñas y claves cuando el panel lo permita. Render permite definir variables de entorno y secretos desde el servicio: [Environment Variables and Secrets](https://render.com/docs/configure-environment-variables).

## 4. Probar el recorrido

1. Abre la URL HTTPS que Render asigna al servicio.
2. Crea una solicitud de demostración y conserva su enlace privado.
3. En otra pestaña, inicia sesión como administración y actualiza el estado de esa solicitud.
4. La página familiar debe añadir el nuevo estado sin que se vuelva a cargar.
5. Revoca el enlace desde administración y comprueba que la conexión en vivo se cierre.

Usa registros inventados y coordenadas reales únicamente con autorización. Esta versión solo transmite estados de solicitud; no recopila GPS ni realiza seguimiento clínico.

## Alcance y crecimiento

Para la exposición, ejecuta una instancia del servicio web y PostgreSQL administrado. El emisor SSE actual vive en memoria: si se agregan instancias web para soportar más tráfico, los eventos deberán pasar por un canal compartido como Redis Pub/Sub. Separar el frontend en otro hosting también requerirá extraerlo de Thymeleaf y configurar una API y CORS; no se necesita esa separación para desplegar esta versión.
