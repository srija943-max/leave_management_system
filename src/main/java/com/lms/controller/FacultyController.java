package com.lms.controller;

import com.lms.config.CurrentUser;
import com.lms.model.*;
import com.lms.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    private final LeaveService leaveService;
    private final AdjustmentService adjustmentService;
    private final TimetableService timetableService;
    private final CurrentUser currentUser;

    public FacultyController(LeaveService leaveService, AdjustmentService adjustmentService,
                             TimetableService timetableService, CurrentUser currentUser) {
        this.leaveService = leaveService;
        this.adjustmentService = adjustmentService;
        this.timetableService = timetableService;
        this.currentUser = currentUser;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User me = currentUser.get(session);
        List<LeaveRequest> leaves = leaveService.myLeaves(me);
        Map<Long, long[]> progress = new HashMap<>();
        for (LeaveRequest l : leaves) {
            if (l.getStatus() == LeaveStatus.PENDING || l.getStatus() == LeaveStatus.APPROVED) {
                progress.put(l.getId(), adjustmentService.progress(l));
            }
        }
        model.addAttribute("leaves", leaves);
        model.addAttribute("progress", progress);
        model.addAttribute("pending", leaveService.count(me, LeaveStatus.PENDING));
        model.addAttribute("approved", leaveService.count(me, LeaveStatus.APPROVED));
        model.addAttribute("requests", adjustmentService.pendingFor(me));
        model.addAttribute("classes", timetableService.count(me));
        return "faculty/dashboard";
    }

    @GetMapping("/apply")
    public String applyForm(Model model) {
        model.addAttribute("leaveTypes", LeaveType.values());
        model.addAttribute("action", "/faculty/apply");
        model.addAttribute("today", LocalDate.now());
        return "leave/apply";
    }

    @PostMapping("/apply")
    public String apply(@RequestParam("leaveType") LeaveType leaveType,
                        @RequestParam("fromDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                        @RequestParam("toDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                        @RequestParam("reason") String reason,
                        HttpSession session, RedirectAttributes ra) {
        try {
            LeaveRequest l = leaveService.apply(currentUser.get(session), leaveType, fromDate, toDate, reason);
            ra.addFlashAttribute("success", "Leave request sent. Now arrange substitutes for your classes.");
            return "redirect:/faculty/leaves/" + l.getId() + "/adjustments";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/faculty/apply";
        }
    }

    @PostMapping("/leaves/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, HttpSession session, RedirectAttributes ra) {
        try {
            leaveService.cancel(id, currentUser.get(session));
            ra.addFlashAttribute("success", "Leave request cancelled and substitute requests withdrawn.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/faculty/dashboard";
    }

    /** List the classes missed during a leave and pick a substitute for each. */
    @GetMapping("/leaves/{id}/adjustments")
    public String adjustments(@PathVariable("id") Long id, HttpSession session, Model model, RedirectAttributes ra) {
        try {
            LeaveRequest leave = leaveService.getOwned(id, currentUser.get(session));
            model.addAttribute("leave", leave);
            model.addAttribute("classes", adjustmentService.affectedClasses(leave));
            model.addAttribute("editable",
                    leave.getStatus() == LeaveStatus.PENDING || leave.getStatus() == LeaveStatus.APPROVED);
            return "faculty/adjustments";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/faculty/dashboard";
        }
    }

    @PostMapping("/leaves/{id}/adjustments")
    public String requestSubstitute(@PathVariable("id") Long id,
                                    @RequestParam("slotId") Long slotId,
                                    @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                    @RequestParam(name = "substituteId", required = false) Long substituteId,
                                    HttpSession session, RedirectAttributes ra) {
        try {
            if (substituteId == null) throw new IllegalArgumentException("Choose a faculty member first.");
            adjustmentService.requestSubstitute(id, currentUser.get(session), slotId, date, substituteId);
            ra.addFlashAttribute("success", "Request sent.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/faculty/leaves/" + id + "/adjustments";
    }

    @GetMapping("/timetable")
    public String timetable(HttpSession session, Model model) {
        User me = currentUser.get(session);
        model.addAttribute("grid", timetableService.grid(me));
        model.addAttribute("days", TimetableService.DAYS);
        model.addAttribute("periods", TimetableService.PERIODS);
        model.addAttribute("duties", adjustmentService.forSubstitute(me).stream()
                .filter(a -> a.getStatus() == AdjustmentStatus.ACCEPTED && !a.getDate().isBefore(LocalDate.now()))
                .toList());
        return "faculty/timetable";
    }

    /** Requests from colleagues asking me to take their class. */
    @GetMapping("/requests")
    public String requests(HttpSession session, Model model) {
        model.addAttribute("items", adjustmentService.forSubstitute(currentUser.get(session)));
        return "faculty/requests";
    }

    @PostMapping("/requests/{id}/{answer}")
    public String respond(@PathVariable("id") Long id, @PathVariable("answer") String answer,
                          @RequestParam(name = "note", required = false) String note,
                          HttpSession session, RedirectAttributes ra) {
        try {
            boolean accept = "accept".equals(answer);
            adjustmentService.respond(id, currentUser.get(session), accept, note);
            ra.addFlashAttribute("success", accept ? "Class accepted. It now appears in your timetable."
                                                   : "Request declined.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/faculty/requests";
    }
}
