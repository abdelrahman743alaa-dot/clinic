# Clinic

Spring Boot + PostgreSQL. Doctors, patients, appointments.

1. `CREATE USER clinic WITH PASSWORD 'clinic'; CREATE DATABASE clinic OWNER clinic;`
2. Connect to the `clinic` DB as the `clinic` user in pgAdmin, run `schema.sql`.
3. `./mvnw spring-boot:run` (`ddl-auto=validate`, so the app fails to start if a mapping is wrong).
4. Try the requests in `clinic.http`.
