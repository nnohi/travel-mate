package com.dongyang.travelProject.dto;

import com.dongyang.travelProject.entity.TripPlanEntity;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TripPlanDto {

    private String title;
    private String country;
    private String city;
    private Double latitude;
    private Double longitude;
    private String timezone;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalBudget;
    private String memo;
    private String departurePlace; // 출발지
    private String arrivalPlace;   // 도착지

    // 여행 만들기 폼의 값 -> TripPlanEntity
    // 비어 있는 칸은 예전 폼 처리 코드와 같은 기본값(서울 좌표, Asia/Seoul, 예산 100만원)을 넣는다.
    public TripPlanEntity toEntity(Long memberId) {
        double lat = (latitude == null) ? 37.5665 : latitude;
        double lon = (longitude == null) ? 126.9780 : longitude;
        String tz = (timezone == null || timezone.isBlank()) ? "Asia/Seoul" : timezone;
        int budget = (totalBudget == null) ? 1000000 : totalBudget;
        // 출발지/도착지는 선택 입력: 빈칸이면 null 로 저장 (화면에서 안 보이게)
        String departure = (departurePlace == null || departurePlace.isBlank()) ? null : departurePlace.trim();
        String arrival = (arrivalPlace == null || arrivalPlace.isBlank()) ? null : arrivalPlace.trim();
        return new TripPlanEntity(null, memberId, title, country, city,
                lat, lon, tz, startDate, endDate, budget, memo, departure, arrival);
    }
}
