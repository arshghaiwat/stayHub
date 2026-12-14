package com.maverickTech.stayHub.dto;

import com.maverickTech.stayHub.entity.HotelContactInfo;
import com.maverickTech.stayHub.entity.User;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class HotelDto {

    private Long hotelId;

    private List<RoomTypeDto> roomType = new ArrayList<>();

    @NotBlank(message = "Hotel name is required")
    @Size(min = 3, max = 100,
            message = "Hotel name must be between 3 and 100 characters")
    private String hotelName;

    @NotBlank(message = "Hotel city is required")
    @Size(min = 2, max = 50,
            message = "Hotel city must be between 2 and 50 characters")
    private String hotelCity;

    @NotNull(message = "Hotel active status is required")
    private Boolean hotelActiveStatus;

    @NotEmpty(message = "At least one hotel image is required")
    private String[] hotelImage;

    @NotEmpty(message = "At least one hotel amenity is required")
    private String[] hotelAmenities;

    @NotNull(message = "Contact information is required")
    private HotelContactInfo contactInfo;

    private User owner;
}