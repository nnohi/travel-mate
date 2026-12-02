package com.dongyang.travelProject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TravelInfoDto {
    private String cityName;           // 도시명
    private String countryName;        // 국가명
    private String countryCode;        // 국가코드
    private String admin1;             // 지역/주
    private Double latitude;           // 위도
    private Double longitude;          // 경도
    private String timezone;           // 시간대
    private boolean domestic;          // 국내 여행 여부
    private boolean notFound;          // 검색 결과 없음(오타/없는 지역) 여부
    private boolean restricted;        // 여행금지 국가(북한 등) 여부
    private String alertMessage;       // 안내/경고 메시지

    private String weatherStatus;      // 실시간 날씨 상태
    private String temperature;        // 현재 기온
    private String windspeed;          // 풍속
    private String flightTime;         // 예상 이동/비행시간
    private String visaInfo;           // 비자 및 입국 요건
    private String currencyInfo;       // 통화 및 실시간 원화 환율
    private String priceLevel;         // 체감 물가 및 현지 팁
    private String voltageInfo;        // 전압 및 콘센트 정보
    private String recommendedCarrier; // 맞춤 추천 캐리어 규격
}