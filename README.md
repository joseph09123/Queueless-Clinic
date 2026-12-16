# 🏥 ClinicQ — Queueless Clinic
### Smarter Queues. Smoother Care.

ClinicQ is a Java-based clinic queue and appointment management application. It provides browser-based and console interfaces that share the same application logic and domain classes.

## Features

- Separate browser landing page, Patient Portal, Staff Portal, Admin Portal, and Doctor Portal with server-side role checks.
- Patient registration, sign-in, profile updates, service viewing, appointment booking and cancellation, appointment history, and queue tracking.
- Staff patient search and verification, registered-patient check-in, walk-in registration, live queue updates, appointment management, service availability, and clinic schedule configuration.
- Recurring weekly operating hours, configurable lunch breaks, appointment duration, and appointment slot capacity.
- Five consultation services and six patient classifications following the project proposal.
- Appointment statuses: `Booked`, `Cancelled`, `Check-in`, `In Consultation`, `Done`, and `No-Show`.
- BCrypt password hashing for patient and staff accounts.
- Local CSV storage for patient records, accounts, queue entries, appointments, schedules, enabled services, and clinic settings.
- MySQL/JPA architecture foundation for database persistence.

## Appointment and Queue Flow

- Staff configures consultation services, clinic operating hours, appointment duration, and maximum patients per appointment time.
- ClinicQ generates available appointment slots based on the configured duration.
- Patients select an available appointment time.
- Full and expired appointment slots are not offered.
- Checked-in appointments are ordered according to their reserved time.
- Walk-in patients are ordered according to check-in time.
- Queue and appointment statuses are synchronized when staff starts, completes, or cancels a consultation.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Backend and domain model |
| Spring Boot 3.4.1 | Web server, REST API, dependency injection |
| Maven | Build and dependency management |
| HTML | Web interface structure |
| CSS | Responsive interface styling |
| JavaScript | Browser interaction and API requests |
| MySQL | Relational database foundation |
| Spring Data JPA / Hibernate | Database persistence foundation |
| JUnit 5 | Automated testing |

## Installation and Requirements

Before running the application, install:

- JDK 17 or newer
- Maven 3.6.3 or newer
- MySQL and XAMPP (when using the MySQL profile)
- Git
- A code editor such as Visual Studio Code or IntelliJ IDEA

An internet connection is required for Maven to download dependencies during the first build.

## Running the Application

### Web Interface

From the project root, run:

```bash
mvn spring-boot:run
```

Open the application in your browser:

```text
http://localhost:8080
```

### Console Interface

Run the console launcher:

```bash
mvn spring-boot:run -Dspring-boot.run.main-class=clinic.ClinicQApp
```

The console interface uses the same application logic as the web interface.

### Swing Desktop Interface

Run:

```powershell
mvn spring-boot:run -Dspring-boot.run.main-class=clinic.ClinicSwingApp
```

The desktop interface supports patient registration, patient check-in, appointment booking, and refreshing patient, queue, and appointment records.

## Initial Configuration

Configure the administrator credentials and designated barangay before starting the application.

In PowerShell:

```powershell
$env:CLINIC_BARANGAY_NAME="Your Barangay"
$env:CLINIC_ADMIN_USERNAME="admin"
$env:CLINIC_ADMIN_PASSWORD="Choose-A-Private-Password"

mvn spring-boot:run
```

The administrator credentials are configured through environment variables.

The administrator can create Staff and Doctor accounts through the Admin Portal. Staff and Doctor accounts cannot create employee accounts themselves.

Patients can register through the Patient Portal.

## Database Configuration

### Local CSV Storage

By default, ClinicQ stores local demonstration data in the `clinicq-data` folder.

It contains CSV files for patient records, patient accounts, staff accounts, queue entries, appointments, appointment slots, enabled services, clinic settings, and weekly schedules.

Keep this folder when updating the project if you want to preserve local demonstration data.

### MySQL Profile

To use the MySQL foundation:

1. Start MySQL through XAMPP.
2. Create a database named `clinicq`.
3. Configure your MySQL environment variables using `.env.example` as a reference.
4. Set `SPRING_PROFILES_ACTIVE=mysql`.
5. Run the application using Maven.

Example:

```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
mvn spring-boot:run
```

**Important:** The current implementation still has legacy CSV-backed workflows that are pending migration to JPA repositories. Refer to `REBUILD_STATUS.md` for the implementation status.

Never commit actual database passwords, API keys, or private credentials.

## Role-Protected API

The application uses REST API endpoints to connect the frontend with backend services.

- **Public:** Service list, patient registration and sign-in, staff sign-in, sign-out, and session lookup.
- **Patient-only:** Profile management, appointment history, queue tracking, appointment booking, and cancellation.
- **Staff-only:** Clinic settings, patient verification, walk-in registration, queue management, service configuration, and appointment management.

The backend checks the user's session role before allowing access to protected endpoints.

## Object-Oriented Programming

ClinicQ applies the four fundamental principles of Object-Oriented Programming.

### 1. Encapsulation

Domain fields are private and accessed or modified through methods. For example, `UserAccount` does not expose its password through a getter.

### 2. Abstraction

`Person` is an abstract class that defines common person information and the abstract `getPersonType()` method.

### 3. Inheritance

`Patient` and `ClinicStaff` extend `Person`, allowing them to reuse common identity and name behavior.

### 4. Polymorphism

A `Person` reference can represent either a `Patient` or `ClinicStaff` object. Each class provides its own implementation of `getPersonType()`.

`UserAccount` remains a separate class and does not extend `Person`.

## Project Structure

```text
Queueless-Clinic/
│
├── .github/
├── .vscode/
├── diagrams/
├── docs/
│
├── src/
│   ├── main/
│   │   ├── java/clinic/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   ├── Person.java
│   │   │   ├── Patient.java
│   │   │   ├── ClinicStaff.java
│   │   │   ├── ClinicService.java
│   │   │   ├── ClinicApiController.java
│   │   │   └── ClinicQApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── database/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/clinic/
│
├── .env.example
├── .gitignore
├── pom.xml
├── README.md
├── TESTING_README.md
├── REBUILD_STATUS.md
└── other project documentation...
```

## GitHub Collaboration Guidelines

Our team uses a shared GitHub repository to organize development work, manage changes, and maintain project stability.

All team members must follow the branching and commit message conventions below.

### 1. Branching Convention

Each branch has a specific purpose.

| Branch | Purpose |
|---|---|
| `main` | Contains the approved and stable version of the project. |
| `dev` | Used for combining, integrating, and testing development work. |
| `feature/name` | Used when developing new features or functionalities. |
| `fix/name` | Used when fixing bugs or errors. |
| `docs/name` | Used when updating documentation. |
| `test/name` | Used when adding or improving test cases. |

**Branch Naming Examples:**

```bash
feature/patient-queue
feature/doctor-dashboard
feature/user-authentication

fix/database-connection
fix/patient-information
fix/staff-authorization

docs/project-documentation
test/clinic-service
```

Use lowercase letters and hyphens to separate words.

### 2. Commit Message Convention

All team members must follow a consistent commit message format.

**Format:**

```text
type: short description of changes
```

| Prefix | Purpose | Example |
|---|---|---|
| `feat:` | Adding new features or functionality. | `feat: add patient queue management` |
| `fix:` | Fixing bugs or errors. | `fix: resolve doctor portal access issue` |
| `docs:` | Updating project documentation. | `docs: update project README` |
| `style:` | Improving UI design or code formatting without changing functionality. | `style: improve dashboard layout` |
| `test:` | Adding or updating test cases. | `test: add clinic service test cases` |
| `refactor:` | Improving code structure without changing functionality. | `refactor: simplify authentication service` |
| `chore:` | Maintenance tasks and project configuration. | `chore: update Maven dependencies` |

**Commit Message Rules:**

- Always use the appropriate prefix.
- Write a short and clear description.
- Use lowercase for the description.
- Describe the actual changes made.
- Avoid vague messages such as `update`, `changes`, or `fix`.

### 3. Development Workflow

All team members must follow this workflow when developing new features or fixing existing issues.

**Step 1: Update the development branch.**

```bash
git switch dev
git pull origin dev
```

**Step 2: Create a separate branch.**

For a new feature:

```bash
git switch -c feature/feature-name
```

For a bug fix:

```bash
git switch -c fix/issue-name
```

**Step 3: Make and test your changes.**

Complete your assigned task and test the affected functionality before committing.

**Step 4: Stage and commit your changes.**

```bash
git add .
git commit -m "feat: describe your new feature"
```

Use the appropriate commit prefix based on the changes.

**Step 5: Push your branch to GitHub.**

```bash
git push -u origin feature/feature-name
```

Replace the branch name with your actual branch.

**Step 6: Create a Pull Request.**

Create a Pull Request (PR) on GitHub targeting the `dev` branch.

**Step 7: Code Review and Testing.**

Another team member should review the changes and verify that the feature or fix works correctly.

**Step 8: Merge Approved Changes.**

Once approved and tested, merge the Pull Request into `dev`.

**Step 9: Update the Stable Branch.**

When the development branch is stable and ready for release, merge `dev` into `main` after team approval.

### 4. Team Rules

To maintain an organized and reliable repository, all members must follow these rules:

1. Avoid committing directly to `main`.
2. Avoid committing directly to `dev` unless specifically agreed upon by the team.
3. Create a separate branch for each feature or bug fix.
4. Follow the required branch naming convention.
5. Follow the commit message convention for every commit.
6. Test changes before creating a Pull Request.
7. Review code before merging changes into `dev`.
8. Do not merge unfinished or untested features into `main`.
9. Pull the latest changes from `dev` before starting new development work.
10. Never upload passwords, API keys, database credentials, or private configuration files.
11. Communicate with team members before modifying shared or critical project files.

### 5. Branch Workflow Overview

```text
main
  |
  | Approved and stable project
  |
  v
dev
  |
  | Integration and testing
  |
  +------ feature/patient-queue
  |
  +------ feature/doctor-dashboard
  |
  +------ fix/database-connection
  |
  +------ docs/project-documentation
  |
  v
Pull Request Review
  |
  v
Merge into dev
  |
  v
Final Testing and Approval
  |
  v
Merge into main
```

**Important:** `main` is reserved for approved project versions. All completed development work must pass through review and testing before being merged into the stable branch.

## Development Team

| Name | Role |
|---|---|
| **Joseph Cresencio** | Lead Developer |
| **Nicole Jean Reconasa** | Backend Developer |
| **Fritz Luke** | Frontend Developer |
| **Jhoan Derit** | UI/UX Designer |
| **Dwayne Anthony Oguan** | Project Manager |
| **Sherwin Anthony Guerrero** | Documentation |

**Project Adviser:** Adam Monreal

## Testing

ClinicQ includes automated tests using JUnit 5 and Spring Boot Test.

For more information about testing procedures and instructions, refer to:

`TESTING_README.md`

## Project Documentation

The project includes additional documentation and implementation notes:

- `TESTING_README.md` – Testing instructions.
- `REBUILD_STATUS.md` – Feature implementation and rebuild status.
- `OOP_IMPLEMENTATION_GUIDE.md` – Object-oriented programming implementation.
- `FINAL_PROJECT_SPECIFICATION.md` – Project specifications.
- `FINAL_REVIEW_NOTES.md` – Project review notes.
- `AUTHORIZATION_REFACTOR_NOTES.md` – Authorization implementation notes.

## Data and Deployment Notes

ClinicQ is an academic software development project demonstrating clinic queue management, appointment scheduling, role-based access, REST API communication, object-oriented programming, and database integration.

The application currently includes legacy CSV-backed workflows alongside a developing MySQL/JPA persistence foundation.

It is not intended for real clinic deployment without a secure shared database, proper audit logging, backups, and a comprehensive security review.

---

**ClinicQ — Queueless Clinic**

*Smarter Queues. Smoother Care.*