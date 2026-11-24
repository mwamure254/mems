package com.mfano.mems.models;

import java.math.BigDecimal;

import com.mfano.mems.auth.models.CommonObject;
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
@Table(name = "fees")
@Setter
@Getter
public class Fees extends CommonObject {
    @Column(name = "grade_id")
    private Long grade; // Grade 1, Grade 2

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "term_id", nullable = true)
    private Term term; // 1,2,3

    private BigDecimal amount;
    private String document;

    @Column(name = "branch_id")
    private Long branch;
}
