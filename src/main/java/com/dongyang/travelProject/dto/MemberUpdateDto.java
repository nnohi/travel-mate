package com.dongyang.travelProject.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberUpdateDto {

    private String name;
    private String phone;
    private String newPassword;   // 비워 두면 비밀번호는 바뀌지 않음
}
