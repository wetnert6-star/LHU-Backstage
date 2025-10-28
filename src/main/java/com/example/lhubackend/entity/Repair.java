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

@Entity
@Table(name = "repairs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Repair {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "repair_id")
    private Long repairId;
    
    @Column(name = "category", nullable = false, length = 100)
    private String category;
    
    @Column(name = "location", nullable = false, length = 200)
    private String location;
    
    @Lob
    @Column(name = "description", nullable = false)
    private String description;
    
    @Column(name = "contact_info", nullable = false, length = 200)
    private String contactInfo;
    
    @ElementCollection
    @CollectionTable(name = "repair_images", joinColumns = @JoinColumn(name = "repair_id"))
    @Column(name = "image_path", length = 255)
    private List<String> images;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private RepairStatus status = RepairStatus.PENDING;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    // 新增欄位以符合API規格
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", length = 20)
    @Builder.Default
    private RepairPriority priority = RepairPriority.NORMAL;
    
    @Column(name = "assigned_to", length = 100)
    private String assignedTo;
    
    @Column(name = "estimated_completion")
    private LocalDateTime estimatedCompletion;
    
    @Column(name = "actual_completion")
    private LocalDateTime actualCompletion;
    
    @Lob
    @Column(name = "notes")
    private String notes;

    public enum RepairStatus {
        PENDING("待處理"),
        IN_PROGRESS("處理中"), 
        COMPLETED("已完成"),
        CANCELLED("已取消");
        
        private final String displayName;
        
        RepairStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum RepairPriority {
        LOW("低"),
        NORMAL("一般"),
        HIGH("高"),
        URGENT("緊急");
        
        private final String displayName;
        
        RepairPriority(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
}
