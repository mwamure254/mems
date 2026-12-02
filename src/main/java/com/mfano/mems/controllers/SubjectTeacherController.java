package com.mfano.mems.controllers;

import java.util.List;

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
import com.mfano.mems.auth.services.SubjectService;
import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.SubjectTeacher;
import com.mfano.mems.services.StaffService;
import com.mfano.mems.services.SubjectTeacherService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/subject-teachers")
public class SubjectTeacherController {
    private final UserService userService;
    private final GradeService gradeService;
    private final StaffService staffService;
    private final SubjectService subjectService;
    private final SubjectTeacherService subjectTeacherService;

    @GetMapping
    public String classTeacher(@AuthenticationPrincipal CustomUserDetails auth,
            @RequestParam(required = false) Long filter, Model model) {
        userService.getPrices(auth, model);

        List<SubjectTeacher> sts = (filter == null)
                ? subjectTeacherService.findByBranch(auth.getBranch().getId())
                : subjectTeacherService.findByBranchAndGrade(auth.getBranch().getId(), filter);

        model.addAttribute("staff", staffService.active(auth.getBranch().getId()));
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("sts", sts);
        
        return "teacher/subject-teacher";
    }

    @PostMapping("/save")
    public String saveClassteacher(@AuthenticationPrincipal CustomUserDetails auth, @ModelAttribute SubjectTeacher entity,
            RedirectAttributes red) {
        try {
            subjectTeacherService.save(auth.getBranch().getId(), entity, red);
        } catch (Exception e) {
            e.printStackTrace();
            red.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/subject-teachers";
    }

    @PostMapping("/update/{id}")
    public String updateClassTeacher(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            @ModelAttribute SubjectTeacher entity, RedirectAttributes redirectAttributes) {
        try {
            subjectTeacherService.update(id, entity, redirectAttributes, auth.getBranch().getId());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addAttribute("error", "Operation not successful.");
        }
        return "redirect:/subject-teachers";
    }

    // manage books module
    @PostMapping("/{option}/{id}")
    public String manageClassTeacher(@PathVariable String option,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {

        switch (option) {
            case "delete":
                try {
                    subjectTeacherService.delete(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    red.addFlashAttribute("error", "Something went wrong, Subject Teacher could not delete.");
                }
                break;

            case "toggle":
                try {
                    subjectTeacherService.toggleActive(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    red.addAttribute("error", "Operation not successful.");
                }
                break;
        }

        return "redirect:/subject-teachers";
    }
}
