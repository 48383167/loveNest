<template>
  <div class="love-map-page">
    <div class="page-header">
      <div>
        <h2><i class="el-icon-location-information"></i> 恋爱地图</h2>
        <p class="subtitle">把每一次同行，落成可以回看的坐标。</p>
      </div>
      <el-button type="primary" icon="el-icon-plus" round @click="$router.push('/moments/create')">
        记录新地点
      </el-button>
    </div>

    <div class="map-panel">
      <div v-if="hasMapConfig" ref="loveMap" class="real-map"></div>
      <div v-else class="map-state">
        <i class="el-icon-warning-outline"></i>
        <p>请先配置高德地图 Key 和安全密钥</p>
      </div>

      <div v-if="hasMapConfig && !loading && mappedMoments.length === 0" class="map-state">
        <i class="el-icon-map-location"></i>
        <p>还没有带坐标的瞬间，去创建页搜索地点或点击地图标记一下。</p>
        <el-button type="primary" size="small" round @click="$router.push('/moments/create')">去标记</el-button>
      </div>
    </div>

    <div class="map-stats">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-icon" :style="{ background: stat.color }">
          <i :class="stat.icon"></i>
        </div>
        <div>
          <strong>{{ stat.value }}</strong>
          <span>{{ stat.label }}</span>
        </div>
      </div>
    </div>

    <div class="location-list">
      <div class="section-title">
        <h3>足迹时间线</h3>
        <span>{{ mappedMoments.length }} 个地点</span>
      </div>

      <el-timeline v-if="mappedMoments.length">
        <el-timeline-item
          v-for="item in mappedMoments"
          :key="item.id"
          :timestamp="formatDate(item.momentDate || item.createTime)"
          placement="top"
          :color="moodColor(item.mood)"
        >
          <div class="location-card" @click="focusMoment(item)">
            <div class="location-header">
              <span>{{ item.location || '未命名地点' }}</span>
              <el-tag size="small" effect="plain">{{ moodLabel(item.mood) }}</el-tag>
            </div>
            <p>{{ item.content }}</p>
          </div>
        </el-timeline-item>
      </el-timeline>

      <el-empty v-else-if="!loading" description="还没有坐标足迹" />
      <div v-if="loading" class="loading-hint"><i class="el-icon-loading"></i> 正在加载足迹...</div>
    </div>
  </div>
</template>

<script>
import { momentAPI } from '@/api'
import { hasAmapConfig, loadAmap } from '@/utils/amap'

const MOODS = {
  happy: { label: '开心', color: '#FF6B6B' },
  touched: { label: '感动', color: '#FFB347' },
  miss: { label: '想念', color: '#5DADE2' },
  love: { label: '恋爱', color: '#FF6B9D' },
  sweet: { label: '甜蜜', color: '#F4B63F' },
  daily: { label: '日常', color: '#8E7CF4' }
}

export default {
  name: 'LoveMap',

  data() {
    return {
      hasMapConfig: hasAmapConfig(),
      loading: false,
      moments: [],
      amap: null,
      map: null,
      markers: [],
      markerMap: {},
      polyline: null
    }
  },

  computed: {
    mappedMoments() {
      return this.moments
        .filter(item => item.longitude && item.latitude)
        .sort((a, b) => new Date(a.momentDate || a.createTime) - new Date(b.momentDate || b.createTime))
    },

    stats() {
      const distance = this.totalDistance()
      const dates = new Set(this.mappedMoments.map(item => item.momentDate || this.formatDate(item.createTime)).filter(Boolean))
      return [
        { icon: 'el-icon-place', value: this.mappedMoments.length, label: '已点亮地点', color: 'linear-gradient(135deg, #FF6B9D, #FF8FB3)' },
        { icon: 'el-icon-date', value: dates.size, label: '足迹天数', color: 'linear-gradient(135deg, #F4B63F, #FFD166)' },
        { icon: 'el-icon-s-marketing', value: `${distance} km`, label: '轨迹长度', color: 'linear-gradient(135deg, #5DADE2, #48C9B0)' }
      ]
    }
  },

  mounted() {
    this.loadMoments()
    this.initMap()
  },

  beforeDestroy() {
    if (this.map) {
      this.map.destroy()
    }
  },

  methods: {
    async initMap() {
      if (!this.hasMapConfig || !this.$refs.loveMap) return

      try {
        const AMap = await loadAmap([])
        this.amap = AMap
        this.map = new AMap.Map(this.$refs.loveMap, {
          zoom: 5,
          center: [104.195397, 35.86166],
          viewMode: '2D',
          mapStyle: 'amap://styles/macaron'
        })
        this.renderMap()
      } catch (error) {
        this.$message.warning(error.message || '高德地图加载失败')
      }
    },

    async loadMoments() {
      this.loading = true
      try {
        const res = await momentAPI.list({ page: 1, size: 200 })
        this.moments = this.normalizePage(res.data)
        this.renderMap()
      } catch {
        // handled by request interceptor
      } finally {
        this.loading = false
      }
    },

    normalizePage(data) {
      if (!data) return []
      if (Array.isArray(data)) return data
      return data.records || data.list || data.rows || []
    },

    renderMap() {
      if (!this.map || !this.amap) return

      this.markers.forEach(marker => this.map.remove(marker))
      this.markers = []
      this.markerMap = {}
      if (this.polyline) {
        this.map.remove(this.polyline)
        this.polyline = null
      }

      const path = this.mappedMoments.map(item => [Number(item.longitude), Number(item.latitude)])
      this.mappedMoments.forEach((item, index) => {
        const position = path[index]
        const marker = new this.amap.Marker({
          position,
          offset: new this.amap.Pixel(-12, -32),
          content: `<div class="love-map-marker" style="--marker-color:${this.moodColor(item.mood)}"><span>${index + 1}</span></div>`
        })
        marker.on('click', () => this.focusMoment(item))
        this.map.add(marker)
        this.markers.push(marker)
        this.markerMap[item.id] = marker
      })

      if (path.length > 1) {
        this.polyline = new this.amap.Polyline({
          path,
          strokeColor: '#FF6B9D',
          strokeWeight: 5,
          strokeOpacity: 0.8,
          lineJoin: 'round'
        })
        this.map.add(this.polyline)
      }

      if (this.markers.length) {
        this.map.setFitView(this.markers, false, [70, 70, 70, 70])
      }
    },

    focusMoment(item) {
      if (!this.map || !item.longitude || !item.latitude) return
      this.map.setZoomAndCenter(15, [Number(item.longitude), Number(item.latitude)])
      const marker = this.markerMap[item.id]
      if (marker) {
        marker.setAnimation('AMAP_ANIMATION_BOUNCE')
        window.setTimeout(() => marker.setAnimation('AMAP_ANIMATION_NONE'), 900)
      }
    },

    moodLabel(mood) {
      return MOODS[mood] ? MOODS[mood].label : '恋爱'
    },

    moodColor(mood) {
      return MOODS[mood] ? MOODS[mood].color : MOODS.love.color
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${d.getFullYear()}-${month}-${day}`
    },

    totalDistance() {
      const points = this.mappedMoments.map(item => [Number(item.longitude), Number(item.latitude)])
      let total = 0
      for (let i = 1; i < points.length; i++) {
        total += this.distanceBetween(points[i - 1], points[i])
      }
      return total.toFixed(total >= 10 ? 0 : 1)
    },

    distanceBetween(a, b) {
      const rad = value => value * Math.PI / 180
      const radius = 6371
      const dLat = rad(b[1] - a[1])
      const dLng = rad(b[0] - a[0])
      const lat1 = rad(a[1])
      const lat2 = rad(b[1])
      const h = Math.sin(dLat / 2) ** 2 +
        Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLng / 2) ** 2
      return radius * 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h))
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;

.love-map-page {
  padding: 20px;
  max-width: 1180px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;

  h2 {
    margin: 0 0 4px;
    font-size: 24px;
    color: #2C3E50;

    i {
      margin-right: 8px;
      color: $primary;
    }
  }

  .subtitle {
    margin: 0;
    color: #7F8C8D;
    font-size: 14px;
  }
}

.map-panel {
  position: relative;
  height: 480px;
  overflow: hidden;
  border-radius: 8px;
  border: 1px solid #E9EEF3;
  background: #F6F8FA;
  box-shadow: 0 10px 32px rgba(44, 62, 80, 0.08);
}

.real-map {
  width: 100%;
  height: 100%;
}

.map-state {
  position: absolute;
  inset: 0;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 20px;
  text-align: center;
  background: rgba(255, 255, 255, 0.78);
  color: #606266;

  i {
    font-size: 42px;
    color: $primary;
  }

  p {
    margin: 0;
    line-height: 1.6;
  }
}

.map-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin: 18px 0 28px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #F0F2F5;
  box-shadow: 0 6px 20px rgba(44, 62, 80, 0.06);

  .stat-icon {
    width: 46px;
    height: 46px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 22px;
  }

  strong,
  span {
    display: block;
  }

  strong {
    font-size: 24px;
    color: #2C3E50;
    line-height: 1.1;
  }

  span {
    margin-top: 4px;
    font-size: 13px;
    color: #95A5A6;
  }
}

.section-title {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 14px;

  h3 {
    margin: 0;
    color: #2C3E50;
    font-size: 18px;
  }

  span {
    color: #95A5A6;
    font-size: 13px;
  }
}

.location-card {
  padding: 16px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #F0F2F5;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(44, 62, 80, 0.08);
  }

  .location-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;

    span:first-child {
      min-width: 0;
      color: #2C3E50;
      font-weight: 600;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  p {
    margin: 0;
    color: #606266;
    line-height: 1.7;
    font-size: 14px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

.loading-hint {
  padding: 26px;
  text-align: center;
  color: #95A5A6;
}

::v-deep .love-map-marker {
  position: relative;
  width: 24px;
  height: 32px;
  border-radius: 14px 14px 14px 2px;
  transform: rotate(-45deg);
  background: var(--marker-color);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  box-shadow: 0 8px 16px rgba(44, 62, 80, 0.24);
}

::v-deep .love-map-marker::after {
  content: '';
  position: absolute;
  inset: 5px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.75);
}

::v-deep .love-map-marker span {
  position: relative;
  z-index: 1;
  transform: rotate(45deg);
  line-height: 1;
}

@media (max-width: 760px) {
  .love-map-page {
    padding: 12px 0;
  }

  .page-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .map-panel {
    height: 380px;
    border-radius: 0;
  }

  .map-stats {
    grid-template-columns: 1fr;
  }
}
</style>
