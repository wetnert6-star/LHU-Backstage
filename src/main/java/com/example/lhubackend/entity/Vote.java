package com.example.lhubackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 投票記錄實體
 */
@Entity
@Table(name = "votes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vote_id")
    private Long voteId;

    @Column(name = "poll_id", nullable = false)
    private Long pollId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", insertable = false, updatable = false)
    private Poll poll;

    @Column(name = "option_id", nullable = false)
    private Long optionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id", insertable = false, updatable = false)
    private PollOption pollOption;

    @Column(name = "user_id")
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "voter_ip", length = 45)
    private String voterIp;

    @Column(name = "voter_session", length = 100)
    private String voterSession;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "is_anonymous", nullable = false)
    @Builder.Default
    private Boolean isAnonymous = false;

    /**
     * 檢查是否為匿名投票
     */
    public boolean isAnonymousVote() {
        return userId == null || isAnonymous;
    }

    /**
     * 獲取投票者識別（用戶ID或IP）
     */
    public String getVoterIdentifier() {
        if (userId != null && !isAnonymous) {
            return "User:" + userId;
        }
        return "IP:" + voterIp;
    }
}
