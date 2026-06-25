<script setup>
const stats = [
  { label: '监测站点', value: '128', unit: '个', trend: '+5' },
  { label: '今日水位', value: '156.8', unit: 'm', trend: '正常' },
  { label: '库容率', value: '78.5', unit: '%', trend: '+2.1%' },
  { label: '在线设备', value: '124', unit: '台', trend: '96.9%' },
]
</script>

<template>
  <div class="page">
    <div class="stat-grid">
      <div v-for="item in stats" :key="item.label" class="stat-card">
        <p class="stat-label">{{ item.label }}</p>
        <p class="stat-value">
          {{ item.value }}<span class="stat-unit">{{ item.unit }}</span>
        </p>
        <span class="stat-trend">{{ item.trend }}</span>
      </div>
    </div>

    <div class="panel">
      <h3>数据概览</h3>
      <p class="panel-desc">水库运行数据实时监控，支持多维度统计分析。</p>
      <div class="chart-placeholder">
        <span>📈 图表区域（待接入数据）</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  border: 1px solid #e2e8f0;
}

.stat-label {
  font-size: 14px;
  color: #64748b;
  margin: 0 0 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #0c4a6e;
  margin: 0 0 8px;
}

.stat-unit {
  font-size: 16px;
  font-weight: 400;
  color: #94a3b8;
  margin-left: 4px;
}

.stat-trend {
  font-size: 13px;
  color: #16a34a;
  background: #f0fdf4;
  padding: 2px 8px;
  border-radius: 4px;
}

.panel {
  background: #fff;
  border-radius: 12px;
  padding: 28px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  border: 1px solid #e2e8f0;
}

.panel h3 {
  margin: 0 0 8px;
  font-size: 18px;
  color: #0f172a;
}

.panel-desc {
  color: #64748b;
  font-size: 14px;
  margin: 0 0 24px;
}

.chart-placeholder {
  height: 280px;
  background: #f8fafc;
  border: 2px dashed #cbd5e1;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 15px;
}

@media (max-width: 1024px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
