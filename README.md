# Integracion de clientes con Spring Boot y RabbitMQ

Prueba de concepto de integracion en linea para enrutar clientes de XYZ hacia distintas empresas del grupo usando Spring Boot, RabbitMQ y el patron **Content-Based Router**.

## Objetivo

XYZ recibe o genera clientes y los publica en RabbitMQ en formato JSON. Un router asincrono lee cada mensaje, analiza el contenido del campo `canalCompra` y reenvia el cliente a la cola de la empresa correspondiente:

- `DIGITAL` -> Empresa 123
- `PRESENCIAL` -> Empresa ABC

## Tecnologias

- Java 21
- Spring Boot
- Maven
- Spring Web
- Spring for RabbitMQ
- Bean Validation
- Jackson para JSON, incluido por defecto por Spring Boot Web
- RabbitMQ `rabbitmq:3-management`
- Docker Compose

## Estructura del proyecto

```text
src/main/java/org/example/rabbitmqdemo/
  IntegracionClientesApplication.java
  RabbitmqdemoApplication.java
  config/
    RabbitConfig.java
  controller/
    ClienteController.java
  dto/
    CanalCompra.java
    ClienteDto.java
  publisher/
    ClienteEntradaPublisher.java
  router/
    ClienteRouter.java
  consumer/
    Empresa123Consumer.java
    EmpresaAbcConsumer.java
src/main/resources/
  application.yml
compose.yaml
pom.xml
```

## RabbitMQ

El archivo `compose.yaml` levanta RabbitMQ con consola web:

- AMQP: `localhost:5672`
- Consola web: `http://localhost:15672`
- Usuario: `guest`
- Password: `guest`

```powershell
docker compose up -d
```

Para validar la consola web, abrir:

```text
http://localhost:15672
```

## Configuracion AMQP

Exchange principal:

- `clientes.exchange` tipo `DirectExchange`

Colas:

- `xyz.clientes.entrada.queue`
- `empresa123.clientes.digital.queue`
- `empresaabc.clientes.presencial.queue`
- `clientes.error.dlq` para mensajes rechazados o no procesables

Routing keys:

- `clientes.entrada`
- `clientes.digital`
- `clientes.presencial`
- `clientes.error`

Bindings principales:

| Cola | Exchange | Routing key |
| --- | --- | --- |
| `xyz.clientes.entrada.queue` | `clientes.exchange` | `clientes.entrada` |
| `empresa123.clientes.digital.queue` | `clientes.exchange` | `clientes.digital` |
| `empresaabc.clientes.presencial.queue` | `clientes.exchange` | `clientes.presencial` |

## Flujo completo

1. XYZ recibe un cliente por HTTP en `POST /api/xyz/clientes`.
2. `ClienteController` valida el JSON con `@Valid`.
3. `ClienteEntradaPublisher` convierte el DTO a JSON y publica en `clientes.exchange` con routing key `clientes.entrada`.
4. `ClienteRouter` escucha `xyz.clientes.entrada.queue`.
5. El router convierte el JSON a `ClienteDto` con `ObjectMapper`.
6. El router evalua `canalCompra`.
7. Si el canal es `DIGITAL`, reenvia a `clientes.exchange` con routing key `clientes.digital`.
8. Si el canal es `PRESENCIAL`, reenvia a `clientes.exchange` con routing key `clientes.presencial`.
9. `Empresa123Consumer` consume clientes digitales desde `empresa123.clientes.digital.queue`.
10. `EmpresaAbcConsumer` consume clientes presenciales desde `empresaabc.clientes.presencial.queue`.

## Ejecutar la aplicacion

Con RabbitMQ levantado:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternativamente, si Maven esta instalado globalmente:

```powershell
mvn spring-boot:run
```

## Pruebas curl

### Cliente digital

```powershell
curl.exe -i -X POST "http://localhost:8080/api/xyz/clientes" `
  -H "Content-Type: application/json" `
  -d '{"idCliente":"C001","identificacion":"0911111111","nombre":"Juan Perez","email":"juan@test.com","telefono":"0999999999","canalCompra":"DIGITAL"}'
```

Respuesta esperada:

```http
HTTP/1.1 202
```

Log esperado:

```text
Empresa 123 recibio un cliente digital: idCliente=C001, nombre=Juan Perez, email=juan@test.com
```

### Cliente presencial

```powershell
curl.exe -i -X POST "http://localhost:8080/api/xyz/clientes" `
  -H "Content-Type: application/json" `
  -d '{"idCliente":"C002","identificacion":"0922222222","nombre":"Maria Lopez","email":"maria@test.com","telefono":"0988888888","canalCompra":"PRESENCIAL"}'
```

Respuesta esperada:

```http
HTTP/1.1 202
```

Log esperado:

```text
Empresa ABC recibio un cliente presencial: idCliente=C002, nombre=Maria Lopez, email=maria@test.com
```

### Validacion de JSON

Ejemplo con email invalido:

```powershell
curl.exe -i -X POST "http://localhost:8080/api/xyz/clientes" `
  -H "Content-Type: application/json" `
  -d '{"idCliente":"C003","identificacion":"0933333333","nombre":"Cliente Error","email":"email-invalido","telefono":"0977777777","canalCompra":"DIGITAL"}'
```

Respuesta esperada: `400 Bad Request`.

## Validacion en RabbitMQ Management

En `http://localhost:15672` validar que existan:

- Exchange `clientes.exchange`
- Exchange `clientes.dlx`
- Cola `xyz.clientes.entrada.queue`
- Cola `empresa123.clientes.digital.queue`
- Cola `empresaabc.clientes.presencial.queue`
- Cola `clientes.error.dlq`
- Bindings con routing keys `clientes.entrada`, `clientes.digital`, `clientes.presencial` y `clientes.error`

## Patron de integracion usado

La solucion implementa **Content-Based Router** porque el destino del mensaje no se define por el productor, sino por una regla que analiza el contenido del mensaje. En este caso, `ClienteRouter` inspecciona el campo `canalCompra` del cliente y decide si debe enviarse a Empresa 123 o a Empresa ABC.

## Comunicacion asincrona y desacoplamiento

La comunicacion es asincrona: XYZ publica el cliente en RabbitMQ y no necesita esperar a que Empresa 123 o Empresa ABC lo procesen. RabbitMQ funciona como middleware de mensajeria y JSON es el formato de intercambio entre componentes.

La ventaja principal es el **desacoplamiento**:

- XYZ no conoce directamente a Empresa 123 ni Empresa ABC.
- Las empresas pueden estar temporalmente no disponibles sin bloquear la recepcion inicial.
- El router centraliza las reglas de enrutamiento.
- Cada consumidor procesa su cola a su propio ritmo.

Si en el futuro aparece una nueva empresa del grupo, se agrega una nueva cola, una nueva routing key y una nueva regla de enrutamiento en `ClienteRouter`, sin cambiar el contrato REST de XYZ.

## Por que RabbitMQ y no Kafka

RabbitMQ fue elegido para esta prueba de concepto porque el caso requiere enrutamiento operativo de mensajes hacia colas especificas segun reglas de negocio. RabbitMQ ofrece exchanges, routing keys, colas y bindings de forma nativa, lo que encaja directamente con el patron Content-Based Router.

Kafka es excelente para streaming de eventos, alto volumen, retencion prolongada y relectura de historicos por multiples consumidores. Sin embargo, para esta necesidad de integracion empresarial con enrutamiento por contenido, confirmacion de entrega y colas por destino, RabbitMQ es mas simple, directo y adecuado.

## Mejoras opcionales incluidas y futuras

Incluido:

- Logs detallados con SLF4J/Logger en lugar de `System.out.println`.
- Dead Letter Queue basica `clientes.error.dlq` para mensajes rechazados por errores de procesamiento.

Futuras mejoras:

- Persistencia en base de datos para registrar clientes enviados y estado de integracion.
- Swagger/OpenAPI para documentar el endpoint REST.
- Reintentos controlados con backoff antes de enviar a DLQ.
- Metricas y trazabilidad distribuida.

