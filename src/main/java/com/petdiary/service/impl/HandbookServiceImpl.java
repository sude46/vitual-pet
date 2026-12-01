package com.petdiary.service.impl;

import com.petdiary.entity.Handbook;
import com.petdiary.mapper.HandbookMapper;
import com.petdiary.service.HandbookService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class HandbookServiceImpl implements HandbookService {

    private final HandbookMapper handbookMapper;

    public HandbookServiceImpl(HandbookMapper handbookMapper) {
        this.handbookMapper = handbookMapper;
    }

    @Override
    public void record(Long userId, String handType, String refKey) {
        Handbook handbook = new Handbook();
        handbook.setUserId(userId);
        handbook.setHandType(handType);
        handbook.setRefKey(refKey);
        handbookMapper.insertIgnore(handbook);
    }

    @Override
    public Map<String, List<Handbook>> grouped(Long userId) {
        Map<String, List<Handbook>> result = new LinkedHashMap<>();
        List<Handbook> statuses = handbookMapper.findByUserAndType(userId, "STATUS");
        for (Handbook item : statuses) {
            item.setDisplayName(com.petdiary.util.StatusUtil.text(item.getRefKey()));
        }
        result.put("SPECIES", handbookMapper.findByUserAndType(userId, "SPECIES"));
        result.put("ITEM", handbookMapper.findByUserAndType(userId, "ITEM"));
        result.put("STATUS", statuses);
        return result;
    }
}
