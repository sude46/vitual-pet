package com.petdiary.service;

public interface CheckinService {

    boolean checkedInToday(Long userId);

    int checkIn(Long userId);
}
