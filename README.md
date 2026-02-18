# Employee Management System

A Spring Boot based Employee Management System that supports employee creation, Excel bulk upload, dynamic filtering, pagination, email activation, and upload logging.

---

## 🚀 Features

- Add employees using JSON request body
- Upload employees in bulk using Excel (.xlsx)
- Dynamic filtering using Specification API
- Pagination and sorting support
- Email activation workflow
- Department auto-creation (Find-or-Create pattern)
- Validation for duplicate employee ID and email
- File upload logging with status tracking
- Proper layered architecture (Controller → Service → Repository)

---

## 🛠 Tech Stack

- Java 17+
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Apache POI (Excel Processing)
- Java Mail Sender
- Maven
