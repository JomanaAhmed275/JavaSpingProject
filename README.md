# Clinic Management System

## 1. Project Overview

The Clinic Management System is a RESTful web application developed using Spring Boot.

The system manages doctors, patients, and medical appointments. It provides APIs for managing clinic data and handling appointment bookings.

## 2. Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Jakarta Validation
- Postman

## 3. Project Features

### Doctor Management
- Create a doctor.
- Get all doctors.
- Get a doctor by ID.
- Update doctor information.
- Delete a doctor.

### Patient Management
- Create a patient.
- Get all patients.
- Get a patient by ID.
- Update patient information.
- Delete a patient.

### Appointment Management
- Create an appointment.
- Get all appointments.
- Get an appointment by ID.
- Update an appointment.
- Delete an appointment.
- Cancel an appointment.
- Mark an appointment as done.
- Get appointments by doctor.
- Get appointments by patient.

### Business Rules
- Prevent double booking for doctors.
- Prevent patients from booking multiple appointments at the same time.
- Limit each doctor to 8 booked appointments per day.
- Validate appointment dates.
- Prevent deleting doctors or patients linked to appointments.

## 4. Database Relationships

- One Doctor can have many Appointments.
- One Patient can have many Appointments.
- Each Appointment belongs to one Doctor and one Patient.

## 5. Project Architecture

The application follows a layered architecture:

- Entity Layer
- Repository Layer
- DTO Layer
- Service Layer
- Controller Layer
- Exception Handling Layer

## 6. API Base URL

http://localhost:8081

### Doctor Endpoints

| Method | Endpoint |
|---|---|
| GET | /api/doctors |
| GET | /api/doctors/{id} |
| POST | /api/doctors |
| PUT | /api/doctors/{id} |
| DELETE | /api/doctors/{id} |

### Patient Endpoints

| Method | Endpoint |
|---|---|
| GET | /api/patients |
| GET | /api/patients/{id} |
| POST | /api/patients |
| PUT | /api/patients/{id} |
| DELETE | /api/patients/{id} |

### Appointment Endpoints

| Method | Endpoint |
|---|---|
| GET | /api/appointments |
| GET | /api/appointments/{id} |
| POST | /api/appointments |
| PUT | /api/appointments/{id} |
| DELETE | /api/appointments/{id} |

Additional appointment endpoints may include cancellation, completion, and filtering by doctor or patient.

## 7. How to Run the Project

1. Clone or download the project.
2. Open it using IntelliJ IDEA.
3. Configure MySQL database connection in application.properties.
4. Make sure MySQL is running.
5. Run the ClinicApplication class.
6. Test the APIs using Postman.

## 8. API Testing

The APIs are tested using Postman.

The tests cover CRUD operations, validation, and appointment management.

## 9. Author

Student Name: [Your Name]
