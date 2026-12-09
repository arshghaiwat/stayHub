package com.maverickTech.stayHub.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Hotel extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long hotelId;

    @OneToMany(mappedBy = "hotel")
    private List<RoomType> roomTypes = new ArrayList<>();

    @Column(nullable = false)
    private String hotelName;

    private String hotelCity;

    @Column(nullable = false)
    private String hotelActiveStatus;

    @Column(columnDefinition = "TEXT[]")
    private String[] hotelImage;

    @Column(columnDefinition = "TEXT[]")
    private String[] hotelAmenities;

    @Embedded
    private HotelContactInfo contactInfo;

}
