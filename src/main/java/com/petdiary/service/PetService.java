package com.petdiary.service;

import com.petdiary.entity.Pet;
import com.petdiary.util.PageResult;

import java.util.List;

public interface PetService {

    int MAX_PETS = 3;

    List<Pet> myPets(Long userId);

    Pet adopt(Long userId, Long speciesId, String nickname);

    Pet getForOwner(Long petId, Long userId);

    Pet get(Long petId);

    boolean feed(Long petId, Long userId);

    boolean play(Long petId, Long userId);

    void useItem(Long petId, Long userId, Long itemId);

    void togglePublic(Long petId, Long userId);

    void updateRoomTheme(Long petId, Long userId, String theme);

    void updateDress(Long petId, Long userId, String[] accessories, String collar, String[] props);

    List<Pet> listAll();

    List<Pet> listPublic();

    PageResult<Pet> pagePublic(int page, int size);

    List<Pet> topByIntimacy(int limit);

    void delete(Long petId);

    long count();
}
