<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as Cesium from 'cesium'
import 'cesium/Build/Cesium/Widgets/widgets.css'
import {
  createImageryViewer,
  addRegionHighlight,
  addWeatherStations,
  flyToNanjing,
  setupStationClickHandler,
} from '../utils/cesiumMap.js'
import { weatherStations } from '../data/nanjingRegion.js'

const router = useRouter()
const cesiumContainer = ref(null)
const selectedStation = ref(null)

let viewer = null
let clickHandler = null

onMounted(() => {
  viewer = createImageryViewer(cesiumContainer.value)
  addRegionHighlight(viewer)
  addWeatherStations(viewer)
  flyToNanjing(viewer)
  clickHandler = setupStationClickHandler(viewer, (station) => {
    selectedStation.value = station
  })
})

onUnmounted(() => {
  clickHandler?.destroy()
  viewer?.destroy()
  viewer = null
})

function enterAdmin() {
  router.push('/admin')
}

function focusStation(station) {
  selectedStation.value = station
  viewer?.camera.flyTo({
    destination: Cesium.Cartesian3.fromDegrees(station.lon, station.lat, 18000),
    orientation: {
      heading: Cesium.Math.toRadians(0),
      pitch: Cesium.Math.toRadians(-45),
      roll: 0,
    },
    duration: 1.5,
  })
}
</script>

<template>
  <div class="big-screen">
    <div ref="cesiumContainer" class="cesium-container"></div>

    <header class="screen-header">
      <button class="screen-title" type="button" @click="enterAdmin">水库服务平台</button>
      <div class="header-meta">
        <span class="location-tag">📍 江苏省南京市</span>
        <span class="live-dot">实时监测</span>
      </div>
    </header>

    <aside class="panel panel-left">
      <h3 class="panel-title">区域概况</h3>
      <div class="stat-item">
        <span class="stat-label">监测区域</span>
        <span class="stat-value">南京市</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">气象站点</span>
        <span class="stat-value highlight">{{ weatherStations.length }} 个</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">在线站点</span>
        <span class="stat-value highlight">{{ weatherStations.length }} 个</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">平均温度</span>
        <span class="stat-value">18.4 ℃</span>
      </div>
    </aside>

    <aside class="legend-panel">
      <h3 class="legend-title">图例</h3>
      <div class="legend-item">
        <span class="legend-color region"></span>
        <span>南京市高亮区域</span>
      </div>
      <div class="legend-item">
        <span class="legend-color province"></span>
        <span>江苏省轮廓</span>
      </div>
      <div class="legend-item">
        <span class="legend-color station"></span>
        <span>气象站点位</span>
      </div>
    </aside>

    <aside class="panel panel-right">
      <h3 class="panel-title">气象站列表</h3>
      <ul class="station-list">
        <li
          v-for="station in weatherStations"
          :key="station.id"
          class="station-item"
          :class="{ active: selectedStation?.id === station.id }"
          @click="focusStation(station)"
        >
          <span class="station-name">{{ station.name }}</span>
          <span class="station-temp">{{ station.temp }} ℃</span>
        </li>
      </ul>

      <div v-if="selectedStation" class="station-detail">
        <h4>{{ selectedStation.name }}</h4>
        <p>温度：<strong>{{ selectedStation.temp }} ℃</strong></p>
        <p>湿度：<strong>{{ selectedStation.humidity }} %</strong></p>
        <p>风向：<strong>{{ selectedStation.wind }}</strong></p>
        <p class="coords">
          坐标：{{ selectedStation.lon.toFixed(4) }}°E，
          {{ selectedStation.lat.toFixed(4) }}°N
        </p>
      </div>
      <p v-else class="hint">点击地图或列表中的气象站查看详情</p>
    </aside>
  </div>
</template>

<style scoped>
.big-screen {
  position: relative;
  width: 100vw;
  height: 100svh;
  overflow: hidden;
  background: #0a1628;
}

.cesium-container {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.screen-header {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px 24px;
  background: linear-gradient(180deg, rgba(10, 22, 40, 0.92) 0%, transparent 100%);
  pointer-events: none;
}

.screen-header > * {
  pointer-events: auto;
}

.screen-title {
  margin: 0;
  font-size: clamp(18px, 2.5vw, 28px);
  font-weight: 700;
  color: #fff;
  letter-spacing: 3px;
  text-shadow: 0 0 20px rgba(34, 211, 238, 0.6);
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: color 0.2s, background 0.2s, text-shadow 0.2s;
}

.header-meta {
  position: absolute;
  right: 24px;
  display: flex;
  gap: 12px;
  align-items: center;
}

.location-tag {
  color: #94a3b8;
  font-size: 14px;
}

.live-dot {
  color: #4ade80;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.live-dot::before {
  content: '';
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #4ade80;
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.panel {
  position: absolute;
  top: 80px;
  bottom: 24px;
  width: 280px;
  z-index: 10;
  background: rgba(10, 22, 40, 0.82);
  border: 1px solid rgba(34, 211, 238, 0.25);
  border-radius: 12px;
  padding: 20px;
  backdrop-filter: blur(8px);
  overflow: auto;
}

.panel-left {
  left: 24px;
  bottom: 160px;
}

.panel-right {
  right: 24px;
}

.panel-title {
  margin: 0 0 16px;
  font-size: 16px;
  color: #67e8f9;
  border-bottom: 1px solid rgba(34, 211, 238, 0.2);
  padding-bottom: 10px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  font-size: 14px;
}

.stat-label {
  color: #94a3b8;
}

.stat-value {
  color: #e2e8f0;
  font-weight: 600;
}

.stat-value.highlight {
  color: #fbbf24;
}

.legend-panel {
  position: absolute;
  left: 24px;
  bottom: 24px;
  z-index: 10;
  width: 200px;
  padding: 16px 18px;
  background: rgba(10, 22, 40, 0.82);
  border: 1px solid rgba(34, 211, 238, 0.25);
  border-radius: 12px;
  backdrop-filter: blur(8px);
}

.legend-title {
  margin: 0 0 12px;
  font-size: 14px;
  font-weight: 600;
  color: #67e8f9;
  border-bottom: 1px solid rgba(34, 211, 238, 0.2);
  padding-bottom: 8px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #cbd5e1;
  margin-bottom: 8px;
}

.legend-item:last-child {
  margin-bottom: 0;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 3px;
  flex-shrink: 0;
}

.legend-color.region {
  background: rgba(34, 211, 238, 0.5);
  border: 1px solid #22d3ee;
}

.legend-color.province {
  background: rgba(56, 189, 248, 0.2);
  border: 1px solid #38bdf8;
}

.legend-color.station {
  background: #fbbf24;
  border-radius: 50%;
}

.station-list {
  list-style: none;
  padding: 0;
  margin: 0 0 16px;
  max-height: 320px;
  overflow-y: auto;
}

.station-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #cbd5e1;
  transition: background 0.2s;
}

.station-item:hover,
.station-item.active {
  background: rgba(34, 211, 238, 0.15);
  color: #fff;
}

.station-temp {
  color: #fbbf24;
  font-weight: 600;
}

.station-detail {
  background: rgba(34, 211, 238, 0.08);
  border: 1px solid rgba(34, 211, 238, 0.2);
  border-radius: 8px;
  padding: 16px;
}

.station-detail h4 {
  margin: 0 0 12px;
  color: #67e8f9;
  font-size: 16px;
}

.station-detail p {
  margin: 6px 0;
  font-size: 14px;
  color: #94a3b8;
}

.station-detail strong {
  color: #e2e8f0;
}

.coords {
  font-size: 12px !important;
  margin-top: 10px !important;
}

.hint {
  font-size: 13px;
  color: #64748b;
  text-align: center;
  margin: 0;
}

@media (max-width: 1024px) {
  .panel {
    width: 220px;
    padding: 14px;
  }

  .panel-left {
    left: 12px;
    bottom: 150px;
  }

  .panel-right {
    right: 12px;
  }

  .legend-panel {
    left: 12px;
    bottom: 12px;
    width: 180px;
    padding: 12px 14px;
  }
}
</style>
