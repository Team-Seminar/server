package com.example.server.domain.reservation.presentation;

import com.example.server.domain.reservation.service.ReservationFacade;
import com.example.server.domain.reservation.presentation.dto.ReadReservationDTO;
import com.example.server.domain.reservation.presentation.dto.BookingDTO;
import com.example.server.domain.reservation.presentation.dto.ReservationUseDTO;
import com.example.server.global.common.dto.ResponseDTO;
import com.example.server.global.error.exception.CustomException;
import com.example.server.global.error.exception.ErrorCode;
import com.example.server.domain.reservation.service.ReservationService;
import com.example.server.domain.reservation.entity.ReservationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reservation")
public class ReservationController {
    final private ReservationService reservationService;
    private final ReservationFacade reservationFacade;

    //생성
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseDTO<String> RequestCreate(
            @RequestHeader("Authorization") String token,
            @RequestBody BookingDTO dto
    ){
        LocalTime nowTime=LocalTime.now(java.time.ZoneId.of("Asia/Seoul"));
        if (
                nowTime.isBefore(LocalTime.of(12,0)) &&
                nowTime.isAfter(LocalTime.of(19,30))
        ){
            throw new CustomException(ErrorCode.IS_TIME_NOT);
        }
        return ResponseDTO.<String>success(
                reservationFacade.booking(token, dto)
        );
    }

    //읽기
    //상세
    @GetMapping("/{id}")
    public ResponseDTO<ReadReservationDTO> RequestGet(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id
    ){
        return ResponseDTO.<ReadReservationDTO>success(reservationService.reservationGet(token,id));
    }

    //전체
    @GetMapping()
    public ResponseDTO<List<ReadReservationDTO>> RequestGetAll(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) Long classroomId
    ){
        return ResponseDTO.<List<ReadReservationDTO>>success(reservationService.reservationGetAll(token, classroomId));
    }

    //수정
    //예약 승인&거절 api
    @PreAuthorize("hasRole('TEACHER')")
    @PatchMapping("/{reservationId}/{status}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void UpdateStatus(
            @PathVariable Long reservationId,
            @PathVariable ReservationStatus status
    ){
        reservationService.reservationUpdate(reservationId, status);
    }

    //임베디드 교실 이용으로 상태 변경을 위한 api
    @PatchMapping("/{classroomId}/use")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void use(
            @PathVariable Long classroomId,
            @RequestBody ReservationUseDTO useDTO
    ){
        reservationService.reservationUse(classroomId, useDTO);
    }

    //삭제
    //예약 취소시 실행
    @DeleteMapping("/{reservationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void DeleteRequest(
            @PathVariable Long reservationId,
            @RequestHeader("Authorization") String token
    ){
        reservationService.reservationDelete(reservationId, token);
    }
}
