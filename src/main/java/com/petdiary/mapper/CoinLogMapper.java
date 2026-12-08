package com.petdiary.mapper;

import com.petdiary.entity.CoinLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CoinLogMapper {

    int insert(CoinLog log);

    int sumToday(@Param("userId") Long userId, @Param("reason") String reason);

    List<CoinLog> findByUser(@Param("userId") Long userId, @Param("limit") int limit);
}
