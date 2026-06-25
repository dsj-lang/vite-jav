<script setup>
const personnel = [
  { id: 1, name: '张三', role: '管理员', phone: '138****1234', department: '运维部', status: '在职' },
  { id: 2, name: '李四', role: '巡检员', phone: '139****5678', department: '巡检组', status: '在职' },
  { id: 3, name: '王五', role: '技术员', phone: '137****9012', department: '技术部', status: '在职' },
  { id: 4, name: '赵六', role: '巡检员', phone: '136****3456', department: '巡检组', status: '休假' },
]
</script>

<template>
  <div class="page">
    <div class="toolbar">
      <button class="btn-primary" type="button">+ 新增人员</button>
      <input class="search-input" type="search" placeholder="搜索姓名或部门..." />
    </div>

    <div class="card-grid">
      <div v-for="person in personnel" :key="person.id" class="person-card">
        <div class="avatar">{{ person.name.charAt(0) }}</div>
        <div class="person-info">
          <h4 class="person-name">{{ person.name }}</h4>
          <p class="person-role">{{ person.role }} · {{ person.department }}</p>
          <p class="person-phone">{{ person.phone }}</p>
        </div>
        <span class="status" :class="person.status === '在职' ? 'active' : 'leave'">
          {{ person.status }}
        </span>
        <div class="person-actions">
          <button class="btn-link" type="button">编辑</button>
          <button class="btn-link danger" type="button">删除</button>
        </div>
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

.btn-primary:hover {
  background: #0c4a6e;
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

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.person-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  border: 1px solid #e2e8f0;
  display: grid;
  grid-template-columns: auto 1fr auto;
  grid-template-rows: auto auto;
  gap: 4px 16px;
  align-items: start;
}

.avatar {
  grid-row: 1 / 3;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #0369a1, #0ea5e9);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 600;
}

.person-name {
  margin: 0;
  font-size: 16px;
  color: #0f172a;
}

.person-role {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}

.person-phone {
  grid-column: 2;
  margin: 4px 0 0;
  font-size: 13px;
  color: #94a3b8;
}

.status {
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 12px;
  font-weight: 500;
}

.status.active {
  background: #f0fdf4;
  color: #16a34a;
}

.status.leave {
  background: #fef9c3;
  color: #ca8a04;
}

.person-actions {
  grid-column: 1 / -1;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
}

.btn-link {
  background: none;
  border: none;
  color: #0369a1;
  cursor: pointer;
  font-size: 14px;
  padding: 0 12px 0 0;
}

.btn-link.danger {
  color: #dc2626;
}

.btn-link:hover {
  text-decoration: underline;
}
</style>
