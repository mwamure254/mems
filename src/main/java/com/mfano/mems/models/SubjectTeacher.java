package com.mfano.mems.models;

import com.mfano.mems.auth.models.BaseObject;
import com.mfano.mems.auth.models.Branch;
import com.mfano.mems.auth.models.Grade;
import com.mfano.mems.auth.models.Subject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subject_teachers")
@Setter
@Getter
@NoArgsConstructor
public class SubjectTeacher extends BaseObject{
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "grade_id")
    private Grade grade;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "staff_id")
    private Staff teacher;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Column(name = "branch_id")
    private Long branch;
}
