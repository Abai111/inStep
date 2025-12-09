<template>
  <div class="search-result-container">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <div class="logo-section" @click="goHome">
            <img alt="logo" class="logo-icon" src="../static/icon/camera_icon_151980.svg">
            <span class="platform-name">合拍</span>
          </div>
        </div>
        <div class="header-center">
          <div class="search-box">
            <input 
              v-model="searchKeyword"
              class="search-input" 
              placeholder="搜索内容" 
              type="text"
              @keyup.enter="handleSearch"
            />
            <span class="search-icon" @click="handleSearch">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <circle cx="7" cy="7" r="5" stroke="currentColor" stroke-width="1.5"/>
                <path d="M11 11L14 14" stroke="currentColor" stroke-linecap="round" stroke-width="1.5"/>
              </svg>
            </span>
          </div>
        </div>
        <div class="header-right">
          <button class="back-btn" @click="goBack">返回</button>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧边栏 -->
      <aside class="sidebar-left">
        <nav class="sidebar-nav">
          <a class="nav-item" href="/" @click.prevent="goHome">
            <span class="nav-icon">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="9"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="9"/>
              </svg>
            </span>
            <span class="nav-text">返回首页</span>
          </a>
        </nav>
      </aside>

      <!-- 中间内容区 -->
      <main class="content-main">
        <!-- 搜索结果标题 -->
        <div class="result-header">
          <h2 class="result-title">搜索结果：{{ keyword }}</h2>
          <span class="result-count">共找到 {{ totalCount }} 条结果</span>
        </div>

        <!-- 标签切换 -->
        <div class="tabs">
          <button
            :class="['tab-item', { active: activeTab === 'posts' }]"
            @click="switchTab('posts')"
          >
            动态 <span class="count">({{ postCount }})</span>
          </button>
          <button
            :class="['tab-item', { active: activeTab === 'wanted' }]"
            @click="switchTab('wanted')"
          >
            招募 <span class="count">({{ wantedCount }})</span>
          </button>
          <button
            :class="['tab-item', { active: activeTab === 'users' }]"
            @click="switchTab('users')"
          >
            用户 <span class="count">({{ userCount }})</span>
          </button>
        </div>

        <!-- 动态列表 -->
        <div v-if="activeTab === 'posts'" class="result-list">
          <div v-if="postList.length === 0 && !loading" class="empty-state">
            <p>暂无相关动态</p>
          </div>
          <div
            v-for="post in postList"
            :key="post.postId"
            class="post-card"
            @click="openPostDetail(post.postId)"
          >
            <div class="post-header">
              <img
                :src="getAvatarUrl(post.avatar)"
                class="post-avatar"
                @error="handleAvatarError"
              />
              <span class="post-author">{{ post.nickName || `用户${post.userId}` }}</span>
            </div>
            <h3 class="post-title">{{ post.title }}</h3>
            <p class="post-content">{{ post.content }}</p>
            <div class="post-footer">
              <div class="post-tags">
                <span v-for="tag in getTags(post.tags)" :key="tag" class="tag">
                  {{ tag }}
                </span>
              </div>
              <div class="post-stats">
                <span class="stat-item">
                  <span class="stat-icon">👍</span>
                  <span>{{ post.likeCount || 0 }}</span>
                </span>
                <span class="stat-item">
                  <span class="stat-icon">💬</span>
                  <span>{{ post.commentCount || 0 }}</span>
                </span>
              </div>
            </div>
          </div>
        </div>

        <!-- 招募列表 -->
        <div v-if="activeTab === 'wanted'" class="result-list">
          <div v-if="wantedList.length === 0 && !loading" class="empty-state">
            <p>暂无相关招募</p>
          </div>
          <div class="wanted-grid">
            <div
              v-for="item in wantedList"
              :key="item.wantedId"
              class="wanted-card"
              @click="openWantedDetail(item.wantedId)"
            >
              <div class="wanted-body">
                <div :class="['wanted-need-type', item.needType === 0 ? 'need-model' : 'need-photo']">
                  {{ item.needType === 0 ? '正在招募模特' : '正在招募摄影' }}
                </div>
                <div class="wanted-category">{{ item.categoryName }}</div>
                <div class="wanted-title">{{ item.title || item.content }}</div>
                <div v-if="item.wantedType === 1" class="wanted-money">¥{{ item.money }}</div>
              </div>
              <div class="wanted-user">
                <img :src="getAvatarUrl(item.avatar)" class="wanted-avatar" @error="handleAvatarError"/>
                <span class="wanted-nick">{{ item.nickName }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 用户列表 -->
        <div v-if="activeTab === 'users'" class="result-list">
          <div v-if="userList.length === 0 && !loading" class="empty-state">
            <p>暂无相关用户</p>
          </div>
          <div
            v-for="user in userList"
            :key="user.userId"
            class="user-card"
            @click="openUserProfile(user.userId)"
          >
            <img :src="getAvatarUrl(user.avatar)" class="user-avatar" @error="handleAvatarError"/>
            <div class="user-info">
              <div class="user-name">{{ user.nickName || `用户${user.userId}` }}</div>
              <div class="user-intro">{{ user.personIntroduction || '这个人很懒，什么都没写' }}</div>
            </div>
            <button class="follow-btn">关注</button>
          </div>
        </div>

        <div v-if="loading" class="loading">加载中...</div>
        <div v-if="noMore && !loading" class="no-more">没有更多了</div>
      </main>

      <!-- 右侧边栏 -->
      <aside class="sidebar-right">
        <div class="category-section">
          <h3 class="category-title">分类</h3>
          <ul class="category-list">
            <li
              v-for="category in categoryList"
              :key="category.categoryId"
              class="category-item"
            >
              <div class="category-info">
                <div class="category-image">
                  <img v-if="category.imagePath" :src="getImageSrc(category.imagePath)" alt="分类图片"
                       @error="$event.target.style.display='none'">
                  <div v-else class="category-placeholder">{{ category.name.charAt(0) }}</div>
                </div>
                <span class="category-name">{{ category.name }}</span>
              </div>
            </li>
          </ul>
        </div>
      </aside>
    </div>

    <!-- Toast 提示 -->
    <transition name="fade">
      <div v-if="toast.visible" class="toast-mask">
        <div class="toast-box">{{ toast.message }}</div>
      </div>
    </transition>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { searchPosts, searchWanted, searchUsers } from '../api/search'
import { getCategoryList } from '../api/category'

export default {
  name: 'SearchResult',
  setup() {
    const keyword = ref('')
    const searchKeyword = ref('')
    const activeTab = ref('posts')
    const loading = ref(false)
    const noMore = ref(false)
    const pageNo = ref(1)
    const pageSize = ref(20)

    const postList = ref([])
    const wantedList = ref([])
    const userList = ref([])

    const postCount = ref(0)
    const wantedCount = ref(0)
    const userCount = ref(0)
    const totalCount = ref(0)
    const categoryList = ref([])

    const toast = reactive({ visible: false, message: '' })
    let toastTimer = null

    const showToast = (msg, duration = 2000) => {
      toast.message = msg
      toast.visible = true
      if (toastTimer) clearTimeout(toastTimer)
      toastTimer = setTimeout(() => {
        toast.visible = false
        toast.message = ''
      }, duration)
    }

    const getAvatarUrl = (avatar) => {
      if (!avatar) {
        return '/web/file/getResource/image/avatar/default.jpg'
      }
      return `/web/file/getResource/${avatar}`
    }

    const handleAvatarError = (e) => {
      e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMzIiIGhlaWdodD0iMzIiIHZpZXdCb3g9IjAgMCAzMiAzMiIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48Y2lyY2xlIGN4PSIxNiIgY3k9IjE2IiByPSIxNiIgZmlsbD0iI2UwZTBlMCIvPjxwYXRoIGQ9Ik0xNiAxMEMxOC4yMDkxIDEwIDIwIDguMjA5MTQgMjAgNkMyMCAzLjc5MDg2IDE4LjIwOTEgMiAxNiAyQzEzLjc5MDkgMiAxMiAzLjc5MDg2IDEyIDZDMTIgOC4yMDkxNCAxMy43OTA5IDEwIDE2IDEwWk0xNiAxMkMxMi42ODYzIDEyIDEwIDE0LjY4NjMgMTAgMThWMjBIMjJWMThDMjIgMTQuNjg2MyAxOS4zMTM3IDEyIDE2IDEyWiIgZmlsbD0iIzk5OTk5OSIvPjwvc3ZnPg=='
    }

    const getTags = (tags) => {
      if (!tags) return []
      return tags.split('，').filter(tag => tag.trim())
    }

    const loadSearchResults = async (reset = false) => {
      if (loading.value || noMore.value) return
      if (!keyword.value) return

      loading.value = true
      try {
        const currentPageNo = reset ? 1 : pageNo.value
        let res

        if (activeTab.value === 'posts') {
          res = await searchPosts(keyword.value, currentPageNo, pageSize.value)
          if (res && res.list) {
            if (reset) {
              postList.value = res.list
              postCount.value = res.total || res.list.length
            } else {
              postList.value.push(...res.list)
            }
          }
        } else if (activeTab.value === 'wanted') {
          res = await searchWanted(keyword.value, currentPageNo, pageSize.value)
          if (res && res.list) {
            if (reset) {
              wantedList.value = res.list
              wantedCount.value = res.total || res.list.length
            } else {
              wantedList.value.push(...res.list)
            }
          }
        } else if (activeTab.value === 'users') {
          res = await searchUsers(keyword.value, currentPageNo, pageSize.value)
          if (res && res.list) {
            if (reset) {
              userList.value = res.list
              userCount.value = res.total || res.list.length
            } else {
              userList.value.push(...res.list)
            }
          }
        }

        if (res && res.list) {
          if (res.list.length < pageSize.value) {
            noMore.value = true
          }
          if (!reset) {
            pageNo.value++
          }
        } else {
          noMore.value = true
        }

        totalCount.value = postCount.value + wantedCount.value + userCount.value
      } catch (error) {
        console.error('搜索失败:', error)
        showToast('搜索失败，请重试')
      } finally {
        loading.value = false
      }
    }

    const switchTab = (tab) => {
      if (activeTab.value === tab) return
      activeTab.value = tab
      pageNo.value = 1
      noMore.value = false
      loadSearchResults(true)
    }

    const handleSearch = () => {
      if (!searchKeyword.value || !searchKeyword.value.trim()) {
        showToast('请输入搜索关键词')
        return
      }
      keyword.value = searchKeyword.value.trim()
      pageNo.value = 1
      noMore.value = false
      postList.value = []
      wantedList.value = []
      userList.value = []
      loadSearchResults(true)
    }

    const openPostDetail = (postId) => {
      window.location.href = `/?postId=${postId}`
    }

    const openWantedDetail = (wantedId) => {
      window.open(`/?wantedId=${wantedId}`, '_blank')
    }

    const openUserProfile = (userId) => {
      window.location.href = `/?userId=${userId}`
    }

    const goHome = () => {
      window.location.href = '/'
    }

    const goBack = () => {
      window.history.back()
    }

    const getImageSrc = (path) => {
      if (!path) return ''
      return `/web/file/getResource/${path}`
    }

    const loadCategoryList = async () => {
      try {
        const res = await getCategoryList()
        if (res && res.list) {
          categoryList.value = res.list
        }
      } catch (error) {
        console.error('加载分类失败:', error)
      }
    }

    onMounted(() => {
      loadCategoryList()
      try {
        const params = new URLSearchParams(window.location.search)
        const keywordParam = params.get('keyword')
        if (keywordParam) {
          keyword.value = keywordParam
          searchKeyword.value = keywordParam
          loadSearchResults(true)
        }
      } catch (e) {
        console.error('获取搜索参数失败:', e)
      }
    })

    return {
      keyword,
      searchKeyword,
      activeTab,
      loading,
      noMore,
      postList,
      wantedList,
      userList,
      postCount,
      wantedCount,
      userCount,
      totalCount,
      toast,
      switchTab,
      handleSearch,
      openPostDetail,
      openWantedDetail,
      openUserProfile,
      goHome,
      goBack,
      getAvatarUrl,
      handleAvatarError,
      getTags,
      categoryList,
      getImageSrc
    }
  }
}
</script>

<style scoped>
.search-result-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e0e0e0;
  padding: 13px 0;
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
  gap: 20px;
}

.header-left {
  flex-shrink: 0;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.logo-icon {
  width: 42px;
  height: 42px;
  filter: brightness(0) saturate(100%) invert(7%) sepia(7%) saturate(1843%) hue-rotate(169deg) brightness(97%) contrast(93%);
}

.platform-name {
  font-size: 26px;
  font-weight: 700;
  color: #14191e;
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
  max-width: 600px;
}

.search-box {
  position: relative;
  width: 100%;
}

.search-input {
  width: 100%;
  padding: 9px 44px 9px 18px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 15px;
  outline: none;
  background-color: #fafbfc;
}

.search-input::placeholder {
  color: #c9ced2;
}

.search-input:focus {
  border-color: #333;
}

.search-icon {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-right {
  flex-shrink: 0;
}

.back-btn {
  padding: 7px 15px;
  background: #fff;
  color: #333;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  background: #f5f5f5;
}

.main-content {
  max-width: 1440px;
  margin: 20px auto;
  display: flex;
  gap: 20px;
  padding: 0 20px;
}

.sidebar-left {
  width: 240px;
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
  cursor: pointer;
}

.nav-item:hover {
  background-color: #f5f5f5;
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

.nav-icon svg {
  width: 16px;
  height: 16px;
}

.nav-text {
  font-size: 14px;
}

.content-main {
  flex: 1;
  background-color: #fff;
  border-radius: 8px;
  padding: 24px;
  max-height: calc(100vh - 120px);
  overflow-y: auto;
  overflow-x: hidden;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.content-main::-webkit-scrollbar {
  display: none;
}

.sidebar-right {
  width: 336px;
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  height: fit-content;
  position: sticky;
  top: 80px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e0e0e0;
}

.result-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.result-count {
  font-size: 14px;
  color: #666;
}

.tabs {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
  border-bottom: 1px solid #e0e0e0;
  padding-bottom: 12px;
}

.tab-item {
  padding: 8px 16px;
  background: none;
  border: none;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
  transition: color 0.2s;
}

.tab-item:hover {
  color: #333;
}

.tab-item.active {
  color: #333;
  font-weight: 600;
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

.tab-item .count {
  font-size: 14px;
  color: #999;
  margin-left: 4px;
}

.result-list {
  min-height: 400px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 16px;
}

.post-card {
  padding: 20px;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
}

.post-card:hover {
  background: #fafafa;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.post-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #e0e0e0;
  object-fit: cover;
}

.post-author {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.post-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.post-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  padding: 4px 8px;
  background-color: #f0f0f0;
  color: #666;
  border-radius: 4px;
  font-size: 12px;
}

.post-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #666;
}

.stat-icon {
  font-size: 16px;
}

.wanted-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.wanted-card {
  background: #fafafa;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s;
}

.wanted-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.wanted-body {
  padding: 16px;
}

.wanted-need-type {
  font-size: 12px;
  font-weight: 500;
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
  margin-bottom: 8px;
}

.wanted-need-type.need-model {
  color: #eb2f96;
  background: #fff0f6;
}

.wanted-need-type.need-photo {
  color: #1890ff;
  background: #e6f4ff;
}

.wanted-category {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.wanted-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.wanted-money {
  color: #fa541c;
  font-weight: 600;
  font-size: 16px;
}

.wanted-user {
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-top: 1px solid #e0e0e0;
}

.wanted-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #e0e0e0;
}

.wanted-nick {
  font-size: 13px;
  color: #666;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.user-card:hover {
  background: #fafafa;
}

.user-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: #e0e0e0;
  object-fit: cover;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.user-intro {
  font-size: 14px;
  color: #666;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.follow-btn {
  padding: 6px 20px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.follow-btn:hover {
  opacity: 0.85;
}

.loading, .no-more {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

.toast-mask {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 3000;
  pointer-events: none;
}

.toast-box {
  padding: 12px 24px;
  background: rgba(0, 0, 0, 0.75);
  color: #fff;
  border-radius: 8px;
  font-size: 14px;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

.category-section {
  margin-bottom: 20px;
}

.category-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
}

.category-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.category-item:last-child {
  border-bottom: none;
}

.category-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.category-image {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
}

.category-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  color: #0284c7;
  font-size: 16px;
  font-weight: bold;
}

.category-name {
  font-size: 14px;
  color: #333;
}
</style>
