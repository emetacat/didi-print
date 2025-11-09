package com.didiprint.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.didiprint.dto.DormitoryHierarchyNode;
import com.didiprint.entity.Campus;
import com.didiprint.entity.Dormitory;
import com.didiprint.entity.DormitoryBuilding;
import com.didiprint.entity.DormitorySection;
import com.didiprint.mapper.DormitoryMapper;
import com.didiprint.service.DormitoryService;
import com.didiprint.service.DormitoryStructureService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DormitoryServiceImpl implements DormitoryService {

    private static final Long NULL_BUILDING_KEY = -1L;

    @Autowired
    private DormitoryMapper dormitoryMapper;

    @Autowired
    private DormitoryStructureService structureService;

    @Override
    public Dormitory create(Dormitory dorm) {
        Dormitory prepared = prepareRoomEntity(dorm, null);
        dormitoryMapper.insert(prepared);
        return dormitoryMapper.selectById(prepared.getId());
    }

    @Override
    public Dormitory update(Long id, Dormitory dorm) {
        Dormitory existing = dormitoryMapper.selectById(id);
        if (existing == null) {
            return null;
        }
        Dormitory prepared = prepareRoomEntity(dorm, existing);
        prepared.setId(id);
        prepared.setCreatedAt(existing.getCreatedAt());
        dormitoryMapper.updateById(prepared);
        return dormitoryMapper.selectById(id);
    }

    @Override
    public Dormitory findById(Long id) {
        return dormitoryMapper.selectById(id);
    }

    @Override
    public Page<Dormitory> page(int page, int size, String q) {
        Page<Dormitory> p = new Page<>(page, size);
        LambdaQueryWrapper<Dormitory> wrapper = new LambdaQueryWrapper<>();
        if (q != null && !q.isBlank()) {
            String keyword = q.trim();
            wrapper.and(w -> w.like(Dormitory::getArea, keyword)
                    .or()
                    .like(Dormitory::getSection, keyword)
                    .or()
                    .like(Dormitory::getBuilding, keyword)
                    .or()
                    .like(Dormitory::getRoomNumber, keyword));
        }
        wrapper.orderByAsc(Dormitory::getArea)
                .orderByAsc(Dormitory::getSection)
                .orderByAsc(Dormitory::getBuilding)
                .orderByAsc(Dormitory::getRoomNumber);
        Page<Dormitory> result = dormitoryMapper.selectPage(p, wrapper);
        Map<Long, Campus> campusMap = structureService.mapCampusesById();
        Map<Long, DormitorySection> sectionMap = structureService.mapSectionsById();
        Map<Long, DormitoryBuilding> buildingMap = structureService.mapBuildingsById();
        result.getRecords().forEach(record ->
                structureService.populateSnapshot(record, campusMap, sectionMap, buildingMap));
        return result;
    }

    @Override
    public boolean deleteById(Long id) {
        return dormitoryMapper.deleteById(id) > 0;
    }

    @Override
    public Dormitory findByLocation(String area, String section, String building, String roomNumber) {
        String normalizedRoom = normalizeRoomNumber(roomNumber);
        if (normalizedRoom == null) {
            return null;
        }
        Campus campus = structureService.findCampusByName(area);
        if (campus == null) {
            return null;
        }
        DormitorySection sec = structureService.findSectionByName(campus.getId(), section);
        if (sec == null) {
            return null;
        }
        DormitoryBuilding bld = null;
        String buildingName = normalizeName(building);
        if (buildingName != null) {
            bld = structureService.findBuildingByName(sec.getId(), buildingName);
            if (bld == null) {
                return null;
            }
        }
        return findByIdentifiers(campus.getId(), sec.getId(), bld != null ? bld.getId() : null, normalizedRoom);
    }

    @Override
    public Dormitory findOrCreate(String area, String section, String building, String roomNumber) {
        String normalizedRoom = normalizeRoomNumber(roomNumber);
        if (normalizedRoom == null) {
            return null;
        }
        Campus campus = structureService.getOrCreateCampus(area);
        if (campus == null) {
            return null;
        }
        DormitorySection sec = structureService.getOrCreateSection(campus.getId(), section);
        if (sec == null) {
            return null;
        }
        DormitoryBuilding bld = null;
        String buildingName = normalizeName(building);
        if (buildingName != null) {
            bld = structureService.getOrCreateBuilding(sec.getId(), buildingName);
        }
        Dormitory existing = findByIdentifiers(campus.getId(), sec.getId(), bld != null ? bld.getId() : null, normalizedRoom);
        if (existing != null) {
            return existing;
        }
        Dormitory toCreate = new Dormitory();
        toCreate.setCampusId(campus.getId());
        toCreate.setSectionId(sec.getId());
        toCreate.setBuildingId(bld != null ? bld.getId() : null);
        toCreate.setRoomNumber(normalizedRoom);
        toCreate.setArea(campus.getName());
        toCreate.setSection(sec.getName());
        toCreate.setBuilding(bld != null ? bld.getName() : null);
        LocalDateTime now = LocalDateTime.now();
        toCreate.setCreatedAt(now);
        toCreate.setUpdatedAt(now);
        try {
            dormitoryMapper.insert(toCreate);
            return dormitoryMapper.selectById(toCreate.getId());
        } catch (DuplicateKeyException ignored) {
            return findByIdentifiers(campus.getId(), sec.getId(), bld != null ? bld.getId() : null, normalizedRoom);
        }
    }

    @Override
    public List<DormitoryHierarchyNode> hierarchy(boolean includeLocked) {
        List<Campus> campuses = structureService.listCampuses(includeLocked);
        if (campuses.isEmpty()) {
            return List.of();
        }
        Map<Long, Campus> campusMap = new LinkedHashMap<>();
        for (Campus campus : campuses) {
            campusMap.putIfAbsent(campus.getId(), campus);
        }
        Map<Long, DormitorySection> allSections = structureService.mapSectionsById();
        Map<Long, DormitoryBuilding> allBuildings = structureService.mapBuildingsById();

        List<DormitorySection> sections = allSections.values().stream()
                .filter(section -> campusMap.containsKey(section.getCampusId()))
                .filter(section -> includeLocked || Boolean.FALSE.equals(section.getLocked()))
                .sorted(sectionComparator())
                .toList();
        Map<Long, List<DormitorySection>> sectionsByCampus = sections.stream()
                .collect(Collectors.groupingBy(DormitorySection::getCampusId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, DormitorySection> allowedSectionMap = new LinkedHashMap<>();
        for (DormitorySection section : sections) {
            allowedSectionMap.putIfAbsent(section.getId(), section);
        }

        List<DormitoryBuilding> buildings = allBuildings.values().stream()
                .filter(building -> allowedSectionMap.containsKey(building.getSectionId()))
                .filter(building -> includeLocked || Boolean.FALSE.equals(building.getLocked()))
                .sorted(buildingComparator())
                .toList();
        Map<Long, List<DormitoryBuilding>> buildingsBySection = buildings.stream()
                .collect(Collectors.groupingBy(DormitoryBuilding::getSectionId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, DormitoryBuilding> allowedBuildingMap = new LinkedHashMap<>();
        for (DormitoryBuilding building : buildings) {
            allowedBuildingMap.putIfAbsent(building.getId(), building);
        }

        LambdaQueryWrapper<Dormitory> roomWrapper = new LambdaQueryWrapper<>();
        roomWrapper.in(Dormitory::getCampusId, campusMap.keySet());
        List<Dormitory> rooms = dormitoryMapper.selectList(roomWrapper).stream()
                .filter(room -> allowedSectionMap.containsKey(room.getSectionId()))
                .filter(room -> {
                    if (room.getBuildingId() == null) {
                        return true;
                    }
                    DormitoryBuilding building = allowedBuildingMap.get(room.getBuildingId());
                    return building != null;
                })
                .toList();
        Map<Long, List<Dormitory>> roomsBySection = rooms.stream()
                .collect(Collectors.groupingBy(Dormitory::getSectionId, LinkedHashMap::new, Collectors.toList()));

        List<DormitoryHierarchyNode> nodes = new ArrayList<>();
        for (Campus campus : campuses) {
            List<DormitorySection> campusSections = sectionsByCampus.getOrDefault(campus.getId(), List.of());
            List<DormitoryHierarchyNode.SectionNode> sectionNodes = new ArrayList<>();
            long campusRoomCount = 0;

            for (DormitorySection section : campusSections) {
                List<Dormitory> sectionRooms = roomsBySection.getOrDefault(section.getId(), List.of());
                Map<Long, List<Dormitory>> roomsByBuilding = sectionRooms.stream()
                        .collect(Collectors.groupingBy(dorm -> dorm.getBuildingId() == null ? NULL_BUILDING_KEY : dorm.getBuildingId(), LinkedHashMap::new, Collectors.toList()));

                List<DormitoryBuilding> sectionBuildings = buildingsBySection.getOrDefault(section.getId(), List.of());
                List<DormitoryHierarchyNode.BuildingNode> buildingNodes = new ArrayList<>();
                long sectionRoomCount = 0;

                for (DormitoryBuilding building : sectionBuildings) {
                    List<Dormitory> buildingRooms = roomsByBuilding.getOrDefault(building.getId(), List.of());
                    long roomCount = buildingRooms.size();
                    sectionRoomCount += roomCount;
                    buildingNodes.add(new DormitoryHierarchyNode.BuildingNode(
                            building.getId(),
                            building.getName(),
                            Boolean.TRUE.equals(building.getLocked()),
                            roomCount,
                            toRoomNodes(buildingRooms)));
                }

                List<Dormitory> standaloneRooms = roomsByBuilding.getOrDefault(NULL_BUILDING_KEY, List.of());
                if (!standaloneRooms.isEmpty() || sectionBuildings.isEmpty()) {
                    long roomCount = standaloneRooms.size();
                    sectionRoomCount += roomCount;
                    buildingNodes.add(new DormitoryHierarchyNode.BuildingNode(
                            null,
                            null,
                            false,
                            roomCount,
                            toRoomNodes(standaloneRooms)));
                }

                campusRoomCount += sectionRoomCount;
                sectionNodes.add(new DormitoryHierarchyNode.SectionNode(
                        section.getId(),
                        section.getName(),
                        Boolean.TRUE.equals(section.getLocked()),
                        sectionRoomCount,
                        buildingNodes));
            }

            nodes.add(new DormitoryHierarchyNode(
                    campus.getId(),
                    campus.getName(),
                    Boolean.TRUE.equals(campus.getLocked()),
                    campusRoomCount,
                    sectionNodes));
        }

        return nodes;
    }

    private Dormitory prepareRoomEntity(Dormitory incoming, Dormitory existing) {
        if (incoming == null) {
            throw new IllegalArgumentException("Dormitory payload cannot be null");
        }
        Long campusId = Optional.ofNullable(incoming.getCampusId()).orElse(existing != null ? existing.getCampusId() : null);
        Long sectionId = Optional.ofNullable(incoming.getSectionId()).orElse(existing != null ? existing.getSectionId() : null);
        Long buildingId = Optional.ofNullable(incoming.getBuildingId()).orElse(existing != null ? existing.getBuildingId() : null);
        String roomNumber = normalizeRoomNumber(Optional.ofNullable(incoming.getRoomNumber()).orElse(existing != null ? existing.getRoomNumber() : null));

        if (campusId == null || sectionId == null || roomNumber == null) {
            throw new IllegalArgumentException("Campus, section, and room number are required");
        }

        Campus campus = structureService.findCampusById(campusId);
        if (campus == null) {
            throw new IllegalArgumentException("Campus does not exist");
        }
        DormitorySection section = structureService.findSectionById(sectionId);
        if (section == null || !Objects.equals(section.getCampusId(), campus.getId())) {
            throw new IllegalArgumentException("Section does not belong to the selected campus");
        }
        DormitoryBuilding building = null;
        if (buildingId != null) {
            building = structureService.findBuildingById(buildingId);
            if (building == null || !Objects.equals(building.getSectionId(), section.getId())) {
                throw new IllegalArgumentException("Building does not belong to the selected section");
            }
        }

        Dormitory result = new Dormitory();
        result.setCampusId(campus.getId());
        result.setSectionId(section.getId());
        result.setBuildingId(building != null ? building.getId() : null);
        result.setArea(campus.getName());
        result.setSection(section.getName());
        result.setBuilding(building != null ? building.getName() : null);
        result.setRoomNumber(roomNumber);
        LocalDateTime now = LocalDateTime.now();
        result.setCreatedAt(existing != null ? existing.getCreatedAt() : now);
        result.setUpdatedAt(now);
        if (existing != null) {
            result.setId(existing.getId());
        }
        return result;
    }

    private Dormitory findByIdentifiers(Long campusId, Long sectionId, Long buildingId, String roomNumber) {
        LambdaQueryWrapper<Dormitory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dormitory::getCampusId, campusId)
                .eq(Dormitory::getSectionId, sectionId)
                .eq(Dormitory::getRoomNumber, roomNumber);
        if (buildingId == null) {
            wrapper.isNull(Dormitory::getBuildingId);
        } else {
            wrapper.eq(Dormitory::getBuildingId, buildingId);
        }
        return dormitoryMapper.selectOne(wrapper);
    }

    private List<DormitoryHierarchyNode.RoomNode> toRoomNodes(List<Dormitory> dormitories) {
        return dormitories.stream()
                .sorted(Comparator.comparing(Dormitory::getRoomNumber))
                .map(dorm -> new DormitoryHierarchyNode.RoomNode(
                        dorm.getId(),
                        dorm.getRoomNumber(),
                        dorm.getBuildingId()))
                .toList();
    }

    private Comparator<DormitorySection> sectionComparator() {
        return Comparator.comparing((DormitorySection section) -> Optional.ofNullable(section.getDisplayOrder()).orElse(Integer.MAX_VALUE))
                .thenComparing(DormitorySection::getId);
    }

    private Comparator<DormitoryBuilding> buildingComparator() {
        return Comparator.comparing((DormitoryBuilding building) -> Optional.ofNullable(building.getDisplayOrder()).orElse(Integer.MAX_VALUE))
                .thenComparing(DormitoryBuilding::getId);
    }

    private String normalizeRoomNumber(String roomNumber) {
        if (roomNumber == null) {
            return null;
        }
        String trimmed = roomNumber.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed;
    }

    private String normalizeName(String name) {
        if (name == null) {
            return null;
        }
        String trimmed = name.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
