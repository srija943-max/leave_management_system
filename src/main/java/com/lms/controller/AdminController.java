package com.lms.controller;

import com.lms.model.*;
import com.lms.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final LeaveService leaveService;
    private final AdjustmentService adjustmentService;
    private final TimetableService timetableService;
    private final UserService userService;

    public AdminController(LeaveService leaveService, AdjustmentService adjustmentService,
                           TimetableService timetableService, UserService userService) {
        this.leaveService = leaveService;
        this.adjustmentService = adjustmentService;
        this.timetableService = timetableService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("students", userService.count(Role.STUDENT));
        model.addAttribute("faculty", userService.count(Role.FACULTY));
        model.addAttribute("pending", leaveService.count(LeaveStatus.PENDING));
        model.addAttribute("approved", leaveService.count(LeaveStatus.APPROVED));
        model.addAttribute("rejected", leaveService.count(LeaveStatus.REJECTED));
        List<LeaveRequest> pendingLeaves = leaveService.all(LeaveStatus.PENDING, null);
        model.addAttribute("leaves", pendingLeaves);
        model.addAttribute("progress", progressMap(pendingLeaves));
        return "admin/dashboard";
    }

    @GetMapping("/leaves")
    public String leaves(@RequestParam(name = "status", required = false) LeaveStatus status,
                         @RequestParam(name = "role", required = false) Role role, Model model) {
        List<LeaveRequest> list = leaveService.all(status, role);
        model.addAttribute("leaves", list);
        model.addAttribute("progress", progressMap(list));
        model.addAttribute("status", status);
        model.addAttribute("role", role);
        model.addAttribute("statuses", LeaveStatus.values());
        return "admin/leaves";
    }

    @GetMapping("/leaves/{id}")
    public String leaveDetail(@PathVariable("id") Long id, Model model, RedirectAttributes ra) {
        try {
            LeaveRequest leave = leaveService.get(id);
            List<AffectedClass> classes = adjustmentService.affectedClasses(leave);
            long accepted = classes.stream().filter(c -> c.getAdjustment() != null
                    && c.getAdjustment().getStatus() == AdjustmentStatus.ACCEPTED).count();
            model.addAttribute("leave", leave);
            model.addAttribute("classes", classes);
            model.addAttribute("accepted", accepted);
            return "admin/leave-detail";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/leaves";
        }
    }

    @PostMapping("/leaves/{id}/decide")
    public String decide(@PathVariable("id") Long id, @RequestParam("decision") String decision,
                         @RequestParam(name = "remark", required = false) String remark, RedirectAttributes ra) {
        try {
            boolean approve = "approve".equals(decision);
            leaveService.decide(id, approve, remark);
            ra.addFlashAttribute("success", approve ? "Leave approved." : "Leave rejected.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/leaves/" + id;
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("facultyList", userService.byRole(Role.FACULTY));
        model.addAttribute("studentList", userService.byRole(Role.STUDENT));
        model.addAttribute("adminList", userService.byRole(Role.ADMIN));
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users")
    public String addUser(@RequestParam("name") String name, @RequestParam("email") String email, @RequestParam("password") String password,
                          @RequestParam("role") Role role, @RequestParam(name = "department", required = false) String department,
                          @RequestParam(name = "idNumber", required = false) String idNumber, RedirectAttributes ra) {
        try {
            userService.create(name, email, password, role, department, idNumber);
            ra.addFlashAttribute("success", "Added " + name.trim() + ".");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/timetable")
    public String timetable(@RequestParam(name = "facultyId", required = false) Long facultyId, Model model) {
        List<User> facultyList = userService.byRole(Role.FACULTY);
        model.addAttribute("facultyList", facultyList);
        model.addAttribute("days", TimetableService.DAYS);
        model.addAttribute("periods", TimetableService.PERIODS);
        if (facultyId == null && !facultyList.isEmpty()) facultyId = facultyList.get(0).getId();
        if (facultyId != null) {
            User f = userService.get(facultyId);
            model.addAttribute("selected", f);
            model.addAttribute("grid", timetableService.grid(f));
        }
        return "admin/timetable";
    }

    @PostMapping("/timetable")
    public String addSlot(@RequestParam("facultyId") Long facultyId, @RequestParam("day") DayOfWeek day, @RequestParam("period") int period,
                          @RequestParam("subject") String subject, @RequestParam("className") String className,
                          @RequestParam(name = "room", required = false) String room, RedirectAttributes ra) {
        try {
            timetableService.add(userService.get(facultyId), day, period, subject, className, room);
            ra.addFlashAttribute("success", "Class added.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/timetable?facultyId=" + facultyId;
    }

    @PostMapping("/timetable/{slotId}/delete")
    public String deleteSlot(@PathVariable("slotId") Long slotId, @RequestParam("facultyId") Long facultyId, RedirectAttributes ra) {
        try {
            timetableService.delete(slotId);
            ra.addFlashAttribute("success", "Class removed.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/timetable?facultyId=" + facultyId;
    }

    @GetMapping("/adjustments")
    public String adjustments(Model model) {
        model.addAttribute("items", adjustmentService.all());
        return "admin/adjustments";
    }

    private Map<Long, long[]> progressMap(List<LeaveRequest> leaves) {
        Map<Long, long[]> map = new HashMap<>();
        for (LeaveRequest l : leaves) {
            if (l.getApplicant().getRole() == Role.FACULTY) map.put(l.getId(), adjustmentService.progress(l));
        }
        return map;
    }
}
