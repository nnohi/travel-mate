package com.dongyang.travelProject.service;

import com.dongyang.travelProject.dto.LocationDto;
import com.dongyang.travelProject.dto.TravelInfoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TravelInfoService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private LocationSearchService locationSearchService;

    // 나라별 도시 검색 결과 캐시 (국가코드 -> 도시 목록) : 같은 나라를 다시 검색하면 바로 보여줌
    private final Map<String, List> countryCityCache = new ConcurrentHashMap<>();

    // 도시 좌표 검색용 (타임아웃: 한 도시가 느려도 전체가 멈추지 않게)
    private final RestTemplate geoRestTemplate = createGeoRestTemplate();

    private static RestTemplate createGeoRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        return new RestTemplate(factory);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private HttpEntity browserHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "Mozilla/5.0");
        return new HttpEntity(headers);
    }

    // 북한 관련 키워드 판별
    private boolean isNorthKoreaKeyword(String text) {
        if (text == null) return false;
        String lower = text.trim().toLowerCase();
        List bannedWords = List.of(
                "북한", "평양", "개성", "금강산", "원산", "함흥", "청진", "신의주", "남포", "사리원",
                "조선민주", "north korea", "pyongyang", "dprk"
        );
        for (Object word : bannedWords) {
            if (lower.contains(word.toString())) {
                return true;
            }
        }
        return false;
    }

    // 1. 국내 + 해외 도시/국가 실시간 통합 검색 (자동완성용)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public List searchLocations(String keyword) {
        List results = new ArrayList();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        String kw = keyword.trim();

        // 북한 검색어는 정상 여행지 자동완성에서 제외
        if (isNorthKoreaKeyword(kw)) {
            return results;
        }

        // 국내 주요 여행지 우선 매칭
        for (Object obj : getDomesticPresetCities()) {
            if (obj instanceof Map) {
                Map dom = (Map) obj;
                String city = dom.get("city").toString();
                String admin1 = dom.get("admin1").toString();
                if (city.contains(kw) || admin1.contains(kw) || "대한민국".equals(kw) || "한국".equals(kw) || "국내".equals(kw)) {
                    results.add(dom);
                }
            }
        }

        // 나라 이름으로 검색한 경우(예: 일본, 프랑스, Japan) -> 그 나라 주요 도시 목록
        if (results.isEmpty()) {
            results.addAll(searchCitiesOfCountry(kw));
        }

        // 전 세계 도시/국가 API 실시간 검색
        try {
            String encoded = URLEncoder.encode(kw, StandardCharsets.UTF_8);
            URI uri = URI.create("https://geocoding-api.open-meteo.com/v1/search?name="
                    + encoded + "&count=10&language=ko&format=json");

            Map response = restTemplate.getForObject(uri, Map.class);
            List apiResults = new ArrayList();   // API 결과만 따로 모았다가 인구 많은 순으로 정렬해서 붙임
            if (response != null && response.get("results") instanceof List) {
                List items = (List) response.get("results");
                for (Object obj : items) {
                    if (obj instanceof Map) {
                        Map item = (Map) obj;
                        String city = item.get("name") != null ? item.get("name").toString() : "";
                        String country = item.get("country") != null ? item.get("country").toString() : "";
                        String countryCode = item.get("country_code") != null ? item.get("country_code").toString() : "";
                        String admin1 = item.get("admin1") != null ? item.get("admin1").toString() : "";
                        double lat = toDouble(item.get("latitude"), 37.5665);
                        double lon = toDouble(item.get("longitude"), 126.9780);
                        String tz = item.get("timezone") != null ? item.get("timezone").toString() : "Asia/Seoul";

                        // 북한(KP) 검색 결과 제외
                        if ("KP".equalsIgnoreCase(countryCode)
                                || country.contains("조선민주")
                                || "North Korea".equalsIgnoreCase(country)) {
                            continue;
                        }

                        // 작은 마을·산·동네 같은 지명은 제외 (예: 경북의 'Pusan', 경남의 'Puch'ŏn')
                        double population = toDouble(item.get("population"), 0);
                        String featureCode = item.get("feature_code") != null ? item.get("feature_code").toString() : "";
                        if (!isRealCity(population, featureCode)) {
                            continue;
                        }

                        if (!city.isEmpty() && !containsCity(results, city, countryCode)
                                && !containsCity(apiResults, city, countryCode)) {
                            Map map = new HashMap();
                            map.put("city", city);
                            map.put("country", country.isEmpty() ? "해외" : country);
                            map.put("countryCode", countryCode);
                            map.put("admin1", admin1);
                            map.put("latitude", lat);
                            map.put("longitude", lon);
                            map.put("timezone", tz);
                            map.put("population", population);
                            apiResults.add(map);
                        }
                    }
                }
            }
            // 인구가 많은 도시가 위로 오게 정렬 (출발지는 목록의 첫 번째를 쓰기 때문)
            Collections.sort(apiResults, new Comparator<Map>() {
                @Override
                public int compare(Map a, Map b) {
                    return Double.compare(toDouble(b.get("population"), 0), toDouble(a.get("population"), 0));
                }
            });
            results.addAll(apiResults);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }

    // 실제 도시인지 판단: 인구 1천 명 이상이거나, 수도·행정 중심지(PPLC, PPLA, PPLA2)이면 도시로 봄
    // (인구 정보가 없는 작은 마을·산·동네 이름은 제외. 인터라켄처럼 작은 관광 도시는 남도록 기준을 1천 명으로)
    private boolean isRealCity(double population, String featureCode) {
        if (population >= 1000) return true;
        return "PPLC".equals(featureCode) || "PPLA".equals(featureCode) || "PPLA2".equals(featureCode);
    }

    // 나라 이름 검색 -> 그 나라 주요 도시들의 좌표를 찾아 목록으로 반환
    @SuppressWarnings({"rawtypes", "unchecked"})
    private List searchCitiesOfCountry(String keyword) {
        LocationDto country = locationSearchService.findCountry(keyword);
        if (country == null) return new ArrayList();

        String code = locationSearchService.getCountryCode(country.getEngName());
        if (code == null || "KR".equals(code) || "KP".equals(code)) return new ArrayList();

        List cached = countryCityCache.get(code);
        if (cached != null) return cached;

        List<String> cities = locationSearchService.getMajorCities(country.getEngName(), 12);

        // 도시마다 좌표 API 를 호출해서 목록에 담기 (찾지 못한 도시는 건너뜀)
        List list = new ArrayList();
        for (String city : cities) {
            Map cityMap = geocodeCityInCountry(city, code, country.getKorName());
            if (cityMap != null) {
                list.add(cityMap);
            }
        }

        if (!list.isEmpty()) {
            countryCityCache.put(code, list); // 성공한 결과만 저장
        }
        return list;
    }

    // 도시 이름 + 국가코드로 좌표 검색 (countryCode 파라미터로 그 나라 안에서만 찾음)
    @SuppressWarnings("rawtypes")
    private Map geocodeCityInCountry(String city, String code, String korCountry) {
        try {
            String encoded = URLEncoder.encode(city, StandardCharsets.UTF_8);
            URI uri = URI.create("https://geocoding-api.open-meteo.com/v1/search?name=" + encoded
                    + "&count=5&language=ko&format=json&countryCode=" + code);
            Map response = geoRestTemplate.getForObject(uri, Map.class);
            List items = null;
            if (response != null && response.get("results") instanceof List) {
                items = (List) response.get("results");
            }
            if (items != null && !items.isEmpty()) {
                // 같은 이름 지명이 여러 개면 인구가 가장 많은 곳(진짜 도시)을 고름
                Map first = (Map) items.get(0);
                for (Object obj : items) {
                    Map candidate = (Map) obj;
                    if (toDouble(candidate.get("population"), 0) > toDouble(first.get("population"), 0)) {
                        first = candidate;
                    }
                }
                String name = first.get("name") != null ? first.get("name").toString() : city;
                String countryName = first.get("country") != null ? first.get("country").toString() : korCountry;
                String admin1 = first.get("admin1") != null ? first.get("admin1").toString() : "";
                double lat = toDouble(first.get("latitude"), 0);
                double lon = toDouble(first.get("longitude"), 0);
                String tz = first.get("timezone") != null ? first.get("timezone").toString() : "UTC";
                return createCityMap(name, countryName, code, admin1, lat, lon, tz);
            }
        } catch (Exception e) {
            System.out.println("[도시 좌표 검색 실패] " + city + " : " + e.getMessage());
        }
        return null;
    }

    // 이미 목록에 같은 도시(이름 + 국가코드)가 있는지
    @SuppressWarnings("rawtypes")
    private boolean containsCity(List results, String city, String countryCode) {
        for (Object obj : results) {
            if (obj instanceof Map) {
                Map m = (Map) obj;
                if (city.equals(m.get("city"))
                        && countryCode.equalsIgnoreCase(String.valueOf(m.get("countryCode")))) {
                    return true;
                }
            }
        }
        return false;
    }

    // 2. 선택한 도시의 실시간 날씨 + 환율 + 비행시간 + 비자 + 물가 통합 조회
    @SuppressWarnings("rawtypes")
    public TravelInfoDto getTravelInfo(String city, String country, String countryCode,
                                       Double lat, Double lon, String timezone, String from) {
        String resolvedCity = (city == null || city.isBlank()) ? "도쿄" : city.trim();
        String resolvedCountry = country;
        String resolvedCode = countryCode;
        Double resolvedLat = lat;
        Double resolvedLon = lon;
        String resolvedTz = timezone;

        // 1차 방어: 북한 키워드 또는 KP 코드 입력 시 즉시 여행금지 결과 반환 (절대 국내로 처리하지 않음)
        if ("KP".equalsIgnoreCase(resolvedCode)
                || isNorthKoreaKeyword(resolvedCity)
                || isNorthKoreaKeyword(resolvedCountry)) {
            return createRestrictedDto(resolvedCity);
        }

        // 검색창에서 직접 엔터를 눌러 좌표 없이 들어온 경우 API 검색
        if (resolvedLat == null || resolvedLon == null || resolvedCode == null || resolvedCode.isBlank()) {
            List searched = searchLocations(resolvedCity);
            if (!searched.isEmpty() && searched.get(0) instanceof Map) {
                Map first = (Map) searched.get(0);
                resolvedCity = first.get("city").toString();
                resolvedCountry = first.get("country").toString();
                resolvedCode = first.get("countryCode").toString();
                resolvedLat = ((Number) first.get("latitude")).doubleValue();
                resolvedLon = ((Number) first.get("longitude")).doubleValue();
                resolvedTz = first.get("timezone").toString();
            } else {
                // 혹시 API 상에서 북한(KP) 소도시인지 추가 확인
                if (checkIfNorthKoreaInApi(resolvedCity)) {
                    return createRestrictedDto(resolvedCity);
                }
                // 오타 또는 존재하지 않는 도시/국가인 경우 서울로 대체하지 않고 '검색 결과 없음' 반환
                return createNotFoundDto(resolvedCity);
            }
        }

        if ("KP".equalsIgnoreCase(resolvedCode)) {
            return createRestrictedDto(resolvedCity);
        }

        if (resolvedCode == null || resolvedCode.isBlank()) {
            resolvedCode = "대한민국".equals(resolvedCountry) ? "KR" : "UN";
        }
        if (resolvedCountry == null || resolvedCountry.isBlank()) {
            resolvedCountry = "KR".equalsIgnoreCase(resolvedCode) ? "대한민국" : "해외 여행지";
        }
        if (resolvedTz == null || resolvedTz.isBlank()) {
            resolvedTz = "Asia/Seoul";
        }

        boolean isDomestic = "KR".equalsIgnoreCase(resolvedCode) || "대한민국".equals(resolvedCountry);

        // (A) 실시간 날씨 API 호출 (Open-Meteo Forecast API)
        String weatherStatus = "맑음";
        String temperature = "18.5°C";
        String windspeed = "8.0 km/h";
        try {
            URI weatherUri = URI.create("https://api.open-meteo.com/v1/forecast?latitude="
                    + resolvedLat + "&longitude=" + resolvedLon + "&current_weather=true");
            Map wRes = restTemplate.getForObject(weatherUri, Map.class);
            if (wRes != null && wRes.get("current_weather") instanceof Map) {
                Map cw = (Map) wRes.get("current_weather");
                temperature = cw.get("temperature") + "°C";
                windspeed = cw.get("windspeed") + " km/h";
                int code = (int) toDouble(cw.get("weathercode"), 0);
                weatherStatus = convertWeatherCode(code);
            }
        } catch (Exception ignored) {
        }

        // (B) 국가 메타정보(통화코드·대륙) API 호출 (REST Countries API)
        String[] fallbackCurrency = getFallbackCurrency(resolvedCode);
        String currencyCode = isDomestic ? "KRW" : fallbackCurrency[0];
        String currencyName = isDomestic ? "대한민국 원" : fallbackCurrency[1];
        String region = isDomestic ? "Asia" : "Global";

        if (!isDomestic && resolvedCode.length() == 2 && !"UN".equalsIgnoreCase(resolvedCode)) {
            try {
                URI countryUri = URI.create("https://restcountries.com/v3.1/alpha/"
                        + resolvedCode + "?fields=currencies,region,translations");
                ResponseEntity resEntity = restTemplate.exchange(
                        countryUri, HttpMethod.GET, browserHeaders(), Object.class
                );
                Object body = resEntity.getBody();
                Map cRes = null;
                if (body instanceof List) {
                    List list = (List) body;
                    if (!list.isEmpty() && list.get(0) instanceof Map) {
                        cRes = (Map) list.get(0);
                    }
                } else if (body instanceof Map) {
                    cRes = (Map) body;
                }

                if (cRes != null) {
                    if (cRes.get("region") != null) {
                        region = cRes.get("region").toString();
                    }
                    if (cRes.get("translations") instanceof Map) {
                        Map trans = (Map) cRes.get("translations");
                        if (trans.get("kor") instanceof Map) {
                            Map kor = (Map) trans.get("kor");
                            if (kor.get("common") != null) {
                                resolvedCountry = kor.get("common").toString();
                            }
                        }
                    }
                    if (cRes.get("currencies") instanceof Map) {
                        Map currMap = (Map) cRes.get("currencies");
                        if (!currMap.isEmpty()) {
                            Object firstKey = currMap.keySet().iterator().next();
                            currencyCode = firstKey.toString();
                            if (currMap.get(firstKey) instanceof Map) {
                                Map currDetail = (Map) currMap.get(firstKey);
                                if (currDetail.get("name") != null) {
                                    currencyName = currDetail.get("name").toString();
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // (C) 실시간 환율 API 호출 (Open Exchange Rate API)
        String currencyInfo = buildLiveCurrencyInfo(isDomestic, currencyCode, currencyName);

        // (D) 좌표 거리 기반 비행/이동 시간 계산
        // 출발지 정하기
        // 기본: 국내 여행은 서울(서울시청), 해외 여행은 인천국제공항
        String originName = isDomestic ? "서울" : "인천국제공항";
        double originLat = isDomestic ? 37.5665 : 37.4602;
        double originLon = isDomestic ? 126.9780 : 126.4407;
        String originCode = "KR";
        String fromNotice = "";

        // 사용자가 출발지를 입력했으면 그 장소를 검색해서 좌표를 얻음
        if (from != null && !from.isBlank()) {
            List fromResults = searchLocations(from.trim());
            if (!fromResults.isEmpty() && fromResults.get(0) instanceof Map) {
                Map fromPlace = (Map) fromResults.get(0);
                originName = fromPlace.get("city").toString();
                originLat = toDouble(fromPlace.get("latitude"), originLat);
                originLon = toDouble(fromPlace.get("longitude"), originLon);
                originCode = String.valueOf(fromPlace.get("countryCode"));
            } else {
                fromNotice = " ※ 출발지 '" + from.trim() + "'를 찾지 못해 기본 출발지로 계산";
            }
        }

        double distanceKm = calculateDistanceKm(originLat, originLon, resolvedLat, resolvedLon);
        // 출발지와 여행지가 같은 나라면 육로/국내선, 다른 나라면 국제선 비행시간
        boolean sameCountry = originCode.equalsIgnoreCase(resolvedCode);
        String flightTime = buildFlightTime(sameCountry, distanceKm, originName, resolvedCity, resolvedCode) + fromNotice;

        // (E) 비자 · 체감 물가 · 전압 · 추천 캐리어 분석
        String visaInfo = buildVisaInfo(isDomestic, resolvedCode, region);
        String priceLevel = buildPriceLevel(isDomestic, resolvedCode, region);
        String voltageInfo = buildVoltageInfo(isDomestic, resolvedCode, region);
        String recommendedCarrier = buildRecommendedCarrier(isDomestic, distanceKm);

        return new TravelInfoDto(
                resolvedCity, resolvedCountry, resolvedCode, "",
                resolvedLat, resolvedLon, resolvedTz, isDomestic,
                false, false, "",
                weatherStatus, temperature, windspeed,
                flightTime, visaInfo, currencyInfo, priceLevel, voltageInfo, recommendedCarrier
        );
    }

    @SuppressWarnings("rawtypes")
    private boolean checkIfNorthKoreaInApi(String keyword) {
        try {
            String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            URI uri = URI.create("https://geocoding-api.open-meteo.com/v1/search?name="
                    + encoded + "&count=3&language=ko&format=json");
            Map response = restTemplate.getForObject(uri, Map.class);
            List items = null;
            if (response != null && response.get("results") instanceof List) {
                items = (List) response.get("results");
            }
            if (items != null && !items.isEmpty()) {
                if (items.get(0) instanceof Map) {
                    Map first = (Map) items.get(0);
                    String cc = first.get("country_code") != null ? first.get("country_code").toString() : "";
                    return "KP".equalsIgnoreCase(cc);
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private TravelInfoDto createRestrictedDto(String keyword) {
        return new TravelInfoDto(
                keyword, "북한 (조선민주주의인민공화국)", "KP", "",
                39.0392, 125.7625, "Asia/Pyongyang", false,
                false, true,
                "북한(KP)은 대한민국 남북교류협력법 및 여권법상 일반 관광 목적의 방문이 금지된 지역입니다. 다른 국내외 여행지를 검색해 주세요.",
                "-", "-", "-", "운항 및 육로 이동 불가",
                "여행금지 국가 (일반 관광 목적 방문 불가)", "-", "-", "-", "-"
        );
    }

    private TravelInfoDto createNotFoundDto(String keyword) {
        return new TravelInfoDto(
                keyword, "", "", "",
                0.0, 0.0, "", false,
                true, false,
                "'" + keyword + "'에 대한 검색 결과가 없습니다. 도시명이나 국가명 철자(예: 도쿄, 오사카, 파리, 제주, 부산)를 다시 확인해 주세요.",
                "-", "-", "-", "-", "-", "-", "-", "-", "-"
        );
    }

    private String[] getFallbackCurrency(String code) {
        if (code == null) return new String[]{"USD", "미국 달러"};
        switch (code.toUpperCase()) {
            case "KR": return new String[]{"KRW", "대한민국 원"};
            case "JP": return new String[]{"JPY", "일본 엔"};
            case "VN": return new String[]{"VND", "베트남 동"};
            case "TH": return new String[]{"THB", "태국 바트"};
            case "CN": return new String[]{"CNY", "중국 위안"};
            case "TW": return new String[]{"TWD", "신타이완 달러"};
            case "HK": return new String[]{"HKD", "홍콩 달러"};
            case "MO": return new String[]{"MOP", "마카오 파타카"};
            case "SG": return new String[]{"SGD", "싱가포르 달러"};
            case "MY": return new String[]{"MYR", "말레이시아 링깃"};
            case "PH": return new String[]{"PHP", "필리핀 페소"};
            case "ID": return new String[]{"IDR", "인도네시아 루피아"};
            case "IN": return new String[]{"INR", "인도 루피"};
            case "FR": case "DE": case "IT": case "ES": case "NL": case "BE":
            case "AT": case "PT": case "GR": case "FI": case "IE":
                return new String[]{"EUR", "유로"};
            case "GB": return new String[]{"GBP", "영국 파운드"};
            case "CH": return new String[]{"CHF", "스위스 프랑"};
            case "AU": return new String[]{"AUD", "호주 달러"};
            case "NZ": return new String[]{"NZD", "뉴질랜드 달러"};
            case "CA": return new String[]{"CAD", "캐나다 달러"};
            case "US": case "GU": return new String[]{"USD", "미국 달러"};
            case "TR": return new String[]{"TRY", "튀르키예 리라"};
            case "AE": return new String[]{"AED", "아랍에미리트 디르함"};
            default: return new String[]{"USD", "현지 통화 (USD 기준)"};
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private String buildLiveCurrencyInfo(boolean isDomestic, String currencyCode, String currencyName) {
        if (isDomestic || "KRW".equalsIgnoreCase(currencyCode)) {
            return "대한민국 원 (KRW) · 국내 여행으로 별도 환전 불필요";
        }
        try {
            URI rateUri = URI.create("https://open.er-api.com/v6/latest/" + currencyCode.toUpperCase());
            ResponseEntity resEntity = restTemplate.exchange(
                    rateUri, HttpMethod.GET, browserHeaders(), Map.class
            );
            Object krwValue = null;
            if (resEntity.getBody() instanceof Map) {
                Map res = (Map) resEntity.getBody();
                if (res.get("rates") instanceof Map) {
                    Map rates = (Map) res.get("rates");
                    krwValue = rates.get("KRW");
                }
            }
            if (krwValue instanceof Number) {
                double krwRate = ((Number) krwValue).doubleValue();
                if ("JPY".equalsIgnoreCase(currencyCode) || "VND".equalsIgnoreCase(currencyCode) || "IDR".equalsIgnoreCase(currencyCode)) {
                    long per100 = Math.round(krwRate * 100);
                    return currencyName + " (" + currencyCode + ") · 실시간 100 " + currencyCode + " ≈ " + String.format("%,d", per100) + "원";
                } else {
                    long per1 = Math.round(krwRate);
                    return currencyName + " (" + currencyCode + ") · 실시간 1 " + currencyCode + " ≈ " + String.format("%,d", per1) + "원";
                }
            }
        } catch (Exception ignored) {
        }
        return currencyName + " (" + currencyCode + ") · 현지 통화 사용";
    }

    // sameCountry : 출발지와 여행지가 같은 나라인지 (같으면 육로·국내선, 다르면 국제선)
    private String buildFlightTime(boolean sameCountry, double distanceKm,
                                   String originName, String cityName, String countryCode) {
        String km = String.format("%,d", Math.round(distanceKm));
        String route = originName + " → " + cityName + " · ";
        if (sameCountry) {
            if (distanceKm < 30) {
                return route + "같은 도시·근교 (대중교통 약 1시간 이내)";
            }
            if (distanceKm > 380) {
                return route + "국내선 항공 약 1시간 10분 (직선거리 약 " + km + "km)";
            }
            String ground = "KR".equalsIgnoreCase(countryCode) ? "KTX / 고속버스 / 자차" : "기차 / 버스 / 자차";
            return route + ground + " 약 2~3시간 (직선거리 약 " + km + "km)";
        }
        int totalMinutes = (int) Math.round((distanceKm / 800.0) * 60) + 35;
        int hours = totalMinutes / 60;
        int mins = totalMinutes % 60;
        return route + "직항 기준 약 " + hours + "시간 " + mins + "분 (직선거리 약 " + km + "km)";
    }

    private String buildVisaInfo(boolean isDomestic, String code, String region) {
        if (isDomestic) return "국내 여행 (비자 불필요 · 신분증 지참)";
        String c = code.toUpperCase();
        switch (c) {
            case "AF": case "IQ": case "SY": case "YE": case "LY": case "SO": case "SD":
                return "여행금지 국가 지정 지역 (외교부 해외안전여행 공지 확인 필수)";
            case "JP": return "무비자 90일 (Visit Japan Web 사전 등록 권장)";
            case "US": case "GU": return "ESTA 전자여행허가 사전 승인 필수 (최대 90일 체류)";
            case "AU": return "ETA 전용 앱 전자비자 사전 발급 필수 (최대 90일)";
            case "NZ": return "NZeTA 전자여행허가 사전 발급 필수";
            case "CA": return "eTA 전자여행허가 사전 발급 필수 (항공 입국 시)";
            case "GB": return "UK ETA 전자여행허가 확인 필요 (무비자 최대 6개월)";
            case "VN": return "무비자 최대 45일 체류 가능 (여권 유효기간 6개월 이상)";
            case "TH": case "SG": case "MY": case "TW": case "HK": case "MO":
                return "무비자 30~90일 체류 가능 (입국신고서 온라인 작성 확인)";
            case "CN": return "무비자 30일 한시 허용 (방문 목적 및 최신 외교부 공지 확인)";
            case "PH": return "무비자 30일 체류 가능 (이 트래블 eTravel 사전 등록 필수)";
            default:
                if ("Europe".equalsIgnoreCase(region)) {
                    return "솅겐협약 기준 무비자 90일 체류 가능 (ETIAS 시행 여부 확인)";
                }
                return "대한민국 여권 기준 무비자 협정 또는 도착비자 대상 (외교부 해외안전여행 확인)";
        }
    }

    private String buildPriceLevel(boolean isDomestic, String code, String region) {
        if (isDomestic) return "국내 표준 물가 (카드·간편결제 100% 사용 가능)";
        String c = code.toUpperCase();
        if (List.of("VN", "TH", "PH", "ID", "MY", "IN", "KH", "LA").contains(c)) {
            return "한국 대비 약 50~65% 수준 (식비·교통비 매우 저렴, 소액 현금 권장)";
        }
        if (List.of("US", "CH", "GB", "FR", "IT", "DE", "ES", "AU", "SG", "NO", "IS").contains(c)
                || "Europe".equalsIgnoreCase(region)) {
            return "한국 대비 약 1.3~1.6배 (외식·숙박 물가 높음, 미주권은 팁 15~20% 문화)";
        }
        if ("JP".equals(c) || "TW".equals(c)) {
            return "한국과 비슷하거나 소폭 저렴 (교통패스 및 트래블카드 활용 추천)";
        }
        return "한국과 유사한 수준 (해외결제 수수료 무료 트래블카드 권장)";
    }

    private String buildVoltageInfo(boolean isDomestic, String code, String region) {
        if (isDomestic) return "220V / 60Hz (한국 표준 플러그 그대로 사용)";
        String c = code.toUpperCase();
        if (List.of("JP", "US", "CA", "TW", "PH", "GU").contains(c)) {
            return "100V~120V (11자 돼지코 어댑터 필수 지참)";
        }
        if (List.of("GB", "HK", "SG", "MY").contains(c)) {
            return "220V~240V (3구 사각 BF타입 멀티 어댑터 필요)";
        }
        if ("AU".equals(c) || "NZ".equals(c)) {
            return "230V~240V (삼발이 O타입 어댑터 필요)";
        }
        return "220V~230V (한국 2구 플러그 호환 가능, 멀티 어댑터 권장)";
    }

    private String buildRecommendedCarrier(boolean isDomestic, double distanceKm) {
        if (isDomestic || distanceKm < 1800) {
            return "20인치 기내용 또는 24인치 화물용 (1~4일 단거리 최적)";
        }
        if (distanceKm < 5000) {
            return "24인치 ~ 26인치 확장형 캐리어 (4~6일 중거리 최적)";
        }
        return "28인치 대형 화물용 캐리어 (장거리 비행·기념품 수납 최적)";
    }

    private double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private String convertWeatherCode(int code) {
        if (code == 0) return "맑음";
        if (code <= 3) return "구름 조금";
        if (code <= 48) return "안개";
        if (code <= 67) return "비";
        if (code <= 77) return "눈";
        return "소나기";
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private List getDomesticPresetCities() {
        List list = new ArrayList();
        list.add(createCityMap("서울", "대한민국", "KR", "서울특별시", 37.5665, 126.9780, "Asia/Seoul"));
        list.add(createCityMap("제주시", "대한민국", "KR", "제주특별자치도", 33.4996, 126.5312, "Asia/Seoul"));
        list.add(createCityMap("서귀포시", "대한민국", "KR", "제주특별자치도", 33.2541, 126.5601, "Asia/Seoul"));
        list.add(createCityMap("부산", "대한민국", "KR", "부산광역시", 35.1796, 129.0756, "Asia/Seoul"));
        list.add(createCityMap("강릉", "대한민국", "KR", "강원특별자치도", 37.7519, 128.8761, "Asia/Seoul"));
        list.add(createCityMap("여수", "대한민국", "KR", "전라남도", 34.7604, 127.6622, "Asia/Seoul"));
        list.add(createCityMap("경주", "대한민국", "KR", "경상북도", 35.8562, 129.2247, "Asia/Seoul"));
        list.add(createCityMap("전주", "대한민국", "KR", "전북특별자치도", 35.8242, 127.1480, "Asia/Seoul"));
        list.add(createCityMap("속초", "대한민국", "KR", "강원특별자치도", 38.2070, 128.5918, "Asia/Seoul"));
        return list;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Map createCityMap(String city, String country, String code, String admin1,
                              double lat, double lon, String tz) {
        Map m = new HashMap();
        m.put("city", city);
        m.put("country", country);
        m.put("countryCode", code);
        m.put("admin1", admin1);
        m.put("latitude", lat);
        m.put("longitude", lon);
        m.put("timezone", tz);
        return m;
    }

    // 숫자 값이면 double 로 바꾸고, 아니면 기본값을 돌려줌
    private double toDouble(Object value, double defaultValue) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return defaultValue;
    }
}
