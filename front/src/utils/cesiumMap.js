import * as Cesium from 'cesium'
import {
  nanjingBoundary,
  jiangsuBoundary,
  NANJING_CENTER,
  weatherStations,
} from '../data/nanjingRegion.js'

function flatCoords(polygon) {
  return polygon.flatMap(([lon, lat]) => [lon, lat])
}

export function createImageryViewer(container) {
  const viewer = new Cesium.Viewer(container, {
    animation: false,
    timeline: false,
    baseLayerPicker: false,
    geocoder: false,
    homeButton: false,
    sceneModePicker: false,
    navigationHelpButton: false,
    fullscreenButton: false,
    infoBox: false,
    selectionIndicator: false,
    creditContainer: document.createElement('div'),
  })

  viewer.imageryLayers.removeAll()
  viewer.imageryLayers.addImageryProvider(
    new Cesium.UrlTemplateImageryProvider({
      url: 'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}',
      maximumLevel: 19,
    }),
  )

  viewer.scene.globe.depthTestAgainstTerrain = false
  viewer.scene.fog.enabled = true
  viewer.scene.fog.density = 0.00015

  return viewer
}

export function addRegionHighlight(viewer) {
  const pulseStart = Date.now()

  viewer.entities.add({
    name: '江苏省',
    polygon: {
      hierarchy: Cesium.Cartesian3.fromDegreesArray(flatCoords(jiangsuBoundary)),
      material: Cesium.Color.fromCssColorString('#38bdf8').withAlpha(0.06),
      outline: true,
      outlineColor: Cesium.Color.fromCssColorString('#38bdf8').withAlpha(0.35),
      outlineWidth: 2,
      height: 0,
    },
  })

  viewer.entities.add({
    name: '南京市',
    polygon: {
      hierarchy: Cesium.Cartesian3.fromDegreesArray(flatCoords(nanjingBoundary)),
      material: new Cesium.ColorMaterialProperty(
        new Cesium.CallbackProperty(() => {
          const t = (Date.now() - pulseStart) / 1000
          const alpha = 0.18 + 0.1 * Math.sin(t * 2.5)
          return Cesium.Color.fromCssColorString('#22d3ee').withAlpha(alpha)
        }, false),
      ),
      outline: true,
      outlineColor: Cesium.Color.fromCssColorString('#22d3ee'),
      outlineWidth: 3,
      height: 0,
    },
  })

  viewer.entities.add({
    name: '南京市边界',
    polyline: {
      positions: Cesium.Cartesian3.fromDegreesArray(flatCoords(nanjingBoundary)),
      width: 4,
      material: new Cesium.PolylineGlowMaterialProperty({
        glowPower: 0.25,
        color: Cesium.Color.fromCssColorString('#67e8f9'),
      }),
      clampToGround: true,
    },
  })

  viewer.entities.add({
    name: '南京市标注',
    position: Cesium.Cartesian3.fromDegrees(
      NANJING_CENTER.longitude,
      NANJING_CENTER.latitude,
      500,
    ),
    label: {
      text: '江苏省 · 南京市',
      font: 'bold 18px "PingFang SC", "Microsoft YaHei", sans-serif',
      fillColor: Cesium.Color.WHITE,
      outlineColor: Cesium.Color.fromCssColorString('#0891b2'),
      outlineWidth: 3,
      style: Cesium.LabelStyle.FILL_AND_OUTLINE,
      verticalOrigin: Cesium.VerticalOrigin.CENTER,
      disableDepthTestDistance: Number.POSITIVE_INFINITY,
    },
  })
}

export function addWeatherStations(viewer) {
  return weatherStations.map((station) => {
    const entity = viewer.entities.add({
      id: `station-${station.id}`,
      name: station.name,
      position: Cesium.Cartesian3.fromDegrees(station.lon, station.lat, 80),
      point: {
        pixelSize: 14,
        color: Cesium.Color.fromCssColorString('#fbbf24'),
        outlineColor: Cesium.Color.WHITE,
        outlineWidth: 2,
        disableDepthTestDistance: Number.POSITIVE_INFINITY,
      },
      label: {
        text: station.name,
        font: '13px "PingFang SC", "Microsoft YaHei", sans-serif',
        fillColor: Cesium.Color.fromCssColorString('#fef08a'),
        outlineColor: Cesium.Color.BLACK,
        outlineWidth: 2,
        style: Cesium.LabelStyle.FILL_AND_OUTLINE,
        verticalOrigin: Cesium.VerticalOrigin.BOTTOM,
        pixelOffset: new Cesium.Cartesian2(0, -16),
        disableDepthTestDistance: Number.POSITIVE_INFINITY,
      },
    })
    entity.stationData = station
    return entity
  })
}

export function flyToNanjing(viewer) {
  viewer.camera.flyTo({
    destination: Cesium.Cartesian3.fromDegrees(
      NANJING_CENTER.longitude,
      NANJING_CENTER.latitude - 0.08,
      NANJING_CENTER.height,
    ),
    orientation: {
      heading: Cesium.Math.toRadians(0),
      pitch: Cesium.Math.toRadians(-52),
      roll: 0,
    },
    duration: 2.5,
  })
}

export function setupStationClickHandler(viewer, onSelect) {
  const handler = new Cesium.ScreenSpaceEventHandler(viewer.scene.canvas)
  handler.setInputAction((movement) => {
    const picked = viewer.scene.pick(movement.position)
    if (Cesium.defined(picked) && picked.id?.stationData) {
      onSelect(picked.id.stationData)
      return
    }
    onSelect(null)
  }, Cesium.ScreenSpaceEventType.LEFT_CLICK)
  return handler
}
