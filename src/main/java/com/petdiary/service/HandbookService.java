package com.petdiary.service;

import com.petdiary.entity.Handbook;

import java.util.List;
import java.util.Map;

public interface HandbookService {

    void record(Long userId, String handType, String refKey);

    Map<String, List<Handbook>> grouped(Long userId);
}
