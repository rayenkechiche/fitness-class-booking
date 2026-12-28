# Fitness Class Booking (Jakarta EE 11)

## Stack
- Java (target 17), Jakarta EE 11, WildFly 41.0.1.Final, Maven
- JPA / Hibernate (`fitnessPU` for dev/H2, `fitnessProdPU` for PostgreSQL with `validate`)
- BCrypt (`jBCrypt`), `HttpSession`, CSRF tokens, PRG web layer

## Build & Test
```powershell
.\mvnw.cmd test -DargLine="-Dnet.bytebuddy.experimental=true"
.\mvnw.cmd clean package -DargLine="-Dnet.bytebuddy.experimental=true"
```
