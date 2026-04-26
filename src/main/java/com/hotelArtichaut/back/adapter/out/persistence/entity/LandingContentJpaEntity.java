package com.hotelArtichaut.back.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "landing_content")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LandingContentJpaEntity {

    @Id
    private int id;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "json")
    private String content;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
