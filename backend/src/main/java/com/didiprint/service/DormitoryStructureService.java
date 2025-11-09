package com.didiprint.service;

import com.didiprint.entity.Campus;
import com.didiprint.entity.Dormitory;
import com.didiprint.entity.DormitoryBuilding;
import com.didiprint.entity.DormitorySection;
import java.util.List;
import java.util.Map;

public interface DormitoryStructureService {

    List<Campus> listCampuses(boolean includeLocked);

    Campus findCampusById(Long id);

    Campus findCampusByName(String name);

    Campus createCampus(Campus campus);

    Campus updateCampus(Long id, Campus campus);

    boolean deleteCampus(Long id);

    List<DormitorySection> listSectionsByCampus(Long campusId, boolean includeLocked);

    DormitorySection findSectionById(Long id);

    DormitorySection findSectionByName(Long campusId, String name);

    DormitorySection createSection(DormitorySection section);

    DormitorySection updateSection(Long id, DormitorySection section);

    boolean deleteSection(Long id);

    List<DormitoryBuilding> listBuildingsBySection(Long sectionId, boolean includeLocked);

    DormitoryBuilding findBuildingById(Long id);

    DormitoryBuilding findBuildingByName(Long sectionId, String name);

    DormitoryBuilding createBuilding(DormitoryBuilding building);

    DormitoryBuilding updateBuilding(Long id, DormitoryBuilding building);

    boolean deleteBuilding(Long id);

    Campus getOrCreateCampus(String name);

    DormitorySection getOrCreateSection(Long campusId, String name);

    DormitoryBuilding getOrCreateBuilding(Long sectionId, String name);

    void updateDormitorySnapshotForCampus(Long campusId, String campusName);

    void updateDormitorySnapshotForSection(Long sectionId, String sectionName);

    void updateDormitorySnapshotForBuilding(Long buildingId, String buildingName);

    Map<Long, Campus> mapCampusesById();

    Map<Long, DormitorySection> mapSectionsById();

    Map<Long, DormitoryBuilding> mapBuildingsById();

    void populateSnapshot(Dormitory dormitory,
                          Map<Long, Campus> campusMap,
                          Map<Long, DormitorySection> sectionMap,
                          Map<Long, DormitoryBuilding> buildingMap);
}
