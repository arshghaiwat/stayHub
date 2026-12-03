package com.maverickTech.stayHub.entity;

import jakarta.persistence.*;
import jdk.jfr.Timestamp;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name="hotel")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long hotelId;

    @Column(nullable = false)
    private String hotelName;

    private String hotelCity;

    private Boolean hotelIsActive;

    @CreationTimestamp
    private LocalDateTime hotelCreatedAt;

    @UpdateTimestamp
    private LocalDateTime hotelUpdatedAt;

    @Column(columnDefinition = "TEXT[]")
    private String[] hotelPhotos;

    @Column(columnDefinition="TEXT[]")
    private String[] hotelAmenities;

    @Embedded
    private HotelContactInfo hotelContactInfo;
}
