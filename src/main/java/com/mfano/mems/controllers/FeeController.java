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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.auth.services.TermService;
import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.Disciplinary;
import com.mfano.mems.models.Fees;
import com.mfano.mems.repositories.FeesRepository;
import com.mfano.mems.services.FeeService;
import com.mfano.mems.utils.documents.FileUpload;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/fees")
@RequiredArgsConstructor
public class FeeController {
    private final UserService userService;
    private final FeeService feeService;
    private final GradeService gradeService;
    private final TermService termService;
    private final FileUpload fileUpload;

    @GetMapping
    public String fees(@AuthenticationPrincipal CustomUserDetails auth,
            @RequestParam(required = false) Long filter, Model model) {
        userService.getPrices(auth, model);
        Map<Long, String> grade = new HashMap<>();

        List<Fees> fees = (filter == null)
                ? feeService.findByBranch(auth.getBranch().getId())
                : feeService.getFilter(auth.getBranch().getId(), filter);

        for (Fees f : fees) {
            grade.put(f.getGrade(), gradeService.findById(f.getGrade()).getName());
        }

        model.addAttribute("terms", termService.findActive());
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("fees", fees);
        model.addAttribute("grade", grade);
        return "bursar/fees";
    }

    @PostMapping("/save")
    public String save(@AuthenticationPrincipal CustomUserDetails auth, @ModelAttribute Fees entity,
            RedirectAttributes red, @RequestParam("file") MultipartFile upload) {
        try {
            if (upload != null && !upload.isEmpty()) {
                entity.setDocument(fileUpload.uploadFile(upload, "profiles", red));
            }
            feeService.save(auth.getBranch().getId(), entity, red);

        } catch (Exception e) {
            e.printStackTrace();
            red.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/fees";
    }

    @PostMapping("/update/{id}")
    public String update(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            @ModelAttribute Fees entity, RedirectAttributes redirectAttributes,
            @RequestParam("file") MultipartFile upload) {
        try {
            if (upload != null && !upload.isEmpty()) {
                entity.setDocument(fileUpload.uploadFile(upload, "profiles", redirectAttributes));
            }
            feeService.update(id, entity, redirectAttributes, auth.getBranch().getId());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addAttribute("error", "Operation not successful.");
        }
        return "redirect:/fees";
    }

    @PostMapping("/{option}/{id}")
    public String manage(@PathVariable String option,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {

        switch (option) {
            case "delete":
                try {
                    feeService.delete(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    red.addFlashAttribute("error", "Something went wrong, structure could not delete.");
                }
                break;

            case "toggle":
                try {
                    feeService.toggleActive(id, red, auth.getBranch().getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    red.addAttribute("error", "Operation not successful.");
                }
                break;
        }

        return "redirect:/fees";
    }
}
