package com.petdiary.service;

import com.petdiary.entity.PetSpecies;

import java.util.List;

public interface SpeciesService {

    List<PetSpecies> listEnabled();

    List<PetSpecies> listAll();

    PetSpecies get(Long id);

    void save(PetSpecies species);

    void update(PetSpecies species);

    void toggle(Long id);

    void delete(Long id);
}
