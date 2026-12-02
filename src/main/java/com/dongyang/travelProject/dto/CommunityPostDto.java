package com.dongyang.travelProject.dto;

import com.dongyang.travelProject.entity.CommunityPostEntity;
import com.dongyang.travelProject.entity.MemberEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommunityPostDto {

    private String category;
    private String title;
    private String content;

    public CommunityPostEntity toEntity(MemberEntity member) {
        String cat = (category == null || category.isBlank()) ? "REVIEW" : category;
        return new CommunityPostEntity(
                null,
                member.getId(),
                member.getName(),
                cat,
                title,
                content,
                0,
                LocalDateTime.now()
        );
    }
}