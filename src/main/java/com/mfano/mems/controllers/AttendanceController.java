package com.mfano.mems.controllers;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.Attendance;
import com.mfano.mems.models.Staff;
import com.mfano.mems.services.AttendanceService;
import com.mfano.mems.services.StaffService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceService attendanceService;
    private final StaffService staffService;
    private final UserService userService;

    @GetMapping
    public String attendance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model, @AuthenticationPrincipal CustomUserDetails auth) {
        userService.getPrices(auth, model);
        LocalDate selectedDate = date != null ? date : LocalDate.now();

        List<Staff> teachers = staffService.findByBranchAndActive(auth.getBranch().getId());

        List<Attendance> attendanceList = new ArrayList<>();

        for (Staff t : teachers) {
            Attendance att = attendanceService.findByStaffAndDate(t.getId(), selectedDate, auth.getBranch().getId());
            if (att == null && staffService.attendanceLookUp(t, selectedDate) == true) {
                Attendance at = new Attendance();
                at.setStaff(t);
                at.setDate(selectedDate);
                at.setBranch(auth.getBranch().getId());
                attendanceList.add(attendanceService.save(at));
            } else {
                attendanceList.add(att);
            }
        }

        long signedCount = attendanceList.stream().filter(a -> a.getTimeIn() != null).count();

        model.addAttribute("attendanceList", attendanceList);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("signedCount", signedCount);
        model.addAttribute("totalTeachers", teachers.size());
        return "principal/attendance";
    }

    @PostMapping("/time-in/{attendance}")
    public String timeIn(@PathVariable Long attendance, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes redirectAttributes, @RequestParam LocalDate date) {
        try {
            attendanceService.timeIn(attendance, auth.getBranch().getId(), redirectAttributes, date);
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/attendance";
    }

    @PostMapping("/time-out/{attendance}")
    public String timeOut(@PathVariable Long attendance, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes redirectAttributes, @RequestParam LocalDate date) {
        try {
            attendanceService.timeOut(attendance, auth.getBranch().getId(), redirectAttributes, date);
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/attendance";
    }
}
