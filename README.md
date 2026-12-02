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

---

## 📌 프로젝트 개요

### 기획 의도
해외여행을 준비할 때는 일정, 예산, 준비물, 현지 정보, 캐리어 준비가 여러 앱과 사이트에 흩어져 있다.  
TravelMate는 **일정 등록 → 예산·준비물 관리 → 현지 날씨·환율 확인 → 캐리어 대여 → 후기 공유**를 하나의 서비스에서 처리하도록 만든 여행 준비 웹 서비스이다.

### 주요 고객
- 여행을 준비하는 모든 연령
- 캐리어를 새로 사기 부담스러운 단기 여행자

### 벤치마킹
- [네이버 여행](https://travel.naver.com/) – 도시별 여행 정보 구성
- [여행준비가이드](https://travelreadyguide.com/) – 준비물 체크리스트

---

## ✨ Key Features

<br>

### 🗓 여행 일정 관리
**"여행 일정, <span style="color: #596070">한 곳에서</span> 정리하세요."**
> 국가·도시·기간·예산·출발지·도착지를 입력해 일정을 등록하고 상세 조회, 삭제할 수 있습니다. 일정을 등록하면 기본 준비물이 자동으로 생성됩니다.

<br>

### 💰 예산 관리 · ✅ 준비물 체크리스트
**"얼마 썼는지, 무엇을 챙겼는지 <span style="color: #757F99">바로 보이게.</span>"**
> 총 예산을 설정하고 지출을 분류별로 기록하면 남은 예산을 확인할 수 있습니다. 준비물은 추가·체크·삭제가 가능합니다.

<br>

### 🌏 실시간 여행 정보 (외부 API)
**"떠나기 전, <span style="color: #94A9BE">꼭 알아야 할 정보.</span>"**
> 국가나 도시를 검색하면 현지 실시간 날씨, 원화 기준 환율, 출발지 기준 예상 이동시간을 보여줍니다.

<br>

### 🧳 캐리어 대여
**"캐리어, <span style="color: #596070">사지 말고 빌리세요.</span>"**
> 인치별 캐리어 조회, 찜, 장바구니, 바로 대여, 대여 내역 확인·취소까지 지원합니다. 같은 기간에 이미 예약된 캐리어는 대여할 수 없습니다.

<br>

### 💬 후기 커뮤니티
**"다녀온 사람에게 <span style="color: #757F99">물어보세요.</span>"**
> 후기·Q&A 게시글과 댓글을 작성할 수 있습니다. 수정·삭제는 작성자 본인과 관리자만 가능합니다.

<br>

### 🛠 관리자
> 캐리어 등록, 전체 대여 조회, 대여 상태 변경(예약 → 사용 중 → 반납 완료 / 취소)

<br>

---

## 🛠 Tech Stack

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

## 🏗 시스템 구조

```
Browser ─▶ Controller ─▶ Service ─▶ Repository (Spring Data JPA) ─▶ MySQL (traveldb)
   ▲            │              │
   │            │              └─▶ RestTemplate ─▶ 외부 API 4종
   └── Mustache 템플릿 ◀── Model
```

- 요청은 Controller가 받아 Service 또는 Repository를 거쳐 MySQL을 조회·저장한다.
- 결과를 Model에 담아 Mustache 템플릿이 HTML로 응답한다.
- 로그인 상태는 `HttpSession`으로 유지한다.

### 사이트 맵
<img src="docs/images/sitemap.png" width="720" alt="사이트 맵"/>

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
| 회원 | 마이페이지 정보 수정, 탈퇴 | | ● | ● |
| 관리자 | 캐리어 등록, 대여 상태 관리 | | | ● |

---

## 🗄 데이터베이스

**DB명:** `traveldb` · **테이블 10개**

| 테이블 | 설명 |
|:---|:---|
| `members` | 회원 (아이디, 비밀번호, 이름, 권한 USER / ADMIN) |
| `trip_plans` | 여행 일정 (국가, 도시, 위도·경도, 기간, 총 예산, 출발지·도착지) |
| `budget_expenses` | 지출 내역 |
| `packing_items` | 준비물 체크리스트 |
| `carriers` | 대여용 캐리어 (인치, 1일 대여료) |
| `wishes` | 찜한 캐리어 |
| `cart_items` | 장바구니 |
| `rentals` | 대여 내역 (점유 기간, 상태 RESERVED / IN_USE / COMPLETED / CANCELED) |
| `community_posts` | 후기·Q&A 게시글 |
| `community_comments` | 댓글 |

> 테이블 간 관계는 `member_id` 등 id 값을 직접 저장하는 방식이며, DB 외래키(FK) 제약은 걸지 않았다.

<details>
<summary><b>ERD 보기</b></summary>
<br>
<img src="docs/images/erd.png" width="420" alt="ERD"/>
</details>

---

## 🔑 핵심 구현

| 기능 | 위치 | 구현 내용 |
|:---|:---|:---|
| 회원가입 | `MemberController` | 폼 값을 DTO로 받아 빈 값·아이디 중복 검사 후 엔티티로 변환해 `save()` |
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

## 🖥 구현 화면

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

## 🚀 Getting Started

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

---

## 📅 추진 일정

| 단계 | 1주 | 2주 | 3주 | 4주 |
|:---|:---:|:---:|:---:|:---:|
| 제안·기획 | ● | | | |
| DB 설계·구현 | | ● | | |
| 디자인·레이아웃 | | ● | | |
| 기능 구현 | | | ● | |
| 테스트·디버깅 | | | ● | |
| 최종 문서 작성 | | | | ● |

회의록과 일정은 [Notion](https://app.notion.com/p/Travel-Mate-420bfc66c97880c3b1f5d3d8a07b9df5)에서 관리했다.

---

## 🔭 향후 발전 방안

- 비밀번호 암호화와 Spring Security 적용
- 실제 결제 연동
- 캐리어·후기 이미지 업로드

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
