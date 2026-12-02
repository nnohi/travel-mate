package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "community_posts")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class CommunityPostEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private String authorName;

    @Column(nullable = false)
    private String category; // REVIEW(여행후기) 또는 QNA(질문)

    @Column(nullable = false)
    private String title;

    @Column(length = 3000, nullable = false)
    private String content;

    private int viewCount;

    private LocalDateTime createdAt;

    public boolean isQna() {
        return "QNA".equals(this.category);
    }

    public String getCategoryLabel() {
        return isQna() ? "Q&A 질문" : "여행 후기";
    }

    public String getFormattedDate() {
        if (createdAt == null) return "";
        return createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}