package com.mfano.mems.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfano.mems.auth.models.Term;
import com.mfano.mems.auth.services.AuditService;
import com.mfano.mems.auth.services.GradeService;
import com.mfano.mems.dtos.PaymentDto;
import com.mfano.mems.models.Fees;
import com.mfano.mems.models.Payment;
import com.mfano.mems.models.Student;
import com.mfano.mems.repositories.PaymentsRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentsRepository paymentRepository;
    private final StudentService studentService;
    private final GradeService gradeservice;
    private final AuditService auditService;

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    public List<Payment> findByBranch(Long branch) {
        return paymentRepository.findByBranch(branch);
    }

    public Payment findById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }

    public List<Payment> findByStudent(Long student) {
        return paymentRepository.findByStudent(student);
    }

    public List<Payment> findByBranchAndTerm(Long branch, Term term) {
        return paymentRepository.findByBranchAndTerm(branch, term);
    }

    public List<Payment> findByBranchAndNameAndTerm(Long branch, String type, Term term) {
        return paymentRepository.findByBranchAndTypeAndTerm(branch, type, term);
    }

    public void savePayment(Payment payment, Long branch, RedirectAttributes red) {
        if (payment == null) {
            red.addFlashAttribute("error", "Invalid payment information");
        } else {

            red.addFlashAttribute("message", "payment for "
                    + studentService.findByReference(payment.getStudent()).getFirstName() + " recorded successfully.");

            paymentRepository.save(payment);
        }
    }

    public void billMultiple(PaymentDto payment, Long branch, RedirectAttributes red, Long grade) {
        if (payment == null) {
            red.addFlashAttribute("error", "Invalid payment information");
        } else {
            for (Student s : studentService.findByGradeActive(branch, grade)) {
                Payment p = new Payment();
                if ("DEBIT".equalsIgnoreCase(payment.getType())) {
                    p.setAmountPaid(payment.getAmount());
                } else if ("CREDIT".equalsIgnoreCase(payment.getType())) {
                    p.setInvoiceAmount(payment.getAmount());
                }
                p.setActive(true);
                p.setPaymentMethod("INVOICE");
                p.setStudent(s.getReference());
                p.setType(payment.getType());
                p.setDescription(payment.getDescription());
                p.setBranch(branch);
                p.setTerm(payment.getTerm());
                p.setTransactionReference(payment.getTransactionReference());

                paymentRepository.save(p);
            }

            auditService.record(branch, "Bill_Multiple", "SUCCESS",
                    "Grade " + gradeservice.findById(grade).getName() + " learners billed successfully.");
            red.addFlashAttribute("message",
                    "Students of " + gradeservice.findById(grade).getName() + " billed successfully.");

        }

    }

    public void billSingle(PaymentDto payment, Long branch, RedirectAttributes red) {
        if (payment == null) {

        } else {
            Payment p = new Payment();
            Student s = studentService.findByReference(payment.getStudent());

            if ("DEBIT".equalsIgnoreCase(payment.getType())) {
                p.setAmountPaid(payment.getAmount());
            } else if ("CREDIT".equalsIgnoreCase(payment.getType())) {
                p.setInvoiceAmount(payment.getAmount());
            }
            p.setActive(true);
            p.setPaymentMethod("INVOICE");
            p.setPaymentMethod(payment.getPaymentMethod());
            p.setStudent(payment.getStudent());
            p.setType(payment.getType());
            p.setDescription(payment.getDescription());
            p.setBranch(branch);
            p.setTerm(payment.getTerm());
            p.setTransactionReference(payment.getTransactionReference());

            auditService.record(branch, "Bill_Single", "SUCCESS",
                    "Learner reference " + s.getReference()
                            + " billed successfully.");
            red.addFlashAttribute("message",
                    "Student " + s.getReference()
                            + " billed successfully.");

            paymentRepository.save(p);
        }
    }

    public void toggleActive(Long id, RedirectAttributes red, Long branch) {
        Payment existing = findById(id);
        if (existing != null) {
            existing.setActive(!Boolean.TRUE.equals(existing.isActive()));
            paymentRepository.save(existing);

            if (existing.isActive() == true) {
                auditService.record(branch, "RESOLVE_PAYMENT", "SUCCESS", "resolved payment " + existing.getReference());
                red.addFlashAttribute(
                        "message",
                        "Payment record resolved successfully.");
            } else {
                auditService.record(branch, "DISPUTE_PAYMENT", "SUCCESS",
                        "disputed payment " + existing.getReference());
                red.addFlashAttribute(
                        "message",
                        "Payment dispute recorded successfully.");
            }
        } else {

            red.addFlashAttribute(
                    "error",
                    "Payment record not found.");
        }
    }

    public void delete(Long id, RedirectAttributes red, Long branch) {
        Payment existing = findById(id);
        if (existing != null) {
            paymentRepository.deleteById(id);
            auditService.record(branch, "DELETE_PAYMENT", "SUCCESS", "Deleted transaction id = " + id);

            red.addFlashAttribute(
                    "message",
                    "Fees deleted successfully.");
        } else {
            red.addFlashAttribute(
                    "error",
                    "payment record not found.");
        }
        paymentRepository.deleteById(id);
    }
}
