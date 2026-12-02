package com.dongyang.travelProject.service;

import com.dongyang.travelProject.dto.LocationDto;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class LocationSearchService {

    private final RestTemplate restTemplate = createRestTemplate();
    private List<LocationDto> cachedCountries = new ArrayList<>();
    private final Map<String, List<String>> cityCache = new ConcurrentHashMap<>();
    // 영문 국가명 -> 국가코드(JP, US ...) : 여행 정보 검색에서 나라별 도시를 찾을 때 사용
    private final Map<String, String> countryCodes = new ConcurrentHashMap<>();

    // 외부 API 가 느려도 화면이 멈추지 않도록 타임아웃 설정
    private static RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(15000);
        return new RestTemplate(factory);
    }

    // REST Countries 의 국가명 -> CountriesNow 가 쓰는 국가명이 다른 경우 보정
    private static final Map<String, String> COUNTRY_ALIAS = new HashMap<>();
    static {
        COUNTRY_ALIAS.put("United States", "United States");
        COUNTRY_ALIAS.put("Czechia", "Czech Republic");
        COUNTRY_ALIAS.put("Myanmar", "Myanmar");
        COUNTRY_ALIAS.put("DR Congo", "Democratic Republic of the Congo");
        COUNTRY_ALIAS.put("Republic of the Congo", "Congo");
        COUNTRY_ALIAS.put("Ivory Coast", "Cote d'Ivoire");
        COUNTRY_ALIAS.put("Cape Verde", "Cabo Verde");
        COUNTRY_ALIAS.put("Russia", "Russian Federation");
        COUNTRY_ALIAS.put("Vietnam", "Viet Nam");
        COUNTRY_ALIAS.put("Laos", "Lao People's Democratic Republic");
        COUNTRY_ALIAS.put("South Korea", "Korea, Republic of");
        COUNTRY_ALIAS.put("Turkey", "Turkiye");
        COUNTRY_ALIAS.put("Eswatini", "Swaziland");
        COUNTRY_ALIAS.put("East Timor", "Timor-Leste");
        COUNTRY_ALIAS.put("Palestine", "Palestinian Territory");
    }

    // 외부 도시 API 가 막히거나 국가명이 안 맞을 때 쓰는 주요 여행지 백업 (수도 외 주요 도시 포함)
    private static final Map<String, List<String>> FALLBACK_CITIES = new HashMap<>();
    static {
        FALLBACK_CITIES.put("Japan", List.of("Tokyo", "Osaka", "Kyoto", "Fukuoka", "Sapporo", "Nagoya", "Yokohama", "Kobe", "Nara", "Hiroshima", "Naha", "Sendai", "Kanazawa", "Hakone", "Beppu", "Nagasaki", "Kagoshima", "Kumamoto", "Matsuyama", "Okayama"));
        FALLBACK_CITIES.put("South Korea", List.of("Seoul", "Busan", "Incheon", "Daegu", "Daejeon", "Gwangju", "Jeju", "Gyeongju", "Suwon", "Ulsan", "Jeonju", "Gangneung", "Sokcho", "Yeosu", "Pyeongtaek"));
        FALLBACK_CITIES.put("United States", List.of("New York", "Los Angeles", "San Francisco", "Las Vegas", "Chicago", "Honolulu", "Seattle", "Boston", "Washington", "Miami", "Orlando", "San Diego", "New Orleans", "Houston", "Dallas", "Atlanta", "Denver", "Philadelphia", "Portland", "Austin"));
        FALLBACK_CITIES.put("China", List.of("Beijing", "Shanghai", "Guangzhou", "Shenzhen", "Chengdu", "Hangzhou", "Xi'an", "Chongqing", "Qingdao", "Guilin", "Kunming", "Harbin", "Nanjing", "Suzhou", "Xiamen", "Zhangjiajie", "Lijiang", "Dalian"));
        FALLBACK_CITIES.put("Taiwan", List.of("Taipei", "Kaohsiung", "Taichung", "Tainan", "Hualien", "Keelung", "Hsinchu", "Chiayi"));
        FALLBACK_CITIES.put("Thailand", List.of("Bangkok", "Chiang Mai", "Phuket", "Pattaya", "Krabi", "Koh Samui", "Chiang Rai", "Hua Hin", "Ayutthaya", "Kanchanaburi", "Pai"));
        FALLBACK_CITIES.put("Vietnam", List.of("Hanoi", "Ho Chi Minh City", "Da Nang", "Nha Trang", "Hoi An", "Hue", "Da Lat", "Phu Quoc", "Sapa", "Ha Long", "Hai Phong", "Can Tho"));
        FALLBACK_CITIES.put("Philippines", List.of("Manila", "Cebu", "Boracay", "Davao", "Puerto Princesa", "Clark", "Bohol", "Baguio", "Makati", "El Nido"));
        FALLBACK_CITIES.put("Singapore", List.of("Singapore"));
        FALLBACK_CITIES.put("Malaysia", List.of("Kuala Lumpur", "Kota Kinabalu", "Penang", "Johor Bahru", "Malacca", "Langkawi", "Kuching", "Ipoh"));
        FALLBACK_CITIES.put("Indonesia", List.of("Jakarta", "Denpasar", "Bali", "Yogyakarta", "Bandung", "Surabaya", "Medan", "Lombok", "Ubud", "Makassar"));
        FALLBACK_CITIES.put("France", List.of("Paris", "Nice", "Lyon", "Marseille", "Bordeaux", "Strasbourg", "Toulouse", "Cannes", "Lille", "Nantes", "Avignon", "Montpellier"));
        FALLBACK_CITIES.put("Italy", List.of("Rome", "Milan", "Venice", "Florence", "Naples", "Turin", "Bologna", "Verona", "Pisa", "Genoa", "Palermo", "Siena", "Catania", "Bari"));
        FALLBACK_CITIES.put("Spain", List.of("Madrid", "Barcelona", "Seville", "Valencia", "Granada", "Malaga", "Bilbao", "San Sebastian", "Palma", "Toledo", "Cordoba", "Zaragoza", "Ibiza"));
        FALLBACK_CITIES.put("United Kingdom", List.of("London", "Edinburgh", "Manchester", "Liverpool", "Birmingham", "Glasgow", "Oxford", "Cambridge", "Bath", "York", "Cardiff", "Belfast", "Bristol"));
        FALLBACK_CITIES.put("Germany", List.of("Berlin", "Munich", "Frankfurt", "Hamburg", "Cologne", "Dusseldorf", "Stuttgart", "Dresden", "Heidelberg", "Nuremberg", "Leipzig", "Bremen"));
        FALLBACK_CITIES.put("Switzerland", List.of("Zurich", "Geneva", "Bern", "Lucerne", "Interlaken", "Basel", "Lausanne", "Zermatt"));
        FALLBACK_CITIES.put("Austria", List.of("Vienna", "Salzburg", "Innsbruck", "Graz", "Hallstatt", "Linz"));
        FALLBACK_CITIES.put("Czechia", List.of("Prague", "Brno", "Cesky Krumlov", "Karlovy Vary", "Ostrava", "Plzen"));
        FALLBACK_CITIES.put("Netherlands", List.of("Amsterdam", "Rotterdam", "The Hague", "Utrecht", "Eindhoven", "Haarlem"));
        FALLBACK_CITIES.put("Portugal", List.of("Lisbon", "Porto", "Faro", "Sintra", "Funchal", "Coimbra", "Braga"));
        FALLBACK_CITIES.put("Greece", List.of("Athens", "Santorini", "Mykonos", "Thessaloniki", "Heraklion", "Rhodes", "Corfu"));
        FALLBACK_CITIES.put("Turkey", List.of("Istanbul", "Ankara", "Antalya", "Izmir", "Cappadocia", "Bodrum", "Pamukkale", "Trabzon"));
        FALLBACK_CITIES.put("Australia", List.of("Sydney", "Melbourne", "Brisbane", "Perth", "Gold Coast", "Cairns", "Adelaide", "Canberra", "Hobart", "Darwin"));
        FALLBACK_CITIES.put("New Zealand", List.of("Auckland", "Queenstown", "Wellington", "Christchurch", "Rotorua", "Dunedin"));
        FALLBACK_CITIES.put("Canada", List.of("Toronto", "Vancouver", "Montreal", "Quebec City", "Calgary", "Ottawa", "Banff", "Victoria", "Edmonton", "Niagara Falls"));
        FALLBACK_CITIES.put("Mexico", List.of("Mexico City", "Cancun", "Guadalajara", "Tulum", "Oaxaca", "Playa del Carmen", "Puerto Vallarta", "Monterrey"));
        FALLBACK_CITIES.put("Brazil", List.of("Rio de Janeiro", "Sao Paulo", "Salvador", "Brasilia", "Florianopolis", "Recife", "Fortaleza", "Manaus"));
        FALLBACK_CITIES.put("India", List.of("New Delhi", "Mumbai", "Jaipur", "Agra", "Goa", "Bengaluru", "Kolkata", "Chennai", "Varanasi", "Udaipur", "Kochi"));
        FALLBACK_CITIES.put("United Arab Emirates", List.of("Dubai", "Abu Dhabi", "Sharjah"));
        FALLBACK_CITIES.put("Egypt", List.of("Cairo", "Luxor", "Alexandria", "Aswan", "Sharm El Sheikh", "Hurghada"));
        FALLBACK_CITIES.put("Morocco", List.of("Marrakech", "Casablanca", "Fes", "Rabat", "Tangier", "Chefchaouen"));
        FALLBACK_CITIES.put("Russia", List.of("Moscow", "Saint Petersburg", "Vladivostok", "Kazan", "Sochi", "Irkutsk"));
        FALLBACK_CITIES.put("Mongolia", List.of("Ulaanbaatar", "Darkhan", "Erdenet"));
        FALLBACK_CITIES.put("Cambodia", List.of("Phnom Penh", "Siem Reap", "Sihanoukville", "Battambang"));
        FALLBACK_CITIES.put("Laos", List.of("Vientiane", "Luang Prabang", "Vang Vieng", "Pakse"));
        FALLBACK_CITIES.put("Nepal", List.of("Kathmandu", "Pokhara", "Lumbini", "Bhaktapur"));
        FALLBACK_CITIES.put("Sri Lanka", List.of("Colombo", "Kandy", "Galle", "Sigiriya", "Ella"));
        FALLBACK_CITIES.put("Maldives", List.of("Male", "Hulhumale", "Maafushi"));
        FALLBACK_CITIES.put("Croatia", List.of("Zagreb", "Dubrovnik", "Split", "Zadar", "Hvar", "Pula"));
        FALLBACK_CITIES.put("Hungary", List.of("Budapest", "Debrecen", "Eger", "Szeged"));
        FALLBACK_CITIES.put("Poland", List.of("Warsaw", "Krakow", "Gdansk", "Wroclaw", "Poznan"));
        FALLBACK_CITIES.put("Sweden", List.of("Stockholm", "Gothenburg", "Malmo", "Uppsala"));
        FALLBACK_CITIES.put("Norway", List.of("Oslo", "Bergen", "Tromso", "Stavanger"));
        FALLBACK_CITIES.put("Denmark", List.of("Copenhagen", "Aarhus", "Odense"));
        FALLBACK_CITIES.put("Finland", List.of("Helsinki", "Rovaniemi", "Tampere", "Turku"));
        FALLBACK_CITIES.put("Iceland", List.of("Reykjavik", "Akureyri", "Vik"));
        FALLBACK_CITIES.put("Ireland", List.of("Dublin", "Cork", "Galway", "Limerick"));
        FALLBACK_CITIES.put("Belgium", List.of("Brussels", "Bruges", "Antwerp", "Ghent"));
    }

    // 1. 전 세계 국가 목록 조회 (REST Countries API + 북한 제외 + 백업 데이터)
    @SuppressWarnings("rawtypes")
    public List<LocationDto> getAllCountries() {
        if (!cachedCountries.isEmpty()) {
            return cachedCountries;
        }

        List<LocationDto> list = new ArrayList<>();
        try {
            URI uri = URI.create("https://restcountries.com/v3.1/independent?status=true&fields=name,translations,capital,latlng,timezones,cca2");
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0");
            HttpEntity entity = new HttpEntity(headers);

            ResponseEntity<List> responseEntity = restTemplate.exchange(uri, HttpMethod.GET, entity, List.class);
            List response = responseEntity.getBody();

            if (response != null) {
                for (Object obj : response) {
                    if (obj instanceof Map) {
                        Map item = (Map) obj;
                        Map nameMap = (Map) item.get("name");
                        String engName = nameMap != null && nameMap.get("common") != null
                                ? nameMap.get("common").toString() : "";

                        String korName = engName;
                        if (item.get("translations") instanceof Map) {
                            Map transMap = (Map) item.get("translations");
                            if (transMap.get("kor") instanceof Map) {
                                Map korMap = (Map) transMap.get("kor");
                                if (korMap.get("common") != null) {
                                    korName = korMap.get("common").toString();
                                }
                            }
                        }

                        // 대한민국 국민 일반 관광 방문 불가 국가(북한) 제외
                        if ("North Korea".equalsIgnoreCase(engName) || korName.contains("조선민주")) {
                            continue;
                        }

                        String capital = "";
                        if (item.get("capital") instanceof List) {
                            List capList = (List) item.get("capital");
                            if (!capList.isEmpty()) {
                                capital = capList.get(0).toString();
                            }
                        }

                        double lat = 37.5665;
                        double lon = 126.9780;
                        if (item.get("latlng") instanceof List) {
                            List latlng = (List) item.get("latlng");
                            if (latlng.size() >= 2) {
                                lat = ((Number) latlng.get(0)).doubleValue();
                                lon = ((Number) latlng.get(1)).doubleValue();
                            }
                        }

                        String tz = "Asia/Seoul";
                        if (item.get("timezones") instanceof List) {
                            List tzList = (List) item.get("timezones");
                            if (!tzList.isEmpty()) {
                                tz = tzList.get(0).toString();
                            }
                        }

                        if (!engName.isEmpty() && item.get("cca2") != null) {
                            countryCodes.put(engName, item.get("cca2").toString().toUpperCase());
                        }
                        if (!engName.isEmpty()) {
                            list.add(new LocationDto(korName, engName, capital, lat, lon, tz));
                        }
                    }
                }
            }
            // 한글 국가명 가나다순 정렬
            Collections.sort(list, new Comparator<LocationDto>() {
                @Override
                public int compare(LocationDto a, LocationDto b) {
                    return a.getKorName().compareTo(b.getKorName());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 외부 API 차단 시 주요 여행 국가 백업
        if (list.isEmpty()) {
            list.add(new LocationDto("대한민국", "South Korea", "Seoul", 37.5665, 126.9780, "Asia/Seoul"));
            list.add(new LocationDto("미국", "United States", "Washington, D.C.", 40.7128, -74.0060, "America/New_York"));
            list.add(new LocationDto("베트남", "Vietnam", "Hanoi", 21.0285, 105.8542, "Asia/Ho_Chi_Minh"));
            list.add(new LocationDto("스페인", "Spain", "Madrid", 40.4168, -3.7038, "Europe/Madrid"));
            list.add(new LocationDto("싱가포르", "Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"));
            list.add(new LocationDto("영국", "United Kingdom", "London", 51.5074, -0.1278, "Europe/London"));
            list.add(new LocationDto("이탈리아", "Italy", "Rome", 41.9028, 12.4964, "Europe/Rome"));
            list.add(new LocationDto("일본", "Japan", "Tokyo", 35.6895, 139.6917, "Asia/Tokyo"));
            list.add(new LocationDto("태국", "Thailand", "Bangkok", 13.7563, 100.5018, "Asia/Bangkok"));
            list.add(new LocationDto("프랑스", "France", "Paris", 48.8566, 2.3522, "Europe/Paris"));
            list.add(new LocationDto("호주", "Australia", "Canberra", -33.8688, 151.2093, "Australia/Sydney"));
            countryCodes.put("South Korea", "KR");
            countryCodes.put("United States", "US");
            countryCodes.put("Vietnam", "VN");
            countryCodes.put("Spain", "ES");
            countryCodes.put("Singapore", "SG");
            countryCodes.put("United Kingdom", "GB");
            countryCodes.put("Italy", "IT");
            countryCodes.put("Japan", "JP");
            countryCodes.put("Thailand", "TH");
            countryCodes.put("France", "FR");
            countryCodes.put("Australia", "AU");
        }

        cachedCountries = list;
        return list;
    }

    // 검색어가 나라 이름(한글 또는 영어)이면 그 나라 정보를 돌려줌 (없으면 null)
    public LocationDto findCountry(String keyword) {
        if (keyword == null || keyword.isBlank()) return null;
        String kw = keyword.trim();
        for (LocationDto c : getAllCountries()) {
            if (kw.equals(c.getKorName()) || kw.equalsIgnoreCase(c.getEngName())) {
                return c;
            }
        }
        return null;
    }

    // 영문 국가명 -> 국가코드 (모르면 null)
    public String getCountryCode(String engCountryName) {
        if (engCountryName == null) return null;
        getAllCountries(); // 국가 목록을 아직 안 불러왔으면 불러오면서 코드도 채움
        return countryCodes.get(engCountryName);
    }

    // 여행 정보 검색용 주요 도시 목록 (백업 주요 도시 우선, 없으면 API 도시 앞부분 + 수도)
    public List<String> getMajorCities(String engCountryName, int limit) {
        List<String> result = new ArrayList<>();
        LocationDto country = null;
        for (LocationDto c : getAllCountries()) {
            if (c.getEngName().equalsIgnoreCase(engCountryName)) { country = c; break; }
        }
        if (country != null && country.getCapital() != null && !country.getCapital().isEmpty()) {
            result.add(country.getCapital()); // 수도를 맨 앞에
        }
        List<String> source = FALLBACK_CITIES.containsKey(engCountryName)
                ? FALLBACK_CITIES.get(engCountryName)
                : getCitiesByCountry(engCountryName);
        for (String city : source) {
            if (result.size() >= limit) break;
            if (!result.contains(city)) result.add(city);
        }
        return result;
    }

    // 2. 선택한 국가의 도시 목록 조회
    //    (CountriesNow API 전체 도시 + 백업 주요도시 + 수도 를 합쳐서 반환 -> 수도만 나오는 문제 방지)
    public List<String> getCitiesByCountry(String engCountryName) {
        if (engCountryName == null || engCountryName.isBlank()) {
            return new ArrayList<>();
        }
        String key = engCountryName.trim();
        List<String> cached = cityCache.get(key);
        if (cached != null) {
            return cached;
        }

        Set<String> merged = new LinkedHashSet<>();

        // (1) 외부 API: 원래 이름 -> 보정한 이름 순으로 시도
        boolean fetched = false;
        List<String> candidates = new ArrayList<>();
        candidates.add(key);
        String alias = COUNTRY_ALIAS.get(key);
        if (alias != null && !alias.equals(key)) {
            candidates.add(alias);
        }
        for (String name : candidates) {
            List<String> apiCities = fetchCitiesFromApi(name);
            if (!apiCities.isEmpty()) {
                merged.addAll(apiCities);
                fetched = true;
                break;
            }
        }

        // (2) 백업 주요 도시
        List<String> fallback = FALLBACK_CITIES.get(key);
        if (fallback != null) {
            merged.addAll(fallback);
        }

        // (3) 수도 (항상 포함)
        for (LocationDto c : getAllCountries()) {
            if (c.getEngName().equalsIgnoreCase(key) && c.getCapital() != null && !c.getCapital().isEmpty()) {
                merged.add(c.getCapital());
                break;
            }
        }

        List<String> result = new ArrayList<>(merged);
        Collections.sort(result);

        // 외부 API 가 실패한 결과는 캐시하지 않아 다음 요청 때 다시 시도
        if (fetched) {
            cityCache.put(key, result);
        }
        return result;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private List<String> fetchCitiesFromApi(String countryName) {
        List<String> cities = new ArrayList<>();
        for (int attempt = 0; attempt < 2 && cities.isEmpty(); attempt++) {
            try {
                URI uri = URI.create("https://countriesnow.space/api/v0.1/countries/cities");
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("User-Agent", "Mozilla/5.0");

                Map body = Collections.singletonMap("country", countryName);
                HttpEntity entity = new HttpEntity(body, headers);

                Map response = restTemplate.postForObject(uri, entity, Map.class);
                if (response != null && response.get("data") instanceof List) {
                    List dataList = (List) response.get("data");
                    for (Object cityObj : dataList) {
                        if (cityObj != null && !cityObj.toString().isBlank()) {
                            cities.add(cityObj.toString().trim());
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("[도시 API 실패] " + countryName + " : " + e.getMessage());
            }
        }
        return cities;
    }

    // 3. 선택한 도시의 상세 좌표 및 시간대 조회 (Open-Meteo Geocoding API)
    @SuppressWarnings("rawtypes")
    public LocationDto getCityDetail(String cityName, String korCountryName) {
        try {
            String encoded = URLEncoder.encode(cityName.trim(), StandardCharsets.UTF_8);
            URI uri = URI.create("https://geocoding-api.open-meteo.com/v1/search?name="
                    + encoded + "&count=5&language=ko&format=json");

            Map response = restTemplate.getForObject(uri, Map.class);
            List items = null;
            if (response != null && response.get("results") instanceof List) {
                items = (List) response.get("results");
            }
            if (items != null && !items.isEmpty()) {
                Map first = (Map) items.get(0);
                String localizedCity = first.get("name") != null ? first.get("name").toString() : cityName;
                double lat = toDouble(first.get("latitude"), 37.5665);
                double lon = toDouble(first.get("longitude"), 126.9780);
                String tz = first.get("timezone") != null ? first.get("timezone").toString() : "Asia/Seoul";

                return new LocationDto(localizedCity, cityName, "", lat, lon, tz);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new LocationDto(cityName, cityName, "", 37.5665, 126.9780, "Asia/Seoul");
    }

    // 숫자 값이면 double 로 바꾸고, 아니면 기본값을 돌려줌
    private double toDouble(Object value, double defaultValue) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return defaultValue;
    }
}
