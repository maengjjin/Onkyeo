package com.onkyeo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(updatable = false)
    @Comment("생성 시각")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Comment("수정 시각")
    private LocalDateTime updatedAt;

    @Column
    @Comment("삭제 시각")
    private LocalDateTime deletedAt;

    @CreatedBy
    @Column(updatable = false)
    @Comment("생성자 ID")
    private Long createdBy;

    @LastModifiedBy
    @Comment("수정자 ID")
    private Long updatedBy;

    @Column
    @Comment("삭제자 ID")
    private Long deletedBy;

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void delete(Long userId) {
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = userId;
    }
}