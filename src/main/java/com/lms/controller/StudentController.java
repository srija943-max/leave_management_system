package com.lms.controller;

import com.lms.config.CurrentUser;
import com.lms.model.LeaveStatus;
import com.lms.model.LeaveType;
import com.lms.model.User;
import com.lms.service.LeaveService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final LeaveService leaveService;
    private final CurrentUser currentUser;

    public StudentController(LeaveService leaveService, CurrentUser currentUser) {
        this.leaveService = leaveService;
        this.currentUser = currentUser;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User me = currentUser.get(session);
        model.addAttribute("leaves", leaveService.myLeaves(me));
        model.addAttribute("pending", leaveService.count(me, LeaveStatus.PENDING));
        model.addAttribute("approved", leaveService.count(me, LeaveStatus.APPROVED));
        model.addAttribute("rejected", leaveService.count(me, LeaveStatus.REJECTED));
        return "student/dashboard";
    }

    @GetMapping("/apply")
    public String applyForm(Model model) {
        model.addAttribute("leaveTypes", LeaveType.values());
        model.addAttribute("action", "/student/apply");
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
            leaveService.apply(currentUser.get(session), leaveType, fromDate, toDate, reason);
            ra.addFlashAttribute("success", "Leave request sent to the admin.");
            return "redirect:/student/dashboard";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/student/apply";
        }
    }

    @PostMapping("/leaves/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, HttpSession session, RedirectAttributes ra) {
        try {
            leaveService.cancel(id, currentUser.get(session));
            ra.addFlashAttribute("success", "Leave request cancelled.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/dashboard";
    }
}
