<template>
  <section class="view-shell">
    <header class="view-header">
      <div>
        <h1>宿舍结构管理</h1>
        <p class="subtitle">
          按照“校区 - 宿舍区 - 楼栋 - 宿舍号”维护宿舍数据，保证不同客户端命名一致、归属清晰。
        </p>
      </div>
      <div class="header-actions">
        <label class="toggle" title="显示被锁定的校区/宿舍区/楼栋">
          <input type="checkbox" v-model="includeLocked" />
          <span>显示锁定项</span>
        </label>
        <button class="secondary" :disabled="loading" @click="loadData()">
          {{ loading ? '刷新中...' : '刷新数据' }}
        </button>
        <button class="primary" :disabled="!canCreateRoom" @click="openRoomCreate">
          新增宿舍号
        </button>
      </div>
    </header>

    <section class="hierarchy-grid">
      <div v-if="loading" class="loading-overlay">
        <span>数据加载中...</span>
      </div>
      <div class="hierarchy-column">
        <div class="column-header">
          <h2>校区</h2>
          <div class="column-actions">
            <button class="link" @click="openCampusCreate">新增校区</button>
            <button class="link muted" :disabled="!selectedCampus" @click="openCampusEdit">
              编辑/解锁
            </button>
          </div>
        </div>
        <ul>
          <li v-for="campus in campusNodes" :key="campus.campusId">
            <button
              :class="['hierarchy-item', { active: campus.campusId === selection.campusId }]"
              @click="selectCampus(campus.campusId)"
            >
              <span class="item-label">{{ campus.campusName }}</span>
              <span class="tag-group">
                <span class="count-tag">{{ campus.roomCount }}</span>
                <span v-if="campus.locked" class="lock-tag">锁定</span>
              </span>
            </button>
          </li>
        </ul>
      </div>
      <div class="hierarchy-column" v-if="sectionNodes.length">
        <div class="column-header">
          <h2>宿舍区</h2>
          <div class="column-actions">
            <button class="link" :disabled="!selectedCampus" @click="openSectionCreate">
              新增宿舍区
            </button>
            <button class="link muted" :disabled="!selectedSection" @click="openSectionEdit">
              编辑/解锁
            </button>
          </div>
        </div>
        <ul>
          <li v-for="section in sectionNodes" :key="section.sectionId">
            <button
              :class="['hierarchy-item', { active: section.sectionId === selection.sectionId }]"
              @click="selectSection(section.sectionId)"
            >
              <span class="item-label">{{ section.sectionName }}</span>
              <span class="tag-group">
                <span class="count-tag">{{ section.roomCount }}</span>
                <span v-if="section.locked" class="lock-tag">锁定</span>
              </span>
            </button>
          </li>
        </ul>
      </div>
      <div class="hierarchy-column" v-if="sectionNodes.length">
        <div class="column-header">
          <h2>楼栋</h2>
          <div class="column-actions">
            <button class="link" :disabled="!selectedSection" @click="openBuildingCreate">
              新增楼栋
            </button>
            <button
              class="link muted"
              :disabled="!selectedBuilding || selectedBuilding.buildingId == null"
              @click="openBuildingEdit"
            >
              编辑/解锁
            </button>
          </div>
        </div>
        <ul>
          <li v-for="building in buildingNodes" :key="buildingKey(building)">
            <button
              :class="['hierarchy-item', { active: isBuildingSelected(building) }]"
              @click="selectBuilding(building.buildingId)"
            >
              <span class="item-label">{{ building.buildingName || '无（独栋）' }}</span>
              <span class="tag-group">
                <span class="count-tag">{{ building.roomCount }}</span>
                <span v-if="building.locked" class="lock-tag">锁定</span>
              </span>
            </button>
          </li>
        </ul>
      </div>
      <div class="rooms-panel">
        <header class="rooms-header">
          <div>
            <h2>{{ selectionSummary.title }}</h2>
            <p>{{ selectionSummary.subtitle }}</p>
          </div>
          <button class="primary" :disabled="!selectedSection" @click="openRoomCreate">
            新增宿舍号
          </button>
        </header>
        <div v-if="!currentRooms.length" class="empty-state">
          <p>该楼栋暂无宿舍，请使用“新增宿舍号”添加。</p>
        </div>
        <ul v-else class="room-list">
          <li v-for="room in currentRooms" :key="room.id" class="room-item">
            <div class="room-info">
              <span class="room-number">{{ room.roomNumber }}</span>
              <div class="room-meta">
                <span>{{ room.sectionName }}</span>
                <span>{{ room.buildingName || '无（独栋）' }}</span>
              </div>
            </div>
            <div class="room-actions">
              <button class="link" @click="openRoomEdit(room)">编辑</button>
              <button class="link danger" @click="confirmDelete(room)">删除</button>
            </div>
          </li>
        </ul>
      </div>
    </section>

    <BaseModal :open="showCampusForm" :title="campusFormTitle" @close="closeCampusForm">
      <form class="form-grid" @submit.prevent="submitCampusForm">
        <label>
          校区名称
          <input v-model.trim="campusForm.name" required placeholder="请输入校区名称" />
        </label>
        <label class="checkbox-field">
          <input type="checkbox" v-model="campusForm.locked" />
          <span>锁定（对非管理员隐藏）</span>
        </label>
      </form>
      <template #footer>
        <button class="secondary" @click="closeCampusForm">取消</button>
        <button :disabled="submitting" @click="submitCampusForm">
          {{ submitting ? '保存中...' : '保存' }}
        </button>
      </template>
    </BaseModal>

    <BaseModal :open="showSectionForm" :title="sectionFormTitle" @close="closeSectionForm">
      <form class="form-grid" @submit.prevent="submitSectionForm">
        <label>
          所属校区
          <select v-model.number="sectionForm.campusId" required>
            <option value="" disabled>请选择校区</option>
            <option v-for="option in campusOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </label>
        <label>
          宿舍区名称
          <input v-model.trim="sectionForm.name" required placeholder="例如 男生宿舍" />
        </label>
        <label class="checkbox-field">
          <input type="checkbox" v-model="sectionForm.locked" />
          <span>锁定（对非管理员隐藏）</span>
        </label>
      </form>
      <template #footer>
        <button class="secondary" @click="closeSectionForm">取消</button>
        <button :disabled="submitting" @click="submitSectionForm">
          {{ submitting ? '保存中...' : '保存' }}
        </button>
      </template>
    </BaseModal>

    <BaseModal :open="showBuildingForm" :title="buildingFormTitle" @close="closeBuildingForm">
      <form class="form-grid" @submit.prevent="submitBuildingForm">
        <label>
          所属校区
          <select v-model.number="buildingForm.campusId" disabled>
            <option v-for="option in campusOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </label>
        <label>
          宿舍区
          <select v-model.number="buildingForm.sectionId" required>
            <option value="" disabled>请选择宿舍区</option>
            <option
              v-for="option in sectionOptionsForBuilding"
              :key="option.value"
              :value="option.value"
            >
              {{ option.label }}
            </option>
          </select>
        </label>
        <label>
          楼栋名称
          <input v-model.trim="buildingForm.name" required placeholder="例如 4号楼" />
        </label>
        <label class="checkbox-field">
          <input type="checkbox" v-model="buildingForm.locked" />
          <span>锁定（对非管理员隐藏）</span>
        </label>
      </form>
      <template #footer>
        <button class="secondary" @click="closeBuildingForm">取消</button>
        <button :disabled="submitting" @click="submitBuildingForm">
          {{ submitting ? '保存中...' : '保存' }}
        </button>
      </template>
    </BaseModal>

    <BaseModal :open="showRoomForm" :title="roomFormTitle" @close="closeRoomForm">
      <form class="form-grid" @submit.prevent="submitRoomForm">
        <label>
          校区
          <select v-model.number="roomForm.campusId" required>
            <option value="" disabled>请选择校区</option>
            <option v-for="option in campusOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </label>
        <label>
          宿舍区
          <select v-model.number="roomForm.sectionId" required>
            <option value="" disabled>请选择宿舍区</option>
            <option
              v-for="option in sectionOptionsForRoom"
              :key="option.value"
              :value="option.value"
            >
              {{ option.label }}
            </option>
          </select>
        </label>
        <label>
          楼栋
          <select v-model="roomForm.buildingId">
            <option v-for="option in buildingOptionsForRoom" :key="option.key" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </label>
        <label>
          宿舍号
          <input
            v-model="roomForm.roomNumber"
            type="text"
            inputmode="numeric"
            maxlength="3"
            required
            placeholder="例如 944"
            @input="onRoomNumberInput"
          />
          <small class="input-hint">宿舍号为 3 位数字，首位不可为 0</small>
        </label>
      </form>
      <template #footer>
        <button class="secondary" @click="closeRoomForm">取消</button>
        <button :disabled="submitting" @click="submitRoomForm">
          {{ submitting ? '保存中...' : '保存' }}
        </button>
      </template>
    </BaseModal>

    <BaseModal :open="showDeletePrompt" title="删除确认" @close="closeDeletePrompt">
      <p>
        确认删除宿舍 {{ formatDormitory(pendingDelete) }} 吗？已关联的订单需要重新分配。
      </p>
      <template #footer>
        <button class="secondary" @click="closeDeletePrompt">取消</button>
        <button class="danger" :disabled="submitting" @click="performDelete">确认删除</button>
      </template>
    </BaseModal>
  </section>
</template>
<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue';
import BaseModal from '@/components/ui/BaseModal.vue';
import {
  createBuilding,
  createCampus,
  createDormitory,
  createSection,
  deleteDormitory,
  fetchDormitoryHierarchy,
  updateBuilding,
  updateCampus,
  updateDormitory,
  updateSection
} from '@/services/dormitoryService';

const hierarchy = ref([]);
const loading = ref(false);
const includeLocked = ref(true);
const selection = reactive({
  campusId: null,
  sectionId: null,
  buildingId: null
});

const showCampusForm = ref(false);
const showSectionForm = ref(false);
const showBuildingForm = ref(false);
const showRoomForm = ref(false);
const showDeletePrompt = ref(false);

const campusFormMode = ref('create');
const sectionFormMode = ref('create');
const buildingFormMode = ref('create');
const roomFormMode = ref('create');

const campusForm = reactive({
  id: null,
  name: '',
  locked: false
});

const sectionForm = reactive({
  id: null,
  campusId: null,
  name: '',
  locked: false
});

const buildingForm = reactive({
  id: null,
  campusId: null,
  sectionId: null,
  name: '',
  locked: false
});

const roomForm = reactive({
  id: null,
  campusId: null,
  sectionId: null,
  buildingId: null,
  roomNumber: ''
});

const submitting = ref(false);
const pendingDelete = ref(null);
const roomNumberPattern = /^[1-9][0-9]{2}$/;

const campusNodes = computed(() => hierarchy.value ?? []);
const campusOptions = computed(() =>
  campusNodes.value.map((item) => ({
    value: item.campusId,
    label: item.campusName,
    locked: item.locked
  }))
);

const selectedCampus = computed(() =>
  campusNodes.value.find((item) => item.campusId === selection.campusId) ?? null
);

const sectionNodes = computed(() => getSectionsByCampus(selection.campusId));

const selectedSection = computed(() =>
  sectionNodes.value.find((item) => item.sectionId === selection.sectionId) ?? null
);

const buildingNodes = computed(() => getBuildingsBySection(selection.sectionId));

const selectedBuilding = computed(() => {
  const target = selection.buildingId ?? null;
  return (
    buildingNodes.value.find((item) => (item.buildingId ?? null) === target) ?? null
  );
});

const sectionOptionsForBuilding = computed(() =>
  getSectionsByCampus(buildingForm.campusId).map((section) => ({
    value: section.sectionId,
    label: section.sectionName
  }))
);

const sectionOptionsForRoom = computed(() =>
  getSectionsByCampus(roomForm.campusId).map((section) => ({
    value: section.sectionId,
    label: section.sectionName
  }))
);

const buildingOptionsForRoom = computed(() => {
  const options = [{ key: 'none', value: null, label: '无（独栋）' }];
  const buildings = getBuildingsBySection(roomForm.sectionId);
  const seen = new Set();
  buildings.forEach((building) => {
    if (building.buildingId != null && !seen.has(building.buildingId)) {
      seen.add(building.buildingId);
      options.push({
        key: `building-${building.buildingId}`,
        value: building.buildingId,
        label: building.buildingName || `楼栋 #${building.buildingId}`
      });
    }
  });
  return options;
});

const currentRooms = computed(() => {
  const campus = selectedCampus.value;
  const section = selectedSection.value;
  const building = selectedBuilding.value;
  const baseRooms = building?.rooms ?? [];
  return baseRooms.map((room) => ({
    id: room.roomId,
    roomNumber: room.roomNumber,
    campusId: campus?.campusId ?? selection.campusId,
    campusName: campus?.campusName ?? '',
    sectionId: section?.sectionId ?? selection.sectionId,
    sectionName: section?.sectionName ?? '',
    buildingId: building?.buildingId ?? null,
    buildingName: building?.buildingName ?? null
  }));
});

const canCreateRoom = computed(() => Boolean(selection.sectionId));

const campusFormTitle = computed(() =>
  campusFormMode.value === 'create' ? '新增校区' : '编辑校区'
);

const sectionFormTitle = computed(() =>
  sectionFormMode.value === 'create' ? '新增宿舍区' : '编辑宿舍区'
);

const buildingFormTitle = computed(() =>
  buildingFormMode.value === 'create' ? '新增楼栋' : '编辑楼栋'
);

const roomFormTitle = computed(() =>
  roomFormMode.value === 'create' ? '新增宿舍号' : '编辑宿舍号'
);

const selectionSummary = computed(() => {
  if (!selectedCampus.value) {
    return {
      title: '请创建校区',
      subtitle: '点击左上角“新增校区”即可开始录入宿舍结构数据。'
    };
  }
  const campusName = selectedCampus.value.campusName;
  if (!selectedSection.value) {
    return {
      title: campusName,
      subtitle: '该校区暂无宿舍区，请先新增宿舍区。'
    };
  }
  const sectionName = selectedSection.value.sectionName;
  if (!selectedBuilding.value) {
    return {
      title: `${campusName} · ${sectionName}`,
      subtitle: '该宿舍区暂无楼栋，请先新增楼栋或直接添加宿舍号。'
    };
  }
  const buildingName = selectedBuilding.value.buildingName || '无（独栋）';
  const roomCount = currentRooms.value.length;
  return {
    title: `${campusName} · ${sectionName} · ${buildingName}`,
    subtitle: roomCount ? `当前共有 ${roomCount} 间宿舍` : '该楼栋暂无宿舍，请使用右上角按钮新增。'
  };
});

watch(includeLocked, () => {
  loadData();
});

watch(
  () => buildingForm.campusId,
  () => {
    if (!showBuildingForm.value || buildingFormMode.value === 'edit') {
      return;
    }
    const sections = getSectionsByCampus(buildingForm.campusId);
    buildingForm.sectionId = sections[0]?.sectionId ?? null;
  }
);

watch(
  () => roomForm.campusId,
  () => {
    const sections = getSectionsByCampus(roomForm.campusId);
    const exists = sections.some((section) => section.sectionId === roomForm.sectionId);
    if (!exists) {
      roomForm.sectionId = sections[0]?.sectionId ?? null;
    }
    adjustRoomBuilding();
  }
);

watch(
  () => roomForm.sectionId,
  () => {
    adjustRoomBuilding();
  }
);

onMounted(() => {
  loadData();
});

function getSectionsByCampus(campusId) {
  if (!campusId) {
    return [];
  }
  const campus = campusNodes.value.find((item) => item.campusId === campusId);
  return campus?.sections ?? [];
}

function getBuildingsBySection(sectionId) {
  if (!sectionId) {
    return [];
  }
  for (const campus of campusNodes.value) {
    const section = campus.sections.find((item) => item.sectionId === sectionId);
    if (section) {
      return section.buildings ?? [];
    }
  }
  return [];
}

function selectCampus(campusId) {
  selection.campusId = campusId;
  selection.sectionId = null;
  selection.buildingId = null;
  ensureSelection();
}

function selectSection(sectionId) {
  selection.sectionId = sectionId;
  selection.buildingId = null;
  ensureSelection();
}

function selectBuilding(buildingId) {
  selection.buildingId = buildingId ?? null;
  ensureSelection();
}

function ensureSelection() {
  const campuses = campusNodes.value;
  if (!campuses.length) {
    selection.campusId = null;
    selection.sectionId = null;
    selection.buildingId = null;
    return;
  }
  if (!campuses.some((campus) => campus.campusId === selection.campusId)) {
    selection.campusId = campuses[0].campusId;
  }
  const sections = getSectionsByCampus(selection.campusId);
  if (!sections.length) {
    selection.sectionId = null;
    selection.buildingId = null;
    return;
  }
  if (!sections.some((section) => section.sectionId === selection.sectionId)) {
    selection.sectionId = sections[0].sectionId;
  }
  const buildings = getBuildingsBySection(selection.sectionId);
  if (!buildings.length) {
    selection.buildingId = null;
    return;
  }
  if (!buildings.some((building) => (building.buildingId ?? null) === (selection.buildingId ?? null))) {
    selection.buildingId = buildings[0].buildingId ?? null;
  }
}

async function loadData(targetSelection) {
  const fallback = targetSelection ?? {
    campusId: selection.campusId,
    sectionId: selection.sectionId,
    buildingId: selection.buildingId
  };
  loading.value = true;
  try {
    const data = await fetchDormitoryHierarchy({ includeLocked: includeLocked.value });
    hierarchy.value = Array.isArray(data) ? data : [];
    selection.campusId = fallback.campusId ?? null;
    selection.sectionId = fallback.sectionId ?? null;
    selection.buildingId = fallback.buildingId ?? null;
    ensureSelection();
  } catch (err) {
    console.error('加载宿舍层级失败', err);
    window.alert('加载宿舍数据失败，请稍后再试。');
  } finally {
    loading.value = false;
  }
}

function openCampusCreate() {
  campusFormMode.value = 'create';
  campusForm.id = null;
  campusForm.name = '';
  campusForm.locked = false;
  showCampusForm.value = true;
}

function openCampusEdit() {
  if (!selectedCampus.value) {
    window.alert('请先选择校区');
    return;
  }
  campusFormMode.value = 'edit';
  campusForm.id = selectedCampus.value.campusId;
  campusForm.name = selectedCampus.value.campusName;
  campusForm.locked = Boolean(selectedCampus.value.locked);
  showCampusForm.value = true;
}

function closeCampusForm() {
  showCampusForm.value = false;
  campusFormMode.value = 'create';
}

async function submitCampusForm() {
  if (!campusForm.name.trim()) {
    window.alert('请填写校区名称');
    return;
  }
  submitting.value = true;
  try {
    if (campusFormMode.value === 'create') {
      const created = await createCampus({
        name: campusForm.name.trim(),
        locked: campusForm.locked
      });
      showCampusForm.value = false;
      await loadData({ campusId: created.id, sectionId: null, buildingId: null });
    } else {
      const updated = await updateCampus(campusForm.id, {
        name: campusForm.name.trim(),
        locked: campusForm.locked
      });
      showCampusForm.value = false;
      await loadData({ campusId: updated.id, sectionId: selection.sectionId, buildingId: selection.buildingId });
    }
  } catch (err) {
    console.error('保存校区失败', err);
    window.alert('保存校区失败，请稍后再试。');
  } finally {
    submitting.value = false;
  }
}

function openSectionCreate() {
  if (!selectedCampus.value) {
    window.alert('请先新增校区');
    return;
  }
  sectionFormMode.value = 'create';
  sectionForm.id = null;
  sectionForm.campusId = selectedCampus.value.campusId;
  sectionForm.name = '';
  sectionForm.locked = false;
  showSectionForm.value = true;
}

function openSectionEdit() {
  if (!selectedSection.value) {
    window.alert('请先选择宿舍区');
    return;
  }
  sectionFormMode.value = 'edit';
  sectionForm.id = selectedSection.value.sectionId;
  sectionForm.campusId = selectedCampus.value?.campusId ?? null;
  sectionForm.name = selectedSection.value.sectionName;
  sectionForm.locked = Boolean(selectedSection.value.locked);
  showSectionForm.value = true;
}

function closeSectionForm() {
  showSectionForm.value = false;
  sectionFormMode.value = 'create';
}

async function submitSectionForm() {
  if (!sectionForm.campusId || !sectionForm.name.trim()) {
    window.alert('请完善宿舍区信息');
    return;
  }
  submitting.value = true;
  try {
    if (sectionFormMode.value === 'create') {
      const created = await createSection({
        campusId: sectionForm.campusId,
        name: sectionForm.name.trim(),
        locked: sectionForm.locked
      });
      showSectionForm.value = false;
      await loadData({ campusId: created.campusId, sectionId: created.id, buildingId: null });
    } else {
      const updated = await updateSection(sectionForm.id, {
        campusId: sectionForm.campusId,
        name: sectionForm.name.trim(),
        locked: sectionForm.locked
      });
      showSectionForm.value = false;
      await loadData({ campusId: updated.campusId, sectionId: updated.id, buildingId: selection.buildingId });
    }
  } catch (err) {
    console.error('保存宿舍区失败', err);
    window.alert('保存宿舍区失败，请稍后再试。');
  } finally {
    submitting.value = false;
  }
}

function openBuildingCreate() {
  if (!selectedSection.value) {
    window.alert('请先选择或新增宿舍区');
    return;
  }
  buildingFormMode.value = 'create';
  buildingForm.id = null;
  buildingForm.campusId = selectedCampus.value?.campusId ?? null;
  buildingForm.sectionId = selectedSection.value.sectionId;
  buildingForm.name = '';
  buildingForm.locked = false;
  showBuildingForm.value = true;
}

function openBuildingEdit() {
  if (!selectedBuilding.value || selectedBuilding.value.buildingId == null) {
    window.alert('请选择需要编辑的楼栋');
    return;
  }
  buildingFormMode.value = 'edit';
  buildingForm.id = selectedBuilding.value.buildingId;
  buildingForm.campusId = selectedCampus.value?.campusId ?? null;
  buildingForm.sectionId = selectedSection.value?.sectionId ?? null;
  buildingForm.name = selectedBuilding.value.buildingName ?? '';
  buildingForm.locked = Boolean(selectedBuilding.value.locked);
  showBuildingForm.value = true;
}

function closeBuildingForm() {
  showBuildingForm.value = false;
  buildingFormMode.value = 'create';
  buildingForm.id = null;
}

async function submitBuildingForm() {
  if (!buildingForm.sectionId || !buildingForm.name.trim()) {
    window.alert('请完善楼栋信息');
    return;
  }
  submitting.value = true;
  try {
    if (buildingFormMode.value === 'create') {
      const created = await createBuilding({
        sectionId: buildingForm.sectionId,
        name: buildingForm.name.trim(),
        locked: buildingForm.locked
      });
      showBuildingForm.value = false;
      await loadData({ campusId: buildingForm.campusId, sectionId: buildingForm.sectionId, buildingId: created.id ?? null });
    } else {
      const updated = await updateBuilding(buildingForm.id, {
        sectionId: buildingForm.sectionId,
        name: buildingForm.name.trim(),
        locked: buildingForm.locked
      });
      showBuildingForm.value = false;
      await loadData({ campusId: buildingForm.campusId, sectionId: buildingForm.sectionId, buildingId: updated.id ?? buildingForm.id });
    }
  } catch (err) {
    console.error('保存楼栋失败', err);
    window.alert('保存楼栋失败，请稍后再试。');
  } finally {
    submitting.value = false;
  }
}

function openRoomCreate() {
  if (!selectedSection.value) {
    window.alert('请先新增宿舍区');
    return;
  }
  roomFormMode.value = 'create';
  roomForm.id = null;
  roomForm.campusId = selectedCampus.value?.campusId ?? null;
  roomForm.sectionId = selectedSection.value.sectionId;
  roomForm.buildingId = selectedBuilding.value?.buildingId ?? null;
  roomForm.roomNumber = '';
  showRoomForm.value = true;
  adjustRoomBuilding();
}

function openRoomEdit(room) {
  roomFormMode.value = 'edit';
  roomForm.id = room.id;
  roomForm.campusId = room.campusId;
  roomForm.sectionId = room.sectionId;
  roomForm.buildingId = room.buildingId ?? null;
  roomForm.roomNumber = room.roomNumber;
  showRoomForm.value = true;
  adjustRoomBuilding();
}

function closeRoomForm() {
  showRoomForm.value = false;
  roomFormMode.value = 'create';
  roomForm.id = null;
  roomForm.roomNumber = '';
}

function onRoomNumberInput(event) {
  const digits = event.target.value.replace(/\D/g, '').slice(0, 3);
  roomForm.roomNumber = digits.replace(/^0+/, '');
}

async function submitRoomForm() {
  if (!roomForm.campusId || !roomForm.sectionId) {
    window.alert('请完善校区与宿舍区信息');
    return;
  }
  if (!roomNumberPattern.test(roomForm.roomNumber)) {
    window.alert('宿舍号应为 3 位数字且首位不可为 0');
    return;
  }
  submitting.value = true;
  try {
    const payload = {
      campusId: roomForm.campusId,
      sectionId: roomForm.sectionId,
      buildingId: roomForm.buildingId ?? null,
      roomNumber: roomForm.roomNumber
    };
    const result = roomFormMode.value === 'create'
      ? await createDormitory(payload)
      : await updateDormitory(roomForm.id, payload);
    showRoomForm.value = false;
    await loadData({
      campusId: result.campusId ?? roomForm.campusId,
      sectionId: result.sectionId ?? roomForm.sectionId,
      buildingId: result.buildingId ?? roomForm.buildingId ?? null
    });
  } catch (err) {
    console.error('保存宿舍号失败', err);
    window.alert('保存宿舍号失败，请稍后再试。');
  } finally {
    submitting.value = false;
  }
}

function confirmDelete(room) {
  pendingDelete.value = room;
  showDeletePrompt.value = true;
}

function closeDeletePrompt() {
  showDeletePrompt.value = false;
  pendingDelete.value = null;
}

async function performDelete() {
  if (!pendingDelete.value) {
    closeDeletePrompt();
    return;
  }
  submitting.value = true;
  try {
    await deleteDormitory(pendingDelete.value.id);
    await loadData({ campusId: selection.campusId, sectionId: selection.sectionId, buildingId: selection.buildingId });
    closeDeletePrompt();
  } catch (err) {
    console.error('删除宿舍失败', err);
    window.alert('删除宿舍失败，请稍后再试。');
  } finally {
    submitting.value = false;
  }
}

function buildingKey(building) {
  return building.buildingId ?? 'none';
}

function isBuildingSelected(building) {
  return (building.buildingId ?? null) === (selection.buildingId ?? null);
}

function adjustRoomBuilding() {
  const buildings = getBuildingsBySection(roomForm.sectionId);
  if (!buildings.length) {
    roomForm.buildingId = null;
    return;
  }
  const exists = buildings.some((building) => (building.buildingId ?? null) === (roomForm.buildingId ?? null));
  if (!exists) {
    roomForm.buildingId = buildings[0].buildingId ?? null;
  }
}

function formatDormitory(room) {
  if (!room) {
    return '';
  }
  const parts = [room.campusName, room.sectionName];
  if (room.buildingName) {
    parts.push(room.buildingName);
  }
  if (room.roomNumber) {
    parts.push(room.roomNumber);
  }
  return parts.filter(Boolean).join(' · ');
}
</script>
<style scoped>
.view-shell {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.view-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.subtitle {
  margin: 8px 0 0;
  color: #64748b;
  max-width: 680px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.toggle {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.9rem;
  color: #475569;
}

.hierarchy-grid {
  position: relative;
  display: grid;
  grid-template-columns: repeat(3, minmax(200px, 240px)) minmax(0, 1fr);
  gap: 24px;
}

.loading-overlay {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.65);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  z-index: 1;
}

.hierarchy-column {
  background: #f8fafc;
  border-radius: 16px;
  padding: 16px;
  box-shadow: inset 0 0 0 1px rgba(148, 163, 184, 0.2);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.column-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.column-header h2 {
  margin: 0;
  font-size: 1.05rem;
  color: #0f172a;
}

.column-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

ul {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.hierarchy-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
  padding: 10px 14px;
  border-radius: 12px;
  border: 1px solid transparent;
  background: #ffffff;
  text-align: left;
  font-size: 0.95rem;
  transition: border 0.15s ease, box-shadow 0.15s ease;
}

.hierarchy-item:hover {
  border-color: rgba(37, 99, 235, 0.3);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.15);
}

.hierarchy-item.active {
  border-color: #2563eb;
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.2);
}

.item-label {
  flex: 1;
  color: #0f172a;
  font-weight: 600;
}

.tag-group {
  display: flex;
  align-items: center;
  gap: 6px;
}

.count-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(59, 130, 246, 0.12);
  color: #1d4ed8;
  font-size: 0.8rem;
  font-weight: 600;
}

.lock-tag {
  padding: 2px 6px;
  border-radius: 999px;
  background: rgba(148, 163, 184, 0.2);
  color: #475569;
  font-size: 0.75rem;
  font-weight: 600;
}

.rooms-panel {
  background: #ffffff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: inset 0 0 0 1px rgba(226, 232, 240, 0.6);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rooms-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.rooms-header h2 {
  margin: 0 0 6px;
  font-size: 1.15rem;
  color: #0f172a;
}

.rooms-header p {
  margin: 0;
  color: #64748b;
}

.empty-state {
  padding: 24px;
  border-radius: 12px;
  background: rgba(148, 163, 184, 0.15);
  color: #475569;
  text-align: center;
}

.room-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 420px;
  overflow-y: auto;
}

.room-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-radius: 12px;
  background: rgba(241, 245, 249, 0.7);
  border: 1px solid transparent;
  transition: border 0.15s ease, transform 0.15s ease;
}

.room-item:hover {
  border-color: rgba(59, 130, 246, 0.35);
  transform: translateY(-1px);
}

.room-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.room-number {
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.15);
  color: #1d4ed8;
  font-weight: 600;
  min-width: 70px;
  text-align: center;
}

.room-meta {
  display: flex;
  gap: 12px;
  color: #475569;
  font-size: 0.9rem;
}

.room-actions {
  display: flex;
  gap: 12px;
}

.room-actions .link {
  background: none;
  border: none;
  color: #2563eb;
  cursor: pointer;
  font-weight: 600;
}

.room-actions .danger {
  color: #dc2626;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px 20px;
}

.form-grid label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 0.95rem;
  color: #374151;
}

.form-grid input,
.form-grid select {
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(99, 102, 241, 0.25);
  font-size: 0.95rem;
  font-family: inherit;
}

.checkbox-field {
  flex-direction: row;
  align-items: center;
  gap: 8px;
  font-size: 0.9rem;
}

.checkbox-field input {
  width: 16px;
  height: 16px;
}

.input-hint {
  color: #64748b;
  font-size: 0.82rem;
}

.danger {
  background: rgba(248, 113, 113, 0.18);
  color: #b91c1c;
  border-radius: 12px;
  padding: 10px 20px;
  border: none;
  cursor: pointer;
}

button.link {
  background: none;
  border: none;
  color: #2563eb;
  font-weight: 600;
  cursor: pointer;
  padding: 0;
}

button.link.muted {
  color: #94a3b8;
}

button.link.muted:disabled {
  color: #cbd5f5;
}

@media (max-width: 1280px) {
  .hierarchy-grid {
    grid-template-columns: repeat(2, minmax(180px, 220px)) minmax(0, 1fr);
  }
}

@media (max-width: 1024px) {
  .hierarchy-grid {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .view-header {
    flex-direction: column;
    align-items: stretch;
  }
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
  .primary,
  .secondary {
    flex: 1;
  }
  .form-grid {
    grid-template-columns: repeat(1, minmax(0, 1fr));
  }
}
</style>
