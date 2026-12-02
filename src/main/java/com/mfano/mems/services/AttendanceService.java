package com.mfano.mems.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.models.Attendance;
import com.mfano.mems.models.Book;
import com.mfano.mems.repositories.AttendanceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final AuditService auditService;
    private final StaffService staffService;

    public List<Attendance> findAll() {
        return attendanceRepository.findAll();
    }

    public List<Attendance> findByBranchAndActive(Long id) {
        return findByBranch(id).stream()
                .filter(entry -> entry.isActive() == true)
                .toList();
    }

    public List<Attendance> findByBranchAndStaff(Long id, Long filter) {
        return attendanceRepository.findByBranchAndStaff(id, staffService.findById(filter));
    }

    public List<Attendance> findByBranch(Long b) {
        return attendanceRepository.findByBranch(b);
    }

    public Attendance findById(Long id) {
        return attendanceRepository.findById(id).orElse(null);
    }

    public Attendance save(Attendance entity) {
        if (entity != null) {
            return attendanceRepository.save(entity);
        } else {
            return null;
        }
    }

    public void timeIn(Long entity, Long branch, RedirectAttributes red, LocalDate date) {
        Attendance existing = findById(entity);
        if (existing != null && existing.getDate() == date) {
            existing.setTimeIn(LocalTime.now());
            existing.setActive(true);
            attendanceRepository.save(existing);
            auditService.record(branch, "ATTENDANCE_IN", "SUCCESS",
                    "Staff attendance in: " + existing.getStaff().getStaffNumber());
            red.addFlashAttribute("message", "Staff signed in successfully!");
        } else {
            red.addFlashAttribute("error", "Invalid attendance object.");
        }
    }

    public void timeOut(Long id, Long branch, RedirectAttributes redirectAttributes, LocalDate date) {
        Attendance existing = findById(id);
        if (existing != null && existing.getDate() == date) {
            existing.setTimeOut(LocalTime.now());
            existing.setActive(false);
            attendanceRepository.save(existing);
            auditService.record(branch, "ATTENDANCE_OUT", "SUCCESS",
                    "Updated staff attendance : " + existing.getStaff().getStaffNumber());
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Staff signed out successfully.");
        } else {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Staff not found.");
        }
    }

    public Book findByReference(Long attendance) {
        return attendanceRepository.findByReference(attendance);
    }

    public Attendance findByStaffAndDate(Long id, LocalDate selectedDate, Long branch) {
        LocalDateTime start;
        LocalDateTime end;

        start = selectedDate.atStartOfDay();
        end = selectedDate.plusDays(1).atStartOfDay();
        return attendanceRepository.findByStaff(staffService.findById(id), start, end, branch);
    }

    public List<Attendance> countStaffAndDate(LocalDate selectedDate, Long branch) {
        LocalDateTime start;
        LocalDateTime end;

        start = selectedDate.atStartOfDay();
        end = selectedDate.plusDays(1).atStartOfDay();
        return attendanceRepository.findBetween(start, end, branch);
    }
}
