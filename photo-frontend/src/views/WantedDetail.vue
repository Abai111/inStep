<template>
  <div class="wanted-detail">
    <header class="wd-header">
      <img :src="getAvatarUrl(detail && detail.avatar)" class="wd-avatar" @click="goProfile"
           @error="handleAvatarError"/>
      <div class="wd-user">
        <div class="wd-name" @click="goProfile">{{ (detail && detail.nickName) || '' }}</div>
        <div class="wd-tags">
          <span v-if="detail && detail.needType === 0" class="wd-tag">TA是摄影师</span>
          <span v-else class="wd-tag">TA是模特</span>
        </div>
      </div>
    </header>

    <section class="wd-body">
      <div class="wd-card">
        <aside v-if="images.length" class="wd-thumbs">
          <div
              v-for="(img, idx) in images"
              :key="img.imageId || idx"
              :class="['wd-thumb', { active: currentIndex === idx }]"
              @click="currentIndex = idx"
          >
            <img :src="getImageUrl(img.imagePath)" @error="handleImageError"/>
          </div>
        </aside>

        <div v-if="images.length" class="wd-gallery">
          <button class="nav prev" @click="prev">‹</button>
          <img :src="getImageUrl(images[currentIndex].imagePath)" class="wd-main" @error="handleImageError"/>
          <button class="nav next" @click="next">›</button>
        </div>
        <div v-else class="wd-gallery">
          <div class="wd-empty">暂无图片</div>
        </div>

        <aside class="wd-info">
          <div class="wd-price">
            <template v-if="detail && detail.wantedType === 1">¥{{ detail.money }}</template>
            <template v-else>互勉</template>
          </div>
          <div class="wd-title">{{ (detail && detail.title) || '' }}</div>
          <div class="wd-content">{{ (detail && detail.content) || '' }}</div>
          <button class="wd-chat" @click="openChat">聊一聊</button>
        </aside>
      </div>
    </section>
  </div>
</template>

<script>
import {onMounted, ref} from 'vue'
import {findWantedInfoByWantedId} from '../api/wanted'

export default {
  name: 'WantedDetail',
  props: {
    wantedId: {type: Number, required: true}
  },
  setup(props) {
    const detail = ref(null)
    const images = ref([])
    const currentIndex = ref(0)

    const getImageUrl = (path) => (path ? `/web/file/getResource/${path}` : '')
    const getAvatarUrl = (avatar) => avatar ? `/web/file/getResource/${avatar}` : '/web/file/getResource/image/avatar/default.jpg'
    const handleAvatarError = (e) => {
      e.target.src = '/web/file/getResource/image/avatar/default.jpg'
    }
    const handleImageError = (e) => {
      e.target.src = ''
    }

    const loadDetail = async () => {
      const res = await findWantedInfoByWantedId(props.wantedId)
      if (res) {
        detail.value = res
        images.value = Array.isArray(res.wantedImagesPath) ? res.wantedImagesPath : []
        currentIndex.value = 0
      }
    }

    const goProfile = () => {
      if (!detail.value || !detail.value.userId) return
      const userId = detail.value.userId
      try {
        const url = new URL(window.location.origin + '/')
        url.searchParams.set('userId', String(userId))
        window.location.href = url.toString()
      } catch (e) {
        window.location.href = `/?userId=${userId}`
      }
    }

    const prev = () => {
      if (!images.value.length) return
      currentIndex.value = (currentIndex.value - 1 + images.value.length) % images.value.length
    }
    const next = () => {
      if (!images.value.length) return
      currentIndex.value = (currentIndex.value + 1) % images.value.length
    }

    const openChat = () => {
      if (!detail.value) return
      try {
        const params = new URLSearchParams()
        params.set('chatWith', detail.value.userId)
        if (detail.value.nickName) params.set('chatNick', detail.value.nickName)
        if (detail.value.avatar) params.set('chatAvatar', detail.value.avatar)
        params.set('wantedInfoId', props.wantedId)
        window.location.href = `${window.location.pathname}?${params.toString()}`
      } catch (e) {
        window.location.href = `${window.location.pathname}?chatWith=${detail.value.userId}&wantedInfoId=${props.wantedId}`
      }
    }

    onMounted(loadDetail)

    return {
      detail,
      images,
      currentIndex,
      getImageUrl,
      getAvatarUrl,
      handleAvatarError,
      handleImageError,
      prev,
      next,
      openChat,
      goProfile
    }
  }
}
</script>

<style scoped>
.wanted-detail {
  max-width: 1440px;
  margin: 0 auto;
  padding: 20px;
  background: #f5f5f5;
  min-height: 100vh;
}

.wd-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
}

.wd-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #e0e0e0;
  object-fit: cover;
}

.wd-user {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.wd-name {
  font-size: 16px;
  color: #333;
  font-weight: 600;
  cursor: pointer;
}

.wd-tags {
  display: flex;
  gap: 8px;
}

.wd-tag {
  font-size: 12px;
  padding: 2px 8px;
  background: #f7f7f7;
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  color: #666;
}

.wd-body {
  padding-top: 16px;
}

.wd-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  padding: 12px;
  display: grid;
  grid-template-columns: 120px 794px 360px;
  gap: 16px;
}

.wd-thumbs {
  display: flex;
  flex-direction: column;
  gap: 8px;
  overflow-y: auto;
}

.wd-thumb {
  border: none;
  border-radius: 6px;
  padding: 4px;
  cursor: pointer;
  background: #fff;
}

.wd-thumb.active {
  border: 2px solid #000;
  outline: none;
}

.wd-thumb img {
  width: 100%;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.wd-gallery {
  position: relative;
  background: #f0f0f0;
  border: none;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  aspect-ratio: 794 / 635;
}

.wd-main {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #e0e0e0;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333;
}

.nav.prev {
  left: 12px;
}

.nav.next {
  right: 12px;
}

.wd-info {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.wd-price {
  font-size: 20px;
  color: #fa541c;
  font-weight: 700;
}

.wd-title {
  font-size: 18px;
  color: #333;
  font-weight: 600;
}

.wd-content {
  font-size: 14px;
  color: #666;
  line-height: 1.7;
  white-space: pre-wrap;
}

.wd-chat {
  margin-top: 8px;
  height: 36px;
  padding: 0 16px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

@media (max-width: 1200px) {
  .wd-card {
    grid-template-columns: 100px 1fr;
  }

  .wd-info {
    grid-column: span 2;
  }
}
</style>
