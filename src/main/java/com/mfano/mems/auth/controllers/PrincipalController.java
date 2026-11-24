package com.mfano.mems.auth.controllers;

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

import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.Student;
import com.mfano.mems.services.StudentService;

import lombok.RequiredArgsConstructor;

@Controller
@PreAuthorize("hasAuthority('PRINCIPAL')")
@RequestMapping("/principal")
@RequiredArgsConstructor
public class PrincipalController {
    private final UserService userService;
    private final StudentService studentService;
    private final GradeService gradeService;

    // manage /GET/* module
    @GetMapping("/{option}")
    public String manage(@AuthenticationPrincipal CustomUserDetails auth, @PathVariable String option,
            @RequestParam(required = false) String filter, Model model) {
        userService.getPrices(auth, model);

        String dir = "redirect:/";
        switch (option) {
            case "dashboard":
                dir = "principal/index";
                break;
                
            case "admission":
                Map<Long, Grade> grade = new HashMap<>();

                List<Student> students = (filter == null)
                        ? studentService.getRecent(auth.getBranch().getId())
                        : studentService.getStudentFilter(auth.getBranch().getId(), filter);

                for (Student s : students) {
                    if (s.getGrade() != null) {
                        grade.put(s.getGrade(), gradeService.findById(s.getGrade()));
                    }
                }

                model.addAttribute("students", students);
                model.addAttribute("grade", grade);
                model.addAttribute("grades", gradeService.findAll());
                model.addAttribute("selected", filter);

                dir = "principal/admission";
                break;
        }

        return dir;
    }

}
