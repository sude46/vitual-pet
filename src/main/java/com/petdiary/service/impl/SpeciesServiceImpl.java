package com.petdiary.service.impl;

import com.petdiary.entity.PetSpecies;
import com.petdiary.exception.BizException;
import com.petdiary.mapper.PetMapper;
import com.petdiary.mapper.PetSpeciesMapper;
import com.petdiary.service.SpeciesService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class SpeciesServiceImpl implements SpeciesService {

    private static final Set<String> MODEL_KEYS = Set.of(
            "cat", "dog", "rabbit", "fox", "penguin", "hamster", "corgi", "panda", "chinchilla");

    private final PetSpeciesMapper speciesMapper;
    private final PetMapper petMapper;

    public SpeciesServiceImpl(PetSpeciesMapper speciesMapper, PetMapper petMapper) {
        this.speciesMapper = speciesMapper;
        this.petMapper = petMapper;
    }

    @Override
    public List<PetSpecies> listEnabled() {
        return speciesMapper.findEnabled();
    }

    @Override
    public List<PetSpecies> listAll() {
        return speciesMapper.findAll();
    }

    @Override
    public PetSpecies get(Long id) {
        return speciesMapper.findById(id);
    }

    @Override
    public void save(PetSpecies species) {
        validate(species);
        species.setEnabled(1);
        if (species.getImagePath() == null) {
            species.setImagePath("");
        }
        speciesMapper.insert(species);
    }
    @Override
    public void update(PetSpecies species) {
        validate(species);
        if (speciesMapper.findById(species.getId()) == null) {
            throw new BizException("宠物种类不存在");
        }
        speciesMapper.update(species);
    }

    private void validate(PetSpecies species) {
        if (species.getName() == null || species.getName().isBlank()) {
            throw new BizException("种类名称不能为空");
        }
        checkRange(species.getInitHunger(), "初始饥饿值");
        checkRange(species.getInitMood(), "初始心情值");
        checkRange(species.getInitHealth(), "初始健康值");
        if (species.getModelKey() == null || species.getModelKey().isBlank()) {
            species.setModelKey("cat");
        } else if (!MODEL_KEYS.contains(species.getModelKey())) {
            throw new BizException("3D 模型标识不合法");
        }
    }

    private void checkRange(Integer value, String label) {
        if (value == null || value < 0 || value > 100) {
            throw new BizException(label + "需在 0-100 之间");
        }
    }

    @Override
    public void toggle(Long id) {
        PetSpecies species = speciesMapper.findById(id);
        if (species == null) {
            throw new BizException("宠物种类不存在");
        }
        species.setEnabled(species.getEnabled() != null && species.getEnabled() == 1 ? 0 : 1);
        speciesMapper.updateEnabled(species);
    }

    @Override
    public void delete(Long id) {
        if (petMapper.countBySpecies(id) > 0) {
            throw new BizException("该种类下还有宠物，不能删除，可先停用");
        }
        speciesMapper.deleteById(id);
    }
}
