package com.maverickTech.stayHub.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name="room_type")
public class RoomType {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long roomTypeId;

        @ManyToOne
        @JoinColumn(name="hotel_id", nullable = false)
        private Hotel hotel;

        @Column(nullable = false)
        private String roomType;

        @Column(nullable = false, precision = 10, scale = 2)
        private BigDecimal basePrice;

        @CreationTimestamp
        @Column(updatable = false)
        private LocalDateTime roomTypecreatedAt;

        @UpdateTimestamp
        private LocalDateTime roomTypeupdatedAt;

        @Column(columnDefinition = "TEXT[]")
        private String[] roomTypeAmenities;

        @Column(columnDefinition = "TEXT[]")
        private String[] roomTypePhotos;

        @Column(nullable = false)
        private Integer roomTypeTotalCount;

        @Column(nullable = false)
        private Integer roomTypeCapacity;

}
