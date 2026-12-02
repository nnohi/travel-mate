package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "trip_plans")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class TripPlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private String title;

    private String country;
    private String city;
    private Double latitude;
    private Double longitude;
    private String timezone;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private int totalBudget; // 목표 총 예산 (원)

    @Column(length = 1000)
    private String memo;

    private String departurePlace; // 출발지 (예: 인천국제공항)
    private String arrivalPlace;   // 도착지 (예: 나리타국제공항)

    // 기존 11개 인자 생성자 호환 유지
    public TripPlanEntity(Long id, Long memberId, String title, String country, String city,
                          Double latitude, Double longitude, String timezone,
                          LocalDate startDate, LocalDate endDate, String memo) {
        this(id, memberId, title, country, city, latitude, longitude, timezone, startDate, endDate, 1000000, memo, null, null);
    }

    public long getNights() {
        if (startDate == null || endDate == null) return 0;
        return Math.max(0, ChronoUnit.DAYS.between(startDate, endDate));
    }

    public long getDays() {
        return getNights() + 1;
    }

    public int getRecommendedInch() {
        long nights = getNights();
        if (nights <= 2) return 20;
        if (nights <= 5) return 24;
        return 28;
    }
}