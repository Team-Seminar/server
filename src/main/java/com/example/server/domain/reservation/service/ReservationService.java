package com.example.server.domain.reservation.service;

import com.example.server.domain.reservation.entity.Reservation;
import com.example.server.domain.reservation.entity.ReservationStatus;
import com.example.server.domain.reservation.presentation.dto.ReservationCreateDTO;
import com.example.server.domain.reservation.presentation.dto.ReadReservationDTO;
import com.example.server.domain.reservation.presentation.dto.ReservationUseDTO;
import com.example.server.domain.classroom.entity.Classroom;
import com.example.server.domain.classroom.repository.ClassroomRepository;
import com.example.server.domain.reservation.repository.ReservationSlotRepository;
import com.example.server.domain.user.entity.UserRole;
import com.example.server.domain.user.repository.UserRepository;
import com.example.server.global.error.exception.CustomException;
import com.example.server.global.error.exception.ErrorCode;
import com.example.server.domain.reservation.repository.ReservationRepository;
import com.example.server.global.security.JWT.TokenManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true, rollbackFor = CustomException.class, timeout = 60) //1분 이상 소요시 자동 롤백
public class ReservationService {
    final private ReservationRepository reservationRepository;
    private final ClassroomRepository classroomRepository;
    private final ReservationSlotRepository slotRepository;
    private final UserRepository userRepository;
    private final TokenManager tokenManager;

    private final Clock clock;

    private int getSlotByLocaltime(){
        LocalTime now = LocalTime.now();

        List<LocalTime> slotTimes = List.of(
                LocalTime.of(1,0),
                LocalTime.of(1,0),
                LocalTime.of(1,0),
                LocalTime.of(1,0),
                LocalTime.of(1,50),
                LocalTime.of(1,0),
                LocalTime.of(1,0),
                LocalTime.of(1,0),
                LocalTime.of(1,50),
                LocalTime.of(1,0)
        );

        LocalTime temp = LocalTime.of(8,30);
        int cnt = 0;
        for (LocalTime plus : slotTimes){
            if (now.isBefore(temp)){
                break;
            }
            cnt++;
            temp=temp.plusHours(plus.getHour());
            temp=temp.plusMinutes(plus.getMinute());
        }

        return cnt;
    }

    //읽기
    //상세 조회
    public ReadReservationDTO reservationGet(String token, Long reservationId){
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(()->new CustomException(ErrorCode.RESERVATION_NOT_FOUND));

        //본인 예약이 맞는지 검증
        String userId = tokenManager.getSubject(token);
        UserRole role = userRepository.findById(userId)
                .orElseThrow(()->new CustomException(ErrorCode.USER_NOT_FOUND))
                .getRole();

        String studentId = reservation.getStudent().getUser().getId();
        if (
                !studentId.equals(userId) &&
                !role.equals(UserRole.TEACHER)
        ){
            throw new CustomException(ErrorCode.IS_NOT_YOUR_RESERVATION);
        }

        return ReadReservationDTO.EntityToDTO(reservation, slotRepository.findPeriodsByReservation_Id(reservationId));
    }

    //전체조회
    public List<ReadReservationDTO> reservationGetAll(String token, Long classroomId){

        List<Reservation> reservations;
        String userId = tokenManager.getSubject(token);
        UserRole role = userRepository.findById(userId)
                .orElseThrow(()->new CustomException(ErrorCode.USER_NOT_FOUND))
                .getRole();

        if (role.equals(UserRole.TEACHER)){ //선생님 권한일 경우
            if (classroomId==null) {
                reservations = reservationRepository.findAll();
            } else{
                reservations = reservationRepository.findAllByClassroom_Id(classroomId);
            }
        } else if (classroomId==null){ //쿼리스트링이 빈 경우
            reservations = reservationRepository.findAllByStudent_User_Id(userId);
        } else { //쿼리스트링이 있는 경우
            reservations = reservationRepository.findAllByClassroom_IdAndStudent_User_Id(classroomId, userId);
        }

        return reservations.stream()
                .map(reservation -> ReadReservationDTO.EntityToDTO(
                        reservation,
                        slotRepository.findPeriodsByReservation_Id(reservation.getId())
                ))
                .toList();
    }

    //생성
    @Transactional
    public Map<String,String> reservationCreate(ReservationCreateDTO dto){
        //4자리수 비밀번호 생성
        int num = ThreadLocalRandom.current().nextInt(0, 10000);
        String randomCode = String.format("%04d", num);
        while(reservationRepository.existsByPassword(randomCode)){ //중복 제외
            num=ThreadLocalRandom.current().nextInt(0, 10000);
            randomCode = String.format("%04d", num);
        }
        //예약 생성
        Reservation reservation = Reservation.builder()
                .createAt(LocalDateTime.now(clock))
                .reason(dto.reason())
                .classroom(
                        classroomRepository.findById(dto.classroomId())
                                .orElseThrow(()->new CustomException(ErrorCode.CLASS_NOT_FOUND))
                )
                .password(randomCode)
                .student(dto.student())
                .build();
        //저장 및 랜덤으로 생성한 비밀번호과 예약id 반환
        reservationRepository.save(reservation);
        return Map.of(
                "code", randomCode,
                "id", reservation.getId().toString()
        );
    }

    //삭제
    @Transactional
    public void reservationDelete(Long id, String token){
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(()-> new CustomException(ErrorCode.RESERVATION_NOT_FOUND));
        String userId = reservation.getStudent().getUser().getId();
        if (!userId.equals(tokenManager.getSubject(token))){
            throw new CustomException(ErrorCode.IS_NOT_YOUR_RESERVATION);
        }
        reservationRepository.deleteById(id);
    }

    //업데이트
    @Transactional
    public void reservationUpdate(Long id, ReservationStatus status){
        Reservation reservation = reservationRepository
                .findById(id)
                .orElseThrow(()->new CustomException(ErrorCode.RESERVATION_NOT_FOUND));
        List<Integer> periods = slotRepository.findPeriodsByReservation_Id(reservation.getId());
        List<Integer> usePeriods = slotRepository.findPeriodsByStudent_Id(reservation.getStudent().getUser().getId());

        for (Integer period:periods){
            if (usePeriods.contains(period)){
                throw new CustomException(ErrorCode.DOUBLE_RESERVATION);
            }
        }
        reservation.setStatus(status);
    }

    @Transactional
    public void reservationUse(Long classroomId, ReservationUseDTO useDTO){
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(()->new CustomException(ErrorCode.CLASS_NOT_FOUND));
        List<Reservation> reservationList = reservationRepository.findByClassroom(classroom);

        Reservation reservation=null;
        for (Reservation temp:reservationList){
            if (temp.getPassword().equals(useDTO.reservationPW())){
                reservation=temp;
                break;
            }
        }
        if (reservation==null){
            throw new CustomException(ErrorCode.RESERVATION_NOT_PASSWORD);
        }

        if (
                !slotRepository.findPeriodsByReservation_Id(reservation.getId())
                        .contains(getSlotByLocaltime())
        ){
            throw new CustomException(ErrorCode.RESERVATION_NOT_TIME);
        }

        if (!reservation.getStatus().equals(ReservationStatus.ALLOW)){
            throw new CustomException(ErrorCode.RESERVATION_NOT_ALLOW);
        }

        reservation.setStatus(ReservationStatus.USE);
    }
}
