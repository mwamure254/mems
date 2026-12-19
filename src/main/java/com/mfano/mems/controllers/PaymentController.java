package com.mfano.mems.controllers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
    public String payments(@AuthenticationPrincipal CustomUserDetails auth, Model model,
            @RequestParam(required = false) String filter) {
        userService.getPrices(auth, model);
        Map<Long, Student> student = new HashMap<>();

        for (Payment pt : paymentService.findByBranch(auth.getBranch().getId())) {
            student.put(pt.getStudent(), studentService.findByReference(pt.getStudent()));
        }

        List<Payment> payments = (filter == null)
                ? paymentService.getPaymentFilter(auth.getBranch().getId(), "year")
                : paymentService.getPaymentFilter(auth.getBranch().getId(), filter);

        model.addAttribute("filter", filter);
        model.addAttribute("payments", payments);
        model.addAttribute("terms", termService.findAll());
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("students", studentService.findByBranch(auth.getBranch().getId()));
        model.addAttribute("student", student);
        return "bursar/payments";
    }

    @GetMapping("/statement")
    public String statement(@AuthenticationPrincipal CustomUserDetails auth, Model model,
            @RequestParam(required = false) Long filter) {
        userService.getPrices(auth, model);
        List<Payment> payments = new ArrayList<>();

        if (filter != null) {
            model.addAttribute("student", studentService.findByReference(filter));
            payments = paymentService.findByStudent(auth.getBranch().getId(), filter);
            model.addAttribute("totalInvoice", paymentService.getStudentInvoices(filter));
            model.addAttribute("totalPaid", paymentService.getStudentPayments(filter));
            model.addAttribute("balance", paymentService.getStudentInvoices(filter)
                    .subtract(paymentService.getStudentPayments(filter)));
        }

        model.addAttribute("statement", filter);
        model.addAttribute("payments", payments);
        model.addAttribute("terms", termService.findAll());
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("students", studentService.findByBranch(auth.getBranch().getId()));
        return "bursar/statements";
    }

    @GetMapping("/balances")
    public String balances(@AuthenticationPrincipal CustomUserDetails auth, Model model,
            @RequestParam(required = false) Long filter) {
        userService.getPrices(auth, model);
        List<Student> students = (filter == null) ? studentService.findByBranch(auth.getBranch().getId())
                : studentService.findByBranchAndGrade(auth.getBranch().getId(), filter);
        Map<Long, BigDecimal> invoices = new HashMap<>();
        Map<Long, BigDecimal> payments = new HashMap<>();
        Map<Long, BigDecimal> balances = new HashMap<>();

        for (Student s : students) {
            invoices.put(s.getReference(), paymentService.getStudentInvoices(s.getReference()));
            payments.put(s.getReference(), paymentService.getStudentPayments(s.getReference()));
            balances.put(s.getReference(), paymentService.getStudentInvoices(s.getReference())
                    .subtract(paymentService.getStudentPayments(s.getReference())));
        }
        model.addAttribute("totalInvoice", paymentService.getBranchInvoices(auth.getBranch().getId()));
        model.addAttribute("totalPaid", paymentService.getBranchPayments(auth.getBranch().getId()));
        model.addAttribute("totalBalance", paymentService.getBranchInvoices(auth.getBranch().getId())
                .subtract(paymentService.getBranchPayments(auth.getBranch().getId())));

        model.addAttribute("invoices", invoices);
        model.addAttribute("payments", payments);
        model.addAttribute("balances", balances);
        model.addAttribute("terms", termService.findAll());
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("filter", filter);
        model.addAttribute("students", students);
        return "bursar/balances";
    }

    @PostMapping("/bill-single")
    public String billSingle(@ModelAttribute PaymentDto entity, @AuthenticationPrincipal CustomUserDetails auth,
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

    @PostMapping("/make-payment")
    public String makePayment(@ModelAttribute PaymentDto entity, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red, Model model) {
        userService.getPrices(auth, model);

        if (entity == null) {
            red.addFlashAttribute("error", "Invalid payment entity");
            return "redirect:/payments";
        } else {
            model.addAttribute("payment", entity);
            model.addAttribute("student", studentService.findByReference(entity.getStudent()));
            
            return "bursar/method-payment";
        }
    }
}
