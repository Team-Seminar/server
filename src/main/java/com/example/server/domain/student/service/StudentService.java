package com.example.server.domain.student.service;

import com.example.server.domain.student.entity.Student;
import com.example.server.domain.student.presentation.dto.StudentJoinDTO;
import com.example.server.domain.student.repository.StudentRepository;
import com.example.server.global.error.exception.CustomException;
import com.example.server.global.error.exception.ErrorCode;
import com.example.server.domain.user.repository.UserRepository;
import com.example.server.domain.user.entity.UserRole;
import com.example.server.domain.user.service.UserService;
import com.example.server.domain.user.presentation.dto.UserJoinDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, rollbackFor = CustomException.class, timeout = 60) //1분 이상 소요시 자동 롤백
public class    StudentService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final UserService userService;

    //회원가입
    @Transactional
    public String join(StudentJoinDTO dto){
        //학번 중복 예외처리
        if (studentRepository.existsBySchoolNumber(dto.schoolNumber())) {
            throw new CustomException(ErrorCode.OVERLAP_JOIN_STUDENT);
        }

        //유저 회원가입 진행
        userService.join(
                new UserJoinDTO(dto.loginId(), dto.pw(), dto.checkPw()),
                UserRole.STUDENT
        );

        //학생 테이블에 정보 저장
        studentRepository.save(
                Student.builder()
                        .schoolNumber(dto.schoolNumber())
                        .user(userRepository.findByLoginId(dto.loginId())
                                .orElseThrow(()->new CustomException(ErrorCode.USER_NOT_FOUND))
                        )
                        .build()
        );

        return "학생의 회원가입이 성공하였습니다";
    }

    //유저 상세 조회
    public Student findUser(String id){
        return studentRepository.findByUser_Id(id)
                .orElseThrow(()->new CustomException(ErrorCode.USER_NOT_FOUND));
    }
}
