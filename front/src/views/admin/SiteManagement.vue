<script setup>
import { ref, onMounted } from 'vue'
import { fetchSites, createSite, updateSite, deleteSite } from '../../api/site.js'

const sites = ref([])
const keyword = ref('')
const loading = ref(false)
const error = ref('')
const showForm = ref(false)
const editingId = ref(null)
const saving = ref(false)

const emptyForm = () => ({
  name: '',
  location: '',
  waterLevel: '',
  status: '在线',
  longitude: '',
  latitude: '',
})

const form = ref(emptyForm())

let searchTimer = null

async function loadSites() {
  loading.value = true
  error.value = ''
  try {
    sites.value = await fetchSites(keyword.value.trim())
  } catch (e) {
    error.value = e.message || '加载站点失败'
    sites.value = []
  } finally {
    loading.value = false
  }
}

function onSearchInput() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(loadSites, 300)
}

function openCreate() {
  editingId.value = null
  form.value = emptyForm()
  showForm.value = true
}

function openEdit(site) {
  editingId.value = site.id
  form.value = {
    name: site.name,
    location: site.location,
    waterLevel: site.waterLevel ?? '',
    status: site.status,
    longitude: site.longitude,
    latitude: site.latitude,
  }
  showForm.value = true
}

function closeForm() {
  showForm.value = false
  editingId.value = null
  form.value = emptyForm()
}

function buildPayload() {
  const waterLevel = form.value.waterLevel === '' ? null : Number(form.value.waterLevel)
  return {
    name: form.value.name.trim(),
    location: form.value.location.trim(),
    waterLevel: Number.isNaN(waterLevel) ? null : waterLevel,
    status: form.value.status,
    longitude: Number(form.value.longitude),
    latitude: Number(form.value.latitude),
  }
}

function validateForm() {
  const payload = buildPayload()
  if (!payload.name) return '请填写站点名称'
  if (!payload.location) return '请填写所在区域'
  if (Number.isNaN(payload.longitude)) return '请填写有效经度'
  if (Number.isNaN(payload.latitude)) return '请填写有效纬度'
  return ''
}

async function submitForm() {
  const message = validateForm()
  if (message) {
    error.value = message
    return
  }

  saving.value = true
  error.value = ''
  try {
    const payload = buildPayload()
    if (editingId.value) {
      await updateSite(editingId.value, payload)
    } else {
      await createSite(payload)
    }
    closeForm()
    await loadSites()
  } catch (e) {
    error.value = e.message || '保存失败'
  } finally {
    saving.value = false
  }
}

async function removeSite(site) {
  if (!confirm(`确定删除站点「${site.name}」吗？`)) return

  error.value = ''
  try {
    await deleteSite(site.id)
    await loadSites()
  } catch (e) {
    error.value = e.message || '删除失败'
  }
}

onMounted(loadSites)
</script>

<template>
  <div class="page">
    <div class="toolbar">
      <button class="btn-primary" type="button" @click="openCreate">+ 新增站点</button>
      <input
        v-model="keyword"
        class="search-input"
        type="search"
        placeholder="搜索站点名称或区域..."
        @input="onSearchInput"
      />
      <button class="btn-secondary" type="button" :disabled="loading" @click="loadSites">
        刷新
      </button>
    </div>

    <p v-if="error" class="error-msg">{{ error }}</p>

    <div class="table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>编号</th>
            <th>站点名称</th>
            <th>所在区域</th>
            <th>当前水位</th>
            <th>状态</th>
            <th>经纬度</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="7" class="empty-cell">加载中...</td>
          </tr>
          <tr v-else-if="sites.length === 0">
            <td colspan="7" class="empty-cell">暂无站点数据</td>
          </tr>
          <tr v-for="site in sites" v-else :key="site.id">
            <td>{{ site.id }}</td>
            <td>{{ site.name }}</td>
            <td>{{ site.location }}</td>
            <td>{{ site.level }}</td>
            <td>
              <span class="status" :class="site.status === '在线' ? 'online' : 'offline'">
                {{ site.status }}
              </span>
            </td>
            <td class="coords">{{ site.longitude }}, {{ site.latitude }}</td>
            <td>
              <button class="btn-link" type="button" @click="openEdit(site)">编辑</button>
              <button class="btn-link danger" type="button" @click="removeSite(site)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showForm" class="modal-mask" @click.self="closeForm">
      <div class="modal">
        <h3 class="modal-title">{{ editingId ? '编辑站点' : '新增站点' }}</h3>
        <form class="form" @submit.prevent="submitForm">
          <label class="field">
            <span>站点名称</span>
            <input v-model="form.name" type="text" required placeholder="例如：东山水库监测站" />
          </label>
          <label class="field">
            <span>所在区域</span>
            <input v-model="form.location" type="text" required placeholder="例如：东山区" />
          </label>
          <label class="field">
            <span>当前水位 (m)</span>
            <input v-model="form.waterLevel" type="number" step="0.1" placeholder="离线可留空" />
          </label>
          <label class="field">
            <span>状态</span>
            <select v-model="form.status">
              <option value="在线">在线</option>
              <option value="离线">离线</option>
            </select>
          </label>
          <div class="field-row">
            <label class="field">
              <span>经度</span>
              <input v-model="form.longitude" type="number" step="0.0001" required placeholder="118.7969" />
            </label>
            <label class="field">
              <span>纬度</span>
              <input v-model="form.latitude" type="number" step="0.0001" required placeholder="32.0603" />
            </label>
          </div>
          <div class="form-actions">
            <button class="btn-secondary" type="button" @click="closeForm">取消</button>
            <button class="btn-primary" type="submit" :disabled="saving">
              {{ saving ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.toolbar {
  display: flex;
  gap: 16px;
  align-items: center;
}

.btn-primary {
  background: #0369a1;
  color: #fff;
  border: none;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-primary:hover:not(:disabled) {
  background: #0c4a6e;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: #fff;
  color: #0369a1;
  border: 1px solid #cbd5e1;
  padding: 10px 16px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
}

.btn-secondary:hover:not(:disabled) {
  background: #f8fafc;
}

.search-input {
  flex: 1;
  max-width: 320px;
  padding: 10px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
}

.search-input:focus {
  border-color: #0369a1;
  box-shadow: 0 0 0 3px rgba(3, 105, 161, 0.1);
}

.error-msg {
  margin: 0;
  padding: 12px 16px;
  background: #fef2f2;
  color: #dc2626;
  border-radius: 8px;
  font-size: 14px;
}

.table-wrap {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  border: 1px solid #e2e8f0;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.table th {
  background: #f8fafc;
  text-align: left;
  padding: 14px 16px;
  color: #475569;
  font-weight: 600;
  border-bottom: 1px solid #e2e8f0;
}

.table td {
  padding: 14px 16px;
  border-bottom: 1px solid #f1f5f9;
  color: #334155;
}

.table tbody tr:hover {
  background: #f8fafc;
}

.empty-cell {
  text-align: center;
  color: #94a3b8;
  padding: 32px !important;
}

.coords {
  font-size: 13px;
  color: #64748b;
}

.status {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status.online {
  background: #f0fdf4;
  color: #16a34a;
}

.status.offline {
  background: #fef2f2;
  color: #dc2626;
}

.btn-link {
  background: none;
  border: none;
  color: #0369a1;
  cursor: pointer;
  font-size: 14px;
  padding: 0 8px 0 0;
}

.btn-link.danger {
  color: #dc2626;
}

.btn-link:hover {
  text-decoration: underline;
}

.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  padding: 20px;
}

.modal {
  background: #fff;
  border-radius: 12px;
  width: 100%;
  max-width: 480px;
  padding: 24px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.modal-title {
  margin: 0 0 20px;
  font-size: 18px;
  color: #0f172a;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 14px;
  color: #475569;
}

.field-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.field input,
.field select {
  padding: 10px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
}

.field input:focus,
.field select:focus {
  border-color: #0369a1;
  box-shadow: 0 0 0 3px rgba(3, 105, 161, 0.1);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;
}
</style>
