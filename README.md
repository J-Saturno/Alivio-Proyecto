# Alivio Web

Aplicación académica de cuidados domiciliarios con Java 21, Spring Boot, Spring Web, Thymeleaf y Bootstrap. La etapa de semanas 9 a 12 incorpora Spring Data JPA, PostgreSQL y Jakarta Validation según el ejemplo AppSmartPhones del profesor.

## Configurar PostgreSQL

1. Crear bases separadas para la aplicación y las pruebas desde pgAdmin o una consola SQL:

```sql
CREATE DATABASE alivio_web;
CREATE DATABASE alivio_web_test;
```

2. Copiar `application-local.properties.example` a `application-local.properties` en la raíz del proyecto y completar el usuario y la contraseña locales. El archivo local está ignorado por Git.
3. También se pueden configurar `ALIVIO_DB_URL`, `ALIVIO_DB_USERNAME` y `ALIVIO_DB_PASSWORD` en el entorno. Si se usa ese método, retirar el archivo local para que sus valores no sustituyan los del entorno.

JPA conecta obligatoriamente a PostgreSQL y crea o actualiza las tablas mediante `ddl-auto=update`, siguiendo el ejemplo de clase. Si PostgreSQL está apagado o no se puede conectar, la aplicación no inicia. Los datos permanecen al detener la aplicación. No usar la base del proyecto del profesor.

## Ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

Abrir http://localhost:8081.

El archivo `application-local.properties` es opcional y permite configurar PostgreSQL localmente. Si se copia desde el ejemplo, ajustar sus credenciales de base de datos según la instalación. Configura `ALIVIO_ADMIN_USERNAME`, `ALIVIO_ADMIN_PASSWORD` y `ALIVIO_JWT_SECRET` en el entorno o en el archivo local ignorado por Git. No hay credenciales predeterminadas. El archivo local está ignorado por Git y no se sube al repositorio.

El acceso administrativo requiere ambas credenciales; no se debe desactivar la protección para resolver un error de arranque. Antes de un despliegue público, reemplazar las credenciales de desarrollo por valores propios y servir la aplicación mediante HTTPS.

El catálogo inicial de productos y servicios se completa desde Java al iniciar la aplicación, insertando solo productos y servicios que aún no existen. Para cargar ejemplos ficticios, definir `ALIVIO_DEMO_ENABLED=true` y una contraseña propia en `ALIVIO_DEMO_PASSWORD` dentro del archivo local ignorado por Git o como variables de entorno en Render. El cargador añade dos cuentas `PACIENTE` (`demo.maria` y `demo.carlos`), tres pedidos pendientes y dos enfermeras técnicas adicionales. Si profesionales y solicitudes están vacíos, añade también los tres profesionales y dos solicitudes originales. Al reiniciar comprueba los ejemplos existentes y no vuelve a crear cuentas, enfermeras ni pedidos; tampoco reemplaza contraseñas de cuentas ya existentes. Estos datos no se cargan cuando `ALIVIO_DEMO_ENABLED` está desactivado.

Las diez imágenes ilustrativas de productos están guardadas en `src/main/resources/static/img/productos/` y se incluyen con el repositorio; no requieren acceso a internet en el laboratorio. En Productos se puede elegir **Pago de demostración** al finalizar una compra. Esa elección muestra un recorrido de presentación sin procesar tarjetas ni realizar cargos; el pedido permanece pendiente de confirmación y no se registra como pagado.

## Funciones de esta etapa

- Solicitudes y profesionales son entidades JPA con identificadores generados por secuencias. Sus códigos visibles SOL-001 y PRO-001 no se reutilizan tras borrar registros.
- Cada solicitud puede tener una profesional asignada; una profesional puede estar asociada a varias solicitudes mediante `ManyToOne` y una clave foránea.
- Solicitudes: registrar, listar, consultar, editar antes de asignar, asignar, cambiar de estado y eliminar si están pendientes o canceladas.
- Profesionales: registrar, listar, consultar en su tabla/modal, editar, cambiar disponibilidad y eliminar si no tienen solicitudes vinculadas.
- Las eliminaciones muestran una confirmación y se ejecutan por POST. No hay borrado en cascada de solicitudes.
- Los formularios usan `@Valid`, `BindingResult` y restricciones como `@NotBlank`, `@Size`, `@NotNull`, `@Pattern`, `@Min`, `@Max` y `@FutureOrPresent`. Se conservan los datos rechazados y se muestran errores por campo.
- El servidor limita los nombres a 100 caracteres, distrito/zona a 80 y descripción a 500; valida celulares que empiezan con 9 y tienen nueve dígitos.
- Los cambios de estado y asignación son transaccionales y bloquean la fila para evitar sobrescribir una cancelación concurrente.
- Para asignar, el panel propone profesionales disponibles cuya especialidad y distrito coinciden con la solicitud y que no tienen otra atención superpuesta en esa fecha. Los distritos de cobertura se escriben separados por comas; se comparan como nombres completos sin distinguir tildes ni mayúsculas. La elección final sigue siendo del coordinador y el servidor rechaza un POST incompatible.
- Los turnos de 12 y 24 horas bloquean conservadoramente cualquier otro turno de esa fecha. `disponible` es un indicador manual; todavía no hay calendario laboral personal ni horarios de inicio y fin.
- Postulaciones: formulario público en `/postular` con datos profesionales y CV PDF de hasta 5 MB. Se guardan como pendientes en PostgreSQL y no aparecen entre profesionales asignables.
- Administración: inicio de sesión común en `/cuenta/ingresar`, revisión privada de postulaciones y descarga del CV como adjunto. Una aceptación crea el registro profesional como no disponible. La decisión requiere nota interna y evita aprobaciones duplicadas.
- La llamada o el mensaje de aceptación y la incorporación al grupo de WhatsApp son tareas manuales del equipo de Alivio.

## Validación y limpieza de textos

Los formularios y los servicios comparten las reglas de `validacion/Textos.java`. Se normalizan espacios Unicode, se retiran caracteres de formato invisibles y se conservan los párrafos de las descripciones y notas. Los nombres requieren letras y admiten tildes, ñ, iniciales, apóstrofes y guiones. Se rechazan nombres numéricos, campos visualmente vacíos y coberturas con elementos vacíos o solo símbolos.

La cobertura se guarda con distritos separados por comas. También se normalizan punto y coma y guiones rodeados de espacios. Esta validación comprueba el formato; todavía no hay un catálogo oficial ni equivalencias entre nombres como `Molina` y `La Molina`. Solicitud y cobertura deben usar el mismo nombre de distrito. La comparación mantiene su tolerancia a tildes y mayúsculas.

Al pegar un celular completo con espacios, el navegador los limpia antes de aplicar el límite del campo. El servidor vuelve a normalizar y exige nueve dígitos que empiecen con 9. El listado administrativo advierte posibles duplicados por nombre normalizado o teléfono, sin bloquear homónimos ni teléfonos compartidos. Los registros existentes no se reescriben ni se fusionan automáticamente.

## Verificaciones profesionales

Desde el listado de profesionales se puede abrir su historial privado de verificaciones. Cada revisión registra comprobación de identidad, credencial y referencias, experiencia declarada, referencia de credencial, evidencia, resultado, fecha y usuario autenticado. Una aprobación requiere las tres comprobaciones y evidencia escrita. Recibir un CV o aceptar una postulación no marca a la profesional como verificada.

Las revisiones se agregan al historial; no se editan ni se borran desde la aplicación. Registrar una revisión no activa la disponibilidad ni cambia asignaciones. El registro de una profesional con verificaciones no se puede eliminar. Estas anotaciones documentan revisiones humanas, no una consulta automática a registros oficiales.

## Seguimiento para la familia

Al registrar una solicitud se muestra un enlace privado con vigencia de 30 días. La página presenta únicamente código, estado, fechas e historial de estados; no incluye nombres, teléfonos, descripción de atención, CV ni notas administrativas. Solo se guarda el hash del token aleatorio en PostgreSQL.

El coordinador puede generar o renovar el enlace y revocarlo desde la tabla de solicitudes. El enlace se muestra una sola vez; renovarlo invalida el anterior. Para solicitudes antiguas, el historial comienza con el estado conocido al empezar a registrar eventos, sin reconstruir cambios anteriores. No hay avisos automáticos: compartir el enlace y comunicar cambios sigue siendo tarea del equipo.

Las respuestas de seguimiento no se almacenan en caché ni se indexan y no envían referencias de navegación. La página no carga recursos externos. En un despliegue público se debe usar HTTPS, evitar registrar rutas secretas en logs del proxy y compartir los enlaces por un canal privado.

Los cambios de estado confirmados en PostgreSQL se envían a la página familiar en vivo mediante Server-Sent Events (SSE). Esta demostración actualiza estados e historial, no transmite ubicación GPS ni datos clínicos. El emisor de eventos vive en memoria; para desplegar varias instancias se necesitaría un canal compartido como Redis Pub/Sub.

## Despliegue en la nube

La aplicación actual sirve Thymeleaf y los recursos del frontend desde el mismo servicio Spring Boot. Para desplegarla en Render se usa un servicio web Docker y PostgreSQL administrado en la misma región; la aplicación se conecta a la base por la red privada. La guía está en [docs/DEPLOY_RENDER.md](docs/DEPLOY_RENDER.md).

## Acceso administrativo

Desde la portada seleccionar `Iniciar sesión` e ingresar con las credenciales configuradas. El sistema dirige a las cuentas ADMIN al panel y a pacientes/cuidadores a su espacio. Las páginas y descargas bajo `/admin/**` requieren sesión y rol ADMIN. Los CV no se publican como archivos estáticos.

## Cuenta de pacientes y cuidadores

El registro público en `/cuenta/registro` crea únicamente cuentas PACIENTE; el rol CUIDADOR no se asigna desde un formulario público. El inicio de sesión está en `/cuenta/ingresar` y las páginas privadas están bajo `/paciente/**`. Las contraseñas se guardan cifradas con BCrypt y la autenticación se mantiene mediante un JWT firmado en una cookie HttpOnly persistente que se renueva mientras la cuenta está activa (30 días de inactividad por defecto; al cerrar sesión se borra la cookie, aunque un token previamente copiado conserva validez hasta su vencimiento). El secreto, la duración y la exigencia de HTTPS para la cookie se configuran con `alivio.jwt.secret`, `alivio.jwt.expiration-ms` y `alivio.jwt.cookie-secure`. Esta cuenta no usa ni comparte entidades, rutas ni datos del proyecto AppSmartPhones.

## Verificar

```powershell
.\mvnw.cmd test
node --test src/test/js/admin-focus.test.cjs src/test/js/telefono-pegado.test.cjs
.\mvnw.cmd package -DskipTests
```

Las pruebas Java también requieren PostgreSQL; usan `alivio_web_test` con `ddl-auto=create-drop` y no se conectan a la base de uso normal. Se pueden configurar con `ALIVIO_TEST_DB_URL`, `ALIVIO_TEST_DB_USERNAME` y `ALIVIO_TEST_DB_PASSWORD`. Para usar `.\mvnw.cmd test` sin definir variables en cada terminal, crear `application-test-local.properties` en la raíz con una sola línea `ALIVIO_TEST_DB_PASSWORD=<contraseña local>`; el archivo está ignorado por Git. No se usa H2 ni otra base en memoria.

## Docker

El Dockerfile compila el ejecutable. Al ejecutar el contenedor, pasar las variables de conexión de PostgreSQL y las credenciales administrativas; en Docker Desktop, el servidor de la computadora puede usarse con `host.docker.internal`. La configuración local y las credenciales no se incluyen en la imagen.

### Última verificación

Historial (24 de octubre de 2026, anterior al cambio de configuración): Maven package completado con 117 pruebas Java sobre H2 y dos pruebas JavaScript aprobadas. La configuración actual de pruebas requiere `alivio_web_test` en PostgreSQL y ya no usa H2.

En navegador, con autenticación y CSRF activos, se comprobaron asignación compatible, postulación con PDF privado, generación del enlace familiar, cambio visible de estado, rechazo de revisión profesional incompleta y registro de una revisión ficticia con autor/fecha. Las dos pantallas nuevas se revisaron a 360, 768 y 1280 px sin desbordamiento horizontal global. Los datos de prueba se mantuvieron en una base temporal separada; no se enviaron mensajes ni se realizaron verificaciones reales de personas.
