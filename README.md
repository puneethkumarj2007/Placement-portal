# Placement Portal

A full-stack **College Placement Portal** built with **Java 17**, **Spring Boot 3.3**, **Spring Security**, **Spring Data JPA**, **Thymeleaf**, and **H2**. Placement officers (Admins) can manage companies, publish campus recruitment drives with eligibility rules, review applicants, update application statuses, and export reports to CSV. Students can complete their academic profiles, instantly see which drives they qualify for (with clear reasons when ineligible), apply online, and track application progress.

---

## Key Features

### Authentication & Security
- Role-based access control (**`ADMIN`** and **`STUDENT`**) using Spring Security 6
- Passwords hashed with **BCrypt**
- **CSRF** protection enabled on all state-changing forms
- Public student self-registration (`/register`) with duplicate email validation
- Automatic role-based redirect after login (`/admin/dashboard` or `/student/dashboard`)

### Student Portal (`/student/**`)
- **Dashboard:** Summary cards for eligible drives and submitted applications, drives closing within 7 days, and recent applications
- **Profile Management:** Maintain USN (normalized to uppercase, uniqueness enforced), branch (`CSE`, `ISE`, `AIML`, `ECE`, `EEE`, `MECH`, `CIVIL`), CGPA, active backlogs, skills, phone number, and resume link
- **Job Drives:** Browse active drives with **automatic eligibility evaluation** (`EligibilityService`) showing every reason when a student is ineligible
- **Apply & Track:** One-click application with duplicate and deadline protection, plus status tracking (`APPLIED`, `SHORTLISTED`, `INTERVIEW`, `SELECTED`, `REJECTED`) with admin remarks

### Admin Portal (`/admin/**`)
- **Dashboard:** Placement statistics (total students, drives, applications, placed count, overall placement percentage), branch-wise placement breakdown, and upcoming active drives
- **Companies CRUD:** Create, edit, and delete recruiting companies (with protection against deleting companies linked to existing drives)
- **Job Drives Management:** Create, edit, and activate/deactivate drives with configurable eligibility rules:
  - Minimum CGPA
  - Maximum allowed backlogs
  - Allowed branches (leaving empty allows all branches)
  - Application deadline (`lastDate` validated to be on or before `driveDate`) and drive date
- **Applicant Management:** Filter applicants by status, search by student name or USN, update application statuses with remarks
- **CSV Export:** Export applicant lists per drive (`/admin/drives/{id}/export`) with spreadsheet formula neutralization

### Core Eligibility Engine (`EligibilityService`)
Evaluates every rule together and returns **all** failure reasons in one response:
1. Drive is active
2. Current date is on or before the application deadline
3. Student CGPA ≥ minimum required CGPA
4. Student backlogs ≤ maximum allowed backlogs
5. Student branch is in the allowed branch list (or list is empty = all branches allowed)
6. Student has not already applied to the drive

Covered by **12 JUnit 5 unit tests** in `EligibilityServiceTest`.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.3.5 (Web, Data JPA, Security, Validation, Thymeleaf) |
| **Templating & Styling** | Thymeleaf + `thymeleaf-extras-springsecurity6`, custom CSS |
| **Database** | H2 (file-based, persistent at `./data/placementdb`) — MySQL-ready |
| **Build Tool** | Apache Maven |
| **Testing** | JUnit 5, Spring Boot Test, Spring Security Test |

---

## Project Structure

```text
placement-portal/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/placement/
│   │   │   ├── PlacementPortalApplication.java
│   │   │   ├── config/
│   │   │   │   ├── DataSeeder.java          # Seeds default accounts & sample drives on first run
│   │   │   │   └── SecurityConfig.java      # Spring Security, BCrypt, role-based routing
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java      # /, /login, /register
│   │   │   │   ├── StudentController.java   # /student/**
│   │   │   │   └── AdminController.java     # /admin/**
│   │   │   ├── dto/                         # Form & view objects (DriveForm, DriveView, ProfileForm, RegisterForm)
│   │   │   ├── model/                       # JPA entities & enums (User, StudentProfile, Company, JobDrive, JobApplication, Branch, Role, AppStatus)
│   │   │   ├── repository/                  # Spring Data JPA repositories
│   │   │   └── service/                     # EligibilityService, EligibilityResult
│   │   └── resources/
│   │       ├── application.properties       # Server port & database configuration
│   │       ├── static/css/style.css
│   │       └── templates/                   # Thymeleaf views (login, register, error, admin/*, student/*)
│   └── test/
│       └── java/com/placement/service/
│           └── EligibilityServiceTest.java  # 12 unit tests for eligibility rules
└── README.md
```

---

## Getting Started

### Prerequisites
- **JDK 17** or **JDK 21** (LTS recommended)
- **Apache Maven 3.8+** (or an IDE with bundled Maven such as Eclipse / IntelliJ IDEA / VS Code)

### Option 1: Run from Terminal
```bash
git clone https://github.com/puneethkumarj2007/Placement-portal.git
cd Placement-portal
mvn spring-boot:run
```
Then open **http://localhost:8080** in your browser.

### Option 2: Run in Eclipse / IntelliJ IDEA / VS Code
1. Open or import the folder as an **Existing Maven Project** (`pom.xml`).
2. Ensure the project JDK is set to **JDK 17** (or JDK 21).
3. Wait for Maven to resolve dependencies (internet access is required on the first run).
4. Run `src/main/java/com/placement/PlacementPortalApplication.java` as a **Java Application**.
5. Open **http://localhost:8080** in your browser.

### Run Unit Tests
```bash
mvn test
```

---

## Default Accounts (Seeded on First Run)

When the database is empty, `DataSeeder` automatically creates sample companies (Infosys, TCS, Bosch), 3 active job drives, 1 sample application, and the following demo logins:

| Role | Email | Password | Sample Details |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@college.edu` | `admin123` | Placement Officer |
| **Student** | `student1@college.edu` | `student123` | Ananya R · `4PM23AI001` · AIML · 8.9 CGPA · 0 backlogs |
| **Student** | `student2@college.edu` | `student123` | Rahul K · `4PM23CS014` · CSE · 7.2 CGPA · 0 backlogs |
| **Student** | `student3@college.edu` | `student123` | Meghana S · `4PM23EC022` · ECE · 6.2 CGPA · 1 backlog |
| **Student** | `student4@college.edu` | `student123` | Kiran M · `4PM23ME030` · MECH · 6.8 CGPA · 3 backlogs |

> **Security Note:** These credentials are for local development and demonstration only. Change or remove `DataSeeder` defaults before deploying to any shared or production environment.

---

## Database Configuration

### Default: H2 File Database
Data persists between runs in `./data/placementdb.mv.db` (ignored by Git). To reset all data to the initial seeded state, stop the app and delete the `data/` folder.

### Optional: Switch to MySQL
1. Add the MySQL driver dependency to `pom.xml`:
   ```xml
   <dependency>
       <groupId>com.mysql</groupId>
       <artifactId>mysql-connector-j</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```
2. Update `src/main/resources/application.properties` (or override with environment variables so real credentials are never committed to Git):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/placementdb
   spring.datasource.username=${DB_USERNAME}
   spring.datasource.password=${DB_PASSWORD}
   spring.jpa.hibernate.ddl-auto=update
   ```

---

## Main Routes

| Access | Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| Public | `GET` | `/login` | Sign-in page |
| Public | `GET` / `POST` | `/register` | Student registration |
| Student | `GET` | `/student/dashboard` | Student overview & closing drives |
| Student | `GET` / `POST` | `/student/profile` | View or update academic profile |
| Student | `GET` | `/student/drives` | Active drives with eligibility feedback |
| Student | `POST` | `/student/apply/{id}` | Apply to a drive |
| Student | `GET` | `/student/applications` | Track submitted applications |
| Admin | `GET` | `/admin/dashboard` | Placement stats & branch-wise breakdown |
| Admin | `GET` / `POST` | `/admin/companies` | Manage companies (plus `/{id}/edit`, `/{id}/delete`) |
| Admin | `GET` / `POST` | `/admin/drives` | List, create (`/new`), edit (`/{id}/edit`), save (`/save`), toggle (`/{id}/toggle`) |
| Admin | `GET` | `/admin/drives/{id}/applicants` | Search & filter drive applicants |
| Admin | `POST` | `/admin/applications/{id}/status` | Update applicant status & remarks |
| Admin | `GET` | `/admin/drives/{id}/export` | Download applicants as CSV |

---

## License

This project is licensed under the **Apache License 2.0** — see the [LICENSE](LICENSE) file for details.
