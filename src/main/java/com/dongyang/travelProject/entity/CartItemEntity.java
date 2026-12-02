package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "cart_items")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class CartItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = true)
    private Long tripPlanId; // 선택 연동 (단독 대여 시 null)

    private String tripTitle;

    @Column(nullable = false)
    private Long carrierId;

    private String carrierName;
    private int sizeInch;

    private LocalDate rentalStart;
    private LocalDate rentalEnd;

    private String receiveMethod; // "DELIVERY"(택배배송) 또는 "AIRPORT"(직접수령)
    private String addressOrHub;  // 배송지 주소 또는 공항/역 지점
    private int shippingFee;
    private int totalPrice;

    public boolean isDelivery() {
        return "DELIVERY".equals(this.receiveMethod);
    }

    public String getReceiveMethodLabel() {
        return isDelivery() ? "왕복 택배 배송 (+6,000원)" : "직접 가서 수령/반납 (무료)";
    }
}