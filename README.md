# Biometric Backend System

Spring Boot backend for biometric authentication, attendance tracking, and guest management system.

## Technologies Used

- Java
- Spring Boot
- MySQL
- JPA / Hibernate
- JWT Authentication
- Maven

## Database Setup

1. Create MySQL database:

```sql
biometric_db
```

2. Execute:

```sql
database-setup.sql
```

3. Update your MySQL username and password inside:

```properties
application.properties
```

## Features

- Employee Login
- Guest Login
- Attendance Tracking
- Break Management
- Shift Transfer
- Biometric Authentication
- Face/Iris Descriptor Storage

  
### Show Tables

```sql
SHOW TABLES;
```

---

## Run Backend

After MySQL setup:

1. Open Spring Boot project
2. Run `BiometricBackendApplication.java`
3. Tables will be created automatically using Hibernate

---

## Notes

- Do not upload real passwords to GitHub
- Replace `YOUR_USERNAME` and `YOUR_PASSWORD` with local MySQL credentials
- This project uses Spring Data JPA with Hibernate
