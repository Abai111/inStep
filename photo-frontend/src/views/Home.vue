<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <div class="logo-section">
            <img alt="logo" class="logo-icon" src="../static/icon/camera_icon_151980.svg">
            <span class="platform-name">合拍</span>
          </div>
        </div>
        <div class="header-center">
          <div ref="searchBoxRef" class="search-box">
            <input
                v-model="searchKeyword"
                class="search-input"
                placeholder="搜索内容"
                type="text"
                @focus="showSearchDrawer = true"
                @keyup.enter="handleSearch"
            />
            <span class="search-icon" @click="handleSearch">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <circle cx="7" cy="7" r="5" stroke="currentColor" stroke-width="1.5"/>
                <path d="M11 11L14 14" stroke="currentColor" stroke-linecap="round" stroke-width="1.5"/>
              </svg>
            </span>

            <!-- 搜索抽屉 -->
            <transition name="drawer">
              <div v-if="showSearchDrawer" class="search-drawer">
                <!-- 历史搜索 -->
                <div v-if="searchHistory.length > 0" class="drawer-section">
                  <div class="section-header">
                    <span class="section-title">历史搜索</span>
                    <span class="clear-btn" @click="clearHistory">清空</span>
                  </div>
                  <div class="keyword-list">
                    <span
                        v-for="(keyword, index) in searchHistory"
                        :key="index"
                        class="keyword-tag"
                        @click="searchByKeyword(keyword)"
                    >
                      {{ keyword }}
                    </span>
                  </div>
                </div>

                <!-- 热门搜索 -->
                <div v-if="hotKeywords.length > 0" class="drawer-section">
                  <div class="section-header">
                    <span class="section-title">热门搜索</span>
                  </div>
                  <div class="hot-keyword-list">
                    <div
                        v-for="(keyword, index) in hotKeywords"
                        :key="index"
                        class="hot-keyword-item"
                        @click="searchByKeyword(keyword)"
                    >
                      {{ keyword }}
                    </div>
                  </div>
                </div>
              </div>
            </transition>
          </div>
        </div>
        <div class="header-right">
          <button v-if="!currentUser" class="login-btn" @click="openLogin">登录</button>
          <div v-else class="user-info">
            <div class="user-trigger" @click.stop="toggleUserMenu">
              <img :src="getAvatarUrl(currentUser && currentUser.avatar)" alt="avatar" class="user-avatar"
                   @error="handleAvatarError"/>
              <span class="username">{{ (currentUser && currentUser.nickName) || `用户${currentUser.userId}` }}</span>
            </div>
            <span class="message-icon" @click.stop="openChat">
              <svg fill="none" height="20" viewBox="0 0 20 20" width="20" xmlns="http://www.w3.org/2000/svg">
                <path d="M2 5L10 10L18 5M2 5H18V15H2V5Z" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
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

    <div v-if="showLogin" class="modal-mask">
      <div class="modal">
        <div class="modal-header">
          <button :class="['tab-item', { active: loginTab === 'code' }]" @click="switchLoginTab('code')">验证码登录
          </button>
          <button :class="['tab-item', { active: loginTab === 'password' }]" @click="switchLoginTab('password')">
            密码登录
          </button>
          <button class="modal-close" @click="closeLogin">×</button>
        </div>
        <div class="modal-body">
          <div class="form-item">
            <input v-model.trim="loginPhone" class="input" placeholder="请输入手机号" type="text"/>
          </div>
          <div v-if="loginTab === 'code'" class="form-item code-row">
            <input v-model.trim="loginCode" class="input" placeholder="请输入验证码" type="text"/>
            <button :disabled="codeCooldown>0" class="code-btn" @click="sendCode">
              {{ codeCooldown > 0 ? `${codeCooldown}s` : '获取验证码' }}
            </button>
          </div>
          <div v-else class="form-item">
            <input v-model.trim="loginPassword" class="input" placeholder="请输入密码" type="password"/>
          </div>
          <button class="primary-btn" @click="submitLogin">登录/注册</button>
        </div>
      </div>
    </div>

    <div v-if="showSetPassword" class="modal-mask">
      <div class="modal">
        <div class="modal-header">
          <div class="modal-title">设置密码</div>
          <button class="modal-close" @click="showSetPassword = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-item">
            <input v-model.trim="newPassword" class="input" placeholder="请输入新密码" type="password"/>
          </div>
          <div class="form-item">
            <input v-model.trim="confirmPassword" class="input" placeholder="请再次输入新密码" type="password"/>
          </div>
          <button class="primary-btn" @click="submitSetPassword">确定</button>
        </div>
      </div>
    </div>

    <transition name="fade">
      <div v-if="toast.visible" class="toast-mask">
        <div class="toast-box">{{ toast.message }}</div>
      </div>
    </transition>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧边栏 -->
      <aside class="sidebar-left">
        <nav class="sidebar-nav">
          <a :class="['nav-item', { active: !detailPostId && !wantedMode && !isSearchMode }]" href="#"
             @click.prevent="goHomeList">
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
          <a :class="['nav-item', { active: !detailPostId && wantedMode && !isSearchMode } ]" href="#"
             @click.prevent="goWantedList">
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
      <main ref="contentMainRef" class="content-main">
        <PostDetail v-if="detailPostId" :postId="detailPostId" @back="closeDetail"/>
        <template v-else-if="wantedMode">
          <div class="tabs">
            <button :class="['tab-item', { active: filterWantedType === 'all' }]" @click="switchWantedType('all')">
              全部
            </button>
            <button :class="['tab-item', { active: filterWantedType === 'mutual' }]"
                    @click="switchWantedType('mutual')">互勉
            </button>
            <button :class="['tab-item', { active: filterWantedType === 'paid' }]" @click="switchWantedType('paid')">
              接单
            </button>
            <button :title="needTypeLabel" class="need-toggle" @click="cycleNeedType">
              <span class="need-text">{{ needTypeLabel }}</span>
              <svg class="need-icon" fill="none" height="14" viewBox="0 0 24 24" width="14"
                   xmlns="http://www.w3.org/2000/svg">
                <path d="M12 5v2a5 5 0 1 1-5 5" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                      stroke-width="1.6"/>
                <path d="M12 5l-2 2M12 5l2 2" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                      stroke-width="1.6"/>
              </svg>
            </button>
          </div>

          <div class="wanted-masonry">
            <div v-for="item in wantedList" :key="item.wantedId" class="wanted-card"
                 @click="openWantedDetail(item.wantedId)">
              <img v-if="item.wantedImagesPath && item.wantedImagesPath.length>0"
                   :src="getImageUrl(item.wantedImagesPath[0].imagePath)" class="wanted-image"
                   @error="handleImageError"/>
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
          <div v-if="wantedLoading" class="loading">加载中...</div>
          <div v-if="!wantedLoading && wantedNoMore && wantedList.length > 0" class="no-more">没有更多了</div>
          <div v-if="!wantedLoading && wantedList.length === 0" class="no-more">暂无数据</div>
        </template>
        <template v-else>
          <!-- 搜索结果模式 - 标签和退出按钮合并 -->
          <div v-if="isSearchMode" class="tabs">
            <button
                :class="['tab-item', { active: searchResultType === 'posts' }]"
                @click="switchSearchType('posts')"
            >
              动态
            </button>
            <button
                :class="['tab-item', { active: searchResultType === 'wanted' }]"
                @click="switchSearchType('wanted')"
            >
              招募
            </button>
            <button
                :class="['tab-item', { active: searchResultType === 'users' }]"
                @click="switchSearchType('users')"
            >
              用户
            </button>
            <button class="exit-search-btn" @click="exitSearchMode">退出搜索</button>
          </div>

          <!-- 标签切换 -->
          <div v-if="!isSearchMode" class="tabs">
            <button
                :class="['tab-item', { active: activeTab === 'follow' }]"
                @click="switchTab('follow')"
            >
              关注
            </button>
            <button
                :class="['tab-item', { active: activeTab === 'latest' }]"
                @click="switchTab('latest')"
            >
              最新
            </button>
            <button
                :class="['tab-item', { active: activeTab === 'hot' }]"
                @click="switchTab('hot')"
            >
              热度
            </button>
          </div>

          <!-- 搜索结果 - 招募列表 -->
          <div v-if="isSearchMode && searchResultType === 'wanted'" class="wanted-masonry">
            <div v-for="item in searchResultList" :key="item.wantedId" class="wanted-card"
                 @click="openWantedDetail(item.wantedId)">
              <div class="wanted-body">
                <div :class="['wanted-need-type', item.needType === 0 ? 'need-model' : 'need-photo']">
                  {{ item.needType === 0 ? '正在招募模特' : '正在招募摄影' }}
                </div>
                <div class="wanted-category">{{ item.categoryName }}</div>
                <div class="wanted-title">{{ item.title || item.content }}</div>
                <div v-if="item.wantedType === 1" class="wanted-money">￥{{ item.money }}</div>
              </div>
              <div class="wanted-user">
                <img :src="getAvatarUrl(item.avatar)" class="wanted-avatar" @error="handleAvatarError"/>
                <span class="wanted-nick">{{ item.nickName }}</span>
              </div>
            </div>
          </div>

          <!-- 搜索结果 - 用户列表 -->
          <div v-else-if="isSearchMode && searchResultType === 'users'" class="user-list">
            <div v-for="user in searchResultList" :key="user.userId" class="user-card"
                 @click="goUserProfile(user.userId)">
              <img :src="getAvatarUrl(user.avatar)" class="user-avatar-large" @error="handleAvatarError"/>
              <div class="user-info-box">
                <div class="user-name-large">{{ user.nickName || `用户${user.userId}` }}</div>
                <div class="user-intro">{{ user.personIntroduction || '这个人很懒，什么都没写' }}</div>
              </div>
              <button v-if="currentUser && user.userId !== currentUser.userId"
                      :class="['user-follow-btn', {'active': !user.haveFocus}]"
                      @click.stop="handleFollowUser(user)">
                {{
                  (user.haveFocus && user.isFan) ? '互相关注' : (user.haveFocus ? '已关注' : (user.isFan ? '回关' : '关注'))
                }}
              </button>
            </div>
          </div>

          <!-- 帖子列表（正常模式或搜索动态） -->
          <div v-else class="post-list">
            <div
                v-for="post in (isSearchMode ? searchResultList : postList)"
                :key="post.postId || post.wantedId || post.userId"
                class="post-card"
                @click="openDetail(post.postId)"
            >
              <div class="post-header">
                <img
                    :alt="post.nickName || `用户${post.userId}`"
                    :src="getAvatarUrl(post.avatar)"
                    class="post-avatar"
                    @error="handleAvatarError"
                />
                <span class="post-author">{{ post.nickName || `用户${post.userId}` }}</span>
              </div>
              <h3 class="post-title">{{ post.title }}</h3>
              <p class="post-content">{{ post.content }}</p>
              <div
                  v-if="post.imagePath && post.imagePath.length > 0"
                  :class="getImageGridClass(post.imagePath.length)"
                  class="post-images"
              >
                <div
                    v-for="(img, index) in post.imagePath.slice(0, 3)"
                    :key="img.imageId"
                    class="post-image-wrapper"
                >
                  <img
                      :alt="post.title"
                      :src="getImageUrl(img.imagePath)"
                      class="post-image"
                      @error="handleImageError"
                  />
                  <span
                      v-if="index === 2 && post.imagePath.length > 3"
                      class="image-count"
                  >
                  共{{ post.imagePath.length }}张图片
                </span>
                </div>
              </div>
              <div class="post-footer">
                <div class="post-tags">
                <span
                    v-for="tag in getTags(post.tags)"
                    :key="tag"
                    class="tag"
                >
                  {{ tag }}
                </span>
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
            <div v-if="isSearchMode ? searchLoading : loading" class="loading">加载中...</div>
            <div v-if="isSearchMode && searchNoMore" class="no-more">没有更多了</div>
            <div v-if="!isSearchMode && !loading && noMore && postList.length > 0" class="no-more">没有更多了</div>
            <div v-if="!isSearchMode && !loading && postList.length === 0" class="no-more">暂无数据</div>
          </div>
        </template>
      </main>

      <!-- 右侧边栏 -->
      <aside class="sidebar-right">
        <div class="category-header">
          <h3 class="category-title">分类</h3>
        </div>
        <div class="category-content-scrollable">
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
              <button :class="['view-btn', { active: selectedCategoryId === category.categoryId }]"
                      @click="selectCategory(category.categoryId)">
                {{ selectedCategoryId === category.categoryId ? '取消' : '查看' }}
              </button>
            </li>
          </ul>
        </div>
        <div v-if="categoryTotalCount > 1" class="category-pagination">
          <button :disabled="categoryPageNo <= 1" class="cat-page-btn"
                  @click="handleCategoryPageChange(categoryPageNo - 1)">
            &lt;
          </button>
          <span class="cat-page-info">{{ categoryPageNo }}/{{ categoryTotalCount }}</span>
          <button :disabled="categoryPageNo >= categoryTotalCount" class="cat-page-btn"
                  @click="handleCategoryPageChange(categoryPageNo + 1)">
            &gt;
          </button>
        </div>
      </aside>
    </div>
  </div>
</template>

<script>
import {computed, nextTick, onMounted, onUnmounted, reactive, ref} from 'vue'
import PostDetail from './PostDetail.vue'
import {getFollowPostList, getPostList} from '../api/post'
import {getCategoryList} from '../api/category'
import {autoLogin, getSmsCode as getSmsCodeApi, loginByPassword, logout, registerLoginByCode} from '../api/account'
import {cancelFocus, focusUser, updateUserInfo} from '../api/userCenter'
import {findWantedListByParam} from '../api/wanted'
import {getHotKeywords, getSearchHistory, searchPosts, searchUsers, searchWanted} from '../api/search'
import {getPendingOrders} from '../api/order'

export default {
  name: 'Home',
  components: {PostDetail},
  setup() {
    const activeTab = ref('latest')
    const postList = ref([])
    const categoryList = ref([])
    const categoryPageNo = ref(1)
    const categoryPageSize = ref(8)
    const categoryTotalCount = ref(0)
    const loading = ref(false)
    const noMore = ref(false)
    const pageNo = ref(1)
    const pageSize = ref(10)
    const postPageTotal = ref(0)
    const contentMainRef = ref(null)
    const listScrollTop = ref(0)
    const wantedScrollTop = ref(0)
    const selectedCategoryId = ref(null)
    const detailPostId = ref(null)
    const wantedMode = ref(false)

    // 招募模块状态
    const wantedList = ref([])
    const wantedLoading = ref(false)
    const wantedNoMore = ref(false)
    const wantedPageNo = ref(1)
    const wantedPageSize = ref(15)
    const wantedPageTotal = ref(0)
    // 招募筛选：类型（全部/互勉/接单）与对象（摄影/模特/随便）
    const filterWantedType = ref('all') // all | mutual(0) | paid(1)
    const filterNeedType = ref('any')   // any | photo(1) | model(0)
    const currentUser = ref(null)

    // 登录弹窗
    const showLogin = ref(false)
    const loginTab = ref('code')
    const loginPhone = ref('')
    const loginCode = ref('')
    const loginPassword = ref('')
    const codeCooldown = ref(0)
    let codeTimer = null

    // 中央提示 Toast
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

    // 右上角用户菜单
    const userMenuOpen = ref(false)

    // 设置密码弹窗
    const showSetPassword = ref(false)
    const newPassword = ref('')
    const confirmPassword = ref('')

    // 搜索相关
    const searchKeyword = ref('')
    const showSearchDrawer = ref(false)
    const searchHistory = ref([])
    const hotKeywords = ref([])
    const searchBoxRef = ref(null)
    const isSearchMode = ref(false)
    const searchResultList = ref([])
    const searchResultType = ref('posts')
    const searchLoading = ref(false)
    const searchNoMore = ref(false)
    const searchPageNo = ref(1)

    // 待办订单
    const pendingOrders = ref([])

    // 获取图片完整URL
    const getImageUrl = (path) => {
      if (!path) return ''
      // 使用 /web/file/getResource 接口获取图片（路径参数方式）
      return `/web/file/getResource/${path}`
    }

    // 获取头像URL
    const getAvatarUrl = (avatar) => {
      if (!avatar) {
        // 如果头像为空，使用默认头像路径
        return '/web/file/getResource/image/avatar/default.jpg'
      }
      // 使用 /web/file/getResource 接口获取头像（路径参数方式）
      return `/web/file/getResource/${avatar}`
    }

    // 头像加载错误处理
    const handleAvatarError = (e) => {
      // 设置为默认头像
      e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMzIiIGhlaWdodD0iMzIiIHZpZXdCb3g9IjAgMCAzMiAzMiIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48Y2lyY2xlIGN4PSIxNiIgY3k9IjE2IiByPSIxNiIgZmlsbD0iI2UwZTBlMCIvPjxwYXRoIGQ9Ik0xNiAxMEMxOC4yMDkxIDEwIDIwIDguMjA5MTQgMjAgNkMyMCAzLjc5MDg2IDE4LjIwOTEgMiAxNiAyQzEzLjc5MDkgMiAxMiAzLjc5MDg2IDEyIDZDMTIgOC4yMDkxNCAxMy43OTA5IDEwIDE2IDEwWk0xNiAxMkMxMi42ODYzIDEyIDEwIDE0LjY4NjMgMTAgMThWMjBIMjJWMThDMjIgMTQuNjg2MyAxOS4zMTM3IDEyIDE2IDEyWiIgZmlsbD0iIzk5OTk5OSIvPjwvc3ZnPg=='
    }

    // 解析tags
    const getTags = (tags) => {
      if (!tags) return []
      // 同时支持中文逗号和英文逗号分隔
      return tags.split(/[，,]/).filter(tag => tag.trim())
    }

    // 获取图片网格类名
    const getImageGridClass = (imageCount) => {
      if (imageCount === 1) return 'image-grid-1'
      if (imageCount === 2) return 'image-grid-2'
      return 'image-grid-3'
    }

    // 图片加载错误处理
    const handleImageError = (e) => {
      e.target.src = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2UwZTBlMCIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LXNpemU9IjE0IiBmaWxsPSIjOTk5IiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBkeT0iLjNlbSI+5Zu+54mH5pyq5Yqg6L29PC90ZXh0Pjwvc3ZnPg=='
    }

    // 打开/关闭登录弹窗
    const resetLoginFields = () => {
      loginPhone.value = ''
      loginCode.value = ''
      loginPassword.value = ''
      loginTab.value = 'code'
      if (codeTimer) {
        clearInterval(codeTimer)
        codeTimer = null
      }
      codeCooldown.value = 0
    }

    const openLogin = () => {
      resetLoginFields()
      showLogin.value = true
    }

    const closeLogin = () => {
      showLogin.value = false
      resetLoginFields()
    }

    const switchLoginTab = (tab) => {
      if (loginTab.value === tab) return
      loginTab.value = tab
      loginCode.value = ''
      loginPassword.value = ''
    }

    // 发送验证码
    const sendCode = async () => {
      if (codeCooldown.value > 0) return
      if (!/^1\d{10}$/.test(loginPhone.value)) {
        showToast('请输入有效的手机号')
        return
      }
      try {
        await getSmsCodeApi(loginPhone.value)
        codeCooldown.value = 60
        codeTimer = setInterval(() => {
          codeCooldown.value--
          if (codeCooldown.value <= 0) {
            clearInterval(codeTimer)
            codeTimer = null
            codeCooldown.value = 0
          }
        }, 1000)
      } catch (e) {
        showToast((e && e.message) || '发送验证码失败')
      }
    }

    // 打开招募详情（新窗口）
    const openWantedDetail = (wantedId) => {
      try {
        const url = new URL(window.location.href)
        url.searchParams.set('wantedId', wantedId)
        window.open(url.toString(), '_blank')
      } catch (e) {
        window.open(window.location.pathname + `?wantedId=${wantedId}`, '_blank')
      }
    }

    // 登录/注册（验证码 或 密码）
    const submitLogin = async () => {
      if (!/^1\d{10}$/.test(loginPhone.value)) {
        showToast('请输入有效的手机号')
        return
      }
      try {
        if (loginTab.value === 'code') {
          if (!loginCode.value) {
            showToast('请输入验证码')
            return
          }
          const res = await registerLoginByCode({phone: loginPhone.value, checkCode: loginCode.value})
          if (res && res.tokenUserInfoDto) {
            const token = res.tokenUserInfoDto.token
            if (token) window.localStorage.setItem('token', token)
            currentUser.value = res.tokenUserInfoDto
            try {
              window.localStorage.setItem('tokenUserInfoDto', JSON.stringify(res.tokenUserInfoDto))
            } catch (e) {
            }
            closeLogin()
            if (res.firstLoginFlag) {
              showSetPassword.value = true
            }
          }
        } else {
          if (!loginPassword.value) {
            showToast('请输入密码')
            return
          }
          const res = await loginByPassword({phone: loginPhone.value, password: loginPassword.value})
          if (res && res.token) {
            window.localStorage.setItem('token', res.token)
            currentUser.value = res
            try {
              window.localStorage.setItem('tokenUserInfoDto', JSON.stringify(res))
            } catch (e) {
            }
            closeLogin()
          }
        }
      } catch (e) {
        showToast((e && e.message) || '请求失败')
      }
    }

    const openSetPassword = () => {
      showSetPassword.value = true
    }

    const submitSetPassword = async () => {
      if (!newPassword.value || newPassword.value !== confirmPassword.value) {
        showToast('两次输入的密码不一致')
        return
      }
      try {
        await updateUserInfo({password: newPassword.value})
        showSetPassword.value = false
        newPassword.value = ''
        confirmPassword.value = ''
      } catch (e) {
        showToast((e && e.message) || '设置密码失败')
      }
    }

    const handleLogout = async () => {
      try {
        const token = window.localStorage.getItem('token')
        if (token) {
          await logout(token)
        }
      } catch (e) {
        // ignore
      } finally {
        window.localStorage.removeItem('token')
        window.localStorage.removeItem('tokenUserInfoDto')
        currentUser.value = null
      }
    }

    // 获取图片 URL
    const getImageSrc = (path) => {
      if (!path) return ''
      // 使用 web 模块的文件服务
      return `/web/file/getResource/${path}`
    }

    // 加载分类列表
    const loadCategoryList = async (page = 1) => {
      try {
        const res = await getCategoryList({
          pageNo: page,
          pageSize: categoryPageSize.value
        })
        if (res && res.list) {
          categoryList.value = res.list
          categoryPageNo.value = res.pageNo || page
          // 计算总页数：如果后端返回pageTotal则使用，否则根据totalCount计算
          if (res.pageTotal) {
            categoryTotalCount.value = res.pageTotal
          } else if (res.totalCount) {
            categoryTotalCount.value = Math.ceil(res.totalCount / categoryPageSize.value)
          } else {
            categoryTotalCount.value = 1
          }
        }
      } catch (error) {
        console.error('加载分类失败:', error)
      }
    }

    const handleCategoryPageChange = (page) => {
      // 假设 totalCount 是总页数或者计算总页数
      // 如果后端返回的是 totalCount (总条数)，则需要计算 pageTotal
      // 如果后端返回的是 pageTotal (总页数)，则直接用
      // 暂且假设 categoryTotalCount 是总页数，参考帖子列表的实现
      const totalPage = categoryTotalCount.value
      if (page < 1 || page > totalPage || page === categoryPageNo.value) return
      loadCategoryList(page)
    }

    // 加载帖子列表
    const loadPostList = async (page = 1, append = false) => {
      if (loading.value) return
      loading.value = true
      try {
        const params = {
          pageNo: page,
          pageSize: pageSize.value,
          orderBy: 'post_time desc'
        }

        if (selectedCategoryId.value) {
          params.categoryId = selectedCategoryId.value
        }

        let res
        if (activeTab.value === 'follow') {
          res = await getFollowPostList(params)
        } else if (activeTab.value === 'latest') {
          res = await getPostList(params)
        } else if (activeTab.value === 'hot') {
          // 热度排序
          params.orderBy = 'heat desc'
          res = await getPostList(params)
        } else {
          res = await getPostList(params)
        }

        if (res && res.list) {
          if (append) {
            postList.value = [...postList.value, ...res.list]
          } else {
            postList.value = res.list
          }
          pageNo.value = res.pageNo || page
          postPageTotal.value = res.pageTotal || 0
          // 检查是否还有更多数据
          noMore.value = pageNo.value >= postPageTotal.value
        } else {
          if (!append) {
            postList.value = []
          }
          postPageTotal.value = 0
          noMore.value = true
        }
      } catch (error) {
        console.error('加载帖子失败:', error)
      } finally {
        loading.value = false
        if (!append && contentMainRef.value) {
          contentMainRef.value.scrollTo({top: 0, behavior: 'auto'})
        }
      }
    }

    // 滚动加载更多帖子
    const loadMorePosts = () => {
      if (loading.value || noMore.value) return
      const nextPage = pageNo.value + 1
      if (nextPage > postPageTotal.value) {
        noMore.value = true
        return
      }
      loadPostList(nextPage, true)
    }

    // 处理滚动事件
    const handleScroll = (e) => {
      if (detailPostId.value || isSearchMode.value) return
      const container = e.target
      const scrollTop = container.scrollTop
      const scrollHeight = container.scrollHeight
      const clientHeight = container.clientHeight
      // 距离底部100px时触发加载
      if (scrollTop + clientHeight >= scrollHeight - 100) {
        if (wantedMode.value) {
          loadMoreWanted()
        } else {
          loadMorePosts()
        }
      }
    }

    // 切换标签
    const switchTab = (tab) => {
      if (activeTab.value === tab) return
      activeTab.value = tab
      loadPostList(1)
    }

    const selectCategory = (categoryId) => {
      if (isSearchMode.value) {
        exitSearchMode()
      }
      const nextId = selectedCategoryId.value === categoryId ? null : categoryId
      if (selectedCategoryId.value === nextId) return
      selectedCategoryId.value = nextId

      // 无论当前是否在详情页，点击分类后都回到列表视图
      if (detailPostId.value) {
        detailPostId.value = null
        // 移除 URL 中的 postId，避免刷新后又进入详情
        try {
          const url = new URL(window.location.href)
          url.searchParams.delete('postId')
          window.history.pushState({}, '', url.toString())
        } catch (e) {
        }
      }

      if (wantedMode.value) {
        // 招募模式下使用分类筛选招募列表
        wantedList.value = []
        wantedPageNo.value = 1
        wantedNoMore.value = false
        loadWantedList(1)
      } else {
        // 社区内容模式
        postList.value = []
        pageNo.value = 1
        noMore.value = false
        loadPostList(1)
      }
    }

    // 打开/关闭帖子详情
    const openDetail = (postId) => {
      // 记录当前模块的滚动位置
      const el = contentMainRef.value
      if (el) {
        if (wantedMode.value) wantedScrollTop.value = el.scrollTop || 0
        else listScrollTop.value = el.scrollTop || 0
      }

      detailPostId.value = postId
      // 进入详情后回到顶部，便于从图片开始浏览
      if (el) el.scrollTo({top: 0, behavior: 'auto'})

      // 将当前帖子ID写入URL，便于从其他页面返回时恢复到详情页
      try {
        const url = new URL(window.location.href)
        url.searchParams.set('postId', String(postId))
        window.history.pushState({}, '', url.toString())
      } catch (e) {
      }
    }

    const closeDetail = () => {
      detailPostId.value = null
      // 等待列表重新渲染后再恢复滚动位置（根据当前模式选择对应的scrollTop）
      nextTick(() => {
        const el = contentMainRef.value
        if (!el) return
        requestAnimationFrame(() => {
          const target = wantedMode.value ? wantedScrollTop.value : listScrollTop.value
          el.scrollTo({top: target || 0, behavior: 'auto'})
        })
      })
    }

    // 左侧“社区内容”点击：返回首页并恢复滚动位置，不重新请求
    const goHomeList = () => {
      if (isSearchMode.value) {
        exitSearchMode()
      }
      wantedMode.value = false
      if (detailPostId.value) {
        closeDetail()
      } else {
        const el = contentMainRef.value
        if (el) {
          requestAnimationFrame(() => {
            el.scrollTo({top: listScrollTop.value || 0, behavior: 'auto'})
          })
        }
      }
    }

    // 进入合作招募模块
    const goWantedList = () => {
      if (isSearchMode.value) {
        exitSearchMode()
      }
      wantedMode.value = true
      if (detailPostId.value) {
        closeDetail()
      } else {
        // 首次进入时加载
        if (wantedList.value.length === 0) {
          loadWantedList(1)
        } else {
          const el = contentMainRef.value
          if (el) {
            requestAnimationFrame(() => {
              el.scrollTo({top: wantedScrollTop.value || 0, behavior: 'auto'})
            })
          }
        }
      }
    }

    const switchWantedType = (type) => {
      if (filterWantedType.value === type) return
      filterWantedType.value = type
      loadWantedList(1)
    }

    const switchNeedType = (type) => {
      if (filterNeedType.value === type) return
      filterNeedType.value = type
      loadWantedList(1)
    }

    // 右侧切换按钮：在 摄影 -> 模特 -> 随便看看 之间循环
    const cycleNeedType = () => {
      const order = ['photo', 'model', 'any']
      const idx = order.indexOf(filterNeedType.value)
      const next = order[(idx + 1) % order.length]
      switchNeedType(next)
    }

    const needTypeLabel = computed(() => {
      if (filterNeedType.value === 'photo') return '我是摄影'
      if (filterNeedType.value === 'model') return '我是模特'
      return '随便看看'
    })

    const loadWantedList = async (page = 1, append = false) => {
      if (wantedLoading.value) return
      wantedLoading.value = true
      try {
        const params = {
          pageNo: page,
          pageSize: wantedPageSize.value
        }
        // 排除当前登录用户的招募
        if (currentUser.value && currentUser.value.userId) {
          params.excludeUserId = currentUser.value.userId
        }
        // 分类筛选（共用右侧分类）
        if (selectedCategoryId.value) params.categoryId = selectedCategoryId.value
        // 招募类型筛选：0互勉 1接单
        if (filterWantedType.value === 'mutual') params.wantedType = 0
        else if (filterWantedType.value === 'paid') params.wantedType = 1
        // 需求对象筛选：0模特 1摄影
        if (filterNeedType.value === 'model') params.needType = 0
        else if (filterNeedType.value === 'photo') params.needType = 1
        // 只查询正在招募中的招募信息（status=0）
        params.status = 0

        const res = await findWantedListByParam(params)
        if (res && res.list) {
          if (append) {
            wantedList.value = [...wantedList.value, ...res.list]
          } else {
            wantedList.value = res.list
          }
          wantedPageNo.value = res.pageNo || page
          wantedPageTotal.value = res.pageTotal || 0
          // 检查是否还有更多数据
          wantedNoMore.value = wantedPageNo.value >= wantedPageTotal.value
        } else {
          if (!append) {
            wantedList.value = []
          }
          wantedPageTotal.value = 0
          wantedNoMore.value = true
        }
      } finally {
        wantedLoading.value = false
        if (!append && contentMainRef.value) {
          contentMainRef.value.scrollTo({top: 0, behavior: 'auto'})
        }
      }
    }

    // 滚动加载更多合作招募
    const loadMoreWanted = () => {
      if (wantedLoading.value || wantedNoMore.value) return
      const nextPage = wantedPageNo.value + 1
      if (nextPage > wantedPageTotal.value) {
        wantedNoMore.value = true
        return
      }
      loadWantedList(nextPage, true)
    }

    const closeUserMenu = () => {
      userMenuOpen.value = false
    }
    const toggleUserMenu = () => {
      userMenuOpen.value = !userMenuOpen.value
    }
    const goProfile = () => {
      if (currentUser.value) {
        window.location.href = `/?userId=${currentUser.value.userId}`
      }
    }

    const goUserProfile = (userId) => {
      window.location.href = `/?userId=${userId}`
    }

    // 处理用户关注/取消关注
    const handleFollowUser = async (user) => {
      if (!currentUser.value || user.userId === currentUser.value.userId) return
      try {
        if (user.haveFocus) {
          await cancelFocus(user.userId)
          user.haveFocus = false
          showToast('已取消关注')
        } else {
          await focusUser(user.userId)
          user.haveFocus = true
          showToast('关注成功')
        }
      } catch (e) {
        showToast((e && e.message) || '操作失败')
      }
    }

    // 右上角私信：跳转到聊天界面（使用 /chat 路径）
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

    const goCreatorCenter = () => window.location.href = '/creatorCenter'

    const goPublish = () => window.location.href = '/publish'

    // 搜索相关方法
    const loadSearchHistory = async () => {
      try {
        const res = await getSearchHistory()
        if (res && Array.isArray(res)) {
          searchHistory.value = res
        }
      } catch (e) {
        console.error('加载搜索历史失败', e)
      }
    }

    const loadHotKeywords = async () => {
      try {
        const res = await getHotKeywords(10)
        if (res && Array.isArray(res)) {
          hotKeywords.value = res
        }
      } catch (e) {
        console.error('加载热门搜索失败', e)
      }
    }

    const handleSearch = async () => {
      if (!searchKeyword.value || !searchKeyword.value.trim()) {
        showToast('请输入搜索关键词')
        return
      }
      showSearchDrawer.value = false
      isSearchMode.value = true
      searchResultType.value = 'posts'
      searchPageNo.value = 1
      searchNoMore.value = false
      await loadSearchResults(true)
    }

    const loadSearchResults = async (reset = false) => {
      if (searchLoading.value || searchNoMore.value) return
      if (!searchKeyword.value || !searchKeyword.value.trim()) return

      searchLoading.value = true
      try {
        const keyword = searchKeyword.value.trim()
        const currentPageNo = reset ? 1 : searchPageNo.value
        let res
        let resultData = []

        // 根据搜索类型调用不同的接口
        if (searchResultType.value === 'posts') {
          res = await searchPosts(keyword, currentPageNo, 20)
          resultData = res && res.list ? res.list : []
        } else if (searchResultType.value === 'wanted') {
          res = await searchWanted(keyword, currentPageNo, 20)
          resultData = res && res.list ? res.list : []
        } else if (searchResultType.value === 'users') {
          res = await searchUsers(keyword, currentPageNo, 20)
          resultData = res && res.list ? res.list : []
        }

        if (reset) {
          searchResultList.value = resultData
        } else {
          searchResultList.value.push(...resultData)
        }

        if (resultData.length < 20) {
          searchNoMore.value = true
        }
        if (!reset) {
          searchPageNo.value++
        }
      } catch (error) {
        console.error('搜索失败:', error)
        showToast('搜索失败，请重试')
      } finally {
        searchLoading.value = false
      }
    }

    const switchSearchType = (type) => {
      if (searchResultType.value === type) return
      searchResultType.value = type
      searchPageNo.value = 1
      searchNoMore.value = false
      loadSearchResults(true)
    }

    const exitSearchMode = () => {
      isSearchMode.value = false
      searchKeyword.value = ''
      searchResultList.value = []
      searchPageNo.value = 1
      searchNoMore.value = false
    }

    const searchByKeyword = (keyword) => {
      searchKeyword.value = keyword
      handleSearch()
    }

    const clearHistory = () => {
      searchHistory.value = []
    }

    const closeSearchDrawer = (e) => {
      if (searchBoxRef.value && !searchBoxRef.value.contains(e.target)) {
        showSearchDrawer.value = false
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

    const handlePopState = () => {
      const params = new URLSearchParams(window.location.search)
      const postId = params.get('postId')

      if (postId) {
        detailPostId.value = Number(postId)
      } else {
        if (detailPostId.value) {
          closeDetail()
        }
      }
    }

    onMounted(async () => {
      window.addEventListener('popstate', handlePopState)
      loadCategoryList(1)

      // 立即从 localStorage 读取用户信息（避免招募列表加载时currentUser为null）
      try {
        const savedUser = window.localStorage.getItem('tokenUserInfoDto')
        if (savedUser) {
          currentUser.value = JSON.parse(savedUser)
        }
      } catch (e) {
        console.error('读取用户信息失败:', e)
      }

      // URL 参数解析
      try {
        const urlParams = new URLSearchParams(window.location.search)
        const postIdFromUrl = urlParams.get('postId')
        const userIdFromUrl = urlParams.get('userId')
        const wantedModeQuery = urlParams.get('wantedMode')

        if (wantedModeQuery === '1') {
          wantedMode.value = true
          loadWantedList(1)
        } else {
          loadPostList(1)
          if (postIdFromUrl) {
            detailPostId.value = Number(postIdFromUrl)
          }
        }
      } catch (e) {
        loadPostList(1)
      }

      // 自动登录（若本地已有 token）
      try {
        const token = window.localStorage.getItem('token')
        if (token) {
          const res = await autoLogin()
          if (res && res.token) {
            window.localStorage.setItem('token', res.token)
            currentUser.value = res
          }
        }
      } catch (e) {
      }

      // 加载搜索历史和热词
      loadSearchHistory()
      loadHotKeywords()

      // 加载待办订单
      loadPendingOrders()

      nextTick(() => {
        const container = contentMainRef.value
        if (container) {
          container.addEventListener('scroll', handleScroll)
        }
        document.addEventListener('click', closeUserMenu)
        document.addEventListener('click', closeSearchDrawer)
      })
    })

    onUnmounted(() => {
      window.removeEventListener('popstate', handlePopState)
      const container = contentMainRef.value
      if (container) {
        container.removeEventListener('scroll', handleScroll)
      }
      if (codeTimer) {
        clearInterval(codeTimer)
        codeTimer = null
      }
      if (toastTimer) {
        clearTimeout(toastTimer)
        toastTimer = null
      }
      document.removeEventListener('click', closeUserMenu)
      document.removeEventListener('click', closeSearchDrawer)
    })

    return {
      activeTab,
      postList,
      categoryList,
      categoryPageNo,
      categoryTotalCount,
      handleCategoryPageChange,
      selectedCategoryId,
      detailPostId,
      listScrollTop,
      wantedScrollTop,
      wantedMode,
      wantedList,
      wantedLoading,
      wantedNoMore,
      filterWantedType,
      filterNeedType,
      needTypeLabel,
      cycleNeedType,
      currentUser,
      userMenuOpen,
      toggleUserMenu,
      goProfile,
      goUserProfile,
      goCreatorCenter,
      goPublish,
      goHomeList,
      goWantedList,
      openWantedDetail,
      switchWantedType,
      switchNeedType,
      postPageTotal,
      wantedPageTotal,
      pageNo,
      wantedPageNo,
      openChat,
      openLogin,
      closeLogin,
      switchLoginTab,
      showLogin,
      loginTab,
      loginPhone,
      loginCode,
      loginPassword,
      codeCooldown,
      toast,
      showToast,
      showSetPassword,
      newPassword,
      confirmPassword,
      loading,
      noMore,
      contentMainRef,
      switchTab,
      selectCategory,
      openDetail,
      getImageSrc,
      closeDetail,
      sendCode,
      submitLogin,
      openSetPassword,
      submitSetPassword,
      handleLogout,
      getImageUrl,
      getAvatarUrl,
      getTags,
      getImageGridClass,
      handleImageError,
      handleAvatarError,
      searchKeyword,
      showSearchDrawer,
      searchHistory,
      hotKeywords,
      searchBoxRef,
      handleSearch,
      searchByKeyword,
      clearHistory,
      isSearchMode,
      searchResultList,
      searchResultType,
      searchLoading,
      searchNoMore,
      exitSearchMode,
      switchSearchType,
      // 待办订单
      pendingOrders,
      getOrderStatusText,
      getOrderRole,
      formatTodoTime,
      goToOrderDetail,
      goToMyOrders,
      handleFollowUser
    }
  }
}
</script>

<style scoped>
.home-container {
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

.header-center {
  flex: 1;
  display: flex;
  justify-content: flex-start;
  padding: 0 20px;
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

.search-icon svg {
  width: 16px;
  height: 16px;
}

.header-right {
  width: 336px;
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
  width: 35px;
  height: 35px;
  border-radius: 50%;
  background-color: #e0e0e0;
  flex-shrink: 0;
}

.username {
  font-size: 15px;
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

.message-icon svg {
  width: 22px;
  height: 22px;
}

.login-btn {
  padding: 7px 15px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 7px;
  font-size: 15px;
  cursor: pointer;
}

.link-btn {
  background: none;
  border: none;
  color: #333;
  cursor: pointer;
  font-size: 14px;
}

.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.modal {
  width: 380px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.modal-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid #eee;
}

.modal-close {
  margin-left: auto;
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
}

.modal-title {
  font-weight: bold;
}

.modal-body {
  padding: 16px;
}

.form-item {
  margin-bottom: 12px;
}

.input {
  width: 100%;
  height: 40px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  padding: 0 12px;
  outline: none;
}

.code-row {
  display: flex;
  gap: 8px;
}

.code-btn {
  padding: 0 12px;
  min-width: 96px;
  background: #f0f0f0;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
}

.primary-btn {
  width: 100%;
  height: 40px;
  background: linear-gradient(to top right, #43484d 0%, #2a2d30 50%, #111 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
}

.error-tip {
  background: #ffecec;
  color: #d93025;
  border: 1px solid #ffd1d1;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 13px;
  margin-bottom: 12px;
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
  transition: all 0.2s;
}

.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.publish-icon {
  font-size: 20px;
  line-height: 1;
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
  padding: 20px;
  max-height: calc(100vh - 120px);
  overflow-y: auto;
  overflow-x: hidden;
  /* 隐藏滚动条 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE/Edge */
}

.content-main::-webkit-scrollbar {
  display: none; /* Chrome/Safari/Webkit */
}

.search-result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e0e0e0;
}

.search-result-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.exit-search-btn {
  margin-left: auto;
  padding: 6px 16px;
  background: #fff;
  color: #333;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.exit-search-btn:hover {
  background: #f5f5f5;
  border-color: #d0d0d0;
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

/* 招募筛选：tabs 右侧状态切换按钮（摄影/模特/随便看看） */
.need-toggle {
  margin-left: auto; /* 推到最右侧 */
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 32px;
  padding: 0 14px;
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 18px;
  color: #333;
  cursor: pointer;
  font-size: 14px;
  box-shadow: 0 1px 0 rgba(0, 0, 0, 0.02);
  transition: background .2s ease, color .2s ease, border-color .2s ease, box-shadow .2s ease;
}

.need-toggle:hover {
  background: #f7f7f7;
  border-color: #d9d9d9;
}

.need-toggle:active {
  background: #f0f0f0;
  border-color: #ccc;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.05);
}

.post-list {
  display: flex;
  flex-direction: column;
  background: #fff;
}

.post-card {
  padding: 20px 20px;
  cursor: pointer;
  border-bottom: 4px solid #f5f5f5;
  margin-left: -20px;
  margin-right: -20px;
  padding-left: 40px;
  padding-right: 40px;
}

.post-card:last-child {
  border-bottom: none;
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
  flex-shrink: 0;
}

.post-author {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.post-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
  line-height: 1.4;
}

.post-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
  line-clamp: 3;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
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
  padding: 4px 8px;
  background-color: #e0e0e0;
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
  width: 16px;
  height: 16px;
  display: inline-block;
  background-color: currentColor;
  vertical-align: middle;
}

/* 使用 CSS mask 引用本地 SVG 图标，保持与文字同色系的深灰 */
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

.loading, .no-more {
  text-align: center;
  padding: 20px;
  color: #999;
  font-size: 14px;
}

/* 合作招募 - 分段控件 */
.segmented {
  display: inline-flex;
  background: #f7f7f7;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
}

.seg-option {
  padding: 8px 14px;
  color: #666;
  cursor: pointer;
  user-select: none;
}

.seg-option + .seg-option {
  border-left: 1px solid #e0e0e0;
}

.seg-option.active {
  background: #fff;
  color: #333;
  font-weight: 600;
}

/* 合作招募 - 列表与卡片 */
.wanted-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.wanted-masonry {
  column-count: 2;
  column-gap: 16px;
}

@media (max-width: 900px) {
  .wanted-masonry {
    column-count: 2;
  }
}

@media (max-width: 600px) {
  .wanted-masonry {
    column-count: 1;
  }
}

.wanted-card {
  background: #fafafa;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 防止卡片在多列布局中被拆分，确保独立高度 */
.wanted-masonry .wanted-card {
  break-inside: avoid;
  -webkit-column-break-inside: avoid;
  margin-bottom: 16px;
}

.wanted-image {
  width: 100%;
  height: 180px;
  object-fit: cover;
  background: #eee;
}

.wanted-body {
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.wanted-need-type {
  font-size: 12px;
  font-weight: 500;
  padding: 2px 6px;
  border-radius: 4px;
  display: inline-block;
  width: fit-content;
}

/* 招募模特 - 粉色 */
.wanted-need-type.need-model {
  color: #eb2f96;
  background: #fff0f6;
}

/* 招募摄影 - 蓝色 */
.wanted-need-type.need-photo {
  color: #1890ff;
  background: #e6f4ff;
}

.wanted-category {
  font-size: 12px;
  color: #666;
}

.wanted-title {
  font-size: 15px;
  color: #333;
  line-height: 1.5;
  line-clamp: 2;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.wanted-money {
  color: #fa541c;
  font-weight: 600;
}

.wanted-user {
  margin-top: auto;
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.wanted-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #e0e0e0;
  object-fit: cover;
}

.wanted-nick {
  font-size: 13px;
  color: #333;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;
  margin-left: -20px;
  margin-right: -20px;
  padding-left: 40px;
  padding-right: 40px;
}

.user-card:hover {
  background: #fafafa;
}

.user-avatar-large {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: #e0e0e0;
  object-fit: cover;
  flex-shrink: 0;
}

.user-info-box {
  flex: 1;
}

.user-name-large {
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

.user-follow-btn {
  padding: 6px 16px;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  border: none;
  background: #f5f5f5;
  color: #666;
  transition: all 0.2s;
  flex-shrink: 0;
}

.user-follow-btn.active {
  background: #333;
  color: #fff;
}

.user-follow-btn:hover {
  opacity: 0.8;
}

.sidebar-right {
  width: 336px;
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.category-header {
  flex-shrink: 0;
  margin-bottom: 16px;
}

.category-content-scrollable {
  flex: 1;
  overflow-y: auto;
  min-height: 0;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.category-content-scrollable::-webkit-scrollbar {
  display: none;
}

.category-pagination {
  flex-shrink: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  margin-top: 10px;
}

.cat-page-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #e0e0e0;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
  color: #666;
  font-family: monospace;
}

.cat-page-btn:hover:not(:disabled) {
  background: #f5f5f5;
  border-color: #ccc;
}

.cat-page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #f9f9f9;
}

.cat-page-info {
  font-size: 13px;
  color: #666;
}

.category-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 0;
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

.view-btn {
  padding: 6px 16px;
  background: linear-gradient(to top right, #43484d 0%, #2a2d30 50%, #111 100%);
  color: #fff;
  border: none;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: color 0.2s;
}

.view-btn.active {
  background: #999;
  color: #fff;
  border: none;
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

/* Fade 过渡动画 */
.fade-enter-active, .fade-leave-active {
  transition: opacity .2s ease, transform .2s ease;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
  transform: translateY(6px) scale(.98);
}

/* 搜索抽屉样式 */
.search-drawer {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 16px;
  z-index: 1000;
  max-height: 400px;
  overflow-y: auto;
}

.drawer-section {
  margin-bottom: 16px;
}

.drawer-section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.clear-btn {
  font-size: 13px;
  color: #666;
  cursor: pointer;
  transition: color 0.2s;
}

.clear-btn:hover {
  color: #333;
}

.keyword-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.keyword-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 13px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s;
}

.keyword-tag:hover {
  background: #e8e8e8;
  color: #111;
}

.hot-keyword-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px 16px;
}

.hot-keyword-item {
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: color 0.2s;
  padding: 4px 0;
}

.hot-keyword-item:hover {
  color: #666;
}

/* 抽屉动画 */
.drawer-enter-active, .drawer-leave-active {
  transition: all 0.3s ease;
}

.drawer-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.drawer-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 20px 0;
  margin-top: 20px;
}

.page-btn {
  padding: 8px 16px;
  background: #fff;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: #f5f5f5;
  border-color: #ccc;
}

.page-btn:disabled {
  cursor: not-allowed;
  opacity: 0.5;
  background: #f9f9f9;
}

.page-info {
  font-size: 14px;
  color: #666;
}
</style>

<style>
/* 全局兜底样式，确保 Toast 与过渡在任何作用域下都正确显示 */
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

.fade-enter-active, .fade-leave-active {
  transition: opacity .2s ease, transform .2s ease;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
  transform: translateY(6px) scale(.98);
}
</style>

