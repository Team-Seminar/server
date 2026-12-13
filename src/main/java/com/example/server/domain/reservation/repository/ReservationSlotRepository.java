package com.example.server.domain.reservation.repository;

import com.example.server.domain.reservation.entity.ReservationSlot;
import com.example.server.domain.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationSlotRepository extends JpaRepository<ReservationSlot, String> {

    boolean existsByReservation_IdAndStudent_User_Id(Long reservationId, String userId);

    boolean existsByStudentAndPeriodIn(Student student, List<Integer> periods);

    @Query("""
        SELECT rp.period
        FROM ReservationSlot rp
        WHERE rp.reservation.id = :reservationId
    """)
    List<Integer> findPeriodsByReservation_Id(Long reservationId);

    //예약에 포함된 학생 반환
    @Query("SELECT DISTINCT r.student FROM ReservationSlot r WHERE r.reservation.id = :reservationId")
    List<Student> findDistinctStudentsByReservationId(@Param("reservationId") String reservationId);

    //학생의 승인된 예약의 모든 교시 반환 (중복 제거)
    @Query("""
        SELECT DISTINCT rp.period
        FROM ReservationSlot rp
        WHERE rp.student.id = :studentId and rp.reservation.status in ('ALLOW', 'USE')
    """)
    List<Integer> findPeriodsByStudent_Id(String studentId);

}
