package com.maverickTech.stayHub.entity;

import com.maverickTech.stayHub.entity.enums.Gender;
import jakarta.persistence.*;

import java.util.Set;

public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long guestId;

    @Column(nullable = false)
    private String guestName;

    @Enumerated(EnumType.STRING)
    private Set<Gender> gender;

    private Integer age;

}
