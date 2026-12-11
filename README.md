# 🏥 ClinicQ
### Smarter Queues. Smoother Care.

A Java-based clinic queue and appointment management system designed to simplify patient registration, appointment scheduling, and clinic operations.

> 💙 Less waiting. Better organizing. Smarter clinic management.

---

## 🏥 About ClinicQ

ClinicQ is a clinic management system designed to improve how patients and clinic staff handle appointments and queues. It aims to provide an organized way of managing patient information, appointment requests, available schedules, and consultation records.

## ✨ Features

- 👤 **Patient Management** – Manage patient information and profiles.
- 📅 **Appointment Management** – Book, update, and cancel appointments.
- 🕒 **Queue Management** – Organize patient queues and track queue status.
- 🏷️ **Patient Classification** – Support different patient classifications.
- 🏥 **Clinic Services** – Manage available clinic services.
- 📋 **Consultation History** – Keep records of previous consultations.
- 👨‍⚕️ **Staff Management** – Organize clinic staff information.
- ⚙️ **Clinic Policies** – Manage clinic rules and scheduling policies.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| ☕ Java | Main programming language |
| 🧩 OOP | Application structure and design |
| 🌐 Spring Boot | Web application framework, if used |
| 🗄️ MySQL | Database management, if used |
| 💻 HTML/CSS/JavaScript | Frontend, if used |

## 📸 Screenshots

Screenshots of the ClinicQ application will be added here as development progresses.

<!-- Add screenshots here -->

## 🧩 Object-Oriented Programming

ClinicQ applies Object-Oriented Programming principles to organize its system components and improve code maintainability.

- **Encapsulation** – Keeps data protected within classes using private fields and controlled access through methods.
- **Inheritance** – Uses shared parent classes, such as the abstract `Person` class, for common properties of patients and clinic staff.
- **Polymorphism** – Allows objects to use shared methods with different implementations.
- **Abstraction** – Uses abstract classes to define common structures and hide unnecessary implementation details.

## 📂 Project Structure

```text
ClinicQ/
└── src/
    └── clinic/
        ├── Appointment.java
        ├── AppointmentSlot.java
        ├── ClinicPolicy.java
        ├── ClinicService.java
        ├── ClinicStaff.java
        ├── ConsultationHistory.java
        ├── Patient.java
        ├── Person.java
        ├── QueueEntry.java
        └── UserAccount.java
```

## ⚙️ Installation and Setup

1. Clone the repository.

   ```bash
   git clone https://github.com/joseph09123/Queueless-Clinic.git
   ```

2. Open the project in your preferred Java IDE.
3. Make sure a compatible JDK is installed.
4. Configure the project dependencies if required.
5. Build and run the application using its main class.

## 👥 Development Team

Meet the people behind ClinicQ.

| Name | Role |
|---|---|
| **Joseph Cresencio** | 👨‍💻 Lead Developer |
| **Nicole Jean Reconasa** | ⚙️ Backend Developer |
| **Fritz Luke** | 🎨 Frontend Developer |
| **Jhoan Derit** | 🖌️ UI/UX Designer |
| **Dwayne Anthony Oguan** | 📋 Project Manager |
| **Sherwin Anthony Guerrero** | 📝 Documentation |

### 🎓 Project Adviser

**Adam Monreal** – Project Adviser / Professor

---

<div align="center">

**Built with teamwork, dedication, and collaboration. 💙**

</div>

## 🚀 Future Improvements

- 🔐 Improved authentication and account security.
- 📱 Responsive interface for mobile devices.
- 📊 Clinic dashboard and reporting.
- 🔔 Appointment notifications.
- 📅 Improved appointment scheduling.
- 📈 More efficient queue monitoring.

---

<div align="center">

**🏥 ClinicQ — Smarter Queues. Smoother Care.**

*Developed as an academic software development project.*

</div>
Our team agreed to use a shared GitHub repository with a simple branching and commit message convention to organize our development work.

**Branching Convention:**
- `main` – Contains the approved and stable project.
- `dev` – Used for combining and testing development work.
- `feature/name` – Used when developing new features.
- `fix/name` – Used when fixing errors or bugs.

**Commit Message Convention:**
- `feat:` – Adding new features.
- `fix:` – Fixing bugs or errors.
- `docs:` – Updating documentation.
- `style:` – Improving design or formatting.
- `test:` – Adding or updating tests.

All members must follow these conventions when creating branches and committing changes. Completed features will be reviewed before merging into the development branch.
