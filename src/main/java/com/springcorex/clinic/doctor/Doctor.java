package com.springcorex.clinic.doctor;

import com.springcorex.clinic.security.AppUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;


@Getter
@Setter
@Entity
@Table(name = "doctor")
@SQLDelete(sql = "UPDATE doctor SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Column(nullable = false)
    private String name;

    private String specialization;

    private boolean deleted = false;
}
