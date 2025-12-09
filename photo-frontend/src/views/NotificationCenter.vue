<template>
  <div class="notification-page">
    <!-- 顶部导航栏（风格对齐 Home/Chat） -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <div class="logo-section">
            <img alt="logo" class="logo-icon" src="../static/icon/camera_icon_151980.svg">
            <span class="platform-name">合拍</span>
          </div>
        </div>
        <div class="header-center">
          <div class="search-box">
            <input v-model="searchText" class="search-input" placeholder="搜索通知" type="text"/>
            <span class="search-icon">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <circle cx="7" cy="7" r="5" stroke="currentColor" stroke-width="1.5"/>
                <path d="M11 11L14 14" stroke="currentColor" stroke-linecap="round" stroke-width="1.5"/>
              </svg>
            </span>
          </div>
        </div>
        <div class="header-right">
          <button v-if="!currentUser" class="login-btn" @click="goHomeLogin">登录</button>
          <div v-else class="user-info">
            <div class="user-trigger" @click.stop="toggleUserMenu">
              <img :src="getAvatarUrl(currentUser && currentUser.avatar)" alt="avatar" class="user-avatar"
                   @error="handleAvatarError"/>
              <span class="username">{{ (currentUser && currentUser.nickName) || `用户${currentUser.userId}` }}</span>
            </div>
            <span class="message-icon" @click.stop="goToChat">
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

    <div class="notification-main">
      <!-- 左侧边栏 -->
      <aside class="sidebar-left">
        <nav class="sidebar-nav">
          <a class="nav-item" href="#" @click.prevent="goHomeCommunity">
            <span class="nav-icon">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="9"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="9"/>
              </svg>
            </span>
            <span class="nav-text">社区内容</span>
          </a>
          <a class="nav-item" href="#" @click.prevent="goHomeWanted">
            <span class="nav-icon">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="2"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="2" y="9"/>
                <rect fill="none" height="5" stroke="currentColor" stroke-width="1.5" width="5" x="9" y="9"/>
              </svg>
            </span>
            <span class="nav-text">合作招募</span>
          </a>
          <a class="nav-item" href="#" @click.prevent="goCreatorCenter">
            <span class="nav-icon">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <path d="M11.5 2.5L13.5 4.5M12 2L3 11V13H5L14 4L12 2Z" stroke="currentColor" stroke-linecap="round"
                      stroke-linejoin="round" stroke-width="1.5"/>
              </svg>
            </span>
            <span class="nav-text">创作者中心</span>
          </a>
        </nav>
        <button class="publish-btn" @click="goPublish">
          <span class="publish-icon">+</span>
          <span>发布内容</span>
        </button>
      </aside>

      <!-- 通知中心主体 -->
      <main class="notification-content">
        <div class="notification-header">
          <h2 class="notification-title">通知中心</h2>
          <div class="notification-actions">
            <button v-if="notifications.length" class="action-btn" @click="handleMarkAllRead">
              全部已读
            </button>
            <button v-if="hasReadNotifications" class="action-btn" @click="handleClearRead">
              清空已读
            </button>
          </div>
        </div>

        <!-- 筛选标签 -->
        <div class="notification-filters">
          <span :class="['filter-tab', {active: currentFilter === 'all'}]" @click="currentFilter='all'">
            全部{{ totalCount > 0 ? `(${totalCount})` : '' }}
          </span>
          <span :class="['filter-tab', {active: currentFilter === 'unread'}]" @click="currentFilter='unread'">
            未读{{ unreadCount > 0 ? `(${unreadCount})` : '' }}
          </span>
          <span :class="['filter-tab', {active: currentFilter === 5}]" @click="currentFilter=5">
            关注
          </span>
          <span :class="['filter-tab', {active: currentFilter === 2}]" @click="currentFilter=2">
            点赞
          </span>
          <span :class="['filter-tab', {active: currentFilter === 3}]" @click="currentFilter=3">
            收藏
          </span>
          <span :class="['filter-tab', {active: currentFilter === 4}]" @click="currentFilter=4">
            评论
          </span>
          <span :class="['filter-tab', {active: currentFilter === 6}]" @click="currentFilter=6">
            回复
          </span>
        </div>

        <!-- 通知列表 -->
        <div class="notification-list">
          <div v-if="loading" class="notification-placeholder">加载中...</div>
          <div v-else-if="error" class="notification-placeholder error">{{ error }}</div>
          <div v-else-if="!filteredNotifications.length" class="notification-placeholder">暂无通知</div>
          <template v-else>
            <div
                v-for="notification in filteredNotifications"
                :key="notification.messageId"
                :class="['notification-card', {unread: notification.readStatus === 0}]"
                @click="handleNotificationClick(notification)"
            >
              <!-- 通知图标 -->
              <div :class="getNotificationIconClass(notification.notificationType)" class="notification-icon">
                <svg v-if="notification.notificationType === 5" fill="none" height="20" viewBox="0 0 20 20" width="20"
                     xmlns="http://www.w3.org/2000/svg">
                  <path
                      d="M10 5C10 3.89543 10.8954 3 12 3C13.1046 3 14 3.89543 14 5C14 6.10457 13.1046 7 12 7H10M10 5V7M10 5H8C6.89543 5 6 5.89543 6 7C6 8.10457 6.89543 9 8 9H10M10 7V9M10 9H12C13.1046 9 14 9.89543 14 11C14 12.1046 13.1046 13 12 13H10M10 9V13M10 13H8C6.89543 13 6 13.8954 6 15C6 16.1046 6.89543 17 8 17H10M10 13V15"
                      stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"/>
                </svg>
                <svg v-else-if="notification.notificationType === 2 || notification.notificationType === 3"
                     fill="none" height="20" viewBox="0 0 20 20" width="20" xmlns="http://www.w3.org/2000/svg">
                  <path d="M10 3.5L11.5 7.5L15.5 8L12.5 11.5L13.5 15.5L10 13.5L6.5 15.5L7.5 11.5L4.5 8L8.5 7.5L10 3.5Z"
                        stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"/>
                </svg>
                <svg v-else-if="notification.notificationType === 4 || notification.notificationType === 6"
                     fill="none" height="20" viewBox="0 0 20 20" width="20" xmlns="http://www.w3.org/2000/svg">
                  <path d="M3 5L10 10L17 5M3 5H17V15H3V5Z" stroke="currentColor" stroke-linecap="round"
                        stroke-linejoin="round" stroke-width="1.5"/>
                </svg>
                <svg v-else fill="none" height="20" viewBox="0 0 20 20" width="20" xmlns="http://www.w3.org/2000/svg">
                  <circle cx="10" cy="10" r="7" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M10 6V10L13 13" stroke="currentColor" stroke-linecap="round" stroke-width="1.5"/>
                </svg>
              </div>

              <!-- 通知内容 -->
              <div class="notification-body">
                <div class="notification-content-text">{{ notification.content }}</div>
                <div class="notification-time">{{ formatTime(notification.sendTime) }}</div>
              </div>

              <!-- 操作按钮 -->
              <div class="notification-actions-btn">
                <button v-if="notification.readStatus === 0" class="mark-read-btn"
                        @click.stop="handleMarkRead(notification)">
                  标记已读
                </button>
                <button class="delete-btn" @click.stop="handleDelete(notification)">删除</button>
              </div>

              <!-- 未读标记 -->
              <div v-if="notification.readStatus === 0" class="unread-dot"></div>
            </div>
          </template>
        </div>

        <!-- 分页 -->
        <div v-if="totalPages > 1" class="pagination">
          <button :disabled="currentPage === 1" class="page-btn" @click="goToPage(currentPage - 1)">上一页</button>
          <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
          <button :disabled="currentPage === totalPages" class="page-btn" @click="goToPage(currentPage + 1)">下一页
          </button>
        </div>
      </main>
    </div>
  </div>
</template>

<script>
import {
  clearReadNotifications,
  deleteNotification,
  getUnreadCount,
  loadNotifications,
  markAllAsRead,
  markAsRead
} from '../api/notification';

export default {
  name: 'NotificationCenter',
  data() {
    return {
      currentUser: null,
      userMenuOpen: false,
      searchText: '',
      currentFilter: 'all', // all, unread, 或通知类型(1-6)
      notifications: [],
      loading: false,
      error: null,
      currentPage: 1,
      pageSize: 20,
      totalCount: 0,
      totalPages: 0,
      unreadCount: 0
    };
  },
  computed: {
    filteredNotifications() {
      let list = this.notifications;
      if (this.searchText) {
        list = list.filter(n => n.content && n.content.includes(this.searchText));
      }
      return list;
    },
    hasReadNotifications() {
      return this.notifications.some(n => n.readStatus === 1);
    }
  },
  watch: {
    currentFilter() {
      this.currentPage = 1;
      this.loadNotificationList();
    }
  },
  mounted() {
    this.currentUser = this.$store.state.user;
    if (!this.currentUser) {
      this.$router.push('/');
      return;
    }
    this.loadNotificationList();
    this.loadUnreadCount();
  },
  methods: {
    async loadNotificationList() {
      this.loading = true;
      this.error = null;
      try {
        const params = {
          pageNo: this.currentPage,
          pageSize: this.pageSize
        };
        if (this.currentFilter === 'unread') {
          params.readStatus = 0;
        } else if (typeof this.currentFilter === 'number') {
          params.notificationType = this.currentFilter;
        }

        const res = await loadNotifications(params);
        if (res.code === 200 && res.data) {
          this.notifications = res.data.list || [];
          this.totalCount = res.data.totalCount || 0;
          this.totalPages = res.data.pageTotal || 0;
        } else {
          this.error = res.info || '加载失败';
        }
      } catch (err) {
        this.error = '网络错误';
        console.error('加载通知列表失败:', err);
      } finally {
        this.loading = false;
      }
    },
    async loadUnreadCount() {
      try {
        const res = await getUnreadCount();
        if (res.code === 200) {
          this.unreadCount = res.data || 0;
        }
      } catch (err) {
        console.error('加载未读数量失败:', err);
      }
    },
    async handleMarkRead(notification) {
      try {
        const res = await markAsRead({messageId: notification.messageId});
        if (res.code === 200) {
          notification.readStatus = 1;
          this.loadUnreadCount();
        }
      } catch (err) {
        console.error('标记已读失败:', err);
      }
    },
    async handleMarkAllRead() {
      try {
        const res = await markAllAsRead();
        if (res.code === 200) {
          this.notifications.forEach(n => n.readStatus = 1);
          this.loadUnreadCount();
        }
      } catch (err) {
        console.error('全部标记已读失败:', err);
      }
    },
    async handleDelete(notification) {
      if (!confirm('确定要删除这条通知吗？')) return;
      try {
        const res = await deleteNotification({messageId: notification.messageId});
        if (res.code === 200) {
          this.loadNotificationList();
          this.loadUnreadCount();
        }
      } catch (err) {
        console.error('删除通知失败:', err);
      }
    },
    async handleClearRead() {
      if (!confirm('确定要清空所有已读通知吗？')) return;
      try {
        const res = await clearReadNotifications();
        if (res.code === 200) {
          this.loadNotificationList();
        }
      } catch (err) {
        console.error('清空已读通知失败:', err);
      }
    },
    handleNotificationClick(notification) {
      // 标记为已读
      if (notification.readStatus === 0) {
        this.handleMarkRead(notification);
      }
      // 根据通知类型跳转到相关页面
      if (notification.relatedId) {
        // 可以跳转到帖子详情、评论等
        // this.$router.push(`/post/${notification.relatedId}`);
      }
    },
    goToPage(page) {
      if (page < 1 || page > this.totalPages) return;
      this.currentPage = page;
      this.loadNotificationList();
    },
    getNotificationIconClass(type) {
      const classMap = {
        1: 'icon-system',
        2: 'icon-like',
        3: 'icon-collect',
        4: 'icon-comment',
        5: 'icon-follow',
        6: 'icon-reply'
      };
      return classMap[type] || 'icon-default';
    },
    formatTime(timeStr) {
      if (!timeStr) return '';
      const date = new Date(timeStr);
      const now = new Date();
      const diff = now - date;
      const minutes = Math.floor(diff / 60000);
      const hours = Math.floor(diff / 3600000);
      const days = Math.floor(diff / 86400000);

      if (minutes < 1) return '刚刚';
      if (minutes < 60) return `${minutes}分钟前`;
      if (hours < 24) return `${hours}小时前`;
      if (days < 7) return `${days}天前`;
      return date.toLocaleDateString();
    },
    getAvatarUrl(avatar) {
      if (!avatar) return require('../static/default-avatar.png');
      if (avatar.startsWith('http')) return avatar;
      return `/web/file/getResource/${avatar}`;
    },
    handleAvatarError(e) {
      e.target.src = require('../static/default-avatar.png');
    },
    toggleUserMenu() {
      this.userMenuOpen = !this.userMenuOpen;
    },
    goHomeLogin() {
      this.$router.push('/');
    },
    goProfile() {
      this.$router.push(`/profile/${this.currentUser.userId}`);
      this.userMenuOpen = false;
    },
    goToChat() {
      this.$router.push('/chat');
    },
    handleLogout() {
      this.$store.commit('clearUser');
      this.$router.push('/');
    },
    goHomeCommunity() {
      this.$router.push('/?tab=community');
    },
    goHomeWanted() {
      this.$router.push('/?tab=wanted');
    },
    goCreatorCenter() {
      this.$router.push('/creator');
    },
    goPublish() {
      this.$router.push('/publish');
    }
  }
};
</script>

<style scoped>
/* 全局样式 - 与 Chat.vue 保持一致 */
.notification-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #fafafa;
}

/* 顶部导航栏 */
.header {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
  border-bottom: 1px solid #e0e0e0;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.logo-icon {
  width: 32px;
  height: 32px;
}

.platform-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.search-box {
  position: relative;
  width: 100%;
  max-width: 500px;
}

.search-input {
  width: 100%;
  height: 38px;
  padding: 0 40px 0 14px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  outline: none;
  font-size: 14px;
}

.search-icon {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.login-btn {
  padding: 8px 20px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
}

.user-info {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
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
  object-fit: cover;
  background: #e0e0e0;
}

.username {
  font-size: 14px;
  color: #333;
}

.message-icon {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #666;
}

.user-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  min-width: 120px;
}

.user-menu-item {
  padding: 12px 16px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
}

.user-menu-item:hover {
  background: #f5f5f5;
}

/* 主体区域 */
.notification-main {
  flex: 1;
  display: flex;
  overflow: hidden;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

/* 左侧边栏 */
.sidebar-left {
  width: 200px;
  background: #fff;
  border-right: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  padding: 20px 16px;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 20px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  color: #666;
  text-decoration: none;
  border-radius: 8px;
  transition: background 0.2s;
}

.nav-item:hover {
  background: #f5f5f5;
}

.nav-icon {
  display: flex;
  align-items: center;
}

.nav-text {
  font-size: 14px;
}

.publish-btn {
  margin-top: auto;
  padding: 10px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
}

.publish-icon {
  font-size: 18px;
  font-weight: bold;
}

/* 通知中心主体 */
.notification-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  overflow: hidden;
}

.notification-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.notification-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.notification-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  padding: 6px 16px;
  background: #f5f5f5;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: background 0.2s;
}

.action-btn:hover {
  background: #e8e8e8;
}

/* 筛选标签 */
.notification-filters {
  display: flex;
  gap: 16px;
  padding: 16px 24px;
  border-bottom: 1px solid #f0f0f0;
  overflow-x: auto;
}

.filter-tab {
  padding: 6px 12px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  border-radius: 16px;
  white-space: nowrap;
  transition: all 0.2s;
}

.filter-tab:hover {
  background: #f5f5f5;
}

.filter-tab.active {
  background: #333;
  color: #fff;
}

/* 通知列表 */
.notification-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 24px;
}

.notification-placeholder {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 14px;
}

.notification-placeholder.error {
  color: #f56c6c;
}

/* 通知卡片 */
.notification-card {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  margin-bottom: 12px;
  background: #fafafa;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.notification-card:hover {
  background: #f5f5f5;
  border-color: #e0e0e0;
}

.notification-card.unread {
  background: #fff;
  border-color: #e0e0e0;
}

.notification-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-follow {
  background: #e6f7ff;
  color: #1890ff;
}

.icon-like {
  background: #fff1f0;
  color: #ff4d4f;
}

.icon-collect {
  background: #fff7e6;
  color: #fa8c16;
}

.icon-comment,
.icon-reply {
  background: #f6ffed;
  color: #52c41a;
}

.icon-system,
.icon-default {
  background: #f0f0f0;
  color: #666;
}

.notification-body {
  flex: 1;
  min-width: 0;
}

.notification-content-text {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 8px;
  word-break: break-word;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.notification-actions-btn {
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.2s;
}

.notification-card:hover .notification-actions-btn {
  opacity: 1;
}

.mark-read-btn,
.delete-btn {
  padding: 4px 12px;
  font-size: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  background: #fff;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
}

.mark-read-btn:hover {
  border-color: #333;
  color: #333;
}

.delete-btn:hover {
  border-color: #ff4d4f;
  color: #ff4d4f;
}

.unread-dot {
  position: absolute;
  top: 20px;
  right: 16px;
  width: 8px;
  height: 8px;
  background: #ff4d4f;
  border-radius: 50%;
}

/* 分页 */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 20px;
  border-top: 1px solid #f0f0f0;
}

.page-btn {
  padding: 6px 16px;
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: #f5f5f5;
  border-color: #333;
  color: #333;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: #666;
}
</style>
