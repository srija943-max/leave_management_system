package com.lms.config;

import com.lms.model.Role;
import com.lms.model.User;
import com.lms.repository.UserRepository;
import com.lms.service.TimetableService;
import com.lms.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import static java.time.DayOfWeek.*;

/** Fills an empty database with demo users and timetables on first run. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final UserService userService;
    private final TimetableService timetableService;

    public DataInitializer(UserRepository userRepo, UserService userService, TimetableService timetableService) {
        this.userRepo = userRepo;
        this.userService = userService;
        this.timetableService = timetableService;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) return;

        userService.create("Admin Office", "admin@college.edu", "admin123", Role.ADMIN, "Administration", "ADM001");

        User ravi   = userService.create("Dr. Ravi Kumar",   "ravi@college.edu",   "faculty123", Role.FACULTY, "CSE", "FAC101");
        User sneha  = userService.create("Prof. Sneha Rao",  "sneha@college.edu",  "faculty123", Role.FACULTY, "CSE", "FAC102");
        User arjun  = userService.create("Mr. Arjun Reddy",  "arjun@college.edu",  "faculty123", Role.FACULTY, "CSE", "FAC103");
        User lakshmi= userService.create("Mrs. Lakshmi Devi","lakshmi@college.edu","faculty123", Role.FACULTY, "CSE", "FAC104");

        userService.create("Kiran Teja",   "kiran@college.edu", "student123", Role.STUDENT, "CSE", "22CS001");
        userService.create("Priya Sharma", "priya@college.edu", "student123", Role.STUDENT, "CSE", "22CS002");

        // Dr. Ravi Kumar
        timetableService.add(ravi, MONDAY, 1, "DBMS", "CSE-3A", "201");
        timetableService.add(ravi, MONDAY, 3, "DBMS", "CSE-3B", "202");
        timetableService.add(ravi, TUESDAY, 2, "DBMS Lab", "CSE-3A", "Lab 1");
        timetableService.add(ravi, WEDNESDAY, 4, "DBMS", "CSE-3A", "201");
        timetableService.add(ravi, THURSDAY, 1, "DBMS", "CSE-3B", "202");
        timetableService.add(ravi, FRIDAY, 5, "Data Mining", "CSE-4A", "301");
        // Prof. Sneha Rao
        timetableService.add(sneha, MONDAY, 2, "Operating Systems", "CSE-3A", "201");
        timetableService.add(sneha, TUESDAY, 1, "Operating Systems", "CSE-3B", "202");
        timetableService.add(sneha, WEDNESDAY, 3, "Operating Systems", "CSE-3A", "201");
        timetableService.add(sneha, FRIDAY, 2, "Cloud Computing", "CSE-4A", "301");
        // Mr. Arjun Reddy
        timetableService.add(arjun, MONDAY, 1, "Java Programming", "CSE-2A", "105");
        timetableService.add(arjun, TUESDAY, 3, "Java Lab", "CSE-2A", "Lab 2");
        timetableService.add(arjun, THURSDAY, 2, "Java Programming", "CSE-2B", "106");
        timetableService.add(arjun, SATURDAY, 1, "Java Programming", "CSE-2A", "105");
        // Mrs. Lakshmi Devi
        timetableService.add(lakshmi, MONDAY, 4, "Computer Networks", "CSE-3B", "202");
        timetableService.add(lakshmi, WEDNESDAY, 1, "Computer Networks", "CSE-3A", "201");
        timetableService.add(lakshmi, THURSDAY, 3, "Computer Networks", "CSE-3A", "201");
        timetableService.add(lakshmi, FRIDAY, 1, "Software Engineering", "CSE-4A", "301");
    }
}
