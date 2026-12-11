package com.mfano.mems.controllers;

import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.auth.services.SubjectService;
import com.mfano.mems.services.StaffService;
import com.mfano.mems.services.SubjectTeacherService;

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
import com.mfano.mems.models.Remarks;
import com.mfano.mems.models.Staff;
import com.mfano.mems.services.ClassTeacherService;
import com.mfano.mems.services.RemarkService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/remarks")
@RequiredArgsConstructor
public class RemarkController {
    private final GradeService gradeService;
    private final StaffService staffService;
    private final RemarkService remarkService;
    private final UserService userService;
    private final ClassTeacherService classTeacherService;
    private final SubjectTeacherService subjectTeacherService;
    private final SubjectService subjectService;

    @GetMapping("/subject")
    public String subject(@RequestParam(required = false) Long filter, Model model,
            @AuthenticationPrincipal CustomUserDetails auth) {
        userService.getPrices(auth, model);
        List<Remarks> remarks = (filter == null)
                ? remarkService.findForSubject(auth.getBranch().getId())
                : remarkService.findForSubjectInGrade(auth.getBranch().getId(), filter);

        Map<Long, Staff> staff = new HashMap<>();
        for (Remarks r : remarks) {
            staff.put(r.getStaff(), staffService.findByReference(r.getStaff()));
        }

        model.addAttribute("stf", staff);
        model.addAttribute("staff", staffService.active(auth.getBranch().getId()));
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("subjects", subjectService.findAll());
        model.addAttribute("subjectRemarks", remarks);
        return "teacher/subject-teacher-remarks";
    }

    @GetMapping("/grade")
    public String grade(@RequestParam(required = false) Long filter, Model model,
            @AuthenticationPrincipal CustomUserDetails auth) {
        userService.getPrices(auth, model);
        Map<Long, Staff> staff = new HashMap<>();
        for (Remarks r : remarkService.findForClass(auth.getBranch().getId())) {
            staff.put(r.getStaff(), staffService.findByReference(r.getStaff()));
        }

        List<Remarks> remarks = (filter == null)
                ? remarkService.findForClass(auth.getBranch().getId())
                : remarkService.findForClassIn(auth.getBranch().getId(), filter);

        model.addAttribute("stf", staff);
        model.addAttribute("staff", staffService.active(auth.getBranch().getId()));
        model.addAttribute("grades", gradeService.findAll());
        model.addAttribute("classRemarks", remarks);
        return "teacher/class-teacher-remarks";
    }

    @GetMapping("/school")
    public String school(Model model, @AuthenticationPrincipal CustomUserDetails auth) {
        userService.getPrices(auth, model);
        Map<Long, Staff> staff = new HashMap<>();
        for (Remarks r : remarkService.findForSchool(auth.getBranch().getId())) {
            staff.put(r.getStaff(), staffService.findByReference(r.getStaff()));
        }

        model.addAttribute("stf", staff);
        model.addAttribute("staff", staffService.active(auth.getBranch().getId()));
        model.addAttribute("schoolRemarks", remarkService.findForSchool(auth.getBranch().getId()));
        return "principal/principal-remarks";
    }

    @PostMapping("/{user}/save")
    public String saveRemarks(@AuthenticationPrincipal CustomUserDetails auth, @ModelAttribute Remarks entity,
            @PathVariable String user, RedirectAttributes red) {
        String dir = "redirect:/";
        try {
            switch (user) {
                case "subject":
                    if (remarkService.findActiveForSubject(auth.getBranch().getId(), entity.getLevel(),
                            entity.getGrade(), entity.getSubject()) != null) {
                        red.addFlashAttribute("error", "Remarks for level already recorded.");
                    } else if (subjectTeacherService.findByGradeAndTeacher(auth.getBranch().getId(), entity.getGrade(),
                            staffService.findByReference(entity.getStaff()), entity.getSubject()) == null) {
                        red.addFlashAttribute("error", "Please assign staff as subject teacher first.");
                    } else {
                        remarkService.save(auth.getBranch().getId(), entity, red);
                    }
                    dir = "redirect:/remarks/subject";
                    break;
                case "grade":
                    if (remarkService.findActiveForClass(auth.getBranch().getId(), entity.getLevel(),
                            entity.getGrade()) != null) {
                        red.addFlashAttribute("error", "Remarks for level already recorded.");
                    } else if (classTeacherService.findByGrade(auth.getBranch().getId(),
                            entity.getGrade().getId()) == null) {
                        red.addFlashAttribute("error", "Please assign staff as class teacher first.");
                    } else {
                        remarkService.save(auth.getBranch().getId(), entity, red);
                    }
                    dir = "redirect:/remarks/grade";
                    break;
                case "school":
                    remarkService.save(auth.getBranch().getId(), entity, red);
                    dir = "redirect:/remarks/school";
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            red.addFlashAttribute("error", e.getMessage());
        }

        return dir;
    }

    @PostMapping("/{user}/update/{id}")
    public String updateRemarks(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            @RequestParam("remark") String entity, RedirectAttributes redirectAttributes,
            @PathVariable String user) {
        String dir = "redirect:/";

        switch (user) {
            case "subject":
                dir = "redirect:/remarks/subject";
                break;
            case "grade":
                dir = "redirect:/remarks/grade";
                break;
            case "school":
                dir = "redirect:/remarks/school";
                break;
        }
        try {
            remarkService.update(id, entity, redirectAttributes, auth.getBranch().getId());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addAttribute("error", "Operation not successful.");
        }
        return dir;
    }

    // manage remarks module
    @PostMapping("/{user}/toggle/{id}")
    public String toggleRemarks(@PathVariable String user,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {

        String dir = "redirect:/";
        switch (user) {
            case "subject":
                dir = "redirect:/remarks/subject";
                break;
            case "grade":
                dir = "redirect:/remarks/grade";
                break;
            case "school":
                dir = "redirect:/remarks/school";
                break;
        }
        try {
            remarkService.toggleActive(id, red, auth.getBranch().getId());
        } catch (Exception e) {
            e.printStackTrace();
            red.addAttribute("error", "Operation not successful.");
        }

        return dir;
    }

    // manage remarks module
    @PostMapping("/{user}/delete/{id}")
    public String deleteRemarks(@PathVariable String user,
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails auth,
            RedirectAttributes red) {

        String dir = "redirect:/";
        switch (user) {
            case "subject":
                dir = "redirect:/remarks/subject";
                break;
            case "grade":
                dir = "redirect:/remarks/grade";
                break;
            case "school":
                dir = "redirect:/remarks/school";
                break;
        }

        try {
            remarkService.delete(id, red, auth.getBranch().getId());
        } catch (Exception e) {
            red.addFlashAttribute("error", "Something went wrong, Book could not delete.");
        }

        return dir;
    }

}
