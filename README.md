# ACME - Servicio de Envío de Pedidos (Spring Boot)

API REST que recibe un pedido en **JSON**, lo transforma a **XML (SOAP)**, consume el endpoint externo y transforma la respuesta XML a **JSON**.

## Requerimiento

- Entrada JSON:

```json
{
  "enviarPedido": {
    "numPedido": "75630275",
    "cantidadPedido": "1",
    "codigoEAN": "00110000765191002104587",
    "nombreProducto": "Armario INVAL",
    "numDocumento": "1113987400",
    "direccion": "CR 72B 45 12 APT 301"
  }
}
```

- Salida JSON:

```json
{
  "enviarPedidoRespuesta": {
    "codigoEnvio": "80375472",
    "estado": "Entregado exitosamente al cliente"
  }
}
```

## Endpoint expuesto

- `POST http://localhost:8080/api/pedidos/enviar`

## Cómo ejecutar localmente

```bash
mvn clean package
java -jar target/envio-pedidos-acme-0.0.1-SNAPSHOT.jar
```

## Docker

```bash
mvn clean package -DskipTests
docker build -t envio-pedidos-acme .
docker run -p 8080:8080 envio-pedidos-acme
```