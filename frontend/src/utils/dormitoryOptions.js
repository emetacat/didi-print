export function normalizeDormitoryHierarchy(hierarchy = [], includeLocked = false) {
  return hierarchy
    .filter((campus) => includeLocked || !campus.locked)
    .map((campus) => ({
      campusId: campus.campusId,
      campusName: campus.campusName,
      locked: Boolean(campus.locked),
      sections: (campus.sections ?? [])
        .filter((section) => includeLocked || !section.locked)
        .map((section) => ({
          sectionId: section.sectionId,
          sectionName: section.sectionName,
          locked: Boolean(section.locked),
          buildings: (section.buildings ?? [])
            .filter((building) => includeLocked || !building.locked)
            .map((building) => ({
              buildingId: building.buildingId,
              buildingName: building.buildingName,
              locked: Boolean(building.locked)
            }))
        }))
    }));
}

export function buildDormitoryOptionMaps(hierarchy = [], includeLocked = false) {
  const normalized = normalizeDormitoryHierarchy(hierarchy, includeLocked);
  const campusOptions = [];
  const sectionMap = new Map();
  const buildingMap = new Map();

  normalized.forEach((campus) => {
    campusOptions.push({
      label: campus.campusName,
      value: campus.campusName,
      campusId: campus.campusId
    });
    const sections = [];
    (campus.sections ?? []).forEach((section) => {
      sections.push({
        label: section.sectionName,
        value: section.sectionName,
        sectionId: section.sectionId
      });
      const key = `${campus.campusName}__${section.sectionName}`;
      const seen = new Set();
      const buildings = [];
      (section.buildings ?? []).forEach((building) => {
        const value = building.buildingName ?? '';
        if (seen.has(value)) {
          return;
        }
        seen.add(value);
        buildings.push({
          label: building.buildingName ?? '无（独栋）',
          value,
          buildingId: building.buildingId
        });
      });
      if (!seen.has('')) {
        buildings.unshift({ label: '无（独栋）', value: '', buildingId: null });
      }
      buildingMap.set(key, buildings);
    });
    sectionMap.set(campus.campusName, sections);
  });

  return { campusOptions, sectionMap, buildingMap };
}

export function resolveSectionOptions(sectionMap, campusName) {
  return sectionMap.get(campusName) ?? [];
}

export function resolveBuildingOptions(buildingMap, campusName, sectionName) {
  return buildingMap.get(`${campusName}__${sectionName}`) ?? [{ label: '无（独栋）', value: '', buildingId: null }];
}
