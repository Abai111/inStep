<template>
  <div class="creator-center">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <div class="logo-section">
            <img alt="logo" class="logo-icon" src="../static/icon/camera_icon_151980.svg">
            <span class="platform-name">合拍</span>
            <span class="divider">|</span>
            <span class="page-title">创作者中心</span>
          </div>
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
            <span class="nav-text">内容管理</span>
          </a>
        </nav>
        <button class="publish-btn" @click="goPublish">
          <span class="publish-icon">+</span>
          <span>发布内容</span>
        </button>

        <!-- 今日待办 -->
        <div v-if="currentUser" class="todo-panel">
          <div class="todo-header">
            <span class="todo-title">📋 今日待办</span>
            <span v-if="pendingOrders.length > 0" class="todo-count">{{ pendingOrders.length }}</span>
          </div>
          <div class="todo-list">
            <div v-if="pendingOrders.length === 0" class="todo-empty">暂无待办订单</div>
            <div
                v-for="order in pendingOrders.slice(0, 5)"
                :key="order.orderId"
                class="todo-item"
                @click="goToOrderDetail(order.orderId)"
            >
              <div class="todo-item-header">
                <span :class="['todo-status', 'status-' + order.orderStatus]">
                  {{ getOrderStatusText(order.orderStatus) }}
                </span>
                <span class="todo-time">{{ formatTodoTime(order.createTime) }}</span>
              </div>
              <div class="todo-item-title">{{ order.wantedTitle || '约拍服务' }}</div>
              <div class="todo-item-role">{{ getOrderRole(order) }}</div>
            </div>
            <div v-if="pendingOrders.length > 5" class="todo-more" @click="goToMyOrders">
              查看更多 ({{ pendingOrders.length - 5 }}+)
            </div>
          </div>
        </div>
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
              <img :src="getItemImage(item)" class="item-thumb" @error="(e) => handleItemImageError(e, item.type)"/>
              <div class="item-body">
                <div class="item-title">{{ item.title || item.content }}</div>
                <div class="item-meta">
                  <span class="item-type">{{ item.type === 'wanted' ? '招募' : '动态' }}</span>
                  <span class="item-time">{{ formatTime(item.createTime) }}</span>
                </div>
                <div class="item-stats">
                  <span class="stat-item">
                    <img alt="like" class="stat-icon" src="../static/icon/like.svg"/>
                    {{ item.likeCount || 0 }}
                  </span>
                  <span class="stat-item">
                    <img alt="comment" class="stat-icon" src="../static/icon/comment.svg"/>
                    {{ item.commentCount || 0 }}
                  </span>
                </div>
              </div>
              <div class="item-actions">
                <button class="action-btn edit-btn" @click.stop="goEdit(item)">编辑内容</button>
                <button class="action-btn delete-btn" @click.stop="handleDelete(item)">删除</button>
              </div>
            </div>
            <div v-if="loading" class="loading-state">加载中...</div>
            <div v-if="noMore" class="no-more-state">没有更多了</div>
          </template>
        </div>
      </main>
    </div>
    <!-- 删除确认弹窗 -->
    <transition name="fade">
      <div v-if="confirmModal.visible" class="modal-mask" @click.self="cancelDelete">
        <div class="confirm-modal">
          <div class="confirm-body">
            <div class="confirm-message">{{ confirmModal.message }}</div>
          </div>
          <div class="confirm-actions">
            <button class="confirm-btn cancel-btn" @click="cancelDelete">取消</button>
            <button class="confirm-btn ok-btn" @click="confirmDelete">确定</button>
          </div>
        </div>
      </div>
    </transition>

    <!-- Toast 提示 -->
    <transition name="fade">
      <div v-if="toast.visible" class="toast-mask">
        <div class="toast-box">{{ toast.message }}</div>
      </div>
    </transition>
  </div>
</template>

<script>
import {onMounted, onUnmounted, reactive, ref} from 'vue'
import {deletePost} from '../api/post'
import {deleteWanted} from '../api/wanted'
import {logout} from '../api/account'
import {loadUserContentList} from '../api/userCenter'
import {getPendingOrders} from '../api/order'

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

    // 待办订单
    const pendingOrders = ref([])

    // Toast 提示
    const toast = reactive({visible: false, message: ''})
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

    // 删除确认弹窗
    const confirmModal = reactive({visible: false, message: '', item: null})
    const showConfirm = (message, item) => {
      confirmModal.message = message
      confirmModal.item = item
      confirmModal.visible = true
    }
    const cancelDelete = () => {
      confirmModal.visible = false
      confirmModal.item = null
    }

    const getAvatarUrl = (path) => path ? `/web/file/getResource/${path}` : '/web/file/getResource/image/avatar/default.jpg'
    const getImageUrl = (path) => path ? `/web/file/getResource/${path}` : ''
    const getItemImage = (item) => {
      if (item.image) return `/web/file/getResource/${item.image}`
      // 使用默认图片
      return item.type === 'wanted'
          ? '/web/file/getResource/image/wanted/default.jpg'
          : '/web/file/getResource/image/post/default.jpg'
    }
    const handleItemImageError = (e, type) => {
      e.target.src = type === 'wanted'
          ? '/web/file/getResource/image/wanted/default.jpg'
          : '/web/file/getResource/image/post/default.jpg'
    }
    const handleAvatarError = (e) => e.target.src = '/web/file/getResource/image/avatar/default.jpg'
    const handleImageError = (e) => e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2UwZTBlMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE0IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+5Zu+54mH5pyq5Yqg6L29PC90ZXh0Pjwvc3ZnPg=='

    const formatTime = (t) => {
      if (!t) return ''
      const date = new Date(t)
      const now = new Date()
      const diff = now - date
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)

      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`

      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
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

        const size = 10
        // 映射前端 tab 到后端 type 参数
        const typeMap = {all: 'all', dynamic: 'dynamic', wanted: 'wanted'}
        const type = typeMap[activeTab.value] || 'all'

        const res = await loadUserContentList({
          userId,
          type,
          pageNo: pageNo.value,
          pageSize: size
        })

        if (res && res.list && res.list.length > 0) {
          const newItems = res.list.map(item => ({
            id: item.type === 'wanted' ? 'w_' + item.id : 'p_' + item.id,
            type: item.type,
            title: item.title,
            content: item.content,
            image: item.image,
            viewCount: item.viewCount || 0,
            likeCount: item.likeCount || 0,
            commentCount: item.commentCount || 0,
            createTime: item.createTime
          }))
          list.value.push(...newItems)
          pageNo.value++

          // 检查是否还有更多
          if (res.pageNo >= res.pageTotal) {
            noMore.value = true
          }
        } else {
          noMore.value = true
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

    // 发布内容 - 新开标签页
    const goPublish = () => {
      window.open('/publish', '_blank')
    }

    // 编辑内容 - 新开标签页
    const goEdit = (item) => {
      const type = item.type === 'wanted' ? 'wanted' : 'post'
      const id = item.type === 'wanted' ? item.id.replace('w_', '') : item.id.replace('p_', '')
      window.open(`/publish?type=${type}&id=${id}`, '_blank')
    }

    // 删除内容 - 显示确认弹窗
    const handleDelete = (item) => {
      showConfirm('确定要删除这条内容吗？', item)
    }

    // 确认删除
    const confirmDelete = async () => {
      const item = confirmModal.item
      if (!item) return
      confirmModal.visible = false

      try {
        if (item.type === 'wanted') {
          const id = item.id.replace('w_', '')
          await deleteWanted(id)
        } else {
          const id = item.id.replace('p_', '')
          await deletePost(id)
        }
        // 从列表中移除
        const index = list.value.findIndex(i => i.id === item.id)
        if (index > -1) {
          list.value.splice(index, 1)
        }
        showToast('删除成功')
      } catch (e) {
        console.error('删除失败', e)
        showToast('删除失败，请重试')
      } finally {
        confirmModal.item = null
      }
    }

    // 加载待办订单
    const loadPendingOrders = async () => {
      if (!currentUser.value) return
      try {
        const res = await getPendingOrders()
        if (res && Array.isArray(res)) {
          pendingOrders.value = res
        } else {
          pendingOrders.value = []
        }
      } catch (e) {
        console.error('加载待办订单失败:', e)
        pendingOrders.value = []
      }
    }

    // 订单状态文本
    const getOrderStatusText = (status) => {
      const statusMap = {
        0: '待付款',
        1: '待拍摄',
        2: '已拍摄',
        3: '已完成',
        4: '已取消'
      }
      return statusMap[status] || '未知'
    }

    // 判断订单中的角色
    const getOrderRole = (order) => {
      if (!order || !currentUser.value) return ''
      const userId = currentUser.value.userId

      if (order.needType === 0) {
        return order.postId === userId ? '摄影师' : '模特'
      } else if (order.needType === 1) {
        return order.postId === userId ? '模特' : '摄影师'
      }

      return order.postId === userId ? '摄影师' : '模特'
    }

    // 格式化待办时间
    const formatTodoTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      const hours = Math.floor(diff / (1000 * 60 * 60))
      const days = Math.floor(hours / 24)

      if (days > 0) return `${days}天前`
      if (hours > 0) return `${hours}小时前`
      const minutes = Math.floor(diff / (1000 * 60))
      if (minutes > 0) return `${minutes}分钟前`
      return '刚刚'
    }

    // 跳转到订单详情
    const goToOrderDetail = (orderId) => {
      window.location.href = `/orderDetail?orderId=${orderId}`
    }

    // 跳转到我的订单
    const goToMyOrders = () => {
      if (currentUser.value) {
        window.location.href = `/?userId=${currentUser.value.userId}`
      }
    }

    onMounted(() => {
      document.addEventListener('click', closeUserMenu)
      loadData()
      loadPendingOrders()
    })
    onUnmounted(() => {
      document.removeEventListener('click', closeUserMenu)
      if (toastTimer) {
        clearTimeout(toastTimer)
        toastTimer = null
      }
    })

    return {
      currentUser,
      userMenuOpen,
      toggleUserMenu,
      activeTab,
      list,
      loading,
      noMore,
      pageNo,
      toast,
      showToast,
      confirmModal,
      showConfirm,
      cancelDelete,
      confirmDelete,
      // 待办订单
      pendingOrders,
      getOrderStatusText,
      getOrderRole,
      formatTodoTime,
      goToOrderDetail,
      goToMyOrders,
      getAvatarUrl,
      getImageUrl,
      getItemImage,
      handleAvatarError,
      handleImageError,
      handleItemImageError,
      formatTime,
      goHome,
      goProfile,
      openChat,
      handleLogout,
      switchTab,
      handleScroll,
      goPublish,
      goEdit,
      handleDelete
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
  padding: 13px 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1440px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  width: 240px;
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

.divider {
  font-size: 24px;
  color: #e0e0e0;
  font-weight: 300;
  margin: 0 4px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #14191e;
}

.header-center {
  flex: 1;
  /* No search box */
}

.header-right {
  width: 240px;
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
  color: #14191e;
  font-weight: 600;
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
  background: linear-gradient(to top right, #43484d 0%, #2a2d30 50%, #111 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: opacity 0.2s;
}

.publish-btn:hover {
  opacity: 0.85;
}

.publish-icon {
  font-size: 18px;
  font-weight: bold;
}

/* 待办面板样式 */
.todo-panel {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.todo-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.todo-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.todo-count {
  background: #ff4d4f;
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 20px;
  text-align: center;
}

.todo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.todo-empty {
  text-align: center;
  padding: 20px 0;
  color: #999;
  font-size: 13px;
}

.todo-item {
  padding: 10px 12px;
  background: #f7f7f7;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.todo-item:hover {
  background: #f0f0f0;
  transform: translateX(2px);
}

.todo-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.todo-status {
  font-size: 12px;
  font-weight: 500;
  padding: 2px 8px;
  border-radius: 4px;
}

.todo-status.status-0 {
  background: #fff1f0;
  color: #ff4d4f;
}

.todo-status.status-1 {
  background: #e6f7ff;
  color: #1890ff;
}

.todo-status.status-2 {
  background: #f6ffed;
  color: #52c41a;
}

.todo-time {
  font-size: 11px;
  color: #999;
}

.todo-item-title {
  font-size: 13px;
  color: #333;
  font-weight: 500;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.todo-item-role {
  font-size: 12px;
  color: #666;
}

.todo-more {
  text-align: center;
  padding: 8px;
  color: #1890ff;
  font-size: 12px;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.todo-more:hover {
  background: #f0f5ff;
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
  align-items: center;
  padding: 16px 20px;
  margin: 0 -20px;
  gap: 16px;
  transition: background-color 0.15s ease;
  cursor: pointer;
  position: relative;
}

.content-item:not(:last-child)::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 20px;
  right: 20px;
  height: 1px;
  background-color: #e8e8e8;
}

.content-item:hover {
  background-color: #f9f9f9;
}

.item-thumb {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  background: #f5f5f5;
  flex-shrink: 0;
}

.item-body {
  flex: 1;
  min-width: 0;
}

.item-title {
  font-size: 15px;
  color: #333;
  font-weight: 500;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.item-type {
  color: #666;
  font-size: 12px;
}

.item-time {
  color: #999;
  font-size: 12px;
}

.item-stats {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #999;
  font-size: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-icon {
  width: 14px;
  height: 14px;
  color: #bbb;
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.action-btn {
  padding: 6px 14px;
  border: none;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.15s ease;
  background-color: transparent;
  color: #666;
}

.edit-btn:hover {
  background-color: #f0f0f0;
  color: #333;
}

.delete-btn:hover {
  background-color: #ffe6e6;
  color: #e53935;
}

.loading-state, .no-more-state, .empty-state {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

/* Toast 居中遮罩与外观 */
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
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 14px 18px;
  min-width: 180px;
  max-width: 320px;
  text-align: center;
  color: #fff;
  background: rgba(33, 33, 33, 0.92);
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
}

.toast-box::before {
  content: '!';
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  line-height: 1;
}

/* 确认弹窗遮罩 */
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2500;
}

/* 确认弹窗 */
.confirm-modal {
  background: #fff;
  border-radius: 12px;
  width: 320px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.confirm-body {
  padding: 32px 24px 24px;
  text-align: center;
}

.confirm-message {
  font-size: 15px;
  color: #333;
  line-height: 1.5;
}

.confirm-actions {
  display: flex;
  border-top: 1px solid #f0f0f0;
}

.confirm-btn {
  flex: 1;
  padding: 14px;
  border: none;
  background: none;
  font-size: 15px;
  cursor: pointer;
  transition: background-color 0.15s ease;
}

.confirm-btn:first-child {
  border-right: 1px solid #f0f0f0;
}

.cancel-btn {
  color: #666;
}

.cancel-btn:hover {
  background-color: #f9f9f9;
}

.ok-btn {
  color: #e53935;
  font-weight: 500;
}

.ok-btn:hover {
  background-color: #fff5f5;
}

/* Fade 过渡动画 */
.fade-enter-active, .fade-leave-active {
  transition: opacity .2s ease, transform .2s ease;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
  transform: translateY(6px) scale(.98);
}
</style>
