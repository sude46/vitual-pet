package com.petdiary.mapper;

import com.petdiary.entity.CareDiary;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CareDiaryMapper {

    List<CareDiary> findByPet(@Param("petId") Long petId,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    List<CareDiary> findAllByPet(Long petId);

    List<CareDiary> findByPetBetween(@Param("petId") Long petId,
                                     @Param("start") LocalDateTime start,
                                     @Param("end") LocalDateTime end);

    long countByPet(Long petId);

    CareDiary findLatestByPet(Long petId);

    CareDiary findById(Long id);

    List<CareDiary> findAll(@Param("offset") int offset, @Param("limit") int limit);

    long countAll();

    int insert(CareDiary diary);

    int updateRemark(@Param("id") Long id, @Param("remark") String remark);

    int deleteById(Long id);

    int deleteByPet(Long petId);
}
