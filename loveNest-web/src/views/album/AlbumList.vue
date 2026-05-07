<template>
  <div class="album-page">
    <div class="page-header">
      <h2 class="text-gradient-love">专属相册</h2>
      <el-button type="primary" icon="el-icon-plus" @click="showCreateDialog = true">创建相册</el-button>
    </div>

    <!-- Album Grid -->
    <div v-if="!currentAlbum" class="album-grid">
      <div v-for="album in albums" :key="album.id" class="album-card" @click="openAlbum(album)">
        <div class="album-cover">
          <img v-if="album.coverUrl" :src="album.coverUrl" alt="" />
          <div v-else class="cover-placeholder">
            <i class="el-icon-picture-outline"></i>
          </div>
          <div class="photo-count-badge">{{ album.photoCount || 0 }} 张</div>
        </div>
        <div class="album-info">
          <h3>{{ album.name }}</h3>
          <p v-if="album.description" class="album-desc">{{ album.description }}</p>
          <span class="album-date">{{ formatDate(album.createTime) }}</span>
          <div class="album-actions">
            <el-button type="danger" size="mini" icon="el-icon-delete" @click.stop="confirmDeleteAlbum(album)">
              删除
            </el-button>
          </div>
        </div>
      </div>

      <div v-if="!albums.length" class="empty-state">
        <i class="el-icon-picture-outline"></i>
        <p>还没有相册，快来创建一个吧~</p>
      </div>
    </div>

    <!-- Album Detail -->
    <div v-else class="album-detail">
      <div class="detail-header">
        <el-button type="text" icon="el-icon-arrow-left" @click="currentAlbum = null">返回相册列表</el-button>
        <h2>{{ currentAlbum.name }}</h2>
        <el-button type="primary" size="small" icon="el-icon-plus" @click="showUploadDialog = true">添加照片</el-button>
      </div>
      <p v-if="currentAlbum.description" class="detail-desc">{{ currentAlbum.description }}</p>

      <div v-if="photos.length" class="photo-masonry">
        <div v-for="photo in photos" :key="photo.id" class="photo-item">
          <el-image
            :src="photo.url"
            :preview-src-list="[photo.url]"
            fit="cover"
            class="photo-img"
          />
          <p v-if="photo.caption" class="photo-caption">{{ photo.caption }}</p>
        </div>
      </div>

      <div v-else class="empty-state">
        <i class="el-icon-picture-outline"></i>
        <p>相册还是空的，添加一些照片吧~</p>
      </div>
    </div>

    <!-- Create Album Dialog -->
    <el-dialog title="创建相册" :visible.sync="showCreateDialog" width="480px" :close-on-click-modal="false">
      <el-form ref="createForm" :model="createForm" label-width="80px">
        <el-form-item label="相册名称" required>
          <el-input v-model="createForm.name" placeholder="给相册取个名字吧" maxlength="30" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="记录下这个相册的故事" />
        </el-form-item>
        <el-form-item label="封面">
          <el-upload
            action=""
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleCoverChange"
            accept="image/*"
          >
            <div class="cover-upload-box">
              <img v-if="coverPreviewUrl" :src="coverPreviewUrl" class="cover-preview" />
              <i v-else class="el-icon-plus cover-upload-icon"></i>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="createAlbum" :disabled="!createForm.name.trim()">创建</el-button>
      </span>
    </el-dialog>

    <!-- Upload Photo Dialog -->
    <el-dialog title="添加照片" :visible.sync="showUploadDialog" width="440px" :close-on-click-modal="false">
      <el-form ref="uploadForm" :model="uploadForm" label-width="80px">
        <el-form-item label="选择照片" required>
          <el-upload
            action=""
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handlePhotoChange"
            accept="image/*"
            list-type="picture-card"
          >
            <img v-if="photoPreviewUrl" :src="photoPreviewUrl" class="photo-preview" />
            <i v-else class="el-icon-plus upload-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="照片说明">
          <el-input v-model="uploadForm.caption" placeholder="给照片写个说明" maxlength="50" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="uploadPhoto" :disabled="!photoFile">上传</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { albumAPI, fileAPI } from '@/api'

export default {
  name: 'AlbumList',
  data() {
    return {
      albums: [],
      currentAlbum: null,
      photos: [],
      showCreateDialog: false,
      showUploadDialog: false,
      creating: false,
      uploading: false,
      coverFile: null,
      coverPreviewUrl: '',
      photoFile: null,
      photoPreviewUrl: '',
      createForm: { name: '', description: '' },
      uploadForm: { caption: '' }
    }
  },
  created() {
    this.fetchAlbums()
  },
  methods: {
    async fetchAlbums() {
      try {
        const res = await albumAPI.list()
        this.albums = res.data || []
      } catch (e) {
        this.$message.error('加载相册失败')
      }
    },
    async openAlbum(album) {
      try {
        const res = await albumAPI.get(album.id)
        this.currentAlbum = res.data
        this.photos = this.normalizePhotos(res.data.photos || [])
      } catch (e) {
        this.$message.error('加载相册详情失败')
      }
    },
    handleCoverChange(file) {
      this.coverFile = file.raw
      this.coverPreviewUrl = URL.createObjectURL(file.raw)
    },
    handlePhotoChange(file) {
      this.photoFile = file.raw
      this.photoPreviewUrl = URL.createObjectURL(file.raw)
    },
    async createAlbum() {
      if (!this.createForm.name.trim()) return
      this.creating = true
      try {
        let coverUrl = ''
        if (this.coverFile) {
          const res = await fileAPI.upload(this.coverFile)
          coverUrl = res.data.url
        }
        await albumAPI.create({ ...this.createForm, coverUrl })
        this.$message.success('相册创建成功')
        this.showCreateDialog = false
        this.createForm = { name: '', description: '' }
        this.coverFile = null
        this.coverPreviewUrl = ''
        this.fetchAlbums()
      } catch (e) {
        this.$message.error('创建相册失败')
      } finally {
        this.creating = false
      }
    },
    async uploadPhoto() {
      if (!this.photoFile) return
      this.uploading = true
      try {
        const res = await fileAPI.upload(this.photoFile)
        await albumAPI.addPhoto(this.currentAlbum.id, res.data.url, this.uploadForm.caption)
        this.$message.success('照片上传成功')
        this.showUploadDialog = false
        this.uploadForm.caption = ''
        this.photoFile = null
        this.photoPreviewUrl = ''
        this.openAlbum(this.currentAlbum)
      } catch (e) {
        this.$message.error('上传失败')
      } finally {
        this.uploading = false
      }
    },
    confirmDeleteAlbum(album) {
      this.$confirm('确定删除这个相册吗？照片也将一并删除。', '确认删除', {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await albumAPI.delete(album.id)
          this.$message.success('已删除')
          this.fetchAlbums()
        } catch (e) {
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    },
    normalizePhotos(photos) {
      return photos.map((photo, index) => {
        if (typeof photo === 'string') {
          return { id: `${photo}-${index}`, url: photo, caption: '' }
        }
        return {
          id: photo.id || `${photo.url}-${index}`,
          url: photo.url,
          caption: photo.caption || ''
        }
      }).filter(photo => photo.url)
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const d = new Date(dateStr)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
  }
}
</script>

<style scoped lang="scss">
$primary: #FF6B9D;
$love: #FF4757;
$bg: #FFF5F7;
$border: #FEE0E6;

.album-page {
  padding: 24px;
  max-width: 1100px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
  h2 {
    font-size: 24px;
    margin: 0;
  }
}

// Grid
.album-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.album-card {
  background: #fff;
  border-radius: 16px;
  border: 1px solid $border;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 30px rgba(255, 107, 157, 0.15);
  }
}

.album-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .cover-placeholder {
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, #FF6B9D, #FFA07A);
    display: flex;
    align-items: center;
    justify-content: center;
    i {
      font-size: 48px;
      color: rgba(255,255,255,0.7);
    }
  }
  .photo-count-badge {
    position: absolute;
    bottom: 10px;
    right: 10px;
    background: rgba(0,0,0,0.55);
    color: #fff;
    font-size: 12px;
    padding: 3px 10px;
    border-radius: 10px;
  }
}

.album-info {
  padding: 16px;
  h3 {
    font-size: 16px;
    margin: 0 0 6px;
    color: #2C3E50;
  }
  .album-desc {
    font-size: 13px;
    color: #7F8C8D;
    margin: 0 0 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .album-date {
    font-size: 12px;
    color: #b0b0b0;
  }
  .album-actions {
    margin-top: 10px;
    text-align: right;
  }
}

// Detail
.album-detail {
  .detail-header {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 12px;
    h2 { margin: 0 16px 0 0; font-size: 22px; }
  }
  .detail-desc {
    color: #7F8C8D;
    margin-bottom: 20px;
  }
}

.photo-masonry {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.photo-item {
  background: #fff;
  border-radius: 12px;
  border: 1px solid $border;
  overflow: hidden;
  transition: transform 0.2s;
  &:hover { transform: translateY(-2px); }
  .photo-img {
    width: 100%;
    height: 200px;
    display: block;
  }
  .photo-caption {
    padding: 10px 12px;
    font-size: 13px;
    color: #555;
    margin: 0;
  }
}

// Empty
.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 0;
  color: #ccc;
  i { font-size: 64px; display: block; margin-bottom: 16px; }
  p { font-size: 15px; }
}

// Cover upload
.cover-upload-box {
  width: 120px;
  height: 120px;
  border: 2px dashed $border;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  &:hover { border-color: $primary; }
  .cover-preview { width: 100%; height: 100%; object-fit: cover; }
  .cover-upload-icon { font-size: 28px; color: #ccc; }
}

.photo-preview {
  width: 146px;
  height: 146px;
  object-fit: cover;
  border-radius: 6px;
}

.upload-icon {
  font-size: 28px;
  color: #ccc;
}
</style>
