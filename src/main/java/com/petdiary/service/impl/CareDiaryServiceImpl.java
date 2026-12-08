package com.petdiary.service.impl;

import com.petdiary.entity.CareDiary;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.CareDiaryMapper;
import com.petdiary.service.CareDiaryService;
import com.petdiary.util.PageResult;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CareDiaryServiceImpl implements CareDiaryService {

    private final CareDiaryMapper careDiaryMapper;

    public CareDiaryServiceImpl(CareDiaryMapper careDiaryMapper) {
        this.careDiaryMapper = careDiaryMapper;
    }

    @Override
    public PageResult<CareDiary> pageByPet(Long petId, int page, int size) {
        long total = careDiaryMapper.countByPet(petId);
        List<CareDiary> list = careDiaryMapper.findByPet(petId, PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public List<CareDiary> listByDate(Long petId, LocalDate date) {
        if (date == null) {
            throw new BizException("请选择日期");
        }
        return careDiaryMapper.findByPetBetween(petId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    @Override
    public List<CareDiary> listAllByPet(Long petId) {
        return careDiaryMapper.findAllByPet(petId);
    }

    @Override
    public CareDiary latestByPet(Long petId) {
        return careDiaryMapper.findLatestByPet(petId);
    }

    @Override
    public void addRemark(Long id, Long userId, String remark) {
        CareDiary diary = careDiaryMapper.findById(id);
        if (diary == null) {
            throw new BizException("记录不存在");
        }
        if (!diary.getUserId().equals(userId)) {
            throw new BizException("无权修改他人的记录");
        }
        if (remark != null && remark.length() > 100) {
            throw new BizException("备注不能超过 100 个字符");
        }
        careDiaryMapper.updateRemark(id, remark == null ? null : remark.trim());
    }

    @Override
    public PageResult<CareDiary> pageAll(int page, int size) {
        long total = careDiaryMapper.countAll();
        List<CareDiary> list = careDiaryMapper.findAll(PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public void delete(Long id) {
        careDiaryMapper.deleteById(id);
    }
}
