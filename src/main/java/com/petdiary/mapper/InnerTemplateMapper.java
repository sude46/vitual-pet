package com.petdiary.mapper;

import com.petdiary.entity.InnerTemplate;

import java.util.List;

public interface InnerTemplateMapper {

    List<InnerTemplate> findEnabledByTag(String ruleTag);

    List<InnerTemplate> findAll();
}
