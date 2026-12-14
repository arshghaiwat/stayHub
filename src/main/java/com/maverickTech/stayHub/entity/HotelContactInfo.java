package com.maverickTech.stayHub.entity;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class HotelContactInfo {

    private String address;

    private String phoneNumber;

    private String email;

    private Double latitude;

    private Double longitude;
}
