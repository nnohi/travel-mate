<div align="center">

# ✈️ TravelMate (트래블메이트)

> **여행 준비부터 관리까지, 한 곳에서.**  
> *All-in-One Travel Planning Web Service*

<br/>

![Java](https://img.shields.io/badge/Java-17-596070?style=for-the-badge)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-757F99?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-8.0-94A9BE?style=for-the-badge)

<br/>

<img src="docs/images/home.png" width="360" alt="TravelMate 메인 화면"/>

</div>

<br/>

## 📑 목차
1. [프로젝트 개요](#-1-프로젝트-개요)
2. [주요 기능](#-2-주요-기능)
3. [기술 스택](#-3-기술-스택)
4. [실행 구조도](#-4-실행-구조도)
5. [데이터베이스](#-5-데이터베이스)
6. [파일 목록](#-6-파일-목록)
7. [핵심 구현](#-7-핵심-구현)
8. [인증과 권한](#-8-인증과-권한)
9. [예외 처리](#-9-예외-처리)
10. [구현 화면](#-10-구현-화면)
11. [기대 효과](#-11-기대-효과)
12. [결론 및 향후 발전 방안](#-12-결론-및-향후-발전-방안)
13. [실행 방법](#-13-실행-방법)

---

## 📌 1. 프로젝트 개요

### 기획 의도
해외여행을 준비할 때는 일정, 예산, 준비물, 현지 정보, 캐리어 준비가 여러 앱과 사이트에 흩어져 있다.  
TravelMate는 **일정 등록 → 예산·준비물 관리 → 현지 날씨·환율 확인 → 캐리어 대여 → 후기 공유**를 하나의 서비스에서 처리하도록 만든 여행 준비 웹 서비스이다.

### 주요 고객
- 여행을 준비하는 모든 연령
- 캐리어를 새로 사기 부담스러운 단기 여행자

### 벤치마킹
- [네이버 여행](https://travel.naver.com/) – 도시별 여행 정보 구성
- [여행준비가이드](https://travelreadyguide.com/) – 준비물 체크리스트

### 개발 정보
| 항목 | 내용 |
|:---|:---|
| 기간 | 4주 (기획 → DB 설계 → 기능 구현 → 테스트·문서화) |
| 인원 | 2명 (노희정, 황지혜) |
| 협업 | Figma(화면 설계), [Notion](https://app.notion.com/p/Travel-Mate-420bfc66c97880c3b1f5d3d8a07b9df5)(회의록·일정), KakaoTalk |

---

## ✨ 2. 주요 기능

### 🗓 여행 일정
**"여행 일정, <span style="color: #596070">한 곳에서</span> 정리하세요."**
> 국가·도시·기간·예산·출발지·도착지를 입력해 일정을 등록하고 상세 조회, 삭제할 수 있습니다. 일정을 등록하면 기본 준비물이 자동으로 생성됩니다.

### 💰 예산 관리 · ✅ 준비물 체크리스트
**"얼마 썼는지, 무엇을 챙겼는지 <span style="color: #757F99">바로 보이게.</span>"**
> 총 예산을 설정하고 지출을 분류별로 기록하면 남은 예산을 확인할 수 있습니다. 준비물은 추가·체크·삭제가 가능합니다.

### 🌏 실시간 여행 정보
**"떠나기 전, <span style="color: #94A9BE">꼭 알아야 할 정보.</span>"**
> 국가나 도시를 검색하면 외부 API로 현지 실시간 날씨, 원화 기준 환율, 출발지 기준 예상 이동시간을 보여줍니다.

### 🧳 캐리어 대여
**"캐리어, <span style="color: #596070">사지 말고 빌리세요.</span>"**
> 인치별 캐리어 조회, 찜, 장바구니, 바로 대여, 대여 내역 확인·취소까지 지원합니다. 같은 기간에 이미 예약된 캐리어는 대여할 수 없습니다.

### 💬 후기 커뮤니티
**"다녀온 사람에게 <span style="color: #757F99">물어보세요.</span>"**
> 후기·Q&A 게시글과 댓글을 작성할 수 있습니다. 수정·삭제는 작성자 본인과 관리자만 가능합니다.

### 🛠 관리자
> 캐리어 등록, 전체 대여 조회, 대여 상태 변경

<br/>

### 기능 상세 (URL)

| 구성 | 세부 메뉴 | 주소 | 내용 |
|:---|:---|:---|:---|
| 회원 | 회원가입 / 로그인 / 로그아웃 | `/members/register`, `/login`, `/logout` | 세션 기반 로그인 |
| 회원 | 마이페이지 | `/members/mypage`, `/mypage/update`, `/withdraw` | 정보 수정, 탈퇴 (진행 중 대여가 있으면 불가) |
| 여행 | 일정 | `/trips`, `/trips/new`, `/trips/{id}`, `/trips/{id}/delete` | 등록, 목록, 상세, 삭제 |
| 여행 | 예산 | `/trips/budget`, `/trips/{id}/budget/...` | 총 예산 설정, 지출 등록·삭제 |
| 여행 | 준비물 | `/trips/packing`, `/trips/{id}/packing/...` | 추가, 완료 체크, 삭제 |
| 여행정보 | 국가·도시 검색 | `/info`, `/info/search`, `/api/locations/*` | 날씨, 환율, 이동시간 (외부 API) |
| 캐리어 | 목록 / 상세 | `/carriers`, `/carriers/{id}` | 인치별 조회 |
| 캐리어 | 찜 | `/wishes`, `/wishes/toggle` | 찜 목록, 찜하기·해제 |
| 캐리어 | 장바구니 | `/cart`, `/cart/add`, `/cart/{id}/delete`, `/cart/checkout` | 담기, 삭제, 일괄 대여 |
| 캐리어 | 대여 | `/rentals/direct`, `/rentals/my`, `/rentals/{id}/cancel` | 바로 대여, 내 내역, 취소 |
| 커뮤니티 | 후기 게시판 | `/community`, `/community/new`, `/community/{id}`, `/community/{id}/edit`, `/community/{id}/delete` | 작성·수정·삭제 |
| 커뮤니티 | 댓글 | `/community/{id}/comments` | 작성·삭제 |
| 관리자 | 캐리어 등록 | `/carriers/new` | 새 캐리어 등록 |
| 관리자 | 대여 관리 | `/rentals/admin`, `/rentals/{id}/status` | 전체 조회, 상태 변경 |

### 메뉴별 권한

| 구성 | 기능 | 비회원 | 회원 | 관리자 |
|:---|:---|:---:|:---:|:---:|
| 메인 | 메인 열람, 회원가입, 로그인 | ● | ● | ● |
| 여행정보 | 국가·도시 검색, 날씨, 환율, 이동시간 | ● | ● | ● |
| 캐리어 | 목록·상세 열람 | ● | ● | ● |
| 캐리어 | 찜, 장바구니, 대여, 대여 내역·취소 | | ● | ● |
| 여행 | 본인 일정·예산·준비물 관리 | | ● | ● |
| 커뮤니티 | 글·댓글 열람 | ● | ● | ● |
| 커뮤니티 | 글·댓글 작성 (수정·삭제는 본인 글만, 관리자는 전체) | | ● | ● |
| 회원 | 마이페이지 정보 수정, 탈퇴 (관리자는 탈퇴 불가) | | ● | ● |
| 관리자 | 캐리어 등록, 대여 상태 관리 | | | ● |

---

## 🛠 3. 기술 스택

<div align="center">

### Frontend
![Mustache](https://img.shields.io/badge/Mustache-596070?style=for-the-badge)
![Bootstrap](https://img.shields.io/badge/Bootstrap_5.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white)
![Bootstrap Icons](https://img.shields.io/badge/Bootstrap_Icons-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white)

### Backend
![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.1.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=for-the-badge)

### Database & Build
![MySQL](https://img.shields.io/badge/MySQL_8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)

### Tools
![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-000000?style=for-the-badge&logo=intellijidea&logoColor=white)
![Figma](https://img.shields.io/badge/Figma-F24E1E?style=for-the-badge&logo=figma&logoColor=white)
![Notion](https://img.shields.io/badge/Notion-000000?style=for-the-badge&logo=notion&logoColor=white)

</div>

### 외부 API

| API | 용도 |
|:---|:---|
| [REST Countries](https://restcountries.com/) | 국가 정보 (통화, 시간대 등) |
| [CountriesNow](https://countriesnow.space/) | 국가별 도시 목록 |
| [Open-Meteo](https://open-meteo.com/) | 지오코딩(좌표 검색), 현지 실시간 날씨 |
| [ExchangeRate-API](https://open.er-api.com/) | 원화(KRW) 기준 실시간 환율 |

---

## 🏗 4. 실행 구조도

### 전체 요청 흐름

```mermaid
flowchart LR
    U([사용자 브라우저]) -->|HTTP 요청| C[Controller]
    C -->|로그인 확인| S{{HttpSession<br/>loginMember}}
    C -->|폼 값| D[DTO]
    D -->|toEntity| SV[Service]
    C --> SV
    SV --> R[Repository<br/>Spring Data JPA]
    R --> DB[(MySQL<br/>traveldb)]
    SV -->|RestTemplate| API[외부 API<br/>REST Countries · CountriesNow<br/>Open-Meteo · ExchangeRate]
    C -->|Model| V[Mustache 템플릿]
    V -->|HTML 응답| U
```

1. 사용자가 요청하면 **Controller**가 받고, 필요한 경우 `HttpSession`에서 로그인 회원을 꺼내 본인 여부를 확인한다.
2. 폼 값은 **DTO**로 받아 `toEntity()`로 엔티티로 바꾼다.
3. **Service / Repository**가 MySQL을 조회·저장하고, 여행정보 기능은 `RestTemplate`으로 외부 API를 호출한다.
4. 결과를 **Model**에 담으면 **Mustache 템플릿**이 HTML로 만들어 응답한다.

### 캐리어 대여 처리 흐름

```mermaid
flowchart TD
    A[대여 요청] --> B{로그인?}
    B -- 아니오 --> L[로그인 페이지]
    B -- 예 --> C{수령 방법}
    C -- 택배 --> D[점유 기간 = 대여 기간 앞뒤 +2일]
    C -- 거점 수령 --> E[점유 기간 = 대여 기간]
    D --> F{같은 캐리어<br/>점유 기간 겹침?}
    E --> F
    F -- 예 --> G[대여 불가 안내]
    F -- 아니오 --> H[RESERVED 상태로 저장]
    H --> I[관리자: IN_USE → COMPLETED]
```

### 사이트 맵
<img src="docs/images/sitemap.png" width="720" alt="사이트 맵"/>

---

## 🗄 5. 데이터베이스

**DB명:** `traveldb` · **테이블 10개**

| 테이블 | 설명 |
|:---|:---|
| `members` | 회원 (아이디, 비밀번호, 이름, 연락처, 권한 USER / ADMIN) |
| `trip_plans` | 여행 일정 (국가, 도시, 위도·경도, 시간대, 기간, 총 예산, 출발지·도착지) |
| `budget_expenses` | 지출 내역 (분류, 항목, 금액, 날짜) |
| `packing_items` | 준비물 체크리스트 (분류, 이름, 챙김 여부) |
| `carriers` | 대여용 캐리어 (브랜드, 인치, 색상, 1일 대여료) |
| `wishes` | 찜한 캐리어 |
| `cart_items` | 장바구니 (대여 기간, 수령 방법, 배송비, 총 금액) |
| `rentals` | 대여 내역 (점유 기간, 상태 RESERVED / IN_USE / COMPLETED / CANCELED) |
| `community_posts` | 후기·Q&A 게시글 (분류, 조회수) |
| `community_comments` | 댓글 |

> 테이블 간 관계는 `member_id` 등 id 값을 직접 저장하는 방식이며, DB 외래키(FK) 제약은 걸지 않았다.

<details>
<summary><b>ERD 보기</b></summary>
<br>
<img src="docs/images/erd.png" width="420" alt="ERD"/>
</details>

---

## 📂 6. 파일 목록

```
travel-mate
├── build.gradle                 # 의존성 (Spring Boot, JPA, Mustache, MySQL, Lombok, H2)
├── settings.gradle
├── gradlew, gradlew.bat         # Gradle 실행 스크립트
├── DB_SETUP.md                  # MySQL 설정 방법
├── docs/images/                 # README 이미지
└── src/main
    ├── java/com/dongyang/...
    │   ├── controller
    │   │   ├── MemberController       # 회원가입, 로그인, 마이페이지
    │   │   ├── TripPlanController     # 여행 일정, 예산, 준비물
    │   │   └── ...                    # 여행정보, 캐리어, 장바구니, 찜, 대여, 커뮤니티
    │   ├── dto
    │   │   ├── MemberDto, LoginDto
    │   │   ├── TripPlanDto
    │   │   └── CommunityPostDto ...
    │   ├── entity
    │   │   ├── MemberEntity, TripPlanEntity
    │   │   ├── CarrierEntity, RentalEntity
    │   │   └── CommunityPostEntity ...
    │   ├── repository
    │   │   ├── RentalRepository       # 대여 기간 중복 검사 JPQL
    │   │   └── ...
    │   ├── service
    │   │   ├── TravelInfoService      # 환율, 이동시간 (외부 API)
    │   │   ├── TravelFeatureService   # 날씨, 게시글 권한 확인
    │   │   └── RentalService          # 점유 기간 계산, 대여 저장
    │   └── DataInitializer            # 기본 데이터 입력
    └── resources
        ├── templates                  # Mustache 화면 (layouts/header·footer)
        ├── static                     # css, 이미지, 폰트
        └── application.properties     # DB 접속 설정
```

---

## 🔑 7. 핵심 구현

| 기능 | 위치 | 구현 내용 |
|:---|:---|:---|
| 회원가입 | `MemberController` | 폼 값을 `MemberDto`로 받아 빈 값·아이디 중복 검사 후 엔티티로 변환해 `save()` |
| 로그인 | `MemberController` | 아이디로 회원을 찾아 비밀번호 비교, 성공 시 `HttpSession`에 `loginMember` 저장 |
| 일정 등록 | `TripPlanController`, `TripPlanDto` | 로그인·입력값·날짜 순서 검사, 빈 칸은 `toEntity()`에서 기본값 처리, 저장 후 기본 준비물 자동 생성 |
| 본인 확인 | `TripPlanController` 외 | 주소의 id만 바꿔 다른 회원의 일정·대여·장바구니에 접근하지 못하도록 서버에서 본인 여부 확인 |
| 현지 날씨 | `TravelFeatureService` | 도시 위도·경도로 Open-Meteo 호출, 날씨 코드를 한글 문구로 변환 |
| 환율 | `TravelInfoService` | 현지 통화 대비 원화 환율을 1단위 가격으로 표시 |
| 이동시간 | `TravelInfoService` | 출발지를 지오코딩해 좌표를 얻고 **하버사인 공식**으로 직선거리 계산. 출발지가 비면 국내는 서울, 해외는 인천국제공항 기준 |
| 캐리어 대여 | `RentalService` | 택배 수령이면 대여 기간 앞뒤로 2일씩 더한 **점유 기간** 계산 후 중복 예약 차단, 통과 시 `RESERVED`로 저장 |
| 중복 검사 | `RentalRepository` | 취소·완료되지 않은 대여 중 점유 기간이 겹치는 건이 있는지 JPQL로 조회 |
| 수정 권한 | `TravelFeatureService` | 게시글·댓글 수정·삭제는 작성자 본인 또는 관리자만 허용 |
| 기본 데이터 | `DataInitializer` | 서버 시작 시 `count() == 0`일 때만 회원·캐리어 기본 데이터 저장 (재시작해도 중복 없음) |

---

## 🔐 8. 인증과 권한

### 인증 (로그인)
- `HttpSession` 기반. 로그인에 성공하면 세션에 `loginMember`(회원 엔티티)를 저장하고, 로그아웃하면 세션에서 제거한다.
- 로그인이 필요한 요청은 Controller에서 세션을 먼저 확인하고, 없으면 로그인 페이지로 보낸다.

```java
MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
if (loginMember == null) return "redirect:/members/login";
```

### 권한
| 구분 | 확인 방법 | 적용 |
|:---|:---|:---|
| 비회원 / 회원 | 세션에 `loginMember`가 있는지 | 일정·예산·준비물, 찜·장바구니·대여, 글쓰기 |
| 본인 여부 | 데이터의 `memberId`와 로그인 회원 `id` 비교 | 일정 상세·삭제·예산·준비물, 대여 취소, 장바구니 삭제 |
| 작성자 또는 관리자 | 작성자 id 비교 또는 `isAdmin()` | 게시글·댓글 수정·삭제 |
| 관리자 | `role == ADMIN` | 캐리어 등록, 전체 대여 조회, 대여 상태 변경 |

```java
// 본인 일정이면 일정을, 아니면 null 반환 → 주소의 id만 바꿔 남의 일정에 접근하는 것을 막음
private TripPlanEntity findMyTrip(Long id, HttpSession session) {
    MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
    if (loginMember == null) return null;
    TripPlanEntity trip = tripPlanRepository.findById(id).orElse(null);
    if (trip == null || !trip.getMemberId().equals(loginMember.getId())) return null;
    return trip;
}
```

```java
// 게시글 수정: 작성자 본인 또는 관리자만
if (!post.getMemberId().equals(member.getId()) && !member.isAdmin()) { ... }
```

---

## ⚠️ 9. 예외 처리

| 상황 | 처리 | 사용자에게 보이는 결과 |
|:---|:---|:---|
| 회원가입 빈 값 | `RedirectAttributes`로 에러 메시지 전달 | "모든 항목을 입력해 주세요." |
| 아이디 중복 | `existsByLoginId()` 확인 | "이미 사용 중인 아이디입니다." |
| 로그인 실패 | 아이디로 조회 후 비밀번호 비교 | "아이디 또는 비밀번호가 일치하지 않습니다." |
| 로그인 안 한 상태로 회원 기능 접근 | 세션 확인 | 로그인 페이지로 이동 |
| 다른 회원의 데이터 주소로 접근 | `findMyTrip()` 등 본인 확인 | 목록 페이지로 이동 |
| 귀국일이 출발일보다 빠름 | 날짜 순서 검사 | "귀국일은 출발일보다 빠를 수 없습니다." |
| 존재하지 않는 캐리어 | `IllegalArgumentException` | 대여 불가 안내 |
| 이미 예약된 기간에 대여 | 점유 기간 중복 JPQL → `IllegalStateException` | "선택하신 기간(…)에 이미 예약된 캐리어입니다." |
| 진행 중인 대여가 있는데 탈퇴 | 대여 상태 확인 | 탈퇴 불가 안내 |
| 관리자 계정 탈퇴 | 권한 확인 | 탈퇴 불가 |
| 외부 API 응답이 없거나 형식이 다름 | 응답이 `Map`인지 확인 후 사용 | 해당 정보만 비우고 나머지 화면은 정상 표시 |

```java
// 대여 기간 중복 → 예외 발생
if (rentalRepository.existsOverlappingRental(carrierId, blockStart, blockEnd)) {
    throw new IllegalStateException("선택하신 기간(" + blockStart + " ~ " + blockEnd + ")에 이미 예약된 캐리어입니다.");
}
```

---

## 🖥 10. 구현 화면

| 여행 정보 검색 (날씨·환율·이동시간) |
|:---:|
| <img src="docs/images/travel-info.png" width="760"/> |

| 여행 일정 등록 | 여행 일정 상세 |
|:---:|:---:|
| <img src="docs/images/trip-new.png" width="380"/> | <img src="docs/images/trip-detail.png" width="380"/> |

| 예산 관리 | 준비물 체크리스트 |
|:---:|:---:|
| <img src="docs/images/budget.png" width="380"/> | <img src="docs/images/packing.png" width="380"/> |

| 캐리어 목록 | 장바구니 |
|:---:|:---:|
| <img src="docs/images/carriers.png" width="380"/> | <img src="docs/images/cart.png" width="380"/> |

| 대여 내역 | 관리자 대여 관리 |
|:---:|:---:|
| <img src="docs/images/rentals.png" width="380"/> | <img src="docs/images/admin-rentals.png" width="380"/> |

| 후기 게시판 & 댓글 | MySQL 저장 데이터 |
|:---:|:---:|
| <img src="docs/images/community.png" width="380"/> | <img src="docs/images/mysql.png" width="380"/> |

<details>
<summary><b>Figma 화면 설계 보기</b></summary>
<br>
<img src="docs/images/figma.png" width="720" alt="Figma 화면 설계"/>
</details>

---

## 🎯 11. 기대 효과

| 대상 | 기대 효과 |
|:---|:---|
| 여행자 | 일정·예산·준비물·현지 정보를 한 사이트에서 확인해 여러 앱을 오가는 번거로움이 줄어든다. |
| 여행자 | 출발 전에 현지 날씨와 환율을 바로 확인해 옷차림과 환전 계획을 세울 수 있다. |
| 단기 여행자 | 캐리어를 새로 사지 않고 여행 기간에 맞춰 빌려 비용과 보관 부담을 줄인다. |
| 예비 여행자 | 다녀온 사람의 후기와 Q&A로 실제 경험 기반 정보를 얻는다. |
| 운영자 | 점유 기간 기반 중복 예약 차단으로 캐리어 재고를 안정적으로 관리하고, 대여 상태를 한 화면에서 처리한다. |

---

## 🏁 12. 결론 및 향후 발전 방안

### 결론
TravelMate는 여행 일정, 예산, 준비물, 현지 정보, 캐리어 대여, 후기 공유를 하나의 서비스로 묶어 여행 준비 과정을 단순하게 만든 웹 서비스이다.
- 외부 API 4종으로 국가·날씨·환율 같은 실시간 정보를 제공한다.
- 모든 데이터를 MySQL에 저장해 서버를 재시작해도 유지된다.
- 주소의 번호만 바꿔 다른 회원의 일정·대여·장바구니에 접근하지 못하도록 서버에서 본인 여부를 확인한다.

### 향후 발전 방안
- 비밀번호 암호화와 Spring Security 적용
- 실제 결제 연동
- 캐리어·후기 이미지 업로드

---

## 🚀 13. 실행 방법

### 1. Clone
```bash
git clone https://github.com/nnohi/travel-mate.git
cd travel-mate
```

### 2. DB 생성
```sql
CREATE DATABASE traveldb DEFAULT CHARACTER SET utf8mb4;
```

### 3. DB 접속 정보
환경변수로 넣는다. 없으면 기본값(`localhost:3306/traveldb`, `root`, 빈 비밀번호)을 쓴다.

IntelliJ: `Run > Edit Configurations > Environment variables`
```
DB_USERNAME=root;DB_PASSWORD=내비밀번호
```

### 4. 실행
```bash
./gradlew bootRun
# http://localhost:8080
```
테이블은 `ddl-auto=update`로 자동 생성되고, 처음 한 번만 기본 데이터가 들어간다. 자세한 내용은 [DB_SETUP.md](DB_SETUP.md) 참고.

> MySQL을 쓸 수 없는 경우: 실행 옵션에 `--spring.profiles.active=h2`

### 테스트 계정
| 구분 | 아이디 | 비밀번호 |
|:---|:---|:---|
| 회원 | `user1` | `1234` |
| 관리자 | `admin` | `1234` |

---

## 👥 Team

| 이름 | 역할 |
|:---:|:---|
| 노희정 | |
| 황지혜 | |

---

<div align="center">

**TravelMate** &copy; 2026 Dongyang Mirae University Backend Project

</div>
