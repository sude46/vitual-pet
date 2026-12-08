package com.petdiary.mapper;

import com.petdiary.entity.InnerDiary;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface InnerDiaryMapper {

    List<InnerDiary> findByPet(@Param("petId") Long petId,
                               @Param("offset") int offset,
                               @Param("limit") int limit);

    List<InnerDiary> findAllByPet(Long petId);

    long countByPet(Long petId);

    InnerDiary findLatestByPet(Long petId);

    List<InnerDiary> findAll(@Param("offset") int offset, @Param("limit") int limit);

    long countAll();

    int insert(InnerDiary diary);

    int deleteById(Long id);

    int deleteByPet(Long petId);
}
