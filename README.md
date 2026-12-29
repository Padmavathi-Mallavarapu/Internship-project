# Online Job Portal (Spring Boot + Thymeleaf + MySQL)

A full-stack Java web application where **job seekers** search and apply for jobs and
**employers** post jobs and manage applications.

* Java 17, Spring Boot 3.3, Spring MVC, Spring Data JPA, Spring Security
* Thymeleaf, HTML5, CSS3, Bootstrap 5, JavaScript
* MySQL (database `jobportal`)
* Runs on **http://localhost:8090**

## 1. Prerequisites

| Tool    | Version |
|---------|---------|
| JDK     | 17 or newer |
| Maven   | 3.8+ (or use VS Code "Extension Pack for Java" which bundles Maven support) |
| MySQL   | 8.x running on `localhost:3306` |

## 2. Configure MySQL

Open `src/main/resources/application.properties` and set your credentials:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

(or set the environment variables `DB_USERNAME` and `DB_PASSWORD`).
The database `jobportal` and all tables are **created automatically** on first start.

## 3. Run

```bash
mvn clean package
mvn spring-boot:run
```

Open <http://localhost:8090>.

In VS Code: open the folder, wait for the Java extension to import the Maven project,
then run `JobPortalApplication.java` (Run ▶) or use the commands above in the terminal.

## 4. Demo accounts (created automatically when the jobs table is empty)

| Role       | Email                    | Password    |
|------------|--------------------------|-------------|
| Employer   | employer@jobportal.com   | employer123 |
| Employer   | hr@codecrafters.in       | employer123 |
| Employer   | careers@datawave.in      | employer123 |
| Job seeker | seeker@jobportal.com     | seeker123   |

8 sample jobs are inserted (Java Developer - Hyderabad, Full Stack Java Developer - Bangalore,
Python Developer - Hyderabad, Software Engineer - Chennai, ...).
Set `app.seed-data=false` to disable the sample data.

## 5. Features / URLs

| URL | Access | Description |
|-----|--------|-------------|
| `/`, `/home` | public | Home page, search box, featured jobs |
| `/jobs?keyword=java&location=hyderabad` | public | Search results (Bootstrap cards) |
| `/job/{id}` | public | Job details + Apply Now |
| `/login`, `/register` | public | Login and registration (job seeker / employer tabs) |
| `/apply/{jobId}` (POST) | job seeker | Apply to a job (duplicate applications are blocked) |
| `/seeker/dashboard` | job seeker | Profile, applied jobs, application status |
| `/employer/dashboard` | employer | Posted jobs, edit / delete, application counts |
| `/employer/jobs/new`, `/employer/jobs/{id}/edit` | employer | Post / edit a job |
| `/employer/jobs/{id}/applications` | employer | View applicants, download resumes, set status (Applied / Shortlisted / Rejected) |

Uploaded resumes are stored in the `uploads/` folder (PDF, DOC, DOCX, max 5 MB).

## 6. Project structure

```
src/main/java/com/jobportal/
  JobPortalApplication.java
  config/        SecurityConfig, DataSeeder
  controller/    Home, Job, Auth, Application, Seeker, Employer controllers
  dto/           Registration and job forms (validation)
  entity/        User, Company, Job, Application (+ Role, ApplicationStatus)
  repository/    Spring Data JPA repositories
  service/       Business logic, user details service, file storage
src/main/resources/
  application.properties
  templates/     home, jobs, job-details, login, register, post-job,
                 employer-dashboard, employer-applications, seeker-dashboard, error
  templates/fragments/  header.html, footer.html, job-card.html
  static/css, static/js
```

## 8. GitHub and security notes

* Do not commit real database passwords, API keys, `.env` files, personal resumes, or files from `uploads/`.
* `application.properties` reads `DB_USERNAME` and `DB_PASSWORD` from environment variables. Set them on your computer before running the app, or replace the placeholder locally (do not commit the real value).
* The accounts listed above are **demo-only accounts** created by `DataSeeder`; do not reuse these passwords in a real deployment.
* Uploaded resumes are intentionally excluded from this repository.

## 7. Troubleshooting

* **Access denied for user 'root'** - wrong MySQL password in `application.properties`.
* **Communications link failure** - MySQL is not running or not on port 3306.
* **Port 8090 already in use** - change `server.port` in `application.properties`.
