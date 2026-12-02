package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "rentals")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RentalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderGroupId;

    @Column(nullable = false)
    private Long memberId;

    private String memberName;

    @Column(nullable = true)
    private Long tripPlanId; // 여행 일정 연동 시 저장 (단독 대여 시 null)

    private String tripTitle;

    @Column(nullable = false)
    private Long carrierId;

    private String carrierName;
    private int sizeInch;

    private LocalDate tripStart;   // 실제 대여 시작일
    private LocalDate tripEnd;     // 실제 대여 종료일
    private LocalDate blockStart;  // 재고 점유 시작일 (택배 시 -2일)
    private LocalDate blockEnd;    // 재고 점유 종료일 (택배 시 +2일)

    private String receiveMethod;  // "DELIVERY" 또는 "AIRPORT"
    private String addressOrHub;   // 배송지 주소 또는 공항/역 지점
    private int totalPrice;

    private String status; // "RESERVED", "IN_USE", "COMPLETED", "CANCELED"

    public boolean isHasTripPlan() {
        return this.tripPlanId != null;
    }

    public boolean isDelivery() {
        return "DELIVERY".equals(this.receiveMethod);
    }

    public String getReceiveMethodLabel() {
        return isDelivery() ? "왕복 택배 배송" : "직접 가서 수령/반납";
    }

    public boolean isReserved() {
        return "RESERVED".equals(this.status);
    }

    public boolean isInUse() {
        return "IN_USE".equals(this.status);
    }

    public String getStatusLabel() {
        if ("RESERVED".equals(this.status)) return "예약 확정";
        if ("IN_USE".equals(this.status)) return "발송/대여중";
        if ("COMPLETED".equals(this.status)) return "반납 완료";
        if ("CANCELED".equals(this.status)) return "예약 취소";
        return this.status;
    }
}