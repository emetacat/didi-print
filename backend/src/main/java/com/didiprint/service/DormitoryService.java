package com.didiprint.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.didiprint.dto.DormitoryHierarchyNode;
import com.didiprint.entity.Dormitory;
import java.util.List;

public interface DormitoryService {
    Dormitory create(Dormitory dorm);
    Dormitory update(Long id, Dormitory dorm);
    Dormitory findById(Long id);
    Page<Dormitory> page(int page, int size, String q);
    boolean deleteById(Long id);
    Dormitory findByLocation(String area, String section, String building, String roomNumber);
    Dormitory findOrCreate(String area, String section, String building, String roomNumber);
    List<DormitoryHierarchyNode> hierarchy(boolean includeLocked);
}
