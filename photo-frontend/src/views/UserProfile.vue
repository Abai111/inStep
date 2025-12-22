<template>
  <div class="profile-container">
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <div class="logo-section">
            <img alt="logo" class="logo-icon" src="../static/icon/camera_icon_151980.svg">
            <span class="platform-name">合拍</span>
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
            <span class="message-icon" @click.stop="openChatIcon">
              <svg fill="none" height="20" viewBox="0 0 20 20" width="20" xmlns="http://www.w3.org/2000/svg">
                <path d="M2 5L10 10L18 5M2 5H18V15H2V5Z" stroke="currentColor" stroke-linecap="round"
                      stroke-linejoin="round" stroke-width="1.5"/>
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
          <a class="nav-item" href="#" @click.prevent="goHomeCommunity">
            <span class="nav-icon icon-grid">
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
            <span class="nav-icon icon-grid">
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
            <span class="nav-icon icon-edit">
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

        <!-- 今日待办 -->
        <div v-if="currentUser" class="todo-panel">
          <div class="todo-header">
            <span class="todo-title"> 今日待办</span>
            <span v-if="pendingOrders.length > 0" class="todo-count">{{ pendingOrders.length }}</span>
          </div>
          <div class="todo-list">
            <div v-if="pendingOrders.length === 0" class="todo-empty">暂无待办订单</div>
            <div
                v-for="order in pendingOrders.slice(0, 5)"
                :key="order.orderId"
                class="todo-item"
                @click="openOrderDetail(order.orderId)"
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
      <main class="content-main">
        <div v-if="showFollowList" class="follow-list-view">
          <div class="follow-header">
            <button class="back-btn" @click="closeFollowList"> &lt; 返回</button>
          </div>
          <div class="follow-tabs">
            <div :class="['follow-tab', {active: followTab==='focus'}]" @click="switchFollowTab('focus')">
              关注 {{ stats.focusCount || 0 }}
            </div>
            <div :class="['follow-tab', {active: followTab==='fans'}]" @click="switchFollowTab('fans')">
              粉丝 {{ stats.fansCount || 0 }}
            </div>
          </div>
          <div class="follow-search">
            <div class="search-box-inner">
              <svg class="search-icon-inner" fill="none" height="16" viewBox="0 0 16 16" width="16"
                   xmlns="http://www.w3.org/2000/svg">
                <circle cx="7" cy="7" r="5" stroke="#999" stroke-width="1.5"/>
                <path d="M11 11L14 14" stroke="#999" stroke-linecap="round" stroke-width="1.5"/>
              </svg>
              <input v-model="followSearchKeyword" class="follow-search-input" placeholder="输入昵称搜索"
                     @keyup.enter="reloadFollowList"/>
            </div>
          </div>
          <div class="follow-list" @scroll="handleFollowScroll">
            <div v-for="user in followList" :key="user.userId" class="follow-item">
              <img :src="getAvatarUrl(user.avatar)" class="follow-avatar" @error="handleAvatarError"/>
              <div class="follow-info">
                <div class="follow-name">{{ user.nickName }}</div>
                <div v-if="user.personIntroduction" class="follow-intro">{{ user.personIntroduction }}</div>
              </div>
              <button v-if="currentUser && user.userId !== currentUser.userId"
                      :class="['follow-action-btn', {'active': !user.haveFocus}]"
                      @click.stop="handleFollow(user)">
                {{
                  (user.haveFocus && user.isFan) ? '互相关注' : (user.haveFocus ? '已关注' : (user.isFan ? '回关' : '关注'))
                }}
              </button>
            </div>
            <div v-if="followList.length === 0 && !followLoading" class="empty-state">暂无更多内容</div>
          </div>
        </div>

        <div v-else-if="showCollectionList" class="follow-list-view">
          <div class="follow-header">
            <button class="back-btn" @click="closeCollectionList"> &lt; 返回</button>
            <span style="font-weight: bold; margin-left: 10px;">我的收藏</span>
          </div>
          <div class="post-list" style="overflow-y: auto; height: 100%;" @scroll="handleCollectionScroll">
            <div v-if="!collectionList.length && !collectionLoading" class="empty-state">暂无收藏</div>
            <div v-for="post in collectionList" :key="post.postId" class="post-card">
              <div class="post-header">
                <img :src="getAvatarUrl(post.avatar)" class="post-avatar" @error="handleAvatarError"/>
                <span class="post-author">{{ post.nickName || `用户${post.userId}` }}</span>
              </div>
              <h3 class="post-title">{{ post.title }}</h3>
              <p class="post-content">{{ post.content }}</p>
              <div v-if="post.imagePath && post.imagePath.length > 0" :class="getImageGridClass(post.imagePath.length)"
                   class="post-images">
                <div v-for="(img, index) in post.imagePath.slice(0, 3)" :key="img.imageId" class="post-image-wrapper">
                  <img :src="getImageUrl(img.imagePath)" class="post-image" @error="handleImageError"/>
                  <span v-if="index === 2 && post.imagePath.length > 3" class="image-count">共{{
                      post.imagePath.length
                    }}张图片</span>
                </div>
              </div>
              <div class="post-footer">
                <div class="post-tags">
                  <span v-for="tag in getTags(post.tags)" :key="tag" class="tag">{{ tag }}</span>
                </div>
                <div class="post-stats">
                <span class="stat-item">
                  <span class="stat-icon icon-like"></span>
                  <span>{{ post.likeCount || 0 }}</span>
                </span>
                  <span class="stat-item">
                  <span class="stat-icon icon-comment"></span>
                  <span>{{ post.commentCount || 0 }}</span>
                </span>
                </div>
              </div>
            </div>
            <div v-if="collectionLoading" class="loading">加载中...</div>
          </div>
        </div>

        <div v-else class="profile-wrapper">
          <div class="profile-top-bar">
            <button class="profile-back-btn" type="button" @click="goBack">&lt; 返回</button>
          </div>
          <div ref="scrollAreaRef" class="profile-scroll-area" @scroll="handleMainScroll">
            <!-- 用户信息头部 -->
            <div class="profile-header">
              <div class="profile-info">
                <div :style="{cursor: isOwner ? 'pointer' : 'default'}" class="avatar-wrapper" @click="openEditProfile">
                  <img :src="getAvatarUrl(userInfo && userInfo.avatar)" class="profile-avatar"
                       @error="handleAvatarError"/>
                  <div v-if="isOwner" class="edit-overlay">
                    <span>更换</span>
                  </div>
                </div>
                <div class="profile-details">
                  <div :style="{cursor: isOwner ? 'pointer' : 'default'}" class="profile-name" @click="openEditProfile">
                    {{ (userInfo && userInfo.nickName) || `用户${userId}` }}
                    <span v-if="isOwner" class="edit-icon">✎</span>
                  </div>
                  <div :style="{cursor: isOwner ? 'pointer' : 'default'}" class="profile-intro"
                       @click="openEditProfile">
                    {{ (userInfo && userInfo.personIntroduction) || '暂无介绍' }}
                    <span v-if="isOwner" class="edit-icon">✎</span>
                  </div>
                </div>
              </div>
              <div class="profile-stats">
                <div class="profile-stat-item" style="cursor: pointer" @click="openFollowList('focus')">
                  <div class="stat-num">{{ stats.focusCount || 0 }}</div>
                  <div class="stat-label">关注</div>
                </div>
                <div class="profile-stat-item" style="cursor: pointer" @click="openFollowList('fans')">
                  <div class="stat-num">{{ stats.fansCount || 0 }}</div>
                  <div class="stat-label">粉丝</div>
                </div>
                <div v-if="isOwner" class="profile-stat-item" style="cursor: pointer" @click="openCollectionList">
                  <div class="stat-num">{{ stats.collectionCount || 0 }}</div>
                  <div class="stat-label">收藏</div>
                </div>
                <div class="profile-stat-item">
                  <div class="stat-num">{{ stats.receivedLikesCount || 0 }}</div>
                  <div class="stat-label">获赞</div>
                </div>
                <div class="profile-stat-item">
                  <div class="stat-num">{{ stats.receivedCollectionsCount || 0 }}</div>
                  <div class="stat-label">获藏</div>
                </div>
              </div>
            </div>

            <!-- Tabs -->
            <div class="tabs">
              <button :class="['tab-item', { active: activeTab === 'dynamic' }]" @click="switchTab('dynamic')">动态
              </button>
              <button :class="['tab-item', { active: activeTab === 'wanted' }]" @click="switchTab('wanted')">招募
              </button>
              <button v-if="isOwner" :class="['tab-item', { active: activeTab === 'orders' }]"
                      @click="switchTab('orders')">订单
              </button>
            </div>

            <!-- 列表内容 -->
            <div v-if="activeTab === 'dynamic'" class="post-list">
              <div v-if="!postList.length && !loading" class="empty-state">暂无动态</div>
              <div v-for="post in postList" :key="post.postId" class="post-card">
                <div class="post-header">
                  <img :src="getAvatarUrl(post.avatar)" class="post-avatar" @error="handleAvatarError"/>
                  <span class="post-author">{{ post.nickName || `用户${post.userId}` }}</span>
                </div>
                <h3 class="post-title">{{ post.title }}</h3>
                <p class="post-content">{{ post.content }}</p>
                <div v-if="post.imagePath && post.imagePath.length > 0"
                     :class="getImageGridClass(post.imagePath.length)"
                     class="post-images">
                  <div v-for="(img, index) in post.imagePath.slice(0, 3)" :key="img.imageId"
                       class="post-image-wrapper">
                    <img :src="getImageUrl(img.imagePath)" class="post-image" @error="handleImageError"/>
                    <span v-if="index === 2 && post.imagePath.length > 3" class="image-count">共{{
                        post.imagePath.length
                      }}张图片</span>
                  </div>
                </div>
                <div class="post-footer">
                  <div class="post-tags">
                    <span v-for="tag in getTags(post.tags)" :key="tag" class="tag">{{ tag }}</span>
                  </div>
                  <div class="post-stats">
                <span class="stat-item">
                  <span class="stat-icon icon-like"></span>
                  <span>{{ post.likeCount || 0 }}</span>
                </span>
                    <span class="stat-item">
                  <span class="stat-icon icon-comment"></span>
                  <span>{{ post.commentCount || 0 }}</span>
                </span>
                  </div>
                </div>
              </div>
            </div>

            <div v-else-if="activeTab === 'wanted'" class="wanted-list">
              <div v-if="!wantedList.length && !loading" class="empty-state">暂无招募</div>
              <div v-for="item in wantedList" :key="item.wantedId" class="wanted-card"
                   @click="openWantedDetail(item.wantedId)">
                <div class="wanted-content-wrapper">
                  <div class="wanted-header">
                    <div class="wanted-category">{{ item.categoryName }}</div>
                    <div v-if="item.wantedType === 1" class="wanted-money">¥{{ item.money }}</div>
                  </div>
                  <div class="wanted-title">{{ item.title || item.content }}</div>
                  <div class="wanted-user">
                    <img :src="getAvatarUrl(item.avatar)" class="wanted-avatar" @error="handleAvatarError"/>
                    <span class="wanted-nick">{{ item.nickName }}</span>
                  </div>
                </div>
                <img v-if="item.wantedImagesPath && item.wantedImagesPath.length>0"
                     :src="getImageUrl(item.wantedImagesPath[0].imagePath)" class="wanted-image-thumb"
                     @error="handleImageError"/>
              </div>
            </div>

            <!-- 订单列表 -->
            <div v-else-if="activeTab === 'orders'" class="order-list">
              <div v-if="!orderList.length && !loading" class="empty-state">暂无订单</div>
              <div v-for="order in orderList" :key="order.orderId" class="order-card"
                   @click="openOrderDetail(order.orderId)">
                <div class="order-header">
                  <span class="order-id">订单号：{{ order.orderId }}</span>
                  <span :class="['order-status', 'status-' + order.orderStatus]">{{
                      getOrderStatusText(order.orderStatus)
                    }}</span>
                </div>
                <div class="order-info">
                  <div class="order-title">{{ order.wantedTitle || '约拍服务' }}</div>
                  <div class="order-detail-row">
                    <span class="order-role">{{ getOrderRole(order) }}</span>
                    <span class="order-money">¥{{ order.money || 0 }}</span>
                  </div>
                </div>
                <div class="order-footer">
                  <span class="order-time">{{ formatTime(order.createTime) }}</span>
                  <span class="order-action">查看详情 ›</span>
                </div>
              </div>
            </div>

            <div v-if="loading" class="loading">加载中...</div>
            <div
                v-if="(activeTab==='dynamic' && postList.length > 0 && postNoMore) || (activeTab==='wanted' && wantedList.length > 0 && wantedNoMore) || (activeTab==='orders' && orderList.length > 0 && orderNoMore)"
                class="empty-state">没有更多了
            </div>
          </div>

          <!-- Bottom Action Bar for Non-Owner -->
          <div v-if="!isOwner" class="bottom-action-bar">
            <div class="bottom-bar-content">
              <button class="chat-nav-btn" @click="openChatIcon">
                <span class="icon-chat-nav"></span>
                <span>私信</span>
              </button>
              <button :class="['follow-nav-btn', {followed: isFocused}]" @click="handleFollowProfile">
                {{ isFocused ? '已关注' : '+ 关注' }}
              </button>
            </div>
          </div>
        </div>
      </main>
    </div>

    <!-- Edit Profile Modal -->
    <div v-if="editProfileVisible" class="modal-overlay" @click.self="closeEditProfile">
      <div class="modal-content">
        <div class="modal-title">编辑个人信息</div>
        <div class="form-item avatar-upload">
          <img :src="getAvatarUrl(editForm.avatar)" class="edit-avatar-preview" @error="handleAvatarError"/>
          <input accept="image/*" class="avatar-input" type="file" @change="handleAvatarChange"/>
          <div style="margin-top: 8px; font-size: 12px; color: #666;">点击更换头像</div>
        </div>
        <div class="form-item">
          <label>昵称</label>
          <input v-model="editForm.nickName" class="form-input" placeholder="请输入昵称"/>
        </div>
        <div class="form-item">
          <label>性别</label>
          <div class="radio-group">
            <label><input v-model="editForm.sex" :value="1" type="radio"/> 男</label>
            <label><input v-model="editForm.sex" :value="0" type="radio"/> 女</label>
          </div>
        </div>
        <div class="form-item">
          <label>个性签名</label>
          <textarea v-model="editForm.personIntroduction" class="form-textarea" placeholder="请输入个性签名"></textarea>
        </div>
        <div class="modal-actions">
          <button class="btn" @click="closeEditProfile">取消</button>
          <button class="btn primary" @click="saveProfile">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {computed, onMounted, onUnmounted, ref, watch} from 'vue'
import {
  cancelFocus,
  focusUser,
  getUserInfo,
  loadFansList,
  loadFocusList,
  loadUserCollection,
  updateUserInfo,
  uploadFile
} from '../api/userCenter'
import {getPostList} from '../api/post'
import {findWantedListByParam} from '../api/wanted'
import {getMyOrders, getPendingOrders} from '../api/order'

export default {
  name: 'UserProfile',
  props: {
    userId: {type: Number, required: true}
  },
  setup(props) {
    const currentUser = ref(null)
    try {
      const tokenUserInfo = window.localStorage.getItem('tokenUserInfoDto')
      if (tokenUserInfo) currentUser.value = JSON.parse(tokenUserInfo)
    } catch (e) {
    }

    const userInfo = ref(null)
    const stats = ref({})
    const activeTab = ref('dynamic')
    const postList = ref([])
    const postPageNo = ref(1)
    const postNoMore = ref(false)
    const collectionList = ref([])
    const collectionLoading = ref(false)
    const collectionPageNo = ref(1)
    const collectionPageSize = ref(20)
    const collectionNoMore = ref(false)
    const showCollectionList = ref(false)

    const wantedList = ref([])
    const wantedPageNo = ref(1)
    const wantedNoMore = ref(false)
    const orderList = ref([])
    const orderPageNo = ref(1)
    const orderNoMore = ref(false)
    const loading = ref(false)
    const scrollAreaRef = ref(null)

    // 待办订单
    const pendingOrders = ref([])

    const isOwner = computed(() => currentUser.value && currentUser.value.userId === props.userId)
    const isFocused = ref(false)

    const checkFollowStatus = async () => {
      if (isOwner.value || !currentUser.value) return
      try {
        const res = await isFocus(props.userId)
        const status = (res !== null && typeof res === 'object' && res.data !== undefined) ? res.data : res
        isFocused.value = (status === 1 || status === 2)
      } catch (e) {
        console.error(e)
      }
    }

    const handleFollowProfile = async () => {
      if (!currentUser.value) return
      try {
        if (isFocused.value) {
          await cancelFocus(props.userId)
          isFocused.value = false
          stats.value.fansCount--
        } else {
          await focusUser(props.userId)
          isFocused.value = true
          stats.value.fansCount++
        }
      } catch (e) {
        console.error(e)
      }
    }

    // Edit Profile
    const editProfileVisible = ref(false)
    const editForm = ref({
      nickName: '',
      sex: 1,
      personIntroduction: '',
      avatar: ''
    })

    const openEditProfile = () => {
      if (!isOwner.value) return
      editForm.value = {
        nickName: userInfo.value.nickName,
        sex: userInfo.value.sex,
        personIntroduction: userInfo.value.personIntroduction,
        avatar: userInfo.value.avatar
      }
      editProfileVisible.value = true
    }

    const closeEditProfile = () => {
      editProfileVisible.value = false
    }

    const handleAvatarChange = async (e) => {
      const file = e.target.files[0]
      if (!file) return
      try {
        const res = await uploadFile(file)
        if (res) {
          // Assuming res is the path string or object containing path
          editForm.value.avatar = (typeof res === 'string') ? res : (res.data || res)
        }
      } catch (error) {
        console.error('Upload failed', error)
      }
    }

    const saveProfile = async () => {
      try {
        await updateUserInfo(editForm.value)
        // Update local state
        userInfo.value = {...userInfo.value, ...editForm.value}
        if (isOwner.value) {
          const newUser = {...currentUser.value, ...editForm.value}
          window.localStorage.setItem('tokenUserInfoDto', JSON.stringify(newUser))
          currentUser.value = newUser
        }
        loadData()
        closeEditProfile()
      } catch (e) {
        console.error(e)
      }
    }

    const openCollectionList = () => {
      showCollectionList.value = true
      collectionList.value = []
      collectionPageNo.value = 1
      collectionNoMore.value = false
      loadCollectionData()
    }

    const closeCollectionList = () => {
      showCollectionList.value = false
    }

    const loadCollectionData = async () => {
      if (collectionLoading.value || collectionNoMore.value) return
      collectionLoading.value = true
      try {
        const res = await loadUserCollection({
          userId: props.userId,
          pageNo: collectionPageNo.value,
          pageSize: collectionPageSize.value
        })
        if (res && res.list) {
          collectionList.value.push(...res.list)
          collectionPageNo.value++
          if (res.pageNo >= res.pageTotal) {
            collectionNoMore.value = true
          }
        } else {
          collectionNoMore.value = true
        }
      } finally {
        collectionLoading.value = false
      }
    }

    const handleCollectionScroll = (e) => {
      const {scrollTop, scrollHeight, clientHeight} = e.target
      if (scrollTop + clientHeight >= scrollHeight - 50) {
        loadCollectionData()
      }
    }

    const userMenuOpen = ref(false)
    const toggleUserMenu = () => userMenuOpen.value = !userMenuOpen.value
    const closeUserMenu = () => userMenuOpen.value = false
    const handleLogout = () => {
      window.localStorage.removeItem('token')
      window.localStorage.removeItem('tokenUserInfoDto')
      window.location.href = '/'
    }

    // Follow List Logic
    const showFollowList = ref(false)
    const followTab = ref('focus')
    const followList = ref([])
    const followLoading = ref(false)
    const followPageNo = ref(1)
    const followPageSize = ref(20)
    const followNoMore = ref(false)
    const followSearchKeyword = ref('')

    const openFollowList = (type) => {
      showFollowList.value = true
      switchFollowTab(type)
    }

    const closeFollowList = () => {
      showFollowList.value = false
    }

    const switchFollowTab = (type) => {
      followTab.value = type
      followSearchKeyword.value = ''
      reloadFollowList()
    }

    const reloadFollowList = () => {
      followList.value = []
      followPageNo.value = 1
      followNoMore.value = false
      loadFollowData()
    }

    const loadFollowData = async () => {
      if (followLoading.value || followNoMore.value) return
      followLoading.value = true
      try {
        const params = {
          userId: props.userId,
          nickName: followSearchKeyword.value,
          pageNo: followPageNo.value,
          pageSize: followPageSize.value
        }
        let res
        if (followTab.value === 'focus') {
          res = await loadFocusList(params)
        } else {
          res = await loadFansList(params)
        }

        if (res && res.list) {
          followList.value.push(...res.list)
          followPageNo.value++
          if (res.pageNo >= res.pageTotal) {
            followNoMore.value = true
          }
        } else {
          followNoMore.value = true
        }
      } finally {
        followLoading.value = false
      }
    }

    const handleFollowScroll = (e) => {
      const {scrollTop, scrollHeight, clientHeight} = e.target
      if (scrollTop + clientHeight >= scrollHeight - 50) {
        loadFollowData()
      }
    }

    const handleFollow = async (user) => {
      if (!currentUser.value || user.userId === currentUser.value.userId) return
      try {
        if (user.haveFocus) {
          await cancelFocus(user.userId)
          user.haveFocus = false
        } else {
          await focusUser(user.userId)
          user.haveFocus = true
        }
      } catch (e) {
        // error handling
      }
    }

    const getImageUrl = (path) => path ? `/web/file/getResource/${path}` : ''
    const getAvatarUrl = (avatar) => avatar ? `/web/file/getResource/${avatar}` : '/web/file/getResource/image/avatar/default.jpg'
    const handleAvatarError = (e) => e.target.src = '/web/file/getResource/image/avatar/default.jpg'
    const handleImageError = (e) => e.target.src = '' // Simple fallback
    const getTags = (tags) => tags ? tags.split(/[，,]/).filter(t => t.trim()) : []
    const getImageGridClass = (n) => n === 1 ? 'image-grid-1' : (n === 2 ? 'image-grid-2' : 'image-grid-3')

    const loadData = async () => {
      try {
        // Load User Info & Stats
        const res = await getUserInfo(props.userId)
        if (res) {
          userInfo.value = res.userInfo
          stats.value = res
        }
        checkFollowStatus()

        // Load Lists
        loadMainData(false)
      } catch (e) {
        console.error(e)
      }
    }

    const loadMainData = async (isLoadMore = false) => {
      if (loading.value) return
      if (activeTab.value === 'dynamic' && postNoMore.value && isLoadMore) return
      if (activeTab.value === 'wanted' && wantedNoMore.value && isLoadMore) return
      if (activeTab.value === 'orders' && orderNoMore.value && isLoadMore) return

      loading.value = true
      try {
        if (activeTab.value === 'dynamic') {
          if (!isLoadMore) {
            postPageNo.value = 1
            postList.value = []
            postNoMore.value = false
          }
          const res = await getPostList({userId: props.userId, pageNo: postPageNo.value, pageSize: 10})
          const list = (res && res.list) || []
          if (isLoadMore) {
            postList.value.push(...list)
          } else {
            postList.value = list
          }
          if (list.length < 10) {
            postNoMore.value = true
          } else {
            postPageNo.value++
          }
        } else if (activeTab.value === 'wanted') {
          if (!isLoadMore) {
            wantedPageNo.value = 1
            wantedList.value = []
            wantedNoMore.value = false
          }
          const res = await findWantedListByParam({userId: props.userId, pageNo: wantedPageNo.value, pageSize: 10})
          const list = (res && res.list) || []
          if (isLoadMore) {
            wantedList.value.push(...list)
          } else {
            wantedList.value = list
          }
          if (list.length < 10) {
            wantedNoMore.value = true
          } else {
            wantedPageNo.value++
          }
        } else if (activeTab.value === 'orders') {
          if (!isLoadMore) {
            orderPageNo.value = 1
            orderList.value = []
            orderNoMore.value = false
          }
          const res = await getMyOrders(props.userId)
          const list = (res && Array.isArray(res)) ? res : ((res && res.list) || [])
          orderList.value = list
          orderNoMore.value = true  // 暂时不分页
        }
      } finally {
        loading.value = false
      }
    }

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

    // 根据订单信息判断当前用户的身份
    const getOrderRole = (order) => {
      if (!order || !currentUser.value) return '未知'
      const userId = currentUser.value.userId

      // needType: 0=需要模特（摄影发布），1=需要摄影（模特发布）
      if (order.needType === 0) {
        // 需要模特的招募：postId是摄影师，receiverId是模特
        if (order.postId === userId) {
          return '我是摄影师'
        } else if (order.receiverId === userId) {
          return '我是模特'
        }
      } else if (order.needType === 1) {
        // 需要摄影的招募：postId是模特，receiverId是摄影师
        if (order.postId === userId) {
          return '我是模特'
        } else if (order.receiverId === userId) {
          return '我是摄影师'
        }
      }

      // 兼容旧数据：如果没有needType字段，使用原来的逻辑
      return order.postId === userId ? '我是摄影师' : '我是模特'
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleDateString('zh-CN')
    }

    const openOrderDetail = (orderId) => {
      window.location.href = `/orderDetail?orderId=${orderId}`
    }

    const switchTab = (tab) => {
      if (activeTab.value === tab) return
      activeTab.value = tab
      if (scrollAreaRef.value) scrollAreaRef.value.scrollTo({top: 0})
      loadMainData(false)
    }

    const handleMainScroll = (e) => {
      const {scrollTop, scrollHeight, clientHeight} = e.target
      if (scrollTop + clientHeight >= scrollHeight - 50) {
        loadMainData(true)
      }
    }

    watch(() => props.userId, loadData, {immediate: true})

    const goHomeLogin = () => window.location.href = '/'
    const goBack = () => {
      try {
        if (window.history.length > 1) {
          window.history.back()
        } else {
          window.location.href = '/'
        }
      } catch (e) {
        window.location.href = '/'
      }
    }
    const goHomeCommunity = () => window.location.href = '/'
    const goHomeWanted = () => window.location.href = '/?wantedMode=1'
    const goCreatorCenter = () => window.location.href = '/creatorCenter'
    const goProfile = () => window.location.href = `/?userId=${currentUser.value.userId}`
    const openChatIcon = () => {
      if (!userInfo.value) return
      const params = new URLSearchParams()
      params.set('chatWith', props.userId)
      if (userInfo.value.nickName) params.set('chatNick', userInfo.value.nickName)
      if (userInfo.value.avatar) params.set('chatAvatar', userInfo.value.avatar)
      window.location.href = `/chat?${params.toString()}`
    }
    const openWantedDetail = (id) => window.open(`/?wantedId=${id}`, '_blank')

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

    // 跳转到我的订单
    const goToMyOrders = () => {
      if (currentUser.value) {
        window.location.href = `/?userId=${currentUser.value.userId}`
      }
    }

    onMounted(() => {
      document.addEventListener('click', closeUserMenu)
      loadPendingOrders()
    })
    onUnmounted(() => {
      document.removeEventListener('click', closeUserMenu)
    })

    return {
      currentUser, userInfo, stats, activeTab, postList, collectionList, wantedList, orderList, loading,
      getAvatarUrl, getImageUrl, handleAvatarError, handleImageError, getTags, getImageGridClass,
      switchTab, openCollectionList, userMenuOpen, toggleUserMenu, handleLogout,
      orderNoMore, getOrderStatusText, getOrderRole, formatTime, openOrderDetail,
      goHomeLogin,
      goHomeCommunity,
      goHomeWanted,
      goCreatorCenter,
      goProfile,
      openChatIcon,
      openWantedDetail,
      goBack,
      showFollowList,
      followTab,
      followList,
      followSearchKeyword,
      openFollowList,
      closeFollowList,
      switchFollowTab,
      reloadFollowList,
      handleFollowScroll,
      handleFollow,
      showCollectionList,
      closeCollectionList,
      handleCollectionScroll,
      collectionLoading,
      isOwner,
      editProfileVisible,
      editForm,
      openEditProfile,
      closeEditProfile,
      handleAvatarChange,
      saveProfile,
      isFocused,
      handleFollowProfile,
      scrollAreaRef,
      handleMainScroll,
      postNoMore,
      wantedNoMore,
      // 待办订单
      pendingOrders,
      formatTodoTime,
      goToMyOrders
    }
  }
}
</script>

<style scoped>
.profile-wrapper {
  position: relative;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 100px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.profile-top-bar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background-color: #fff;
}

.profile-back-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  font-size: 14px;
  color: #111;
  background-color: #f5f5f5;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
}

.profile-back-btn:hover {
  background-color: #ececec;
}

.profile-scroll-area {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 20px;
  -ms-overflow-style: none; /* IE and Edge */
  scrollbar-width: none; /* Firefox */
}

/* 隐藏 .profile-scroll-area 的滚动条 */
.profile-scroll-area::-webkit-scrollbar {
  display: none;
}

.bottom-action-bar {
  position: relative;
  background: #fff;
  padding: 12px 20px;
  z-index: 99;
  display: flex;
  justify-content: center;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  border-top: 1px solid #eee;
  flex-shrink: 0;
}

.bottom-bar-content {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.chat-nav-btn {
  flex: 1;
  background: #f5f5f5;
  border-radius: 4px;
  padding: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
  border: none;
  cursor: pointer;
  transition: background 0.2s;
}

.chat-nav-btn:hover {
  background: #eee;
}

.follow-nav-btn {
  flex: 1;
  background: #333;
  color: #fff;
  border: none;
  padding: 12px;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.follow-nav-btn:hover {
  opacity: 0.9;
}

.follow-nav-btn.followed {
  background: #eee;
  color: #999;
}

.icon-chat-nav {
  width: 16px;
  height: 16px;
  background-color: currentColor;
  -webkit-mask: url('../static/icon/comment.svg') no-repeat center/contain;
  mask: url('../static/icon/comment.svg') no-repeat center/contain;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  width: 400px;
  max-width: 90%;
}

.modal-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  text-align: center;
}

.form-item {
  margin-bottom: 16px;
}

.form-item label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #333;
}

.form-input, .form-textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #eee;
  border-radius: 4px;
}

.form-textarea {
  resize: none;
  height: 80px;
}

.avatar-upload {
  text-align: center;
  position: relative;
  cursor: pointer;
}

.edit-avatar-preview {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #eee;
}

.avatar-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}

.radio-group label {
  display: inline-flex;
  align-items: center;
  margin-right: 16px;
  cursor: pointer;
}

.radio-group input {
  margin-right: 4px;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.btn {
  padding: 8px 16px;
  border-radius: 4px;
  border: 1px solid #ccc;
  background: #fff;
  cursor: pointer;
}

.btn.primary {
  background: #333;
  color: #fff;
  border-color: #333;
}

.avatar-wrapper {
  position: relative;
  width: 80px;
  height: 80px;
}

.edit-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.2s;
}

.avatar-wrapper:hover .edit-overlay {
  opacity: 1;
}

.edit-icon {
  margin-left: 4px;
  color: #999;
  font-size: 12px;
}

.profile-container {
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
  max-width: 1440px;
  margin: 0 auto;
  display: flex;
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

.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

.header-right {
  width: 240px;
  display: flex;
  justify-content: flex-end;
}

.search-box {
  position: relative;
  width: 100%;
  max-width: 550px;
}

.search-input {
  width: 100%;
  padding: 9px 44px 9px 18px;
  border: 1px solid #e0e0e0;
  border-radius: 22px;
  font-size: 15px;
}

.search-icon {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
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
}

.message-icon {
  cursor: pointer;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-menu {
  position: absolute;
  right: 0;
  top: 110%;
  width: 140px;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  padding: 8px 0;
  z-index: 101;
}

.user-menu-item {
  padding: 10px 12px;
  text-align: center;
  cursor: pointer;
}

.user-menu-item:hover {
  background: #f7f7f7;
}

.login-btn {
  padding: 7px 15px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 7px;
  cursor: pointer;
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

/* 选中态样式 */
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

.nav-icon svg {
  width: 16px;
  height: 16px;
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

.content-main {
  flex: 1;
  background-color: #fff;
  border-radius: 8px;
  /* padding: 20px; Remove padding to allow full width lines */
  padding-bottom: 20px;
  overflow-y: auto; /* 允许垂直滚动 */
  overflow-x: hidden; /* 隐藏水平滚动条 */
  -ms-overflow-style: none; /* IE and Edge */
  scrollbar-width: none; /* Firefox */
}

/* 隐藏 Webkit 浏览器的滚动条 */
.content-main::-webkit-scrollbar {
  display: none;
}

.profile-header {
  /* background: #fff; Removed */
  /* border-radius: 10px; Removed */
  padding: 20px 20px 0 20px; /* Keep padding but remove bottom margin */
  margin-bottom: 20px;
}

.profile-info {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 20px;
}

.profile-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #eee;
}

.profile-details {
  flex: 1;
}

.profile-name {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
}

.profile-intro {
  font-size: 14px;
  color: #666;
}

.profile-stats {
  display: flex;
  padding-top: 20px;
  padding-bottom: 20px;
  border-bottom: 4px solid #f5f5f5;
  margin: 0 -20px;
}

.profile-stat-item {
  text-align: center;
  flex: 1;
}

.stat-num {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.tabs {
  display: flex;
  margin: 20px;
  padding: 3px;
  background-color: #f5f5f5;
  border-radius: 6px;
  /* border-bottom: 1px solid #eee; Removed */
}

.tab-item {
  flex: 1;
  background: transparent;
  border: none;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  padding: 8px 0;
  border-radius: 4px;
  transition: all 0.2s;
  text-align: center;
}

.tab-item.active {
  color: #333;
  font-weight: 600;
  background-color: #fff;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  /* border-bottom: 2px solid #333; Removed */
}

.post-card {
  /* background: #fff; Removed */
  /* border-radius: 10px; Removed */
  padding: 20px;
  margin-bottom: 0; /* Removed margin */
  border-bottom: 4px solid #f5f5f5; /* Add separator line */
}

.post-card:last-child {
  border-bottom: none;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.post-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.post-author {
  font-size: 14px;
  font-weight: 600;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.post-content {
  font-size: 14px;
  color: #333;
  margin-bottom: 12px;
  line-height: 1.6;
}

.post-images {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

/* 单张图片：保持原比例，不拉伸 */
.post-images.image-grid-1 .post-image-wrapper {
  flex: none;
  width: auto;
  max-width: 100%;
}

.post-images.image-grid-1 .post-image {
  height: 214px;
  width: auto;
  object-fit: contain;
}

/* 两张图片：保持原比例，不拉伸 */
.post-images.image-grid-2 .post-image-wrapper {
  flex: none;
  width: auto;
  max-width: calc(50% - 4px);
}

.post-images.image-grid-2 .post-image {
  height: 214px;
  width: auto;
  max-width: 100%;
  object-fit: contain;
}

/* 三张及以上：平分宽度 */
.post-image-wrapper {
  position: relative;
  height: 214px;
  flex: 1;
  min-width: 0;
  border-radius: 6px;
  overflow: hidden;
}

.post-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-count {
  position: absolute;
  top: 8px;
  right: 8px;
  background-color: rgba(0, 0, 0, 0.6);
  color: #fff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  min-height: 24px;
}

.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex: 1;
}

.tag {
  background: #f5f5f5;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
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
  width: 16px;
  height: 16px;
  display: inline-block;
  background-color: currentColor;
  vertical-align: middle;
}

.icon-like {
  -webkit-mask: url('../static/icon/like.svg') no-repeat center / contain;
  mask: url('../static/icon/like.svg') no-repeat center / contain;
}

.icon-comment {
  -webkit-mask: url('../static/icon/comment.svg') no-repeat center / contain;
  mask: url('../static/icon/comment.svg') no-repeat center / contain;
  -webkit-mask-size: 120% 120%;
  mask-size: 120% 120%;
}

.wanted-list {
  display: flex;
  flex-direction: column;
}

.wanted-card {
  /* background: #fff; Removed */
  /* border-radius: 10px; Removed */
  padding: 20px;
  margin-bottom: 0;
  border-bottom: 4px solid #f5f5f5;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.wanted-card:last-child {
  border-bottom: none;
}

.wanted-content-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 75px;
}

.wanted-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.wanted-category {
  font-size: 12px;
  color: #999;
  background: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.wanted-money {
  color: #ff4d4f;
  font-weight: 600;
  font-size: 14px;
}

.wanted-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  line-height: 1.4;
}

.wanted-user {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: auto;
}

.wanted-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
}

.wanted-nick {
  font-size: 12px;
  color: #666;
}

.wanted-image-thumb {
  width: 100px;
  height: 75px;
  object-fit: cover;
  border-radius: 6px;
  background: #f5f5f5;
  flex-shrink: 0;
}

/* 订单列表样式 */
.order-list {
  display: flex;
  flex-direction: column;
}

.order-card {
  padding: 20px;
  margin-bottom: 0;
  border-bottom: 4px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.2s;
}

.order-card:hover {
  background: #fafafa;
}

.order-card:last-child {
  border-bottom: none;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-id {
  font-size: 12px;
  color: #999;
}

.order-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 500;
}

.order-status.status-0 {
  background: #fff3e0;
  color: #f57c00;
}

.order-status.status-1 {
  background: #e3f2fd;
  color: #1976d2;
}

.order-status.status-2 {
  background: #e8f5e9;
  color: #388e3c;
}

.order-status.status-3 {
  background: #fce4ec;
  color: #c2185b;
}

.order-info {
  margin-bottom: 12px;
}

.order-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.order-detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-role {
  font-size: 13px;
  color: #666;
  background: #f5f5f5;
  padding: 2px 8px;
  border-radius: 4px;
}

.order-money {
  font-size: 16px;
  font-weight: 600;
  color: #ff4d4f;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-action {
  font-size: 13px;
  color: #333;
  font-weight: 500;
}

.empty-state {
  padding: 20px 0;
  text-align: center;
  color: #999;
  font-size: 14px;
  border-top: 4px solid #f5f5f5;
}

.loading {
  text-align: center;
  padding: 20px;
  color: #999;
}

/* Follow List Styles */
.follow-list-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0;
}

.follow-header {
  padding: 10px 20px;
}

.back-btn {
  background: #f5f5f5;
  border: none;
  font-size: 14px;
  cursor: pointer;
  color: #333;
  padding: 6px 12px;
  border-radius: 4px;
}

.follow-tabs {
  display: flex;
  border-bottom: 1px solid #eee;
  background: #f5f5f5;
  border-radius: 6px;
  margin: 0 20px 10px 20px;
}

.follow-tab {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  cursor: pointer;
  font-size: 14px;
  color: #666;
}

.follow-tab.active {
  color: #333;
  font-weight: 600;
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.follow-search {
  padding: 10px 20px;
}

.search-box-inner {
  position: relative;
  background: #f5f5f5;
  border-radius: 4px;
  display: flex;
  align-items: center;
}

.search-icon-inner {
  margin-left: 10px;
}

.follow-search-input {
  width: 100%;
  padding: 10px;
  border: none;
  background: transparent;
  outline: none;
  font-size: 14px;
}

.follow-list {
  flex: 1;
  overflow-y: auto;
  -ms-overflow-style: none; /* IE and Edge */
  scrollbar-width: none; /* Firefox */
}

/* 隐藏 .follow-list 的滚动条 */
.follow-list::-webkit-scrollbar {
  display: none;
}

.follow-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #f5f5f5;
}

.follow-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 12px;
  object-fit: cover;
}

.follow-info {
  flex: 1;
}

.follow-username {
  font-size: 14px;
  color: #14191e;
  font-weight: 600;
  margin-bottom: 4px;
}

.follow-intro {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}

.follow-action-btn {
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  border: none;
  background: #f5f5f5;
  color: #666;
}

.follow-action-btn.active {
  background: #333;
  color: #fff;
}
</style>
