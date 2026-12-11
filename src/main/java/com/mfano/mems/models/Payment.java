package com.mfano.mems.models;

import java.math.BigDecimal;

import com.mfano.mems.auth.models.BaseObject;
import com.mfano.mems.auth.models.Term;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "payments")
@Setter
@Getter
public class Payment extends BaseObject{
    @Column(name = "student_id")
    private Long student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "term_id", nullable = true)
    private Term term;
    
    private BigDecimal invoiceAmount; //credit
    private BigDecimal amountPaid; //debit
    private String type;
    private String description;
    private String paymentMethod; // M-Pesa, Bank, Cash, Airtel Money //Invoice
    private String transactionReference; // M-Pesa code// invoice number

    @Column(name = "branch_id")
    private Long branch;
}
