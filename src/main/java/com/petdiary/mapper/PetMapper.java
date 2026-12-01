package com.petdiary.mapper;

import com.petdiary.entity.Pet;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PetMapper {

    List<Pet> findByOwner(Long ownerId);

    Pet findById(Long id);

    long countByOwner(Long ownerId);

    long countBySpecies(Long speciesId);

    List<Pet> findPublic();

    List<Pet> findTopByIntimacy(@Param("limit") int limit);

    List<Pet> findAllWithOwner();

    List<Pet> findAllForSettle();

    int insert(Pet pet);

    int updateAttributes(Pet pet);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int updatePublic(@Param("id") Long id, @Param("isPublic") Integer isPublic);

    int updateRoomTheme(@Param("id") Long id, @Param("theme") String theme);

    int updateDress(@Param("id") Long id, @Param("accessory") String accessory,
                    @Param("collar") String collar, @Param("props") String props);

    int deleteById(Long id);

    long count();
}
