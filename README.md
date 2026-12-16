# ClinicQ – Queueless Clinic

**Smarter Queues. Smoother Care.**

## Project Overview
ClinicQ is a Java-based clinic queue and appointment management system. It provides browser-based and console interfaces for patient registration, appointment booking, queue tracking, and clinic staff management.

## Development Team and Primary Contributions

| Member | Role | Primary Contributions |
|---|---|---|
| Joseph Crescencio | Lead Developer | `ClinicQApplication`, `Person`, `Patient`, `ClinicStaff`, `OopConceptDemo` |
| Nicole Jean Reconasa | Backend Developer | `ClinicService`, `ClinicAuthService`, `ClinicApiController`, `AppointmentManagement`, `QueueManagement` |
| Fritz Luke | Frontend Developer | HTML pages, JavaScript files, frontend integration |
| Jhoan Derit | UI/UX Designer | User interface design, CSS styling, and layouts |
| Dwayne Anthony Oguan | Project Manager | Project coordination and task management |
| Sherwin Anthony Guerrero | Documentation | README, technical documentation, and testing documentation |

*Class contributions are role-based assignments and should be confirmed against actual development records.*

## Technologies
- Java 17+
- Spring Boot 3.4.1
- Maven
- HTML, CSS, and JavaScript
- MySQL / Spring Data JPA foundation
- JUnit 5

## Requirements
Install the following before running ClinicQ:

1. JDK 17 or newer
2. Maven 3.6.3 or newer
3. Git
4. MySQL and XAMPP (only when using the MySQL profile)
5. Internet connection for downloading Maven dependencies

## How to Run

**1. Clone the repository**

```bash
git clone https://github.com/joseph09123/Queueless-Clinic.git
cd Queueless-Clinic
```

**2. Select the development branch**

```bash
git switch dev
```

**3. Configure administrator credentials**

PowerShell:

```powershell
$env:CLINIC_BARANGAY_NAME="Your Barangay"
$env:CLINIC_ADMIN_USERNAME="admin"
$env:CLINIC_ADMIN_PASSWORD="YourPrivatePassword"
```

**4. Start the application**

```bash
mvn spring-boot:run
```

**5. Open ClinicQ**

Visit:

http://localhost:8080

## Run Tests

```bash
mvn test
```

## Database Notes
ClinicQ currently uses local CSV storage for several application workflows. MySQL/JPA is an existing persistence foundation, but migration is not yet complete. See `REBUILD_STATUS.md` for details.

**Project Adviser:** Adam Monreal

**GitHub Repository:** https://github.com/joseph09123/Queueless-Clinic