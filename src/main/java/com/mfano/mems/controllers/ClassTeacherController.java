package com.mfano.mems.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.ClassTeacher;
import com.mfano.mems.services.ClassTeacherService;
import com.mfano.mems.services.StaffService;
import com.mfano.mems.services.StudentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/class-teachers")
public class ClassTeacherController {
    private final UserService userService;
    private final ClassTeacherService classTeacherService;
    private final StaffService staffService;
    private final GradeService gradeService;
    private final StudentService studentService;

    @GetMapping
    public String classTeacher(@AuthenticationPrincipal CustomUserDetails auth,
            @RequestParam(required = false) Long filter, Model model) {
        userService.getPrices(auth, model);
        Map<Long, Integer> enrollment = new HashMap<>();

        List<ClassTeacher> ct = (filter == null)
                ? classTeacherService.findByBranch(auth.getBranch().getId())
                : classTeacherService.findFilter(auth.getBranch().getId(), filter);

        for (ClassTeacher c : ct) {
            enrollment.put(c.getGrade().getId(),
                    studentService.countByGrade(auth.getBranch().getId(), c.getGrade().getId()));
        }

        model.addAttribute("staff", staffService.active(auth.getBranch().getId()));
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("cts", ct);
        model.addAttribute("enrollment", enrollment);
        return "teacher/class-teacher";

    }

    @PostMapping("/save")
    public String saveClassteacher(@AuthenticationPrincipal CustomUserDetails auth, @ModelAttribute ClassTeacher entity,
            RedirectAttributes red) {
        try {
            classTeacherService.save(auth.getBranch().getId(), entity, red);
        } catch (Exception e) {
            e.printStackTrace();
            red.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/class-teachers";
    }

    @PostMapping("/update/{id}")
    public String updateClassTeacher(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            @ModelAttribute ClassTeacher entity, RedirectAttributes redirectAttributes) {
        try {
            classTeacherService.update(id, entity, redirectAttributes, auth.getBranch().getId());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addAttribute("error", "Operation not successful.");
        }
        return "redirect:/class-teachers";
    }

    // manage books module
    @PostMapping("/{option}/{id}")
    public String manageClassTeacher(@PathVariable String option,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {

        switch (option) {
            case "delete":
                try {
                    classTeacherService.delete(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    red.addFlashAttribute("error", "Something went wrong, Class Teacher could not delete.");
                }
                break;

            case "toggle":
                try {
                    classTeacherService.toggleActive(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    red.addAttribute("error", "Operation not successful.");
                }
                break;
        }

        return "redirect:/class-teachers";
    }
}
