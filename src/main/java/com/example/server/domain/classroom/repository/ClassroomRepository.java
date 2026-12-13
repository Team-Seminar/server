package com.example.server.domain.classroom.repository;

import com.example.server.domain.classroom.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
}
