package com.maverickTech.stayHub.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelPriceDto {

    private Long hotelId;
    private String hotelName;
    private String hotelCity;
    private String[] hotelImage;
    private Double price;

}
