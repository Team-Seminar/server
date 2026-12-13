package com.example.server.domain.classroom.service;

import com.example.server.domain.classroom.entity.Classroom;
import com.example.server.domain.classroom.repository.ClassroomRepository;
import com.example.server.global.error.exception.CustomException;
import com.example.server.global.error.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true, rollbackFor = CustomException.class, timeout = 60) //1분 이상 소요시 자동 롤백
public class ClassroomService {
    private final ClassroomRepository classroomRepository;

    //조회
    //상세 조회
    public Classroom classroomGet(Long classId) {
        return classroomRepository
                .findById(classId)
                .orElseThrow(()->new CustomException(ErrorCode.CLASS_NOT_FOUND));
    }
    //전체 조회
    public List<Classroom> classroomGetAll() {
        return classroomRepository.findAll();
    }

}
