package com.mfano.mems.models;

import com.mfano.mems.auth.models.BaseObject;
import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.models.Subject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "remarks")
@Setter
@Getter
public class Remarks extends BaseObject{
    @Column(name = "staff_id", nullable = true)
    private Long staff;
    private String level;
    private String remark; 

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "grade_id", nullable = true)
    private Grade grade;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = true)
    private Subject subject;

    @Column(name = "branch_id")
    private Long branch;
}
