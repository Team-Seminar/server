package com.example.server.domain.student.repository;

import com.example.server.domain.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, String> {

    //학번 기반 유무 조회
    boolean existsBySchoolNumber(String schoolNumber);

    //유저 로그인 아이디 기반 조회
    Optional<Student> findByUser_LoginId(String userLoginId);

    Optional<Student> findByUser_Id(String userId);
}
