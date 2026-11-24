package com.mfano.mems.controllers;

import java.util.ArrayList;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.services.UserService;
import com.mfano.mems.config.CustomUserDetails;
import com.mfano.mems.models.Staff;
import com.mfano.mems.services.StaffService;
import com.mfano.mems.utils.documents.FileUpload;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/staff")
@RequiredArgsConstructor
public class StaffController {
    public final UserService userService;
    public final StaffService staffService;
    public final FileUpload fileUpload;

    @GetMapping("/{staff}")
    public String students(@AuthenticationPrincipal CustomUserDetails auth, RedirectAttributes red,
            @RequestParam(required = false) String filter, Model model, @PathVariable String staff) {
        userService.getPrices(auth, model);
        String dir = "redirect:/";
        List<Staff> staffing = new ArrayList<>();

        switch (staff) {
            case "teaching":
                try {

                    staffing = (filter == null)
                            ? staffService.findByBranch(auth.getBranch().getId()).stream()
                                    .filter(entry -> entry.getJobType().equals("TEACHING")).toList()
                            : staffService.findStaffFilter(auth.getBranch().getId(), filter).stream()
                                    .filter(entry -> entry.getJobType().equals("TEACHING")).toList();
                } catch (Exception e) {
                    e.printStackTrace();
                    red.addFlashAttribute("error", e.getMessage());
                }
                dir = "teacher/staff";
                break;

            case "support":
                try {
                    staffing = (filter == null)
                            ? staffService.findByBranch(auth.getBranch().getId()).stream()
                                    .filter(entry -> entry.getJobType().equals("SUPPORT")).toList()
                            : staffService.findStaffFilter(auth.getBranch().getId(), filter).stream()
                                    .filter(entry -> entry.getJobType().equals("SUPPORT")).toList();
                } catch (Exception e) {
                    e.printStackTrace();
                    red.addFlashAttribute("error", e.getMessage());
                }
                dir = "principal/staff";
                break;

            default:
                staffing = null;
                red.addFlashAttribute("error", "Invalid staff type.");
                dir = "redirect:/";
                break;
        }

        model.addAttribute("staff", staffing);
        model.addAttribute("selected", filter);
        return dir;
    }

    @PostMapping("/save")
    public String admitStaff(@ModelAttribute Staff entity, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red, @RequestParam("file") MultipartFile upload) {
        String dir = "redirect:/";
        if ("TEACHING".equalsIgnoreCase(entity.getJobType())) {
            dir = "redirect:/staff/teaching";
        }
        if ("SUPPORT".equalsIgnoreCase(entity.getJobType())) {
            dir = "redirect:/staff/support";

        }
        try {
            if (upload != null && !upload.isEmpty()) {
                entity.setUpload(fileUpload.uploadFile(upload, "profiles", red));
            }
            staffService.save(auth.getBranch().getId(), entity, red);
        } catch (Exception e) {
            e.printStackTrace();
            red.addFlashAttribute("error", e.getMessage());
        }
        return dir;
    }

    @PostMapping("/update/{id}")
    public String updateStaff(@PathVariable Long id, @ModelAttribute Staff entity, @AuthenticationPrincipal CustomUserDetails auth,
            @RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        String dir = "redirect:/";
        if ("TEACHING".equalsIgnoreCase(entity.getJobType())) {
            dir = "redirect:/staff/teaching";
        }
        if ("SUPPORT".equalsIgnoreCase(entity.getJobType())) {
            dir = "redirect:/staff/support";
        }

        try {
            if (file != null && !file.isEmpty()) {
                entity.setUpload(fileUpload.uploadFile(file, "profiles", redirectAttributes));
            }
            staffService.update(id, entity, redirectAttributes, auth.getBranch().getId());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return dir;
    }

    @PostMapping("/{manage}/{id}")
    public String manageStaff(@AuthenticationPrincipal CustomUserDetails auth,
            @PathVariable Long id, @PathVariable String manage,
            RedirectAttributes redirectAttributes) {
        String dir = "redirect:/";

        Staff existing = staffService.findById(id);
        if ("TEACHING".equalsIgnoreCase(existing.getJobType())) {
            dir = "redirect:/staff/teaching";
        }
        if ("SUPPORT".equalsIgnoreCase(existing.getJobType())) {
            dir = "redirect:/staff/support";
        }

        switch (manage) {
            case "toggle":
                try {
                    staffService.toggleActive(id, redirectAttributes, auth.getBranch().getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    redirectAttributes.addFlashAttribute("error", e.getMessage());
                }
                break;
            case "delete":
                try {
                    staffService.delete(id, redirectAttributes, auth.getBranch().getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    redirectAttributes.addFlashAttribute("error", e.getMessage());
                }
                break;
        }
        return dir;
    }

}
