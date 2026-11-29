# Leave Management System (Spring Boot + MySQL)

Students and faculty apply for leave, the admin approves or rejects it, and faculty
hand the classes they will miss to colleagues who are free in that period.

## Tech stack
Java 17, Spring Boot 3.3, Spring Data JPA (Hibernate), Thymeleaf, MySQL 8, Maven, BCrypt passwords.

## Run it in IntelliJ IDEA
1. Install JDK 17 (or newer) and MySQL 8. Start the MySQL server.
2. In IntelliJ: File > Open > select the `leave-management-system` folder (the one with `pom.xml`).
   Wait for Maven to download the dependencies.
3. Open `src/main/resources/application.properties` and set your MySQL username and password:
   ```
   spring.datasource.username=root
   spring.datasource.password=root
   ```
   The database `leave_db` and all tables are created automatically.
4. Open `LeaveManagementApplication.java` and click the green Run arrow.
5. Go to http://localhost:8080

## Demo logins (created on first run)
| Role    | Email               | Password   |
|---------|---------------------|------------|
| Admin   | admin@college.edu   | admin123   |
| Faculty | ravi@college.edu    | faculty123 |
| Faculty | sneha@college.edu, arjun@college.edu, lakshmi@college.edu | faculty123 |
| Student | kiran@college.edu, priya@college.edu | student123 |

## Try the class-adjustment flow
1. Log in as Ravi, apply for leave on a date that falls on a Monday.
2. The next page lists his Monday classes (period 1 and 3) with only free colleagues in each dropdown. Send requests.
3. Log out, log in as Sneha or Lakshmi > Substitute requests > Accept.
4. Log in as admin > the leave shows "2 of 2" classes covered > Review > Approve.

## Tables (auto-created)
- `users` (id, name, email, password, role, department, id_number)
- `leave_requests` (applicant_id, leave_type, from_date, to_date, reason, status, admin_remark, applied_on, decided_on)
- `timetable_slots` (faculty_id, day_of_week, period_no, subject, class_name, room)
- `adjustments` (leave_id, slot_id, class_date, substitute_id, status, note)

## Rules built in
- No overlapping pending/approved leaves for the same person; no leave starting in the past.
- A substitute must have no own class in that period, not be on leave that day, and not already be covering another class then.
- Rejecting or cancelling a leave withdraws its substitute requests.
- Admin cannot add two classes for one faculty, or for one section, in the same period.
- Each role can only open its own pages.

Working days (Mon to Sat) and periods per day (7) are set in `TimetableService`.
To start over with fresh demo data, run `DROP DATABASE leave_db;` in MySQL and restart.
