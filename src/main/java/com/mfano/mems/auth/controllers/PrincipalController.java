package com.mfano.mems.auth.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.mfano.mems.auth.models.AuditEntry;
import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.Disciplinary;
import com.mfano.mems.models.Student;
import com.mfano.mems.services.AnnouncementService;
import com.mfano.mems.services.DisciplinaryService;
import com.mfano.mems.services.StaffService;
import com.mfano.mems.services.StudentService;
import com.mfano.mems.services.TransferService;

import lombok.RequiredArgsConstructor;

@Controller
@PreAuthorize("hasAuthority('PRINCIPAL')")
@RequestMapping("/principal")
@RequiredArgsConstructor
public class PrincipalController {
    private final UserService userService;
    private final StudentService studentService;
    private final GradeService gradeService;
    private final TransferService transferService;
    private final StaffService staffService;
    private final AuditService auditService;
    private final DisciplinaryService disciplinaryService;
    private final AnnouncementService announcementService;

    // manage /GET/* module
    @GetMapping("/{option}")
    public String manage(@AuthenticationPrincipal CustomUserDetails auth, @PathVariable String option,
            @RequestParam(required = false) String filter, Model model) {
        userService.getPrices(auth, model);

        String dir = "redirect:/";
        Map<Long, Grade> grade = new HashMap<>();
        List<Student> students = new ArrayList<>();
        Map<Long, Student> student = new HashMap<>();

        switch (option) {
            case "dashboard":
                model.addAttribute("studentCount", studentService.countByBranchAndActive(auth.getBranch().getId()));
                model.addAttribute("teacherCount", staffService.countByBranchAndActive1(auth.getBranch().getId()));
                model.addAttribute("staffCount", staffService.countByBranchAndActive2(auth.getBranch().getId()));
                model.addAttribute("transferCount", transferService.countByBranch(auth.getBranch().getId()));
                model.addAttribute("enrollmentReport", studentService.getEnrollmentReports(auth.getBranch().getId()));
                model.addAttribute("announcements", announcementService.findByBranch(auth.getBranch().getId()));

                students = studentService.getRecent(auth.getBranch().getId());

                for (Student s : students) {
                    if (s.getGrade() != null) {
                        grade.put(s.getAdmissionGrade(),
                                gradeService.findById(s.getAdmissionGrade() != null ? s.getAdmissionGrade() : '1'));
                    }
                }
                model.addAttribute("studentsAdmitted", students);
                model.addAttribute("grade", grade);
                
                List<Disciplinary> disciplinaries = disciplinaryService.getRecent(auth.getBranch().getId());
                for (Disciplinary d : disciplinaries) {
                    student.put(d.getStudent(), studentService.findByReference(d.getStudent()));
                }
                model.addAttribute("disciplinary", disciplinaries);
                model.addAttribute("student", student);
                model.addAttribute("auditEntries", auditService.getRecent(auth.getBranch().getId()));

                dir = "principal/index";
                break;

            case "admission":
                students = (filter == null)
                        ? studentService.getRecent(auth.getBranch().getId())
                        : studentService.getStudentFilter(auth.getBranch().getId(), filter);

                for (Student s : students) {
                    if (s.getGrade() != null) {
                        grade.put(s.getAdmissionGrade(),
                                gradeService.findById(s.getAdmissionGrade() != null ? s.getAdmissionGrade() : '1'));
                    }
                }

                model.addAttribute("students", students);
                model.addAttribute("grade", grade);
                model.addAttribute("grades", gradeService.findAll());
                model.addAttribute("selected", filter);

                dir = "principal/admission";
                break;

            case "audits":
                List<AuditEntry> audits = (filter == null)
                        ? auditService.findByBranchAndActionContaining(auth.getBranch().getId(), "USER_LOG")
                        : auditService.getAuditFilterBranch(auth.getBranch().getId(), filter);

                model.addAttribute("auditEntries", audits);
                dir = "principal/audits";
                break;
        }

        return dir;
    }

}
