package com.petdiary.service;

import com.petdiary.entity.InnerDiary;
import com.petdiary.util.PageResult;

public interface InnerDiaryService {

    PageResult<InnerDiary> pageByPet(Long petId, int page, int size);

    java.util.List<InnerDiary> listAllByPet(Long petId);

    PageResult<InnerDiary> pageAll(int page, int size);

    void delete(Long id);
}
