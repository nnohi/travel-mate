package com.dongyang.travelProject.config;

import com.dongyang.travelProject.entity.CarrierEntity;
import com.dongyang.travelProject.entity.CommunityPostEntity;
import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.repository.CarrierRepository;
import com.dongyang.travelProject.repository.CommunityPostRepository;
import com.dongyang.travelProject.repository.MemberRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer {

    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private CarrierRepository carrierRepository;
    @Autowired
    private CommunityPostRepository communityPostRepository;

    @PostConstruct
    public void initData() {
        MemberEntity user = null;
        if (memberRepository.count() == 0) {
            user = memberRepository.save(new MemberEntity(null, "user1", "1234", "김여행", "010-1234-5678", "USER"));
            memberRepository.save(new MemberEntity(null, "admin", "1234", "관리자", "010-9999-0000", "ADMIN"));
        }

        if (carrierRepository.count() == 0) {
            // 인치가 작은 순서대로 등록합니다. 사진은 static/images/carriers/{인치}.png 입니다.
            // (이름, 브랜드, 색상, 1일 대여료, 설명은 자유롭게 바꿔도 됩니다)
            carrierRepository.save(new CarrierEntity(
                    null, "미니 기내용 캐리어 16인치", "TravelMate", 16, "블랙", 2500,
                    "/images/carriers/16.png",
                    "당일치기나 1박 짧은 여행에 어울리는 작은 기내용 캐리어입니다. 노트북과 카메라 같은 소지품을 넣기 좋아요."
            ));
            carrierRepository.save(new CarrierEntity(
                    null, "슬림 기내용 캐리어 18인치", "TravelMate", 18, "핑크", 3000,
                    "/images/carriers/18.png",
                    "기내에 들고 타기 편한 슬림형 캐리어입니다. 1박 2일 짧은 여행에 알맞아요."
            ));
            carrierRepository.save(new CarrierEntity(
                    null, "에어라이트 기내용 캐리어 20인치", "Samsonite", 20, "라이트블루", 3500,
                    "/images/carriers/20.png",
                    "1~2박 단거리 여행 및 기내 반입에 최적화된 초경량 폴리카보네이트 캐리어입니다."
            ));
            carrierRepository.save(new CarrierEntity(
                    null, "트래블프로 화물용 캐리어 24인치", "Rimowa Style", 24, "실버", 4500,
                    "/images/carriers/24.png",
                    "3~5박 일본·동남아 여행에 가장 인기가 많은 표준 수하물용 캐리어입니다."
            ));
            carrierRepository.save(new CarrierEntity(
                    null, "글로브 확장형 캐리어 26인치", "American Tourister", 26, "실버", 5500,
                    "/images/carriers/26.png",
                    "지퍼 확장 기능과 TSA 잠금장치가 탑재된 중장기 여행용 캐리어입니다."
            ));
            carrierRepository.save(new CarrierEntity(
                    null, "익스플로러 대형 캐리어 28인치", "National Geographic", 28, "아이보리", 6500,
                    "/images/carriers/28.png",
                    "6박 이상 유럽·미주 장거리 여행이나 겨울 외투 수납에 넉넉한 대형 캐리어입니다."
            ));
            carrierRepository.save(new CarrierEntity(
                    null, "트렁크형 대형 캐리어 30인치", "TravelMate", 30, "다크그레이", 7500,
                    "/images/carriers/30.png",
                    "2주 이상 장기 여행이나 짐이 많은 가족 여행에 쓰는 가장 큰 사이즈의 캐리어입니다."
            ));
        }

        if (communityPostRepository.count() == 0 && user != null) {
            communityPostRepository.save(new CommunityPostEntity(
                    null, user.getId(), user.getName(), "REVIEW",
                    "도쿄 3박 4일 자유여행 & 24인치 캐리어 대여 후기!",
                    "여행 일정 등록하고 추천받은 24인치 캐리어를 집 앞 왕복 택배로 받아서 너무 편하게 다녀왔습니다. 예산 관리 기능으로 식비도 딱 맞췄네요!",
                    15, LocalDateTime.now().minusDays(1)
            ));
            communityPostRepository.save(new CommunityPostEntity(
                    null, user.getId(), user.getName(), "QNA",
                    "[질문] 인천공항 직접 수령 시 몇 터미널에서 픽업하나요?",
                    "다음 주 오사카 출국 예정인데 공항 직접 수령으로 신청하면 제1터미널 어디로 가면 되는지 궁금합니다.",
                    8, LocalDateTime.now()
            ));
        }
    }
}