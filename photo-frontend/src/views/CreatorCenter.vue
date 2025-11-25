<template>
  <div class="creator-center">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <div class="page-title">创作者中心</div>
        </div>
        <div class="header-center">
          <!-- 创作者中心不需要搜索框 -->
        </div>
        <div class="header-right">
          <div v-if="currentUser" class="user-info">
            <div class="user-trigger" @click.stop="toggleUserMenu">
              <img :src="getAvatarUrl(currentUser.avatar)" class="user-avatar" @error="handleAvatarError"/>
              <span class="username">{{ currentUser.nickName || `用户${currentUser.userId}` }}</span>
            </div>
            <span class="message-icon" @click.stop="openChat">
              <svg fill="none" height="20" viewBox="0 0 20 20" width="20" xmlns="http://www.w3.org/2000/svg">
                <path d="M2 5L10 10L18 5M2 5H18V15H2V5Z" stroke="currentColor" stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="1.5"/>
              </svg>
            </span>
            <div v-if="userMenuOpen" class="user-menu">
              <div class="user-menu-item" @click.stop="goProfile">个人主页</div>
              <div class="user-menu-item" @click.stop="handleLogout">退出登录</div>
            </div>
          </div>
        </div>
      </div>
    </header>

    <div class="main-content">
      <!-- 左侧边栏 -->
      <aside class="sidebar-left">
        <nav class="sidebar-nav">
          <a class="nav-item" href="#" @click.prevent="goHome">
            <span class="nav-icon icon-grid">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="9"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="9"/>
              </svg>
            </span>
            <span class="nav-text">首页</span>
          </a>
          <a class="nav-item active" href="#" @click.prevent>
            <span class="nav-icon icon-edit">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <path d="M11.5 2.5L13.5 4.5M12 2L3 11V13H5L14 4L12 2Z" stroke="currentColor" stroke-linecap="round"
                      stroke-linejoin="round" stroke-width="1.5"/>
              </svg>
            </span>
            <span class="nav-text">创作者中心</span>
          </a>
        </nav>
        <button class="publish-btn">
          <span class="publish-icon">+</span>
          <span>发布内容</span>
        </button>
      </aside>

      <!-- 中间内容区 -->
      <main class="content-main" @scroll="handleScroll">
        <div class="content-header">
          <h2>内容管理</h2>
        </div>

        <div class="tabs">
          <button :class="['tab-item', {active: activeTab === 'all'}]" @click="switchTab('all')">全部</button>
          <button :class="['tab-item', {active: activeTab === 'dynamic'}]" @click="switchTab('dynamic')">动态</button>
          <button :class="['tab-item', {active: activeTab === 'wanted'}]" @click="switchTab('wanted')">招募</button>
        </div>

        <div class="content-list">
          <div v-if="loading && pageNo === 1" class="loading-state">加载中...</div>
          <div v-else-if="list.length === 0" class="empty-state">暂无更多内容</div>
          <template v-else>
            <div v-for="item in list" :key="item.id" class="content-item">
              <div class="item-body">
                <div class="item-header">
                  <span class="item-type">{{ item.type === 'wanted' ? '招募' : '动态' }}</span>
                  <span class="item-time">{{ formatTime(item.createTime) }}</span>
                </div>
                <div class="item-title">{{ item.title || item.content }}</div>
                <div class="item-stats">
                  <span>浏览 {{ item.viewCount || 0 }}</span>
                  <span>点赞 {{ item.likeCount || 0 }}</span>
                  <span>评论 {{ item.commentCount || 0 }}</span>
                </div>
              </div>
              <img v-if="item.image" :src="getImageUrl(item.image)" class="item-thumb" @error="handleImageError"/>
            </div>
            <div v-if="loading" class="loading-state">加载中...</div>
            <div v-if="noMore" class="no-more-state">没有更多了</div>
          </template>
        </div>
      </main>
    </div>
  </div>
</template>

<script>
import {onMounted, onUnmounted, ref} from 'vue'
import {getPostList} from '../api/post'
import {findWantedListByParam} from '../api/wanted'
import {logout} from '../api/account'

export default {
  name: 'CreatorCenter',
  setup() {
    const currentUser = ref(null)
    const userMenuOpen = ref(false)
    try {
      const u = window.localStorage.getItem('tokenUserInfoDto')
      if (u) currentUser.value = JSON.parse(u)
    } catch (e) {
    }

    const activeTab = ref('all')
    const list = ref([])
    const loading = ref(false)
    const pageNo = ref(1)
    const noMore = ref(false)

    const getAvatarUrl = (path) => path ? `/web/file/getResource/${path}` : '/web/file/getResource/image/avatar/default.jpg'
    const getImageUrl = (path) => path ? `/web/file/getResource/${path}` : ''
    const handleAvatarError = (e) => e.target.src = '/web/file/getResource/image/avatar/default.jpg'
    const handleImageError = (e) => e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2UwZTBlMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE0IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+5Zu+54mH5pyq5Yqg6L29PC90ZXh0Pjwvc3ZnPg=='

    const formatTime = (t) => {
      if (!t) return ''
      return new Date(t).toLocaleString()
    }

    const toggleUserMenu = () => userMenuOpen.value = !userMenuOpen.value
    const closeUserMenu = () => userMenuOpen.value = false

    const goHome = () => window.location.href = '/'
    const goProfile = () => {
      if (currentUser.value) {
        window.location.href = `/?userId=${currentUser.value.userId}`
      }
    }
    const openChat = () => {
      try {
        const url = new URL(window.location.href)
        url.pathname = '/chat'
        url.search = ''
        window.location.href = url.toString()
      } catch (e) {
        window.location.href = '/chat'
      }
    }

    const handleLogout = async () => {
      try {
        const token = window.localStorage.getItem('token')
        if (token) await logout(token)
      } catch (e) {
      } finally {
        window.localStorage.removeItem('token')
        window.localStorage.removeItem('tokenUserInfoDto')
        window.location.href = '/'
      }
    }

    const switchTab = (tab) => {
      if (activeTab.value === tab) return
      activeTab.value = tab
      pageNo.value = 1
      list.value = []
      noMore.value = false
      loadData()
    }

    const loadData = async () => {
      if (loading.value || noMore.value) return
      loading.value = true
      try {
        const userId = currentUser.value ? currentUser.value.userId : null
        if (!userId) return

        let newItems = []
        const size = 10

        if (activeTab.value === 'dynamic') {
          const res = await getPostList({userId, pageNo: pageNo.value, pageSize: size})
          if (res && res.list) {
            newItems = res.list.map(p => ({
              id: 'p_' + p.postId,
              type: 'dynamic',
              title: p.title,
              content: p.content,
              image: p.imagePath && p.imagePath.length > 0 ? p.imagePath[0].imagePath : null,
              viewCount: p.viewCount,
              likeCount: p.likeCount,
              commentCount: p.commentCount,
              createTime: p.createTime
            }))
            if (res.pageNo >= res.pageTotal) noMore.value = true
          } else {
            noMore.value = true
          }
        } else if (activeTab.value === 'wanted') {
          const res = await findWantedListByParam({userId, pageNo: pageNo.value, pageSize: size})
          if (res && res.list) {
            newItems = res.list.map(w => ({
              id: 'w_' + w.wantedId,
              type: 'wanted',
              title: w.title,
              content: w.content,
              image: w.wantedImagesPath && w.wantedImagesPath.length > 0 ? w.wantedImagesPath[0].imagePath : null,
              viewCount: w.viewCount,
              likeCount: 0,
              commentCount: 0,
              createTime: w.createTime
            }))
            if (res.pageNo >= res.pageTotal) noMore.value = true
          } else {
            noMore.value = true
          }
        } else {
          // Load both and sort by time desc
          const [pRes, wRes] = await Promise.all([
            getPostList({userId, pageNo: pageNo.value, pageSize: size}),
            findWantedListByParam({userId, pageNo: pageNo.value, pageSize: size})
          ])

          let pItems = (pRes && pRes.list || []).map(p => ({
            id: 'p_' + p.postId,
            type: 'dynamic',
            title: p.title,
            content: p.content,
            image: p.imagePath && p.imagePath.length > 0 ? p.imagePath[0].imagePath : null,
            viewCount: p.viewCount,
            likeCount: p.likeCount,
            commentCount: p.commentCount,
            createTime: p.createTime,
            timestamp: new Date(p.createTime).getTime()
          }))

          let wItems = (wRes && wRes.list || []).map(w => ({
            id: 'w_' + w.wantedId,
            type: 'wanted',
            title: w.title,
            content: w.content,
            image: w.wantedImagesPath && w.wantedImagesPath.length > 0 ? w.wantedImagesPath[0].imagePath : null,
            viewCount: 0,
            likeCount: 0,
            commentCount: 0,
            createTime: w.createTime,
            timestamp: new Date(w.createTime).getTime()
          }))

          newItems = [...pItems, ...wItems].sort((a, b) => b.timestamp - a.timestamp)

          if ((!pRes || pRes.pageNo >= pRes.pageTotal) && (!wRes || wRes.pageNo >= wRes.pageTotal)) {
            noMore.value = true
          }
        }

        if (newItems.length) {
          list.value.push(...newItems)
          pageNo.value++
        } else {
          if (list.value.length > 0 && activeTab.value === 'all' && !noMore.value) {
            noMore.value = true
          }
        }

      } finally {
        loading.value = false
      }
    }

    const handleScroll = (e) => {
      const {scrollTop, clientHeight, scrollHeight} = e.target
      if (scrollTop + clientHeight >= scrollHeight - 50) {
        loadData()
      }
    }

    onMounted(() => {
      document.addEventListener('click', closeUserMenu)
      loadData()
    })
    onUnmounted(() => {
      document.removeEventListener('click', closeUserMenu)
    })

    return {
      currentUser,
      userMenuOpen,
      toggleUserMenu,
      activeTab,
      list,
      loading,
      noMore,
      getAvatarUrl,
      getImageUrl,
      handleAvatarError,
      handleImageError,
      formatTime,
      goHome,
      goProfile,
      openChat,
      handleLogout,
      switchTab,
      handleScroll
    }
  }
}
</script>

<style scoped>
.creator-center {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* Header Styles - Consistent with Home.vue */
.header {
  background-color: #fff;
  border-bottom: 1px solid #e0e0e0;
  padding: 12px 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  width: 200px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.header-center {
  flex: 1;
  /* No search box */
}

.header-right {
  width: 200px;
  display: flex;
  justify-content: flex-end;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  position: relative;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #e0e0e0;
  flex-shrink: 0;
}

.username {
  font-size: 14px;
  color: #333;
}

.message-icon {
  cursor: pointer;
  color: #333;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  transition: background-color .15s ease;
}

.message-icon:hover {
  background-color: #f5f5f5;
}

.user-menu {
  position: absolute;
  right: 0;
  top: 110%;
  width: 140px;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.08);
  padding: 8px 0;
  z-index: 101;
}

.user-menu-item {
  padding: 10px 12px;
  text-align: center;
  color: #111;
  cursor: pointer;
}

.user-menu-item:hover {
  background: #f7f7f7;
}

/* Main Content - Consistent with Home.vue */
.main-content {
  max-width: 1200px;
  margin: 20px auto;
  display: flex;
  gap: 20px;
  padding: 0 20px;
}

.sidebar-left {
  width: 200px;
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  height: fit-content;
  position: sticky;
  top: 80px;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  color: #333;
  text-decoration: none;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.nav-item:hover {
  background-color: #f5f5f5;
}

.nav-item.active {
  background-color: #f7f7f7;
}

.nav-item.active .nav-text {
  color: #111;
  font-weight: 600;
}

.nav-item.active .nav-icon {
  color: #333;
}

.nav-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  color: #666;
  flex-shrink: 0;
}

.nav-text {
  font-size: 14px;
}

.publish-btn {
  width: 100%;
  padding: 12px;
  background-color: #333;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background-color 0.2s;
}

.publish-btn:hover {
  background-color: #555;
}

.publish-icon {
  font-size: 18px;
  font-weight: bold;
}

/* Content Main */
.content-main {
  flex: 1;
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  max-height: calc(100vh - 120px);
  overflow-y: auto;
  overflow-x: hidden;
}

.content-header h2 {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #333;
}

.tabs {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  border-bottom: 1px solid #e0e0e0;
  padding-bottom: 12px;
  align-items: center;
}

.tab-item {
  padding: 8px 16px;
  background: none;
  border: none;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
}

.tab-item:hover {
  color: #333;
}

.tab-item.active {
  color: #333;
  font-weight: bold;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -13px;
  left: 0;
  right: 0;
  height: 2px;
  background-color: #333;
}

.content-list {
  display: flex;
  flex-direction: column;
}

.content-item {
  display: flex;
  justify-content: space-between;
  padding: 20px 0;
  border-bottom: 1px solid #f5f5f5;
}

.item-body {
  flex: 1;
  padding-right: 20px;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.item-type {
  background: #f5f5f5;
  color: #666;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.item-time {
  color: #999;
  font-size: 12px;
}

.item-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 10px;
  font-weight: 500;
}

.item-stats {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 12px;
}

.item-thumb {
  width: 120px;
  height: 80px;
  border-radius: 4px;
  object-fit: cover;
  background: #f5f5f5;
}

.loading-state, .no-more-state, .empty-state {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}
</style>
