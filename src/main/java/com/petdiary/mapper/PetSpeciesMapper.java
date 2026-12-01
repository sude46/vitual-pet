package com.petdiary.mapper;

import com.petdiary.entity.PetSpecies;

import java.util.List;

public interface PetSpeciesMapper {

    List<PetSpecies> findEnabled();

    List<PetSpecies> findAll();

    PetSpecies findById(Long id);

    int insert(PetSpecies species);

    int update(PetSpecies species);

    int updateEnabled(PetSpecies species);

    int deleteById(Long id);
}
