# MySQL 설정 방법

1. MySQL 설치 후 실행 (MySQL Workbench 또는 터미널)
2. DB 만들기
   CREATE DATABASE traveldb DEFAULT CHARACTER SET utf8mb4;
3. 비밀번호 설정 (둘 중 하나)
   - IntelliJ: Run > Edit Configurations > Environment variables 에
     DB_USERNAME=root;DB_PASSWORD=내비밀번호
   - 또는 application.properties 의 spring.datasource.password 에 직접 입력 (git에 올리지 말 것)
4. 실행하면 테이블이 자동 생성되고, 처음 한 번만 회원/캐리어/후기 기본 데이터가 들어갑니다.
   (DataInitializer 가 count()==0 일 때만 저장하므로 재시작해도 중복되지 않습니다.)

클라우드 DB 사용 시: DB_URL, DB_USERNAME, DB_PASSWORD 환경변수만 팀 공용 값으로 바꾸면 됩니다.
MySQL을 쓸 수 없는 비상 상황: 실행 옵션에 --spring.profiles.active=h2
