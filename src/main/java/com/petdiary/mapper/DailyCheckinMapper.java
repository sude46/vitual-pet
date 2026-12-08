package com.petdiary.mapper;

import com.petdiary.entity.DailyCheckin;
import org.apache.ibatis.annotations.Param;

public interface DailyCheckinMapper {

    int insert(DailyCheckin checkin);

    int countToday(@Param("userId") Long userId);
}
