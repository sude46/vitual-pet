package com.petdiary.service;

import com.petdiary.entity.CareDiary;
import com.petdiary.util.PageResult;

import java.time.LocalDate;
import java.util.List;

public interface CareDiaryService {

    PageResult<CareDiary> pageByPet(Long petId, int page, int size);

    List<CareDiary> listByDate(Long petId, LocalDate date);

    List<CareDiary> listAllByPet(Long petId);

    CareDiary latestByPet(Long petId);

    void addRemark(Long id, Long userId, String remark);

    PageResult<CareDiary> pageAll(int page, int size);

    void delete(Long id);
}
