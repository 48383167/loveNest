<template>
  <div class="moment-create">
    <div class="create-card">
      <!-- Header -->
      <div class="card-title">
        <i class="el-icon-star-on title-icon"></i>
        <span>记录恋爱瞬间</span>
      </div>

      <div class="inspiration-panel">
        <div class="inspiration-copy">
          <span>灵感引擎</span>
          <strong>{{ currentPrompt.text }}</strong>
        </div>
        <div class="inspiration-actions">
          <el-button size="mini" icon="el-icon-refresh" circle @click="nextPrompt"></el-button>
          <el-button size="mini" type="primary" round @click="applyPrompt">用这个开头</el-button>
        </div>
      </div>

      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-position="top"
        class="create-form"
      >
        <!-- Content -->
        <el-form-item label="甜蜜时刻" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            maxlength="2000"
            show-word-limit
            placeholder="写下你们的甜蜜时刻..."
          />
          <div class="prompt-chips">
            <button
              v-for="chip in promptChips"
              :key="chip"
              type="button"
              @click="appendChip(chip)"
            >
              {{ chip }}
            </button>
          </div>
        </el-form-item>

        <!-- Mood -->
        <el-form-item label="此刻心情" prop="mood">
          <div class="mood-row">
            <div
              v-for="m in moods"
              :key="m.value"
              class="mood-card"
              :class="{ selected: form.mood === m.value }"
              :style="{ '--mood-color': m.color }"
              @click="form.mood = m.value"
            >
              <span class="mood-emoji">{{ m.emoji }}</span>
              <span class="mood-text">{{ m.label }}</span>
            </div>
          </div>
        </el-form-item>

        <!-- Date -->
        <el-form-item label="发生时间" prop="momentDate">
          <el-date-picker
            v-model="form.momentDate"
            type="date"
            placeholder="选择日期"
            value-format="yyyy-MM-dd"
            style="width: 100%"
          />
        </el-form-item>

        <!-- Location -->
        <el-form-item label="地点（可选）">
          <div class="location-picker">
            <div class="location-search">
              <el-input
                v-model="form.location"
                placeholder="搜索地点，或直接在地图上点一下"
                prefix-icon="el-icon-location-outline"
                @keyup.enter.native="searchLocation"
              />
              <el-button
                type="primary"
                icon="el-icon-search"
                :loading="searchingLocation"
                @click="searchLocation"
              >
                定位
              </el-button>
            </div>
            <div v-if="hasMapConfig" class="mini-map-wrap">
              <div ref="locationMap" class="mini-map"></div>
              <div class="map-hint">
                <span v-if="form.longitude && form.latitude">
                  已标记：{{ form.longitude }}, {{ form.latitude }}
                </span>
                <span v-else>点击地图可保存精确足迹</span>
              </div>
            </div>
            <p v-else class="location-tip">还没有配置高德地图 Key，当前只能保存文字地点。</p>
          </div>
        </el-form-item>

        <!-- Photos -->
        <el-form-item label="甜蜜照片">
          <el-upload
            class="photo-upload"
            action=""
            accept="image/*"
            :limit="9"
            :file-list="fileList"
            :http-request="handleUpload"
            :on-remove="handleRemove"
            :before-upload="beforeUpload"
            :on-exceed="onExceed"
            list-type="picture-card"
            multiple
          >
            <div class="upload-trigger">
              <i class="el-icon-plus"></i>
              <span>添加照片</span>
            </div>
          </el-upload>
          <p class="upload-tip">最多 9 张，支持 jpg、png、gif、webp，单张不超过 10MB</p>
        </el-form-item>

        <!-- Actions -->
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="submit-btn"
            :loading="submitting"
            @click="handleSubmit"
          >
            <i class="el-icon-check"></i> 保存瞬间
          </el-button>
          <el-button
            size="large"
            plain
            class="cancel-btn"
            @click="$router.back()"
          >
            取消
          </el-button>
        </el-form-item>
      </el-form>

      <div class="memory-preview">
        <span class="preview-label">回忆卡预览</span>
        <div class="preview-card" :style="{ '--preview-color': selectedMood.color }">
          <div class="preview-date">{{ form.momentDate || '今天' }}</div>
          <div class="preview-mood">{{ selectedMood.emoji }}</div>
          <p>{{ form.content || '一会儿，这里会长出你们今天的故事。' }}</p>
          <small v-if="form.location"><i class="el-icon-location-outline"></i>{{ form.location }}</small>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { momentAPI, fileAPI } from '@/api'
import { hasAmapConfig, loadAmap } from '@/utils/amap'

export default {
  name: 'MomentCreate',

  data() {
    return {
      moods: [
        { value: 'happy', emoji: '😊', label: '开心', color: '#FF6B6B' },
        { value: 'touched', emoji: '🥺', label: '感动', color: '#FFB347' },
        { value: 'miss', emoji: '🌙', label: '想念', color: '#74B9FF' },
        { value: 'love', emoji: '❤️', label: '恋爱', color: '#FF6B9D' },
        { value: 'sweet', emoji: '🍬', label: '甜蜜', color: '#FDCB6E' },
        { value: 'daily', emoji: '😌', label: '日常', color: '#A29BFE' }
      ],
      promptIndex: 0,
      prompts: [
        { mood: 'love', text: '今天最想保存的一秒是什么？' },
        { mood: 'sweet', text: '把今天的一件小甜事写成一句话。' },
        { mood: 'happy', text: '你们今天为什么笑了？' },
        { mood: 'touched', text: '哪一个细节让你觉得被爱着？' },
        { mood: 'miss', text: '如果现在能见面，你最想做什么？' },
        { mood: 'daily', text: '记录一个普通但很安心的画面。' }
      ],
      promptChips: ['今天的光很好', '想把这一刻留下', '一起走过这里', '这句话我记住了', '很小，但很喜欢'],
      form: {
        content: '',
        mood: 'love',
        momentDate: this.formatToday(),
        location: '',
        longitude: null,
        latitude: null,
        photos: []
      },
      fileList: [],
      uploadingCount: 0,
      hasMapConfig: hasAmapConfig(),
      searchingLocation: false,
      amap: null,
      locationMap: null,
      locationMarker: null,
      geocoder: null,
      submitting: false,
      rules: {
        content: [
          { required: true, message: '写下你们的甜蜜时刻吧~', trigger: 'blur' },
          { min: 2, message: '内容太短啦', trigger: 'blur' }
        ],
        momentDate: [
          { required: true, message: '请选择日期', trigger: 'change' }
        ]
      }
    }
  },

  created() {
    const editId = this.$route.query.id
    if (editId) {
      this.fetchMoment(editId)
    } else {
      this.applyRoutePrompt()
    }
  },

  mounted() {
    this.initLocationMap()
  },

  beforeDestroy() {
    if (this.locationMap) {
      this.locationMap.destroy()
    }
  },

  computed: {
    currentPrompt() {
      return this.prompts[this.promptIndex]
    },
    selectedMood() {
      return this.moods.find(m => m.value === this.form.mood) || this.moods[0]
    }
  },

  methods: {
    formatToday() {
      const d = new Date()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${d.getFullYear()}-${month}-${day}`
    },

    async fetchMoment(id) {
      try {
        const res = await momentAPI.get(id)
        const item = res.data
        this.form = {
          content: item.content || '',
          mood: item.mood || 'love',
          momentDate: item.momentDate || this.formatToday(),
          location: item.location || '',
          longitude: item.longitude || null,
          latitude: item.latitude || null,
          photos: this.normalizePhotos(item.photos || [])
        }
        this.fileList = (item.photos || []).map((p, i) => ({
          uid: i,
          name: `photo-${i}`,
          url: this.photoUrl(p),
          status: 'success'
        }))
        this.$nextTick(() => this.syncMarkerFromForm())
      } catch {
        // handled by interceptor
      }
    },

    applyRoutePrompt() {
      const mood = this.$route.query.mood
      const prompt = this.$route.query.prompt
      if (mood && this.moods.some(item => item.value === mood)) {
        this.form.mood = mood
      }
      if (prompt && !this.form.content) {
        this.form.content = prompt
      }
    },

    nextPrompt() {
      this.promptIndex = (this.promptIndex + 1) % this.prompts.length
      this.form.mood = this.currentPrompt.mood
    },

    applyPrompt() {
      if (this.form.content) {
        this.form.content = `${this.form.content}\n${this.currentPrompt.text}`
      } else {
        this.form.content = this.currentPrompt.text
      }
      this.form.mood = this.currentPrompt.mood
    },

    appendChip(chip) {
      this.form.content = this.form.content ? `${this.form.content}，${chip}` : chip
    },

    async initLocationMap() {
      if (!this.hasMapConfig || !this.$refs.locationMap) return

      try {
        const AMap = await loadAmap(['AMap.Geocoder'])
        this.amap = AMap
        this.geocoder = new AMap.Geocoder()
        this.locationMap = new AMap.Map(this.$refs.locationMap, {
          zoom: 11,
          center: [116.397428, 39.90923],
          viewMode: '2D',
          mapStyle: 'amap://styles/macaron'
        })

        this.locationMap.on('click', event => {
          const longitude = Number(event.lnglat.getLng().toFixed(6))
          const latitude = Number(event.lnglat.getLat().toFixed(6))
          this.setLocationPoint(longitude, latitude)
          this.reverseGeocode(longitude, latitude)
        })

        this.syncMarkerFromForm()
      } catch (error) {
        this.$message.warning(error.message || '高德地图加载失败')
      }
    },

    syncMarkerFromForm() {
      if (!this.locationMap || !this.form.longitude || !this.form.latitude) return
      this.setLocationPoint(Number(this.form.longitude), Number(this.form.latitude), false)
    },

    setLocationPoint(longitude, latitude, shouldPan = true) {
      this.form.longitude = longitude
      this.form.latitude = latitude
      const position = [longitude, latitude]

      if (!this.locationMarker) {
        this.locationMarker = new this.amap.Marker({ position })
        this.locationMap.add(this.locationMarker)
      } else {
        this.locationMarker.setPosition(position)
      }

      if (shouldPan) {
        this.locationMap.setZoomAndCenter(15, position)
      }
    },

    reverseGeocode(longitude, latitude) {
      if (!this.geocoder) return
      this.geocoder.getAddress([longitude, latitude], (status, result) => {
        const address = result && result.regeocode && result.regeocode.formattedAddress
        if (status === 'complete' && address) {
          this.form.location = address
        }
      })
    },

    searchLocation() {
      if (!this.form.location) {
        this.$message.warning('先输入一个地点吧')
        return
      }
      if (!this.geocoder) {
        this.$message.warning('地图还没有加载完成')
        return
      }

      this.searchingLocation = true
      this.geocoder.getLocation(this.form.location, (status, result) => {
        this.searchingLocation = false
        const geo = result && result.geocodes && result.geocodes[0]
        if (status === 'complete' && geo && geo.location) {
          const longitude = Number(geo.location.lng.toFixed(6))
          const latitude = Number(geo.location.lat.toFixed(6))
          this.setLocationPoint(longitude, latitude)
          this.form.location = geo.formattedAddress || this.form.location
        } else {
          this.$message.warning('没有找到这个地点，可以换个关键词试试')
        }
      })
    },

    async handleUpload(options) {
      try {
        const res = await fileAPI.upload(options.file)
        const url = res.data.url
        this.form.photos.push(url)
        options.onSuccess(res, options.file)
      } catch {
        options.onError()
      }
    },

    handleRemove(file, fileList) {
      const url = file.url || (file.response && file.response.data.url)
      this.form.photos = this.form.photos.filter(p => this.photoUrl(p) !== url)
    },

    normalizePhotos(photos) {
      return photos.map(this.photoUrl).filter(Boolean)
    },

    photoUrl(photo) {
      return typeof photo === 'string' ? photo : (photo && photo.url) || ''
    },

    beforeUpload(file) {
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        this.$message.error('只能上传图片文件')
        return false
      }
      const isLt10M = file.size / 1024 / 1024 < 10
      if (!isLt10M) {
        this.$message.error('图片大小不能超过 10MB')
        return false
      }
      return true
    },

    onExceed() {
      this.$message.warning('最多上传 9 张照片')
    },

    async handleSubmit() {
      try {
        await this.$refs.form.validate()
      } catch {
        return
      }

      this.submitting = true
      try {
        const data = {
          content: this.form.content,
          mood: this.form.mood,
          momentDate: this.form.momentDate,
          location: this.form.location || undefined,
          longitude: this.form.longitude || undefined,
          latitude: this.form.latitude || undefined,
          photos: this.normalizePhotos(this.form.photos)
        }

        const editId = this.$route.query.id
        if (editId) {
          await momentAPI.update(editId, data)
          this.$message.success('恋爱瞬间已更新~')
        } else {
          await momentAPI.create(data)
          this.$message.success('恋爱瞬间记录成功~')
        }
        this.$router.push('/moments')
      } catch {
        // handled by interceptor
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;

.moment-create {
  min-height: 100%;
  padding: 30px 20px;
  display: flex;
  justify-content: center;
}

.create-card {
  width: 100%;
  max-width: 760px;
  background: #fff;
  border-radius: 20px;
  padding: 36px 40px;
  box-shadow: 0 8px 40px rgba(255, 107, 157, 0.1);

  .card-title {
    text-align: center;
    margin-bottom: 32px;
    font-size: 22px;
    font-weight: 700;
    color: $primary;

    .title-icon {
      margin-right: 8px;
      animation: sparkle 2s ease-in-out infinite;
      font-size: 24px;
      color: #FDCB6E;
    }

    span {
      background: linear-gradient(135deg, $primary, #FF8FB3);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
}

.inspiration-panel {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 18px;
  border-radius: 16px;
  background: linear-gradient(135deg, #FFF5F7, #FFFBEF);
  border: 1px solid #FEE0E6;

  .inspiration-copy {
    min-width: 0;
  }

  span {
    display: block;
    margin-bottom: 4px;
    font-size: 12px;
    color: #9AA2AA;
  }

  strong {
    display: block;
    color: #2C3E50;
    line-height: 1.5;
  }

  .inspiration-actions {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-shrink: 0;
  }
}

.create-form {
  ::v-deep .el-form-item__label {
    font-weight: 600;
    font-size: 14px;
    color: #555;
  }

  ::v-deep .el-textarea__inner {
    border-radius: 12px;
    border-color: #FEE0E6;
    font-size: 14px;
    line-height: 1.8;

    &:focus {
      border-color: $primary;
    }
  }

  ::v-deep .el-input__inner {
    border-radius: 12px;
    border-color: #FEE0E6;

    &:focus {
      border-color: $primary;
    }
  }
}

.prompt-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;

  button {
    border: 1px solid #FEE0E6;
    background: #FFFAFB;
    color: #7F8C8D;
    border-radius: 999px;
    padding: 6px 10px;
    font-size: 12px;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      color: $primary;
      border-color: $primary;
      background: #FFF1F6;
    }
  }
}

.location-picker {
  .location-search {
    display: flex;
    gap: 10px;

    .el-button {
      flex-shrink: 0;
      border-radius: 12px;
    }
  }

  .mini-map-wrap {
    position: relative;
    margin-top: 12px;
    border: 1px solid #FEE0E6;
    border-radius: 16px;
    overflow: hidden;
    background: #FFFAFB;
  }

  .mini-map {
    width: 100%;
    height: 260px;
  }

  .map-hint {
    position: absolute;
    left: 12px;
    bottom: 12px;
    max-width: calc(100% - 24px);
    padding: 7px 10px;
    border-radius: 12px;
    background: rgba(255, 255, 255, 0.92);
    color: #606266;
    font-size: 12px;
    box-shadow: 0 4px 14px rgba(44, 62, 80, 0.1);
  }

  .location-tip {
    margin: 8px 0 0;
    color: #A8AEB5;
    font-size: 12px;
  }
}

// Mood Selector
.mood-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.mood-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 88px;
  height: 88px;
  border-radius: 16px;
  background: #FFFAFB;
  border: 2px solid #FEE0E6;
  cursor: pointer;
  transition: all 0.3s;
  user-select: none;

  &:hover {
    border-color: var(--mood-color);
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  }

  &.selected {
    border-color: var(--mood-color);
    background: #FFF0F3;
    box-shadow: 0 0 0 3px rgba(255, 107, 157, 0.2);
  }

  .mood-emoji {
    font-size: 28px;
    margin-bottom: 4px;
  }

  .mood-text {
    font-size: 12px;
    color: #777;
    font-weight: 500;
  }
}

// Photo Upload
.photo-upload {
  width: 100%;

  ::v-deep .el-upload-list--picture-card {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    line-height: 1;
  }

  ::v-deep .el-upload-list--picture-card .el-upload-list__item {
    width: 112px;
    height: 112px;
    margin: 0;
    border-radius: 14px;
    border-color: #FEE0E6;
    overflow: hidden;
  }

  ::v-deep .el-upload--picture-card {
    width: 112px;
    height: 112px;
    margin: 0;
    line-height: normal;
    border-radius: 14px;
    border-color: #FEE0E6;
    background: #FFFAFB;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    vertical-align: top;

    &:hover {
      border-color: $primary;
    }
  }

  .upload-trigger {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: $primary;

    i {
      font-size: 24px;
    }

    span {
      font-size: 12px;
      color: #999;
    }
  }
}

.upload-tip {
  margin: 10px 0 0;
  color: #A8AEB5;
  font-size: 12px;
  line-height: 1.5;
}

// Buttons
.submit-btn {
  width: 100%;
  border-radius: 28px;
  background: linear-gradient(135deg, $primary, #FF8FB3);
  border: none;
  font-size: 16px;
  height: 48px;

  &:hover {
    background: linear-gradient(135deg, #FF8FB3, $primary);
  }
}

.cancel-btn {
  width: 100%;
  border-radius: 28px;
  margin-top: 10px;
  margin-left: 0 !important;
  height: 44px;
  border-color: #FEE0E6;
  color: #999;

  &:hover {
    color: $primary;
    border-color: $primary;
  }
}

.memory-preview {
  margin-top: 24px;
}

.preview-label {
  display: block;
  margin-bottom: 10px;
  color: #95A5A6;
  font-size: 12px;
}

.preview-card {
  position: relative;
  overflow: hidden;
  min-height: 150px;
  padding: 20px;
  border-radius: 18px;
  color: #fff;
  background:
    linear-gradient(135deg, rgba(44, 62, 80, 0.8), rgba(44, 62, 80, 0.18)),
    linear-gradient(135deg, var(--preview-color), #FFA502);

  .preview-date {
    font-size: 12px;
    opacity: 0.78;
    margin-bottom: 18px;
  }

  .preview-mood {
    position: absolute;
    top: 16px;
    right: 18px;
    font-size: 30px;
  }

  p {
    max-width: 560px;
    margin: 0;
    line-height: 1.8;
    white-space: pre-wrap;
  }

  small {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    margin-top: 16px;
    opacity: 0.86;
  }
}

@media (max-width: 640px) {
  .moment-create {
    padding: 12px 0;
  }

  .create-card {
    padding: 24px 18px;
  }

  .inspiration-panel {
    align-items: flex-start;
    flex-direction: column;
  }

  .location-picker .location-search {
    flex-direction: column;
  }
}
</style>
