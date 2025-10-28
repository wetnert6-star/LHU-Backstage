package com.example.lhubackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 投票活動實體
 */
@Entity
@Table(name = "polls")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "poll_id")
    private Long pollId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private PollType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private PollStatus status = PollStatus.ACTIVE;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "max_participants")
    private Integer maxParticipants;

    @Column(name = "current_participants")
    @Builder.Default
    private Integer currentParticipants = 0;

    @Column(name = "allow_multiple_votes")
    @Builder.Default
    private Boolean allowMultipleVotes = false;

    @Column(name = "require_login")
    @Builder.Default
    private Boolean requireLogin = true;

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", insertable = false, updatable = false)
    private User creator;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PollOption> options;

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Vote> votes;

    @Column(name = "created_at", nullable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * 投票類型枚舉
     */
    public enum PollType {
        STUDENT_PRESIDENT("學生會長選舉"),
        FOOD_RATING("校園美食評選"),
        ACTIVITY_SURVEY("社團活動調查"),
        GENERAL("一般投票"),
        SINGLE_CHOICE("單選投票"),
        MULTIPLE_CHOICE("多選投票");

        private final String displayName;

        PollType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 投票狀態枚舉
     */
    public enum PollStatus {
        DRAFT("草稿"),
        ACTIVE("進行中"),
        PAUSED("暫停"),
        ENDED("已結束"),
        CANCELLED("已取消");

        private final String displayName;

        PollStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 檢查投票是否進行中
     */
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return status == PollStatus.ACTIVE && 
               now.isAfter(startDate) && 
               now.isBefore(endDate);
    }

    /**
     * 檢查是否已達參與人數上限
     */
    public boolean isParticipantLimitReached() {
        return maxParticipants != null && 
               currentParticipants >= maxParticipants;
    }

    /**
     * 增加參與人數
     */
    public void incrementParticipants() {
        this.currentParticipants = this.currentParticipants + 1;
    }

    /**
     * 計算投票進度百分比
     */
    public double getProgressPercentage() {
        if (maxParticipants == null || maxParticipants == 0) {
            return 0.0;
        }
        return (currentParticipants.doubleValue() / maxParticipants.doubleValue()) * 100.0;
    }
}
