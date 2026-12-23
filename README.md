# Purchase Order Generator (Server)

Back end for managing vendors and products and creating purchase orders. The client is in [vendor-product-po-generator-client](https://github.com/akirakayaba/vendor-product-po-generator-client).

## Features

- CRUD for vendors and products
- Create purchase orders and list them by vendor
- PDF purchase orders with QR codes

## Tech stack

Java 25, Spring Boot, Spring Data JPA, H2, Maven

## Getting started

```bash
git clone https://github.com/akirakayaba/vendor-product-po-generator-server.git
cd vendor-product-po-generator-server
./mvnw spring-boot:run
```

## API

| Endpoint | Methods |
|---|---|
| `/api/vendors` | GET, POST, PUT, DELETE `/{id}` |
| `/api/products` | GET, POST, PUT, DELETE `/{id}`, GET `/vendor/{vendorId}` |
| `/api/po` | POST, GET `/vendor/{vendorId}`, GET `/pdf/{id}` |
