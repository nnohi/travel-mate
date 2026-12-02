package com.dongyang.travelProject.dto;

import com.dongyang.travelProject.entity.CarrierEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarrierDto {

    private String name;
    private String brand;
    private int sizeInch;
    private String color;
    private int dailyPrice;
    private String imageUrl;
    private String description;

    // 캐리어 등록 폼의 값 -> CarrierEntity
    public CarrierEntity toEntity() {
        return new CarrierEntity(null, name, brand, sizeInch, color, dailyPrice, imageUrl, description);
    }
}
