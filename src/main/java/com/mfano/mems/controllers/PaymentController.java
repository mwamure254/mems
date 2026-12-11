package com.mfano.mems.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.auth.services.TermService;
import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.dtos.PaymentDto;
import com.mfano.mems.models.Payment;
import com.mfano.mems.models.Student;
import com.mfano.mems.services.PaymentService;
import com.mfano.mems.services.StudentService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final UserService userService;
    private final StudentService studentService;
    private final GradeService gradeService;
    private final TermService termService;

    @GetMapping
    public String payments(@AuthenticationPrincipal CustomUserDetails auth, Model model) {
        userService.getPrices(auth, model);
        Map<Long, Student> student = new HashMap<>();

        for (Payment pt : paymentService.findByBranch(auth.getBranch().getId())) {
            student.put(pt.getStudent(), studentService.findByReference(pt.getStudent()));
        }

        model.addAttribute("payments", paymentService.findByBranch(auth.getBranch().getId()));
        model.addAttribute("terms", termService.findAll());
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("students", studentService.findByBranch(auth.getBranch().getId()));
        model.addAttribute("student", student);
        return "bursar/payments";
    }

    @PostMapping("/bill-single")
    public String billsingle(@ModelAttribute PaymentDto entity, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {
        if (entity == null) {
            red.addFlashAttribute("error", "Invalid payment entity");
        } else {
            try {
                paymentService.billSingle(entity, auth.getBranch().getId(), red);
            } catch (Exception e) {
                e.printStackTrace();
                red.addFlashAttribute("error", e.getMessage());
            }
        }
        return "redirect:/payments";
    }

    @PostMapping("/bill-multiple")
    public String billMultiple(@ModelAttribute PaymentDto entity, @RequestParam Long grade,
            @AuthenticationPrincipal CustomUserDetails auth, RedirectAttributes red) {
        if (entity == null) {
            red.addFlashAttribute("error", "Invalid payment entity");
        } else {
            try {
                paymentService.billMultiple(entity, auth.getBranch().getId(), red, grade);
            } catch (Exception e) {
                e.printStackTrace();
                red.addFlashAttribute("error", e.getMessage());
            }
        }

        return "redirect:/payments";
    }

    @PostMapping("/{option}/{id}")
    public String manage(@PathVariable String option,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {

        switch (option) {
            case "delete":
                try {
                    paymentService.delete(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    red.addFlashAttribute("error", "Something went wrong, transaction could not delete.");
                }
                break;

            case "toggle":
                try {
                    paymentService.toggleActive(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    red.addAttribute("error", "Operation not successful.");
                }
                break;
        }

        return "redirect:/payments";
    }
}
