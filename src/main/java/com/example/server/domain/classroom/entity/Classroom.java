package com.example.server.domain.classroom.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        check = @CheckConstraint(name = "check_floor", constraint = "floor >= 1 and floor <= 5")
)
public class Classroom {

    //기본키
    @Id
    private Long id;

    //교실 이름
    @Column(nullable = false, length = 20)
    private String name;

    //교실이 존재하는 층
    @Column(nullable = false)
    private int floor;
}
