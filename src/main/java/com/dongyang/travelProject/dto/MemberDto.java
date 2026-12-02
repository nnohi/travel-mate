package com.dongyang.travelProject.dto;

import com.dongyang.travelProject.entity.MemberEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberDto {

    private String loginId;
    private String password;
    private String name;
    private String phone;

    // 회원가입 폼의 값 -> MemberEntity (권한은 항상 일반 회원 USER)
    public MemberEntity toEntity() {
        return new MemberEntity(null, loginId, password, name, phone, "USER");
    }
}
