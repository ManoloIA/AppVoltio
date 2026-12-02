# Microservicios de AppVoltio

* `ms-equipos` (puerto 8081): equipos y pruebas eléctricas.
* `ms-usuarios` (puerto 8082): usuarios, login y administración.

Cada uno es un proyecto Spring Boot independiente con su propia base de datos H2 (archivo en `data/`).

```
cd ms-equipos
./mvnw spring-boot:run     # Windows: mvnw.cmd spring-boot:run
./mvnw test
```

La consola de H2 queda disponible en `http://localhost:8081/h2-console` (equipos) y
`http://localhost:8082/h2-console` (usuarios). URL JDBC: `jdbc:h2:file:./data/equiposdb` o
`jdbc:h2:file:./data/usuariosdb`, usuario `sa`, sin contraseña.
