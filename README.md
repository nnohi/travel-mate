<div align="center">

# ✈️ Travel Mate (트래블메이트)

> **여행 준비부터 관리까지, 한 번에.**  
> *All-in-One Travel Planning & Management Platform*

<br/>

[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg?style=for-the-badge&color=596070)](https://github.com/your-username/TravelMate)
[![Project](https://img.shields.io/badge/project-Backend_Final-blue.svg?style=for-the-badge&color=757F99)](#)
[![Team](https://img.shields.io/badge/team-2_members-blue.svg?style=for-the-badge&color=94A9BE)](#-team)

</div>

---

## ✨ Key Features

<br>

### 🗓 Trip Planner
**"여행 일정, <span style="color: #596070">한 곳에서</span> 정리하세요."**
> 여행을 등록하고 날짜별 일정과 방문할 장소, 메모를 남길 수 있습니다. 흩어져 있던 계획을 하나의 여행 페이지에서 확인하세요.

<br>

### 💰 Budget Manager
**"얼마 썼는지, <span style="color: #757F99">바로 보이게.</span>"**
> 여행 경비를 정하고 지출을 기록하면 항목별 사용 금액과 남은 예산을 분석해 보여줍니다.

<br>

### ✅ Packing Checklist
**"빠뜨린 짐, <span style="color: #94A9BE">이제 없습니다.</span>"**
> 여행별 준비물 체크리스트를 만들고, 챙긴 항목을 체크하면 완료율이 표시됩니다.

<br>

### 🧳 Carrier Rental
**"캐리어, <span style="color: #596070">사지 말고 빌리세요.</span>"**
> 인치별 캐리어 상품을 보고 예약 → 결제 → 반납까지 사이트 안에서 처리합니다.

<br>

### 🌏 Travel Info
**"떠나기 전, <span style="color: #757F99">꼭 알아야 할 정보.</span>"**
> 항공, 비자, 날씨, 현지 물가 정보를 외부 API로 받아와 여행지별로 보여줍니다.

<br>

### 💬 Community
**"다녀온 사람에게 <span style="color: #94A9BE">물어보세요.</span>"**
> 여행 후기 게시글과 Q&A를 작성하고 댓글로 정보를 나눌 수 있습니다.

<br>

### 👤 Member
> 회원가입, 로그인, 마이페이지. Spring Security + JWT 기반 인증을 사용합니다.

<br>

---

## 🛠 Tech Stack

<div align="center">

### Frontend
![Mustache](https://img.shields.io/badge/Mustache-596070?style=for-the-badge)
![Bootstrap](https://img.shields.io/badge/Bootstrap-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)

### Backend
![Java 17](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=for-the-badge)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

### Infrastructure
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)

</div>

---

## 🏗 Architecture

```
Browser ─▶ Controller ─▶ Service ─▶ Repository(CrudRepository) ─▶ MySQL
   ▲            │                                      
   └── Mustache View (layouts/header · footer)     External API (날씨·환율 등)
```

```
src/main/java/.../travelmate
 ├── controller   # 요청 처리, DTO로 폼 값 받기
 ├── dto          # ...DTO (폼 ↔ 엔티티 변환)
 ├── entity       # JPA 엔티티
 ├── repository   # CrudRepository
 ├── service      # 비즈니스 로직
 └── config       # Spring Security, JWT 설정

src/main/resources
 ├── templates/layouts   # header, footer
 ├── static              # css, images, fonts
 └── application.properties
```

---

## 🎨 Design

| Color | Hex | 용도 |
|:---:|:---:|:---|
| ![#EAF1F1](https://img.shields.io/badge/-%20%20%20%20-EAF1F1?style=flat-square) | `#EAF1F1` | 배경 |
| ![#596070](https://img.shields.io/badge/-%20%20%20%20-596070?style=flat-square) | `#596070` | 본문 글자 |
| ![#757F99](https://img.shields.io/badge/-%20%20%20%20-757F99?style=flat-square) | `#757F99` | 강조 |
| ![#94A9BE](https://img.shields.io/badge/-%20%20%20%20-94A9BE?style=flat-square) | `#94A9BE` | 버튼 |
| ![#B2CDDF](https://img.shields.io/badge/-%20%20%20%20-B2CDDF?style=flat-square) | `#B2CDDF` | 보조 |
| ![#C9D9E6](https://img.shields.io/badge/-%20%20%20%20-C9D9E6?style=flat-square) | `#C9D9E6` | 카드 테두리 |

- Font: 조선굴림체
- Layout: 큰 히어로 사진 + 카드형 섹션

---

## 🚀 Getting Started

### 1. Clone the repository
```bash
git clone https://github.com/nnohi/travel-mate.git
cd travel-mate
```

### 2. Create Database
```sql
CREATE DATABASE traveldb DEFAULT CHARACTER SET utf8mb4;
```

### 3. Configure DB
접속 정보는 환경변수로 넣습니다. 없으면 기본값(`localhost:3306/traveldb`, `root`, 빈 비밀번호)을 씁니다.

```bash
# Windows (PowerShell)
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_PASSWORD"
```

테이블은 `spring.jpa.hibernate.ddl-auto=update` 설정으로 실행 시 자동 생성됩니다. 자세한 내용은 [DB_SETUP.md](DB_SETUP.md)를 참고하세요.

> MySQL을 쓸 수 없는 경우: 실행 옵션에 `--spring.profiles.active=h2` (H2 인메모리 DB)

### 4. Run
```bash
./gradlew bootRun
# http://localhost:8080
```

---

## 👥 Team

| 이름 | 역할 |
|:---:|:---|
| 노희정 | |
| 황지혜 | |

---

<div align="center">

**Travel Mate** &copy; 2026. All rights reserved.
<br>
Made with 🩵 by the Travel Mate Team.

</div>
