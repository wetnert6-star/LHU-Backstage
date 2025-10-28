package com.example.lhubackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 投票選項實體
 */
@Entity
@Table(name = "poll_options")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PollOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "option_id")
    private Long optionId;

    @Column(name = "poll_id", nullable = false)
    private Long pollId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", insertable = false, updatable = false)
    private Poll poll;

    @Column(name = "option_text", nullable = false, length = 200)
    private String optionText;

    @Column(name = "option_description", columnDefinition = "TEXT")
    private String optionDescription;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 1;

    @Column(name = "vote_count", nullable = false)
    @Builder.Default
    private Integer voteCount = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    /**
     * 增加投票數
     */
    public void incrementVoteCount() {
        this.voteCount = this.voteCount + 1;
    }

    /**
     * 減少投票數
     */
    public void decrementVoteCount() {
        if (this.voteCount > 0) {
            this.voteCount = this.voteCount - 1;
        }
    }

    /**
     * 計算投票百分比
     */
    public double getVotePercentage(int totalVotes) {
        if (totalVotes == 0) {
            return 0.0;
        }
        return (voteCount.doubleValue() / totalVotes) * 100.0;
    }
}
