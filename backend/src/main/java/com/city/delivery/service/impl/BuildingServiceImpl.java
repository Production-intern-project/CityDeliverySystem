package com.city.delivery.service.impl;

import com.city.delivery.dto.response.BuildingVO;
import com.city.delivery.entity.Building;
import com.city.delivery.mapper.BuildingMapper;
import com.city.delivery.service.BuildingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BuildingServiceImpl implements BuildingService {
    
    @Autowired
    private BuildingMapper buildingMapper;
    
    @Override
    public List<BuildingVO> listAll() {
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Building::getDeleted, 0);
        return buildingMapper.selectList(wrapper).stream()
                .map(BuildingVO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public IPage<BuildingVO> listPage(Integer page, Integer size, String name) {
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Building::getDeleted, 0);
        if (name != null && !name.isEmpty()) {
            wrapper.like(Building::getName, name);
        }
        Page<Building> pageParam = new Page<>(page, size);
        IPage<Building> resultPage = buildingMapper.selectPage(pageParam, wrapper);
        return resultPage.convert(BuildingVO::fromEntity);
    }
    
    @Override
    public List<BuildingVO> listWarehouses() {
        return buildingMapper.selectWarehouses().stream()
                .map(BuildingVO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public BuildingVO getById(Long id) {
        Building building = buildingMapper.selectById(id);
        return building != null ? BuildingVO.fromEntity(building) : null;
    }
    
    @Override
    public BuildingVO searchByName(String name) {
        LambdaQueryWrapper<Building> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Building::getName, name)
                .eq(Building::getDeleted, 0);
        Building building = buildingMapper.selectOne(wrapper);
        return building != null ? BuildingVO.fromEntity(building) : null;
    }
    
    @Override
    public BuildingVO findNearest(Double x, Double y) {
        Building building = buildingMapper.selectNearestBuilding(x, y);
        return building != null ? BuildingVO.fromEntity(building) : null;
    }
}
