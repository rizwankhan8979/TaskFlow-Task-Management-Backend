TaskFlow — Task Management Backend

A role-based Task & User Management REST API built with Spring Boot, Spring Security (JWT), Spring Data JPA, and MySQL.

Tech Stack
Java 21 • Spring Boot 4.1.2
Spring Security + JWT (jjwt 0.12.6)
Spring Data JPA + MySQL

Key Features
JWT Auth: Register, Login & Stateless Bearer Token Security
Role-Based Access: Separate permissions for ROLE_USER & ROLE_ADMIN
User Profiles: Auto-linked profile onboarding, self-update & Admin CRUD
Task Workflow: Admin task assignment, status tracking (PENDING → IN_PROGRESS → DONE) & live summary counts
CORS & Error Handling: Global JSON exception responses & Angular (localhost:4200) CORS support

Main APIs
Auth: /auth/register, /auth/login, /auth/profile
Users: /user/add, /user/my-profile, /user/getAll, /user/update/{id}, /user/delete/{id}
Tasks: /tasks/assign/{userId}, /tasks/my, /tasks/{id}/status, /tasks/all, /tasks/summary
