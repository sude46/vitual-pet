package com.petdiary.mapper;

import com.petdiary.entity.Handbook;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface HandbookMapper {

    int insertIgnore(Handbook handbook);

    List<Handbook> findByUserAndType(@Param("userId") Long userId, @Param("handType") String handType);

    int deleteByUser(Long userId);
}
