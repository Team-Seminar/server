package com.example.server.domain.reservation.repository;

import com.example.server.domain.classroom.entity.Classroom;
import com.example.server.domain.reservation.entity.Reservation;
import com.example.server.domain.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findAllByClassroom_IdAndStudent_User_Id(Long classroomId, String studentUserId);

    List<Reservation> findAllByStudent_User_Id(String studentUserId);

    List<Reservation> findAllByClassroom_Id(Long classroomId);

    //비밀번호 중복 여부
    boolean existsByPassword(String password);

    //교실, 비밀번호, 상태를 기반으로 조회
    //임베디드 교실 사용으로 상태 변경을 위해 사용
    List<Reservation> findByClassroom(Classroom classroom);

    //생성일자 이전 전체 삭제 및 개수 반환
    long deleteAllByCreateAtBefore(LocalDateTime createAtBefore);
}
