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

import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.Disciplinary;
import com.mfano.mems.models.Student;
import com.mfano.mems.services.DisciplinaryService;
import com.mfano.mems.services.StudentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/disciplinary")
@RequiredArgsConstructor
public class DisciplinaryController {
    private final UserService userService;
    private final DisciplinaryService disciplinaryService;
    private final StudentService studentService;

    @GetMapping
    public String disciplinary(@AuthenticationPrincipal CustomUserDetails auth,
            @RequestParam(required = false) String filter, Model model) {
        userService.getPrices(auth, model);
        Map<Long, Student> student = new HashMap<>();

        List<Disciplinary> disciplinaries = (filter == null)
                ? disciplinaryService.getRecent(auth.getBranch().getId())
                : disciplinaryService.getStudentFilter(auth.getBranch().getId(), filter);
        for (Disciplinary d : disciplinaries) {
            student.put(d.getStudent(), studentService.findByReference(d.getStudent()));
        }

        model.addAttribute("disciplinary", disciplinaries);
        model.addAttribute("students", studentService.findByBranch(auth.getBranch().getId()));
        model.addAttribute("student", student);
        return "student/disciplinary";
    }

    @PostMapping("/save")
    public String saveCategory(@AuthenticationPrincipal CustomUserDetails auth, @ModelAttribute Disciplinary cat,
            RedirectAttributes red) {
        try {
            disciplinaryService.save(auth.getBranch().getId(), cat, red);
        } catch (Exception e) {
            e.printStackTrace();
            red.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/disciplinary";
    }

    @PostMapping("/update/{id}")
    public String updateCategory(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            @ModelAttribute Disciplinary cat, RedirectAttributes redirectAttributes) {
        try {
            disciplinaryService.update(id, cat, redirectAttributes, auth.getBranch().getId());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addAttribute("error", "Operation not successful.");
        }
        return "redirect:/disciplinary";
    }

    // manage book category module
    @PostMapping("/{option}/{id}")
    public String manageCategories(@PathVariable String option,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {

        switch (option) {
            case "delete":
                try {
                    disciplinaryService.delete(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    red.addFlashAttribute("error", "Something went wrong, category could not delete.");
                }
                break;

            case "toggle":
                try {
                    disciplinaryService.toggleActive(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    red.addAttribute("error", "Operation not successful.");
                }
                break;
        }

        return "redirect:/disciplinary";
    }
}
