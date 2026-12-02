package com.dongyang.travelProject.dto;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RentalRequestDto {

    private Long carrierId;
    private Long tripPlanId;
    private LocalDate rentalStart;
    private LocalDate rentalEnd;
    private String receiveMethod;
    private String deliveryAddress;
    private String pickupHub;
}
