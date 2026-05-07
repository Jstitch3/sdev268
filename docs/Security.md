# Security Documentation

## Password Encryption

Passwords are hashed using BCrypt.

Example:

```text
$2a$10$encryptedpasswordhash
```

Passwords are never stored in plain text.

---

## SQL Injection Prevention

Prepared statements are used:

```java
PreparedStatement ps = conn.prepareStatement(sql);
```

This prevents malicious SQL injection.

---

## Role-Based Access

Admin:

- Full access

Employee:

- Limited access

---

## Validation Protection

System validates:

- email format
- date format
- age >= 18
- hours <= 24/day
- valid salary type
- valid department
