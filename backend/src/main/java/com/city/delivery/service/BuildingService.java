package com.city.delivery.service;

import com.city.delivery.dto.response.BuildingVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

public interface BuildingService {
    
    List<BuildingVO> listAll();
    
    IPage<BuildingVO> listPage(Integer page, Integer size, String name);
    
    List<BuildingVO> listWarehouses();
    
    BuildingVO getById(Long id);
    
    BuildingVO searchByName(String name);
    
    BuildingVO findNearest(Double x, Double y);
}