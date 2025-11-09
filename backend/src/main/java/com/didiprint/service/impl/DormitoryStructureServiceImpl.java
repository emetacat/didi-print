package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.didiprint.entity.Campus;
import com.didiprint.entity.Dormitory;
import com.didiprint.entity.DormitoryBuilding;
import com.didiprint.entity.DormitorySection;
import com.didiprint.mapper.CampusMapper;
import com.didiprint.mapper.DormitoryBuildingMapper;
import com.didiprint.mapper.DormitoryMapper;
import com.didiprint.mapper.DormitorySectionMapper;
import com.didiprint.service.DormitoryStructureService;
import org.springframework.lang.Nullable;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DormitoryStructureServiceImpl implements DormitoryStructureService {

    @Autowired
    private CampusMapper campusMapper;

    @Autowired
    private DormitorySectionMapper sectionMapper;

    @Autowired
    private DormitoryBuildingMapper buildingMapper;

    @Autowired
    private DormitoryMapper dormitoryMapper;

    @Override
    public List<Campus> listCampuses(boolean includeLocked) {
        LambdaQueryWrapper<Campus> wrapper = new LambdaQueryWrapper<>();
        if (!includeLocked) {
            wrapper.eq(Campus::getLocked, Boolean.FALSE);
        }
        wrapper.orderByAsc(Campus::getDisplayOrder)
                .orderByAsc(Campus::getId);
        return campusMapper.selectList(wrapper);
    }

    @Override
    public Campus findCampusById(Long id) {
        if (id == null) {
            return null;
        }
        return campusMapper.selectById(id);
    }

    @Override
    public Campus findCampusByName(String name) {
        String normalized = normalizeName(name);
        if (normalized == null) {
            return null;
        }
        QueryWrapper<Campus> wrapper = new QueryWrapper<>();
        wrapper.eq("name", normalized).last("LIMIT 1");
        return campusMapper.selectOne(wrapper);
    }

    @Override
    public Campus createCampus(Campus campus) {
        Campus toSave = prepareCampus(campus, null);
        campusMapper.insert(toSave);
        return campusMapper.selectById(toSave.getId());
    }

    @Override
    public Campus updateCampus(Long id, Campus campus) {
        Campus existing = campusMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        Campus toSave = prepareCampus(campus, existing);
        toSave.setId(id);
        campusMapper.updateById(toSave);
        updateDormitorySnapshotForCampus(id, toSave.getName());
        return campusMapper.selectById(id);
    }

    @Override
    public boolean deleteCampus(Long id) {
        if (id == null) {
            return false;
        }
        if (hasSectionsUnderCampus(id) || hasDormitoriesUnderCampus(id)) {
            return false;
        }
        return campusMapper.deleteById(id) > 0;
    }

    @Override
    public List<DormitorySection> listSectionsByCampus(Long campusId, boolean includeLocked) {
        if (campusId == null) {
            return List.of();
        }
        LambdaQueryWrapper<DormitorySection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormitorySection::getCampusId, campusId);
        if (!includeLocked) {
            wrapper.eq(DormitorySection::getLocked, Boolean.FALSE);
        }
        wrapper.orderByAsc(DormitorySection::getDisplayOrder)
                .orderByAsc(DormitorySection::getId);
        return sectionMapper.selectList(wrapper);
    }

    @Override
    public DormitorySection findSectionById(Long id) {
        if (id == null) {
            return null;
        }
        return sectionMapper.selectById(id);
    }

    @Override
    public DormitorySection findSectionByName(Long campusId, String name) {
        if (campusId == null) {
            return null;
        }
        String normalized = normalizeName(name);
        if (normalized == null) {
            return null;
        }
        QueryWrapper<DormitorySection> wrapper = new QueryWrapper<>();
        wrapper.eq("campus_id", campusId)
                .eq("name", normalized)
                .last("LIMIT 1");
        return sectionMapper.selectOne(wrapper);
    }

    @Override
    public DormitorySection createSection(DormitorySection section) {
        DormitorySection toSave = prepareSection(section, null);
        sectionMapper.insert(toSave);
        return sectionMapper.selectById(toSave.getId());
    }

    @Override
    public DormitorySection updateSection(Long id, DormitorySection section) {
        DormitorySection existing = sectionMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        DormitorySection toSave = prepareSection(section, existing);
        toSave.setId(id);
        sectionMapper.updateById(toSave);
        updateDormitorySnapshotForSection(id, toSave.getName());
        return sectionMapper.selectById(id);
    }

    @Override
    public boolean deleteSection(Long id) {
        if (id == null) {
            return false;
        }
        if (hasBuildingsUnderSection(id) || hasDormitoriesUnderSection(id)) {
            return false;
        }
        return sectionMapper.deleteById(id) > 0;
    }

    @Override
    public List<DormitoryBuilding> listBuildingsBySection(Long sectionId, boolean includeLocked) {
        if (sectionId == null) {
            return List.of();
        }
        LambdaQueryWrapper<DormitoryBuilding> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DormitoryBuilding::getSectionId, sectionId);
        if (!includeLocked) {
            wrapper.eq(DormitoryBuilding::getLocked, Boolean.FALSE);
        }
        wrapper.orderByAsc(DormitoryBuilding::getDisplayOrder)
                .orderByAsc(DormitoryBuilding::getId);
        return buildingMapper.selectList(wrapper);
    }

    @Override
    public DormitoryBuilding findBuildingById(Long id) {
        if (id == null) {
            return null;
        }
        return buildingMapper.selectById(id);
    }

    @Override
    public DormitoryBuilding findBuildingByName(Long sectionId, String name) {
        if (sectionId == null) {
            return null;
        }
        QueryWrapper<DormitoryBuilding> wrapper = new QueryWrapper<>();
        wrapper.eq("section_id", sectionId);
        if (name == null) {
            wrapper.isNull("name");
        } else {
            wrapper.eq("name", normalizeName(name));
        }
        wrapper.last("LIMIT 1");
        return buildingMapper.selectOne(wrapper);
    }

    @Override
    public DormitoryBuilding createBuilding(DormitoryBuilding building) {
        DormitoryBuilding toSave = prepareBuilding(building, null);
        buildingMapper.insert(toSave);
        return buildingMapper.selectById(toSave.getId());
    }

    @Override
    public DormitoryBuilding updateBuilding(Long id, DormitoryBuilding building) {
        DormitoryBuilding existing = buildingMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        DormitoryBuilding toSave = prepareBuilding(building, existing);
        toSave.setId(id);
        buildingMapper.updateById(toSave);
        updateDormitorySnapshotForBuilding(id, toSave.getName());
        return buildingMapper.selectById(id);
    }

    @Override
    public boolean deleteBuilding(Long id) {
        if (id == null) {
            return false;
        }
        if (hasDormitoriesUnderBuilding(id)) {
            return false;
        }
        return buildingMapper.deleteById(id) > 0;
    }

    @Override
    public Campus getOrCreateCampus(String name) {
        String normalized = normalizeName(name);
        if (normalized == null) {
            return null;
        }
        Campus existing = findCampusByName(normalized);
        if (existing != null) {
            return existing;
        }
        Campus campus = new Campus();
        campus.setName(normalized);
        campus.setLocked(Boolean.FALSE);
        campus.setDisplayOrder(nextCampusDisplayOrder());
        campus.setCreatedAt(LocalDateTime.now());
        campus.setUpdatedAt(LocalDateTime.now());
        campusMapper.insert(campus);
        return campus;
    }

    @Override
    public DormitorySection getOrCreateSection(Long campusId, String name) {
        if (campusId == null) {
            return null;
        }
        String normalized = normalizeName(name);
        if (normalized == null) {
            return null;
        }
        DormitorySection existing = findSectionByName(campusId, normalized);
        if (existing != null) {
            return existing;
        }
        DormitorySection section = new DormitorySection();
        section.setCampusId(campusId);
        section.setName(normalized);
        section.setLocked(Boolean.FALSE);
        section.setDisplayOrder(nextSectionDisplayOrder(campusId));
        section.setCreatedAt(LocalDateTime.now());
        section.setUpdatedAt(LocalDateTime.now());
        sectionMapper.insert(section);
        return section;
    }

    @Override
    public DormitoryBuilding getOrCreateBuilding(Long sectionId, String name) {
        if (sectionId == null) {
            return null;
        }
        String normalized = normalizeName(name);
        DormitoryBuilding existing = findBuildingByName(sectionId, normalized);
        if (existing != null) {
            return existing;
        }
        DormitoryBuilding building = new DormitoryBuilding();
        building.setSectionId(sectionId);
        building.setName(normalized);
        building.setLocked(Boolean.FALSE);
        building.setDisplayOrder(nextBuildingDisplayOrder(sectionId));
        building.setCreatedAt(LocalDateTime.now());
        building.setUpdatedAt(LocalDateTime.now());
        buildingMapper.insert(building);
        return building;
    }

    @Override
    public void updateDormitorySnapshotForCampus(Long campusId, String campusName) {
        LambdaUpdateWrapper<Dormitory> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Dormitory::getCampusId, campusId)
                .set(Dormitory::getArea, campusName);
        dormitoryMapper.update(null, wrapper);
    }

    @Override
    public void updateDormitorySnapshotForSection(Long sectionId, String sectionName) {
        LambdaUpdateWrapper<Dormitory> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Dormitory::getSectionId, sectionId)
                .set(Dormitory::getSection, sectionName);
        dormitoryMapper.update(null, wrapper);
    }

    @Override
    public void updateDormitorySnapshotForBuilding(Long buildingId, String buildingName) {
        LambdaUpdateWrapper<Dormitory> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Dormitory::getBuildingId, buildingId)
                .set(Dormitory::getBuilding, buildingName);
        dormitoryMapper.update(null, wrapper);
    }

    @Override
    public Map<Long, Campus> mapCampusesById() {
        return campusMapper.selectList(null).stream()
                .collect(Collectors.toMap(Campus::getId, campus -> campus));
    }

    @Override
    public Map<Long, DormitorySection> mapSectionsById() {
        return sectionMapper.selectList(null).stream()
                .collect(Collectors.toMap(DormitorySection::getId, section -> section));
    }

    @Override
    public Map<Long, DormitoryBuilding> mapBuildingsById() {
        return buildingMapper.selectList(null).stream()
                .collect(Collectors.toMap(DormitoryBuilding::getId, building -> building));
    }

    @Override
    public void populateSnapshot(Dormitory dormitory,
                                 Map<Long, Campus> campusMap,
                                 Map<Long, DormitorySection> sectionMap,
                                 Map<Long, DormitoryBuilding> buildingMap) {
        if (dormitory == null) {
            return;
        }
        Campus campus = campusMap.get(dormitory.getCampusId());
        DormitorySection section = sectionMap.get(dormitory.getSectionId());
        DormitoryBuilding building = Optional.ofNullable(dormitory.getBuildingId())
                .map(buildingMap::get)
                .orElse(null);
        if (campus != null) {
            dormitory.setArea(campus.getName());
        }
        if (section != null) {
            dormitory.setSection(section.getName());
        }
        if (building != null) {
            dormitory.setBuilding(building.getName());
        } else if (dormitory.getBuildingId() == null) {
            dormitory.setBuilding(null);
        }
    }

    private Campus prepareCampus(Campus incoming, @Nullable Campus existing) {
        Campus result = new Campus();
        String name = normalizeName(incoming != null ? incoming.getName() : null);
        if (name == null) {
            throw new IllegalArgumentException("Campus name is required");
        }
        result.setName(name);
        result.setLocked(Optional.ofNullable(incoming)
                .map(Campus::getLocked)
                .orElseGet(() -> existing != null ? existing.getLocked() : Boolean.FALSE));
        Integer order = Optional.ofNullable(incoming)
                .map(Campus::getDisplayOrder)
                .orElse(null);
        if (order == null) {
            order = existing != null ? existing.getDisplayOrder() : nextCampusDisplayOrder();
        }
        result.setDisplayOrder(order);
        LocalDateTime now = LocalDateTime.now();
        result.setCreatedAt(existing != null ? existing.getCreatedAt() : now);
        result.setUpdatedAt(now);
        return result;
    }

    private DormitorySection prepareSection(DormitorySection incoming, @Nullable DormitorySection existing) {
        if (incoming == null) {
            throw new IllegalArgumentException("Section payload is required");
        }
        Long campusId = Optional.ofNullable(incoming.getCampusId())
                .orElseGet(() -> existing != null ? existing.getCampusId() : null);
        if (campusId == null) {
            throw new IllegalArgumentException("Campus ID is required for section");
        }
        if (campusMapper.selectById(campusId) == null) {
            throw new IllegalArgumentException("Campus does not exist");
        }
        DormitorySection result = new DormitorySection();
        result.setCampusId(campusId);
        String name = normalizeName(incoming.getName());
        if (name == null) {
            throw new IllegalArgumentException("Section name is required");
        }
        result.setName(name);
        result.setLocked(Optional.ofNullable(incoming.getLocked())
                .orElseGet(() -> existing != null ? existing.getLocked() : Boolean.FALSE));
        Integer order = incoming.getDisplayOrder();
        if (order == null) {
            order = existing != null ? existing.getDisplayOrder() : nextSectionDisplayOrder(campusId);
        }
        result.setDisplayOrder(order);
        LocalDateTime now = LocalDateTime.now();
        result.setCreatedAt(existing != null ? existing.getCreatedAt() : now);
        result.setUpdatedAt(now);
        return result;
    }

    private DormitoryBuilding prepareBuilding(DormitoryBuilding incoming, @Nullable DormitoryBuilding existing) {
        if (incoming == null) {
            throw new IllegalArgumentException("Building payload is required");
        }
        Long sectionId = Optional.ofNullable(incoming.getSectionId())
                .orElseGet(() -> existing != null ? existing.getSectionId() : null);
        if (sectionId == null) {
            throw new IllegalArgumentException("Section ID is required for building");
        }
        if (sectionMapper.selectById(sectionId) == null) {
            throw new IllegalArgumentException("Section does not exist");
        }
        DormitoryBuilding result = new DormitoryBuilding();
        result.setSectionId(sectionId);
        result.setName(normalizeName(incoming.getName()));
        result.setLocked(Optional.ofNullable(incoming.getLocked())
                .orElseGet(() -> existing != null ? existing.getLocked() : Boolean.FALSE));
        Integer order = incoming.getDisplayOrder();
        if (order == null) {
            order = existing != null ? existing.getDisplayOrder() : nextBuildingDisplayOrder(sectionId);
        }
        result.setDisplayOrder(order);
        LocalDateTime now = LocalDateTime.now();
        result.setCreatedAt(existing != null ? existing.getCreatedAt() : now);
        result.setUpdatedAt(now);
        return result;
    }

    private Integer nextCampusDisplayOrder() {
        return campusMapper.selectList(null).stream()
                .map(Campus::getDisplayOrder)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .map(order -> order + 1)
                .orElse(1);
    }

    private Integer nextSectionDisplayOrder(Long campusId) {
        return listSectionsByCampus(campusId, true).stream()
                .map(DormitorySection::getDisplayOrder)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .map(order -> order + 1)
                .orElse(1);
    }

    private Integer nextBuildingDisplayOrder(Long sectionId) {
        return listBuildingsBySection(sectionId, true).stream()
                .map(DormitoryBuilding::getDisplayOrder)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .map(order -> order + 1)
                .orElse(1);
    }

    private boolean hasSectionsUnderCampus(Long campusId) {
        QueryWrapper<DormitorySection> wrapper = new QueryWrapper<>();
        wrapper.eq("campus_id", campusId).last("LIMIT 1");
        return sectionMapper.selectCount(wrapper) > 0;
    }

    private boolean hasBuildingsUnderSection(Long sectionId) {
        QueryWrapper<DormitoryBuilding> wrapper = new QueryWrapper<>();
        wrapper.eq("section_id", sectionId).last("LIMIT 1");
        return buildingMapper.selectCount(wrapper) > 0;
    }

    private boolean hasDormitoriesUnderCampus(Long campusId) {
        QueryWrapper<Dormitory> wrapper = new QueryWrapper<>();
        wrapper.eq("campus_id", campusId).last("LIMIT 1");
        return dormitoryMapper.selectCount(wrapper) > 0;
    }

    private boolean hasDormitoriesUnderSection(Long sectionId) {
        QueryWrapper<Dormitory> wrapper = new QueryWrapper<>();
        wrapper.eq("section_id", sectionId).last("LIMIT 1");
        return dormitoryMapper.selectCount(wrapper) > 0;
    }

    private boolean hasDormitoriesUnderBuilding(Long buildingId) {
        QueryWrapper<Dormitory> wrapper = new QueryWrapper<>();
        wrapper.eq("building_id", buildingId).last("LIMIT 1");
        return dormitoryMapper.selectCount(wrapper) > 0;
    }

    private String normalizeName(String name) {
        if (name == null) {
            return null;
        }
        String normalized = name.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
