package com.petdiary.service.impl;

import com.petdiary.entity.InnerDiary;
import com.petdiary.mapper.InnerDiaryMapper;
import com.petdiary.service.InnerDiaryService;
import com.petdiary.util.PageResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InnerDiaryServiceImpl implements InnerDiaryService {

    private final InnerDiaryMapper innerDiaryMapper;

    public InnerDiaryServiceImpl(InnerDiaryMapper innerDiaryMapper) {
        this.innerDiaryMapper = innerDiaryMapper;
    }

    @Override
    public PageResult<InnerDiary> pageByPet(Long petId, int page, int size) {
        long total = innerDiaryMapper.countByPet(petId);
        List<InnerDiary> list = innerDiaryMapper.findByPet(petId, PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public List<InnerDiary> listAllByPet(Long petId) {
        return innerDiaryMapper.findAllByPet(petId);
    }

    @Override
    public PageResult<InnerDiary> pageAll(int page, int size) {
        long total = innerDiaryMapper.countAll();
        List<InnerDiary> list = innerDiaryMapper.findAll(PageResult.offset(page, size), size);
        return new PageResult<>(list, page, size, total);
    }

    @Override
    public void delete(Long id) {
        innerDiaryMapper.deleteById(id);
    }
}
