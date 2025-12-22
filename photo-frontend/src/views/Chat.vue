<template>
  <div class="chat-page">
    <!-- 顶部导航栏（风格对齐 Home） -->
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
            <input v-model="searchText" class="search-input" placeholder="搜索聊天/用户" type="text"/>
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
            <span class="message-icon" @click.stop="openChatIcon">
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

    <div class="chat-main">
      <!-- 左侧边栏，与 Home 统一 -->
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
        <button class="publish-btn">
          <span class="publish-icon">+</span>
          <span>发布内容</span>
        </button>
      </aside>

      <!-- 聊天主体 -->
      <main class="chat-content">
        <!-- 会话列表 -->
        <aside class="session-list">
          <div class="session-header">
            <div class="session-tabs">
              <span :class="['tab', {active: currentTab==='all'}]" @click="currentTab='all'">全部</span>
              <span :class="['tab', {active: currentTab==='personal'}]" @click="currentTab='personal'">个人</span>
              <span :class="['tab', {active: currentTab==='wanted'}]" @click="currentTab='wanted'">合作</span>
            </div>
            <input v-model="searchText" class="session-search" placeholder="搜索好友/会话"/>
          </div>
          <div class="session-items">
            <div v-if="loadingSessions" class="session-placeholder">会话加载中...</div>
            <div v-else-if="sessionsError" class="session-placeholder error">{{ sessionsError }}</div>
            <div v-else-if="!filteredSessions.length" class="session-placeholder">暂无会话</div>
            <template v-else>
              <div
                  v-for="s in filteredSessions"
                  :key="s.id"
                  :class="['session-item', {active: s.id === activeSessionId}]"
                  @click="activateSession(s.id)"
              >
                <img :src="getAvatarUrl(s.avatar)" class="session-avatar" @error="handleAvatarError"/>
                <div class="session-meta">
                  <div class="session-title">{{ s.name }}</div>
                  <div class="session-sub">{{ s.lastMsg || (s.isSystem ? '暂无消息' : '') }}</div>
                </div>
                <div class="session-time">
                  <span>{{ s.time || '' }}</span>
                  <span v-if="s.unreadCount" class="session-unread">{{ formatUnread(s.unreadCount) }}</span>
                </div>
              </div>
            </template>
          </div>
        </aside>

        <!-- 聊天窗口 -->
        <section class="dialog">
          <div class="dialog-header">
            <div class="dialog-title">{{ getDialogTitle() }}</div>
            <!-- 招募信息卡片 -->
            <div v-if="activeWantedInfo" class="wanted-card" @click="goToWantedDetail">
              <img v-if="activeWantedInfo.wantedImagesPath && activeWantedInfo.wantedImagesPath.length > 0"
                   :src="getImageUrl(activeWantedInfo.wantedImagesPath[0].imagePath)"
                   class="wanted-card-image" @error="handleImageError"/>
              <div class="wanted-card-info">
                <div class="wanted-card-title">{{ activeWantedInfo.title || activeWantedInfo.content }}</div>
                <div class="wanted-card-meta">
                  <span class="wanted-card-type">{{ activeWantedInfo.wantedType === 1 ? '接单' : '互勉' }}</span>
                  <span v-if="activeWantedInfo.wantedType === 1" class="wanted-card-money">¥{{
                      activeWantedInfo.money
                    }}</span>
                </div>
              </div>
            </div>
          </div>
          <div ref="dialogBodyRef" class="dialog-body" @scroll="handleDialogScroll">
            <div v-if="loadingMessages || (loadingNotifications && !systemNotifications.length)" class="dialog-status">
              消息加载中...
            </div>
            <div v-else-if="messageError" class="dialog-status error">{{ messageError }}</div>
            <!-- 系统消息列表 - 优先判断 -->
            <template v-else-if="activeSessionId === 'system-notification'">
              <div v-if="!systemNotifications.length && !loadingNotifications" class="dialog-empty">暂无系统消息</div>
              <div v-else class="notification-list">
                <div
                    v-for="notification in systemNotifications"
                    :key="notification.messageId"
                    class="notification-item"
                    @click="handleNotificationClick(notification)"
                >
                  <img
                      :src="getAvatarUrl(notification.senderAvatar)"
                      class="notification-avatar"
                      @error="handleAvatarError"
                  />
                  <div class="notification-content">
                    <div class="notification-text">{{ notification.content }}</div>
                    <div class="notification-time">{{ formatNotificationTime(notification.sendTime) }}</div>
                  </div>
                  <div v-if="notification.readStatus === 0" class="notification-unread-dot"></div>
                </div>
                <div v-if="loadingNotifications && systemNotifications.length" class="dialog-status small">加载更多...
                </div>
              </div>
            </template>
            <!-- 未选择会话 -->
            <div v-else-if="!activeSession" class="dialog-empty">请选择左侧会话开始聊天</div>
            <!-- 普通聊天消息 -->
            <template v-else>
              <template v-if="computedMessages.length">
                <template v-for="(m, idx) in computedMessages" :key="idx">
                  <div v-if="m.showTime" class="message-time">{{ m.timeDisplay }}</div>
                  <div
                      :id="'msg-' + idx"
                      :class="['msg', m.mine ? 'mine' : 'other']"
                  >
                    <img
                      :src="getAvatarUrl(m.mine ? (currentUser && currentUser.avatar) : activeSession && activeSession.avatar)"
                      class="msg-avatar" @error="handleAvatarError"/>
                    <div class="msg-content">
                      <!-- 合作邀请卡片消息 -->
                      <template v-if="m.isCooperationInvite">
                        <div class="cooperation-card invite">
                          <div class="cooperation-card-text">我想要与你建立合作，您是否同意？</div>
                          <div v-if="!m.mine && !m.handled" class="cooperation-card-actions">
                            <button
                                :disabled="sendingCooperation"
                                class="cooperation-btn accept"
                                @click="handleAcceptCooperation(m)">
                              {{ sendingCooperation ? '处理中...' : '同意' }}
                            </button>
                            <button class="cooperation-btn reject" disabled>拒绝</button>
                          </div>
                          <div v-else-if="m.handled" class="cooperation-card-status">已处理</div>
                        </div>
                      </template>
                      <!-- 合作确认卡片消息 -->
                      <template v-else-if="m.isCooperationConfirm">
                        <div class="cooperation-card confirm">
                          <div class="cooperation-card-text">{{
                              m.raw.content || '我已接受合作，请你尽快支付订单'
                            }}
                          </div>
                          <!-- 如果是对方发来的确认消息且包含orderId，显示去支付按钮 -->
                          <div v-if="!m.mine && m.raw.orderId" class="cooperation-card-actions">
                            <button
                                class="cooperation-btn pay"
                                @click="goToPay(m.raw.orderId)">
                              去支付
                            </button>
                          </div>
                        </div>
                      </template>
                      <!-- 图片消息 -->
                      <template v-else-if="m.isImage && m.imagePath">
                        <img
                            :src="'/web/file/getResource/' + m.imagePath"
                            alt="图片"
                            class="msg-image"
                        />
                      </template>
                      <!-- 普通文本消息 -->
                      <template v-else>
                        <div class="bubble">{{ m.text }}</div>
                      </template>
                    </div>
                  </div>
                </template>
              </template>
              <div v-else class="dialog-empty">暂无消息，发送第一条吧</div>
            </template>
          </div>
          <div v-if="activeReceiverId" class="dialog-input">
            <!-- 合作按钮：只有招募发布者才能看到 -->
            <button
                v-if="canShowCooperationBtn"
                :disabled="sendingCooperation || cooperationSent"
                class="cooperation-invite-btn"
                type="button"
                @click="sendCooperationInvite">
              {{ cooperationSent ? '已发起合作' : (sendingCooperation ? '发送中...' : '与你合作') }}
            </button>
            <button class="image-btn" type="button" @click="triggerSelectImage">图片</button>
            <textarea
                v-model.trim="draft"
                placeholder="输入消息..."
                @keydown.enter.exact.prevent="send"
            />
            <button :disabled="!draft || sending" class="send-btn" @click="send">
              {{ sending ? '发送中' : '发送' }}
            </button>
            <input ref="imageInputRef" accept="image/*" style="display: none" type="file" @change="handleImageChange"/>
          </div>
        </section>
      </main>
    </div>

    <!-- Toast 提示框 -->
    <transition name="fade">
      <div v-if="toast.visible" class="toast-mask">
        <div class="toast-box">{{ toast.message }}</div>
      </div>
    </transition>
  </div>
</template>

<script>
import {computed, nextTick, onMounted, onUnmounted, reactive, ref, watch} from 'vue'
import {
  confirmCooperation as confirmCooperationApi,
  getHistoryMessages,
  getSessionList,
  markAsRead,
  sendCooperationInvite as sendCooperationInviteApi,
  sendImage as sendImageApi,
  sendMessage as sendMessageApi,
  uploadChatImage
} from '../api/chat'
import {findWantedInfoByWantedId} from '../api/wanted'
import {getUnreadCount, loadNotifications, markAsRead as markNotificationAsRead} from '../api/notification'

// 消息类型常量
const MESSAGE_TYPE = {
  TEXT: 1,
  IMAGE: 2,
  SYSTEM: 3,
  COOPERATION_INVITE: 4,
  COOPERATION_CONFIRM: 5
}

export default {
  name: 'Chat',
  props: {
    chatWith: {type: Number, default: null},
    chatNick: {type: String, default: ''},
    chatAvatar: {type: String, default: ''},
    wantedInfoId: {type: Number, default: null}
  },
  setup(props) {
    const currentUser = ref(null)
    try {
      const tokenUserInfo = window.localStorage.getItem('tokenUserInfoDto')
      if (tokenUserInfo) currentUser.value = JSON.parse(tokenUserInfo)
    } catch (e) {
    }

    const getAvatarUrl = (avatar) => avatar ? `/web/file/getResource/${avatar}` : '/web/file/getResource/image/avatar/default.jpg'
    const getImageUrl = (path) => path ? `/web/file/getResource/${path}` : ''
    const handleAvatarError = (e) => {
      e.target.src = '/web/file/getResource/image/avatar/default.jpg'
    }
    const handleImageError = (e) => {
      e.target.style.display = 'none'
    }

    // 招募信息缓存
    const wantedInfoCache = ref({})
    const activeWantedInfo = ref(null)

    // 加载招募详情
    const loadWantedInfo = async (wantedId) => {
      if (!wantedId) {
        activeWantedInfo.value = null
        return
      }
      // 优先从缓存获取
      if (wantedInfoCache.value[wantedId]) {
        activeWantedInfo.value = wantedInfoCache.value[wantedId]
        return
      }
      try {
        const res = await findWantedInfoByWantedId(wantedId)
        if (res) {
          wantedInfoCache.value[wantedId] = res
          activeWantedInfo.value = res
        }
      } catch (e) {
        console.error('加载招募信息失败', e)
        activeWantedInfo.value = null
      }
    }

    // 跳转到招募详情
    const goToWantedDetail = () => {
      if (activeWantedInfo.value && activeWantedInfo.value.wantedId) {
        window.open(`/?wantedMode=1&wantedId=${activeWantedInfo.value.wantedId}`, '_blank')
      }
    }

    // 会话与消息状态（当前仍为前端内存，后续可接入真实接口）
    const sessions = ref([])
    const messagesMap = ref({})
    const sessionPageInfo = ref({}) // 每个会话的分页信息：{ [sessionKey]: { pageNo, pageTotal } }
    const loadingSessions = ref(false)
    const sessionsError = ref('')
    const loadingMessages = ref(false)
    const messageError = ref('')

    // Toast 提示框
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
    const sending = ref(false)
    const imageInputRef = ref(null)

    // 系统通知状态
    const systemNotifications = ref([])
    const loadingNotifications = ref(false)
    const latestNotificationMsg = ref('暂无消息') // 最新系统消息内容
    const latestNotificationTime = ref('') // 最新系统消息时间
    const notificationPageInfo = ref({
      pageNo: 1,
      pageSize: 20,
      pageTotal: 1,
      totalCount: 0
    })

    // 先定义 activeSessionId，避免在 ensureSessionFromProps 中提前访问
    const activeSessionId = ref(null)

    const ensureSessionFromProps = () => {
      if (!props.chatWith) {
        return
      }
      // 查找是否存在匹配的会话（匹配对方ID和招募ID）
      const exists = sessions.value.find(s =>
          s.otherUserId === props.chatWith &&
          (s.wantedInfoId === props.wantedInfoId || (!s.wantedInfoId && !props.wantedInfoId))
      )

      if (exists) {
        activeSessionId.value = exists.id
        // 如果该会话没有加载过消息，触发加载
        if (!messagesMap.value[exists.id]) {
          // 这里不直接调用loadMessages，因为loadMessages需要session对象，而activeSessionId改变后watch或computed会自动处理？
          // 实际上 activeSession 是 computed，依赖 activeSessionId。
          // 我们需要手动触发加载，或者依赖 activateSession 的逻辑。
          // 但这是初始化逻辑。我们可以简单地 let activeSession handle it via user interaction,
          // OR explicitly load it.
          // 这里的逻辑主要是选中它。
          // 之前的逻辑是 assign payload。
          loadMessages(exists)
        }
      } else {
        // 创建临时会话，使用负的时间戳作为临时ID，避免冲突
        const tempId = -Date.now()
        const sessionPayload = {
          id: tempId,
          sessionId: null,
          otherUserId: props.chatWith,
          name: props.chatNick || `用户${props.chatWith}`,
          avatar: props.chatAvatar || 'image/avatar/default.jpg',
          lastMsg: '',
          time: '',
          wantedInfoId: props.wantedInfoId,
          unreadCount: 0,
          isTemp: true
        }
        sessions.value.unshift(sessionPayload)
        messagesMap.value[tempId] = []
        activeSessionId.value = tempId
      }
    }

    watch(() => [props.chatWith, props.chatNick, props.chatAvatar, props.wantedInfoId], ensureSessionFromProps, {immediate: true})
    const activeSession = computed(() => sessions.value.find(s => s.id === activeSessionId.value))
    const activeMessages = computed(() => messagesMap.value[activeSessionId.value] || [])

    // 监听 activeSession 变化，加载对应的招募信息
    watch(activeSession, (session) => {
      if (session && session.wantedInfoId) {
        loadWantedInfo(session.wantedInfoId)
      } else {
        activeWantedInfo.value = null
      }
    }, {immediate: true})

    // 处理消息列表，计算是否显示时间
    const computedMessages = computed(() => {
      const msgs = activeMessages.value
      if (!msgs.length) return []

      const result = []
      for (let i = 0; i < msgs.length; i++) {
        const current = msgs[i]
        const rawTime = current.raw.sendTime || current.raw.createTime
        const currentTime = rawTime ? new Date(rawTime).getTime() : 0

        let showTime = false
        if (i === 0) {
          // 第一条消息总是显示时间
          showTime = true
        } else {
          const prev = msgs[i - 1]
          const prevRawTime = prev.raw.sendTime || prev.raw.createTime
          const prevTime = prevRawTime ? new Date(prevRawTime).getTime() : 0
          // 间隔大于5分钟 (5 * 60 * 1000 ms)
          if (currentTime - prevTime > 5 * 60 * 1000) {
            showTime = true
          }
        }

        result.push({
          ...current,
          showTime,
          timeDisplay: formatTime(currentTime)
        })
      }
      return result
    })

    // receiverId 必须是会话对象（对方用户）的 userId，而不是会话本身的 id
    const activeReceiverId = computed(() => {
      if (!activeSession.value) return null
      return activeSession.value.otherUserId || activeSession.value.id
    })

    const draft = ref('')
    const searchText = ref('')
    const currentTab = ref('all')
    const notificationUnreadCount = ref(0)

    const filteredSessions = computed(() => {
      let list = sessions.value
      if (currentTab.value === 'personal') {
        list = list.filter(s => !s.wantedInfoId)
      } else if (currentTab.value === 'wanted') {
        list = list.filter(s => s.wantedInfoId)
      }

      // 过滤搜索
      if (searchText.value) {
        list = list.filter(s => s.name && s.name.includes(searchText.value))
      }

      // 在列表开头添加系统消息会话
      const systemSession = {
        id: 'system-notification',
        name: '系统消息',
        avatar: 'image/avatar/system.jpg', // 系统消息头像
        lastMsg: latestNotificationMsg.value,
        time: latestNotificationTime.value,
        unreadCount: notificationUnreadCount.value,
        isSystem: true
      }

      const result = [systemSession, ...list]
      console.log('[Chat] 会话列表已更新，包含系统消息会话，总数:', result.length)
      console.log('[Chat] 系统消息会话详情:', {
        未读数量: notificationUnreadCount.value,
        最新消息: latestNotificationMsg.value,
        时间: latestNotificationTime.value
      })
      return result
    })
    const formatUnread = (n) => {
      if (!n) return ''
      return n > 99 ? '99+' : String(n)
    }

    // 格式化通知时间
    const formatNotificationTime = (time) => {
      if (!time) return ''
      try {
        const date = new Date(time)
        const now = new Date()
        const diff = now - date
        const seconds = Math.floor(diff / 1000)
        const minutes = Math.floor(seconds / 60)
        const hours = Math.floor(minutes / 60)
        const days = Math.floor(hours / 24)

        if (seconds < 60) return '刚刚'
        if (minutes < 60) return `${minutes}分钟前`
        if (hours < 24) return `${hours}小时前`
        if (days < 7) return `${days}天前`

        const year = date.getFullYear()
        const month = String(date.getMonth() + 1).padStart(2, '0')
        const day = String(date.getDate()).padStart(2, '0')
        return `${year}-${month}-${day}`
      } catch (e) {
        return ''
      }
    }

    // 加载未读通知数量
    const loadNotificationUnreadCount = async () => {
      try {
        const res = await getUnreadCount()
        console.log('[Chat] 未读通知数量接口返回:', res)

        // axios 拦截器已经解构了数据，直接使用返回值
        if (typeof res === 'number') {
          notificationUnreadCount.value = res
        } else if (res && res.code === 200) {
          notificationUnreadCount.value = res.data || 0
        } else if (res !== undefined && res !== null) {
          notificationUnreadCount.value = res
        }

        console.log('[Chat] 未读通知数量已更新为:', notificationUnreadCount.value)
      } catch (e) {
        console.error('加载未读通知数量失败:', e)
      }
    }

    // 加载最新系统消息（用于会话列表显示）
    const loadLatestNotification = async () => {
      try {
        const res = await loadNotifications({
          pageNo: 1,
          pageSize: 1,
          readStatus: null,
          notificationType: null
        })

        let list = []
        if (res) {
          if (res.code === 200 && res.data) {
            if (Array.isArray(res.data.list)) {
              list = res.data.list
            } else if (Array.isArray(res.data)) {
              list = res.data
            }
          } else if (res.list && Array.isArray(res.list)) {
            list = res.list
          } else if (Array.isArray(res)) {
            list = res
          }
        }

        if (list.length > 0) {
          const latest = list[0]
          latestNotificationMsg.value = latest.content || '系统消息'
          latestNotificationTime.value = formatNotificationTime(latest.sendTime)
        } else {
          latestNotificationMsg.value = '暂无消息'
          latestNotificationTime.value = ''
        }
      } catch (e) {
        console.error('[Chat] 加载最新系统消息失败:', e)
      }
    }

    // 处理通知点击
    const handleNotificationClick = async (notification) => {
      console.log('[Chat] 点击通知:', notification)

      // 标记为已读
      if (notification.readStatus === 0) {
        try {
          await markNotificationAsRead({messageId: notification.messageId})
          notification.readStatus = 1
          console.log('[Chat] 通知已标记为已读:', notification.messageId)
          // 刷新未读数量
          loadNotificationUnreadCount()
        } catch (e) {
          console.error('[Chat] 标记已读失败:', e)
        }
      }

      // 根据通知类型和relatedId跳转到相关内容
      const notificationType = notification.notificationType
      const relatedId = notification.relatedId
      const senderId = notification.senderId
      const postId = notification.postId

      console.log('[Chat] 准备跳转，通知类型:', notificationType, 'relatedId:', relatedId, 'postId:', postId, 'senderId:', senderId)

      // 根据通知类型确定跳转目标
      switch (notificationType) {
        case 2: // LIKE - 点赞（可能是点赞动态或点赞评论）
          if (postId) {
            // 判断是点赞动态还是点赞评论
            if (relatedId === postId) {
              // relatedId 等于 postId，说明是点赞动态
              window.location.href = `/post.html?postId=${postId}`
            } else {
              // relatedId 不等于 postId，说明是点赞评论
              window.location.href = `/post.html?postId=${postId}#comment-${relatedId}`
            }
          }
          break

        case 3: // COLLECT - 收藏动态
          // postId 指向动态，跳转到动态详情页
          if (postId) {
            window.location.href = `/post.html?postId=${postId}`
          }
          break

        case 4: // COMMENT - 评论动态
        case 6: // REPLY - 回复评论
          // postId 指向动态，relatedId 指向评论
          if (postId) {
            window.location.href = `/post.html?postId=${postId}#comment-${relatedId}`
          }
          break

        case 5: // FOLLOW - 关注
          // 跳转到关注者的主页
          if (senderId) {
            window.location.href = `/userCenter.html?userId=${senderId}`
          }
          break

        default:
          console.warn('[Chat] 未知的通知类型:', notificationType)
      }
    }

    // 获取对话框标题
    const getDialogTitle = () => {
      if (activeSessionId.value === 'system-notification') {
        return '系统消息'
      }
      return activeSession.value ? activeSession.value.name : '请选择会话'
    }

    const formatTime = (time) => {
      if (!time) return ''
      try {
        const date = new Date(time)
        const now = new Date()
        const pad = (v) => String(v).padStart(2, '0')

        // 如果是当天，只显示 HH:mm
        if (date.getFullYear() === now.getFullYear() &&
            date.getMonth() === now.getMonth() &&
            date.getDate() === now.getDate()) {
          return `${pad(date.getHours())}:${pad(date.getMinutes())}`
        }
        
        return `${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
      } catch (e) {
        return ''
      }
    }

    const mergeSessionsFromServer = (list = []) => {
      const selfId = currentUser.value && currentUser.value.userId
      const serverSessions = list
          .filter(item => item && item.sessionId)
          .map(item => {
            const otherUserId = item.otherUserId
                || (selfId
                    ? (item.user1Id === selfId ? item.user2Id : item.user1Id)
                    : null)
            const name = item.otherNickName
                || (otherUserId ? `用户${otherUserId}` : `会话${item.sessionId}`)
            const avatar = item.otherAvatar || ''
            return {
              id: item.sessionId,
              sessionId: item.sessionId,
              otherUserId,
              name,
              avatar,
              lastMsg: item.lastMessageContent || '',
              time: formatTime(item.lastMessageTime),
              unreadCount: selfId
                  ? (item.user1Id === selfId ? item.unreadCount1 : item.unreadCount2)
                  : 0,
              isTemp: false,
              wantedInfoId: item.wantedInfoId,
              raw: item
            }
          })

      // 过滤掉已经存在于服务端返回列表中的临时会话
      const tempSessions = sessions.value.filter(s => {
        if (!s.isTemp) return false
        // 检查服务端列表中是否存在相同的会话
        const existsInServer = serverSessions.find(serverS =>
            serverS.otherUserId === s.otherUserId &&
            (serverS.wantedInfoId === s.wantedInfoId || (!serverS.wantedInfoId && !s.wantedInfoId))
        )
        // 如果存在对应服务端会话，且当前激活的是这个临时会话，则切换激活ID到真实会话ID
        if (existsInServer) {
          if (activeSessionId.value === s.id) {
            activeSessionId.value = existsInServer.id
            // 迁移可能已有的消息记录（如果有的话，虽然后端会返回历史消息，但前端可能刚发了消息）
            if (messagesMap.value[s.id]) {
              // 简单处理：重新加载真实会话的消息，因为后端才是权威
              // 但如果刚才发的 pending 消息还在本地？
              // 这里的逻辑比较复杂，简化处理：直接切换ID，让用户看真实会话
              // 触发加载真实会话消息
              if (!messagesMap.value[existsInServer.id]) {
                loadMessages(existsInServer)
              }
            }
          }
          return false // 移除该临时会话
        }
        return true // 保留该临时会话
      })
      
      sessions.value = [...tempSessions, ...serverSessions]
    }

    const loadSessions = async () => {
      loadingSessions.value = true
      sessionsError.value = ''
      try {
        const res = await getSessionList({pageNo: 1, pageSize: 50})
        const list = Array.isArray(res) ? res : []
        mergeSessionsFromServer(list)
      } catch (e) {
        sessionsError.value = e.message || '会话加载失败'
      } finally {
        loadingSessions.value = false
      }
    }

    const dialogBodyRef = ref(null)
    const scrollToBottom = () => nextTick(() => {
      const el = dialogBodyRef.value
      if (!el) return
      el.scrollTop = el.scrollHeight - el.clientHeight
    })

    const loadMessages = async (session) => {
      if (!session || !session.sessionId) return
      loadingMessages.value = true
      messageError.value = ''
      const unreadCount = 0
      try {
        const res = await getHistoryMessages({sessionId: session.sessionId, pageNo: 1, pageSize: 10})
        let list = res && Array.isArray(res.list) ? res.list : []
        // 后端按 send_time desc 返回，这里反转为时间从早到晚，最新消息在底部
        list = list.slice().reverse()
        const key = session.id
        const selfId = currentUser.value && currentUser.value.userId
        const mappedMessages = list.map(m => {
          const isMine = !!(selfId && m.senderId === selfId)
          const isImage = !!m.fileUrl && m.contentType === MESSAGE_TYPE.IMAGE
          const isCooperationInvite = m.contentType === MESSAGE_TYPE.COOPERATION_INVITE
          const isCooperationConfirm = m.contentType === MESSAGE_TYPE.COOPERATION_CONFIRM
          return {
            mine: isMine,
            text: (isImage || isCooperationInvite || isCooperationConfirm) ? '' : (m.content || ''),
            isImage,
            imagePath: m.fileUrl || '',
            isCooperationInvite,
            isCooperationConfirm,
            handled: false, // 用于标记合作邀请是否已处理
            raw: m
          }
        })

        // 如果消息列表中有确认消息，标记所有邀请消息为已处理
        const hasConfirmMessage = mappedMessages.some(m => m.isCooperationConfirm)
        if (hasConfirmMessage) {
          mappedMessages.forEach(m => {
            if (m.isCooperationInvite) {
              m.handled = true
            }
          })
        }

        messagesMap.value[key] = mappedMessages

        const pageNo = res && typeof res.pageNo === 'number' ? res.pageNo : 1
        const pageTotal = res && typeof res.pageTotal === 'number' ? res.pageTotal : 1
        sessionPageInfo.value[key] = {pageNo, pageTotal}

        nextTick(() => {
          if (unreadCount > 0) {
            // 有未读消息，定位到第一条未读
            // 计算索引：总数 - 未读数。如果未读数大于当前加载数，则定位到第一条(索引0)
            const targetIndex = Math.max(0, list.length - unreadCount)
            const targetEl = document.getElementById('msg-' + targetIndex)

            if (targetEl && dialogBodyRef.value) {
              // 计算目标元素相对于滚动容器的顶部距离
              // offsetTop 是相对于 offsetParent (即设置了 relative 的 dialog-body)
              const top = targetEl.offsetTop
              dialogBodyRef.value.scrollTop = top - 20 // 留出20px顶部余量，体验更好
            } else {
              scrollToBottom()
            }
          } else {
            // 没有未读消息，默认到底部
            scrollToBottom()
          }
        })

        try {
          await markAsRead({sessionId: session.sessionId})
          // 本地清除未读数
          session.unreadCount = 0
        } catch (e) {
        }
      } catch (e) {
        messageError.value = e.message || '消息加载失败'
      } finally {
        loadingMessages.value = false
      }
    }

    const loadMoreMessages = async (session) => {
      if (!session || !session.sessionId) return
      const key = session.id
      const pageInfo = sessionPageInfo.value[key] || {}
      const currentPage = pageInfo.pageNo || 1
      const pageTotal = pageInfo.pageTotal || 1
      if (currentPage >= pageTotal) return
      if (loadingMessages.value) return

      const container = dialogBodyRef.value
      let oldHeight = 0
      let oldScrollTop = 0
      if (container) {
        oldHeight = container.scrollHeight
        oldScrollTop = container.scrollTop
      }

      loadingMessages.value = true
      messageError.value = ''
      const nextPage = currentPage + 1
      try {
        const res = await getHistoryMessages({sessionId: session.sessionId, pageNo: nextPage, pageSize: 10})
        let list = res && Array.isArray(res.list) ? res.list : []
        list = list.slice().reverse()
        const selfId = currentUser.value && currentUser.value.userId
        const mappedMessages = list.map(m => {
          const isMine = !!(selfId && m.senderId === selfId)
          const isImage = !!m.fileUrl && m.contentType === MESSAGE_TYPE.IMAGE
          const isCooperationInvite = m.contentType === MESSAGE_TYPE.COOPERATION_INVITE
          const isCooperationConfirm = m.contentType === MESSAGE_TYPE.COOPERATION_CONFIRM
          return {
            mine: isMine,
            text: (isImage || isCooperationInvite || isCooperationConfirm) ? '' : (m.content || ''),
            isImage,
            imagePath: m.fileUrl || '',
            isCooperationInvite,
            isCooperationConfirm,
            handled: false,
            raw: m
          }
        })

        const hasConfirmMessage = mappedMessages.some(m => m.isCooperationConfirm)
        if (hasConfirmMessage) {
          mappedMessages.forEach(m => {
            if (m.isCooperationInvite) {
              m.handled = true
            }
          })
        }

        const existing = messagesMap.value[key] || []
        messagesMap.value[key] = [...mappedMessages, ...existing]

        const pageNo = res && typeof res.pageNo === 'number' ? res.pageNo : nextPage
        const total = res && typeof res.pageTotal === 'number' ? res.pageTotal : pageTotal
        sessionPageInfo.value[key] = {pageNo, pageTotal: total}

        nextTick(() => {
          if (container) {
            const newHeight = container.scrollHeight
            container.scrollTop = newHeight - oldHeight + oldScrollTop
          }
        })
      } catch (e) {
        messageError.value = e.message || '消息加载失败'
      } finally {
        loadingMessages.value = false
      }
    }

    const handleDialogScroll = () => {
      const container = dialogBodyRef.value
      if (!container) return

      // 系统消息会话：向下滚动到底部时加载更多
      if (activeSessionId.value === 'system-notification') {
        const scrollBottom = container.scrollHeight - container.scrollTop - container.clientHeight
        if (scrollBottom < 50) { // 距离底部50px时触发
          loadMoreNotifications()
        }
        return
      }

      // 普通聊天会话：向上滚动到顶部时加载更多
      if (container.scrollTop > 20) return
      if (loadingMessages.value) return
      const session = activeSession.value
      if (!session || !session.sessionId) return
      const key = session.id
      const pageInfo = sessionPageInfo.value[key] || {}
      const currentPage = pageInfo.pageNo || 1
      const pageTotal = pageInfo.pageTotal || 1
      if (currentPage >= pageTotal) return
      loadMoreMessages(session)
    }

    // 加载系统通知（第一页）
    const loadSystemNotifications = async () => {
      loadingNotifications.value = true
      try {
        const res = await loadNotifications({
          pageNo: 1,
          pageSize: notificationPageInfo.value.pageSize,
          readStatus: null, // 加载所有通知
          notificationType: null
        })
        console.log('[Chat] loadNotifications 接口返回:', res)

        // 处理多种可能的数据结构
        let list = []
        let totalCount = 0
        let pageTotal = 1

        if (res) {
          // 情况1: {code: 200, data: {list: [...]}}
          if (res.code === 200 && res.data) {
            if (Array.isArray(res.data.list)) {
              list = res.data.list
              totalCount = res.data.totalCount || 0
              pageTotal = res.data.pageTotal || 1
            } else if (Array.isArray(res.data)) {
              list = res.data
            }
          }
          // 情况2: 直接是分页对象 {totalCount, pageSize, list: [...]}
          else if (res.list && Array.isArray(res.list)) {
            list = res.list
            totalCount = res.totalCount || 0
            pageTotal = res.pageTotal || 1
          }
          // 情况3: 直接是数组 [...]
          else if (Array.isArray(res)) {
            list = res
          }
        }

        console.log('[Chat] 解析到的通知列表，数量:', list.length)
        console.log('[Chat] 通知详情:', list)

        // 处理系统消息头像
        list.forEach(item => {
          if (item.notificationType === 1) {
            item.senderAvatar = 'image/avatar/system.jpg'
          }
        })
        
        systemNotifications.value = list

        // 更新分页信息
        notificationPageInfo.value.pageNo = 1
        notificationPageInfo.value.totalCount = totalCount
        notificationPageInfo.value.pageTotal = pageTotal

        // 刷新未读数量
        loadNotificationUnreadCount()
      } catch (e) {
        console.error('[Chat] 加载系统通知失败:', e)
      } finally {
        loadingNotifications.value = false
      }
    }

    // 加载更多系统通知
    const loadMoreNotifications = async () => {
      if (loadingNotifications.value) return
      const {pageNo, pageTotal} = notificationPageInfo.value
      if (pageNo >= pageTotal) {
        console.log('[Chat] 已加载所有系统通知')
        return
      }

      loadingNotifications.value = true
      try {
        const nextPage = pageNo + 1
        const res = await loadNotifications({
          pageNo: nextPage,
          pageSize: notificationPageInfo.value.pageSize,
          readStatus: null,
          notificationType: null
        })
        console.log('[Chat] 加载更多通知，第', nextPage, '页，返回:', res)

        let list = []
        if (res) {
          if (res.code === 200 && res.data) {
            if (Array.isArray(res.data.list)) {
              list = res.data.list
            } else if (Array.isArray(res.data)) {
              list = res.data
            }
          } else if (res.list && Array.isArray(res.list)) {
            list = res.list
          } else if (Array.isArray(res)) {
            list = res
          }
        }

        if (list.length > 0) {
          // 处理系统消息头像
          list.forEach(item => {
            if (item.notificationType === 1) {
              item.senderAvatar = 'image/avatar/system.jpg'
            }
          })

          // 追加到现有列表
          systemNotifications.value = [...systemNotifications.value, ...list]
          notificationPageInfo.value.pageNo = nextPage
          console.log('[Chat] 已加载更多通知，当前总数:', systemNotifications.value.length)
        }
      } catch (e) {
        console.error('[Chat] 加载更多通知失败:', e)
      } finally {
        loadingNotifications.value = false
      }
    }

    const activateSession = async (id) => {
      console.log('[Chat] 激活会话:', id)
      activeSessionId.value = id

      // 判断是否是系统消息会话
      if (id === 'system-notification') {
        console.log('[Chat] 这是系统消息会话，开始加载通知列表')
        await loadSystemNotifications()
        console.log('[Chat] 通知加载完成，systemNotifications.value.length =', systemNotifications.value.length)
        console.log('[Chat] activeSessionId.value =', activeSessionId.value)
        // 系统消息不需要滚动到底部，从顶部开始显示
        nextTick(() => {
          const el = dialogBodyRef.value
          if (el) el.scrollTop = 0
        })
        return
      }
      
      const session = sessions.value.find(s => s.id === id)
      if (session && session.sessionId) {
        await loadMessages(session)
        scrollToBottom()
      } else {
        scrollToBottom()
      }
    }

    const send = async () => {
      if (!draft.value || !activeReceiverId.value || sending.value) return
      const currentKey = activeSessionId.value
      const receiverId = activeReceiverId.value
      const content = draft.value
      const wantedInfoId = activeSession.value ? activeSession.value.wantedInfoId : null
      sending.value = true
      messageError.value = ''
      try {
        const res = await sendMessageApi({receiverId, content, wantedInfoId})
        const newSessionId = res && res.sessionId

        // 如果当前是临时会话，拿到 sessionId 后升级为真实会话
        let session = sessions.value.find(s => s.id === currentKey)
        if (session && session.isTemp && newSessionId) {
          const oldKey = session.id
          const newKey = newSessionId
          session.id = newKey
          session.sessionId = newSessionId
          session.isTemp = false
          if (messagesMap.value[oldKey]) {
            messagesMap.value[newKey] = messagesMap.value[oldKey]
            delete messagesMap.value[oldKey]
          }
          activeSessionId.value = newKey
          session = sessions.value.find(s => s.id === newKey)
        } else if (!session && newSessionId) {
          // 没有任何本地会话时，创建一个简单会话
          const simpleSession = {
            id: newSessionId,
            sessionId: newSessionId,
            otherUserId: receiverId,
            name: `用户${receiverId}`,
            avatar: '',
            lastMsg: '',
            time: '',
            unreadCount: 0,
            isTemp: false,
            wantedInfoId
          }
          sessions.value.unshift(simpleSession)
          activeSessionId.value = simpleSession.id
          session = simpleSession
        }

        const key = activeSessionId.value
        if (!messagesMap.value[key]) messagesMap.value[key] = []
        messagesMap.value[key].push({
          mine: true,
          text: content,
          isImage: false,
          imagePath: '',
          raw: res
        })
        sessions.value = sessions.value.map(s => s.id === key ? ({
          ...s,
          lastMsg: content,
          time: formatTime(res && res.sendTime)
        }) : s)
        draft.value = ''
        scrollToBottom()
      } catch (e) {
        messageError.value = e.message || '消息发送失败'
      } finally {
        sending.value = false
      }
    }

    const triggerSelectImage = () => {
      if (!activeReceiverId.value || !imageInputRef.value || sending.value) return
      imageInputRef.value.click()
    }

    const handleImageChange = async (event) => {
      const files = event.target.files
      const file = files && files[0]
      if (!file || !activeReceiverId.value) return
      sending.value = true
      messageError.value = ''
      try {
        const uploadRes = await uploadChatImage(file)
        if (!uploadRes || !uploadRes.fileUrl) {
          throw new Error('图片上传失败')
        }
        const fileUrl = uploadRes.fileUrl
        const fileName = uploadRes.fileName || file.name
        const fileSize = uploadRes.fileSize || file.size
        const receiverId = activeReceiverId.value
        const wantedInfoId = activeSession.value ? activeSession.value.wantedInfoId : null
        const res = await sendImageApi({receiverId, fileUrl, content: '', fileName, fileSize, wantedInfoId})
        const key = activeSessionId.value
        if (!messagesMap.value[key]) messagesMap.value[key] = []
        messagesMap.value[key].push({
          mine: true,
          text: '',
          isImage: true,
          imagePath: fileUrl,
          raw: res
        })
        sessions.value = sessions.value.map(s => s.id === key ? ({
          ...s,
          lastMsg: '[图片]',
          time: formatTime(res && res.sendTime)
        }) : s)
        scrollToBottom()
      } catch (e) {
        messageError.value = e.message || '图片发送失败'
      } finally {
        sending.value = false
        if (imageInputRef.value) {
          imageInputRef.value.value = ''
        }
      }
    }

    // 顶部用户区域交互
    const userMenuOpen = ref(false)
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
    const handleLogout = () => {
      window.localStorage.removeItem('token')
      window.localStorage.removeItem('tokenUserInfoDto')
      currentUser.value = null
      closeUserMenu()
    }
    const goHomeLogin = () => {
      try {
        const url = new URL(window.location.href)
        url.search = ''
        window.location.href = url.toString()
      } catch (e) {
        window.location.href = window.location.pathname
      }
    }
    const openChatIcon = () => {
      try {
        const url = new URL(window.location.href)
        url.pathname = '/chat'
        url.search = ''
        window.location.href = url.toString()
      } catch (e) {
        window.location.href = '/chat'
      }
    }

    // 从私信左侧导航返回首页对应模块
    const goHomeCommunity = () => {
      try {
        const url = new URL(window.location.origin + '/')
        url.search = ''
        window.location.href = url.toString()
      } catch (e) {
        window.location.href = '/'
      }
    }

    const goHomeWanted = () => {
      try {
        const url = new URL(window.location.origin + '/')
        url.searchParams.set('wantedMode', '1')
        window.location.href = url.toString()
      } catch (e) {
        window.location.href = '/?wantedMode=1'
      }
    }

    const goCreatorCenter = () => {
      try {
        const url = new URL(window.location.origin + '/creatorCenter')
        window.location.href = url.toString()
      } catch (e) {
        window.location.href = '/creatorCenter'
      }
    }

    // ========== 合作功能相关 ==========
    const sendingCooperation = ref(false)
    const cooperationSent = ref(false) // 标记是否已发送合作邀请

    // 判断当前用户是否是招募发布者（只有招募发布者才能发起合作邀请）
    const canShowCooperationBtn = computed(() => {
      if (!activeWantedInfo.value || !currentUser.value) return false
      // 当前用户是招募发布者
      return activeWantedInfo.value.userId === currentUser.value.userId
    })

    // 检查当前会话是否已发送过合作邀请或已有订单
    const checkCooperationStatus = () => {
      if (!activeMessages.value) return
      const messages = activeMessages.value
      // 检查是否有合作邀请或确认消息
      const hasCooperationMessage = messages.some(m =>
          m.isCooperationInvite || m.isCooperationConfirm
      )
      cooperationSent.value = hasCooperationMessage

      // 如果有确认消息，标记所有邀请消息为已处理
      const hasConfirmMessage = messages.some(m => m.isCooperationConfirm)
      if (hasConfirmMessage) {
        messages.forEach(m => {
          if (m.isCooperationInvite) {
            m.handled = true
          }
        })
      }
    }

    // 监听活动会话变化，重置合作状态
    watch(activeSessionId, () => {
      cooperationSent.value = false
      checkCooperationStatus()
    })

    // 监听消息变化，更新合作状态
    watch(activeMessages, () => {
      checkCooperationStatus()
    }, {deep: true})

    // 发送合作邀请
    const sendCooperationInvite = async () => {
      if (!activeReceiverId.value || !activeWantedInfo.value || sendingCooperation.value || cooperationSent.value) return

      sendingCooperation.value = true
      messageError.value = ''
      try {
        const res = await sendCooperationInviteApi({
          receiverId: activeReceiverId.value,
          wantedId: activeWantedInfo.value.wantedId
        })

        // 添加消息到本地列表
        const key = activeSessionId.value
        if (!messagesMap.value[key]) messagesMap.value[key] = []
        messagesMap.value[key].push({
          mine: true,
          text: '',
          isImage: false,
          imagePath: '',
          isCooperationInvite: true,
          isCooperationConfirm: false,
          handled: false,
          raw: res
        })
        cooperationSent.value = true // 标记已发送
        scrollToBottom()
      } catch (e) {
        messageError.value = e.message || '发送合作邀请失败'
      } finally {
        sendingCooperation.value = false
      }
    }

    // 处理同意合作
    const handleAcceptCooperation = async (message) => {
      if (!activeSession.value || !activeWantedInfo.value) return

      // 防止重复点击：如果已经在处理中或已处理，直接返回
      if (sendingCooperation.value || message.handled) return

      // 获取招募发布者ID（即消息发送者）
      const publisherId = message.raw.senderId
      const wantedId = activeWantedInfo.value.wantedId
      const needType = activeWantedInfo.value.needType // 0=需要模特, 1=需要摄影

      // 立即标记为已处理，防止重复点击
      message.handled = true
      sendingCooperation.value = true
      messageError.value = ''

      try {
        const res = await confirmCooperationApi({
          receiverId: publisherId,
          wantedId: wantedId
        })

        // 添加确认消息到本地列表
        const key = activeSessionId.value
        if (!messagesMap.value[key]) messagesMap.value[key] = []
        messagesMap.value[key].push({
          mine: true,
          text: '',
          isImage: false,
          imagePath: '',
          isCooperationInvite: false,
          isCooperationConfirm: true,
          handled: false,
          raw: res
        })
        cooperationSent.value = true // 标记已完成合作
        scrollToBottom()

        console.log('确认合作返回数据:', res, 'needType:', needType)

        // 根据招募类型决定后续行为
        if (needType === 0) {
          // needType=0：需要模特的招募，摄影发布，模特同意后自动跳转支付
          showToast('已同意合作，订单已生成，3秒后自动跳转支付页面...', 3000)
          if (res && res.orderId) {
            setTimeout(() => {
              window.location.href = `/orderPay?orderId=${res.orderId}`
            }, 3000)
          } else {
            console.error('返回数据中没有orderId:', res)
          }
        } else if (needType === 1) {
          // needType=1：需要摄影的招募，模特发布，摄影同意后发消息，模特点"去支付"按钮
          showToast('已同意合作，订单已生成', 2000)
        } else {
          // 未知类型，默认显示提示
          showToast('已同意合作，订单已生成', 2000)
        }
      } catch (e) {
        // 如果失败，恢复handled状态
        message.handled = false
        messageError.value = e.message || '确认合作失败'
      } finally {
        sendingCooperation.value = false
      }
    }

    // 跳转到支付页面
    const goToPay = (orderId) => {
      if (!orderId) {
        showToast('订单ID为空，无法跳转', 2000)
        return
      }
      window.location.href = `/orderPay?orderId=${orderId}`
    }

    const wsRef = ref(null)
    const heartbeatTimerRef = ref(null)

    const handleIncomingMessage = (msg) => {
      if (!msg) return
      const selfId = currentUser.value && currentUser.value.userId
      if (!selfId) return
      if (!msg.receiverId || msg.receiverId !== selfId) return

      // 处理系统通知消息
      if (msg.contentType === MESSAGE_TYPE.SYSTEM) {
        console.log('[Chat] 收到系统通知消息')
        // 刷新未读数量
        loadNotificationUnreadCount()
        // 刷新最新消息预览
        loadLatestNotification()
        // 如果当前正在查看系统消息会话，重新加载第一页（这样新消息会显示在顶部）
        if (activeSessionId.value === 'system-notification') {
          loadSystemNotifications()
        }
        return
      }

      const sessionId = msg.sessionId
      const sendTime = msg.sendTime || msg.createTime

      let session = sessions.value.find(s => s.sessionId === sessionId || s.id === sessionId)
      const otherUserId = msg.senderId === selfId ? msg.receiverId : msg.senderId

      if (!session) {
        const simpleSession = {
          id: sessionId || otherUserId,
          sessionId: sessionId || null,
          otherUserId,
          name: `用户${otherUserId}`,
          avatar: '',
          lastMsg: '',
          time: '',
          unreadCount: 0,
          isTemp: !sessionId,
          wantedInfoId: msg.wantedId
        }
        sessions.value.unshift(simpleSession)
        session = simpleSession
      }

      const key = session.id
      if (!messagesMap.value[key]) messagesMap.value[key] = []

      const isMine = !!(selfId && msg.senderId === selfId)
      const isImage = !!msg.fileUrl && msg.contentType === MESSAGE_TYPE.IMAGE
      const isCooperationInvite = msg.contentType === MESSAGE_TYPE.COOPERATION_INVITE
      const isCooperationConfirm = msg.contentType === MESSAGE_TYPE.COOPERATION_CONFIRM

      const item = {
        mine: isMine,
        text: (isImage || isCooperationInvite || isCooperationConfirm) ? '' : (msg.content || ''),
        isImage,
        imagePath: msg.fileUrl || '',
        isCooperationInvite,
        isCooperationConfirm,
        handled: false,
        raw: msg
      }

      messagesMap.value[key].push(item)

      if (isCooperationConfirm) {
        messagesMap.value[key].forEach(m => {
          if (m.isCooperationInvite) {
            m.handled = true
          }
        })
      }

      const previewText = isImage
          ? '[图片]'
          : isCooperationInvite
              ? '合作邀请'
              : isCooperationConfirm
                  ? '合作确认'
                  : (msg.content || '')

      const isActiveSession = activeSessionId.value === key

      sessions.value = sessions.value.map(s => {
        if (s.id !== key) return s
        const baseUnread = s.unreadCount || 0
        return {
          ...s,
          lastMsg: previewText,
          time: formatTime(sendTime),
          unreadCount: isActiveSession ? 0 : baseUnread + 1
        }
      })

      if (isActiveSession) {
        if (session.sessionId) {
          try {
            markAsRead({sessionId: session.sessionId})
          } catch (e) {
          }
        }

        let shouldAutoScroll = true
        const container = dialogBodyRef.value
        if (container) {
          const threshold = 60
          const distanceToBottom = container.scrollHeight - (container.scrollTop + container.clientHeight)
          shouldAutoScroll = distanceToBottom <= threshold
        }

        if (shouldAutoScroll) {
          scrollToBottom()
        }
      }
    }

    const clearHeartbeat = () => {
      if (heartbeatTimerRef.value) {
        window.clearInterval(heartbeatTimerRef.value)
        heartbeatTimerRef.value = null
      }
    }

    const connectWebSocket = () => {
      if (!currentUser.value) return
      const token = window.localStorage.getItem('token')
      if (!token) return
      try {
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
        const hostname = window.location.hostname
        const wsPort = 8888
        const url = `${protocol}//${hostname}:${wsPort}/ws?token=${encodeURIComponent(token)}`
        console.log('[Chat] 尝试建立 WebSocket 连接:', url)
        const ws = new WebSocket(url)
        wsRef.value = ws

        ws.onopen = () => {
          console.log('[Chat] WebSocket 连接成功')
          clearHeartbeat()
          heartbeatTimerRef.value = window.setInterval(() => {
            if (wsRef.value && wsRef.value.readyState === WebSocket.OPEN) {
              try {
                wsRef.value.send(JSON.stringify({contentType: MESSAGE_TYPE.SYSTEM}))
              } catch (e) {
              }
            } else {
              clearHeartbeat()
            }
          }, 5000)
        }

        ws.onmessage = (event) => {
          try {
            const data = JSON.parse(event.data)
            console.log('[Chat] 收到 WebSocket 消息:', data)
            handleIncomingMessage(data)
          } catch (e) {
            console.error('处理WebSocket消息失败', e)
          }
        }

        ws.onclose = () => {
          console.log('[Chat] WebSocket 连接关闭')
          clearHeartbeat()
          wsRef.value = null
        }

        ws.onerror = (e) => {
          console.error('[Chat] WebSocket 出错', e)
          clearHeartbeat()
        }
      } catch (e) {
        console.error('建立WebSocket连接失败', e)
      }
    }

    onMounted(() => {
      document.addEventListener('click', closeUserMenu)
      loadSessions()
      connectWebSocket()
      loadNotificationUnreadCount()
      loadLatestNotification() // 加载最新系统消息
    })

    onUnmounted(() => {
      document.removeEventListener('click', closeUserMenu)
      clearHeartbeat()
      if (wsRef.value) {
        try {
          wsRef.value.close()
        } catch (e) {
        }
        wsRef.value = null
      }
      // 清理 Toast 定时器
      if (toastTimer) {
        clearTimeout(toastTimer)
        toastTimer = null
      }
    })

    return {
      currentUser,
      getAvatarUrl,
      getImageUrl,
      getDialogTitle,
      handleAvatarError,
      handleImageError,
      activeWantedInfo,
      goToWantedDetail,
      sessions,
      filteredSessions,
      loadingSessions,
      sessionsError,
      loadingMessages,
      messageError,
      sending,
      activeSessionId,
      activeSession,
      activeMessages,
      computedMessages,
      activeReceiverId,
      activateSession,
      dialogBodyRef,
      draft,
      send,
      searchText,
      currentTab,
      formatUnread,
      notificationUnreadCount,
      systemNotifications,
      loadingNotifications,
      handleNotificationClick,
      formatNotificationTime,
      imageInputRef,
      userMenuOpen,
      toggleUserMenu,
      goProfile,
      handleLogout,
      goHomeLogin,
      openChatIcon,
      goHomeCommunity,
      goHomeWanted,
      goCreatorCenter,
      triggerSelectImage,
      handleImageChange,
      // 合作功能
      sendingCooperation,
      cooperationSent,
      canShowCooperationBtn,
      sendCooperationInvite,
      handleAcceptCooperation,
      goToPay,
      handleDialogScroll,
      // Toast
      toast,
      showToast
    }
  }
}
</script>

<style scoped>
.chat-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 顶部导航，与 Home 保持一致 */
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
  justify-content: center;
}

.search-box {
  position: relative;
  width: 100%;
  max-width: 500px;
}

.search-input {
  width: 100%;
  padding: 9px 44px 9px 18px;
  border: 1px solid #e0e0e0;
  border-radius: 22px;
  font-size: 15px;
  outline: none;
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
  width: 240px;
  display: flex;
  justify-content: flex-end;
}

.login-btn {
  padding: 6px 14px;
  background-color: #333;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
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

.message-icon svg {
  width: 20px;
  height: 20px;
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

/* 主体区域与左侧导航，与 Home 一致 */
.chat-main {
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

/* 聊天布局保持原有样式 */
.chat-content {
  flex: 1;
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 16px;
  /* 固定聊天区域高度：随视口高度变化，但不随内容增高 */
  height: calc(100vh - 160px);
  min-height: 480px;
  overflow: hidden;
}

.session-list {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.session-header {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.session-tabs {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  padding: 0 4px;
}

.tab {
  font-size: 14px;
  color: #666;
  cursor: pointer;
  padding-bottom: 4px;
  position: relative;
}

.tab.active {
  color: #333;
  font-weight: 600;
}

.tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 16px;
  height: 2px;
  background-color: #333;
  border-radius: 1px;
}

.session-search {
  width: 100%;
  height: 34px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  padding: 0 10px;
  font-size: 14px;
}

.session-items {
  flex: 1;
  overflow-y: auto;
  /* 确保滚动条在会话列表内部生效 */
  min-height: 0;
}

.session-item {
  display: grid;
  grid-template-columns: 40px 1fr auto;
  gap: 10px;
  align-items: center;
  padding: 10px 12px;
  cursor: pointer;
}

.session-item.active,
.session-item:hover {
  background: #f7f7f7;
}

.session-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #e0e0e0;
  object-fit: cover;
}

.session-meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.session-title {
  color: #111;
  font-weight: 600;
}

.session-sub {
  font-size: 12px;
  color: #999;
}

.session-time {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  font-size: 12px;
  color: #bbb;
}

.session-unread {
  background-color: #ff4d4f;
  color: white;
  border-radius: 10px;
  padding: 0 6px;
  font-size: 11px;
  height: 16px;
  line-height: 16px;
  min-width: 16px;
  text-align: center;
  display: inline-block;
}

.dialog {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  display: grid;
  grid-template-rows: auto 1fr auto;
  height: 100%;
  overflow: hidden;
}

.dialog-header {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
}

.dialog-title {
  font-weight: 600;
  margin-bottom: 0;
}

/* 招募信息卡片 */
.wanted-card {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
  padding: 8px 10px;
  background: #f9f9f9;
  border: 1px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.wanted-card:hover {
  background: #f0f0f0;
}

.wanted-card-image {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}

.wanted-card-info {
  flex: 1;
  min-width: 0;
}

.wanted-card-title {
  font-size: 13px;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.wanted-card-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
  font-size: 12px;
}

.wanted-card-type {
  padding: 2px 6px;
  background: #e6f4ff;
  color: #1890ff;
  border-radius: 4px;
}

.wanted-card-money {
  color: #ff4d4f;
  font-weight: 500;
}

.dialog-body {
  position: relative;
  padding: 16px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
  /* 确保滚动条在消息区域内部生效 */
  min-height: 0;
}

.dialog-empty {
  padding: 40px 0;
  text-align: center;
  color: #999;
}

.dialog-status {
  text-align: center;
  color: #999;
  font-size: 13px;
  padding: 10px 0;
}

.dialog-status.small {
  font-size: 12px;
  padding: 5px 0;
}

.dialog-status.error {
  color: #ff4d4f;
}

/* 系统通知列表样式 */
.notification-list {
  padding: 8px 0;
}

.notification-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  margin-bottom: 0;
  background: #fafafa;
  cursor: pointer;
  transition: background-color 0.2s ease;
  position: relative;
  border-bottom: 1px solid #f0f0f0;
}

.notification-item:hover {
  background: #f5f5f5;
}

.notification-item:first-child {
  border-top: 1px solid #f0f0f0;
}

.notification-avatar {
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.notification-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.notification-text {
  color: #262626;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  font-weight: 400;
}

.notification-time {
  color: #8c8c8c;
  font-size: 12px;
  line-height: 1.4;
}

.notification-unread-dot {
  flex-shrink: 0;
  width: 8px;
  height: 8px;
  background: #ff4d4f;
  border-radius: 50%;
  margin-left: 8px;
}

.message-time {
  text-align: center;
  font-size: 12px;
  color: #999;
  margin: 4px 0;
}

.msg {
  display: flex;
  gap: 20px;
  align-items: flex-start;
}

.msg.mine {
  flex-direction: row-reverse;
  justify-content: flex-end;
  /* 整条我方消息靠右对齐 */
  margin-left: auto;
}

.msg-content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.msg.mine .msg-content {
  align-items: flex-end;
}

.msg .bubble {
  display: inline-block;
  background: #f5f5f5;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 8px 10px;
  color: #333;
  line-height: 1.5;
  box-sizing: border-box;
  white-space: pre-wrap;
  word-break: break-word; /* 只在接近容器边界时换行，不主动截断短文本 */
  max-width: 100%; /* 由外层对话窗口控制最大宽度，气泡随内容自然增大 */
}

.msg.mine .bubble {
  background: #e6f4ff;
  border-color: #d0e7ff;
  margin-left: 0;
}

.msg-image {
  display: block;
  max-width: 220px;
  max-height: 220px;
  border-radius: 6px;
  object-fit: cover;
}

/* 图片消息不需要气泡背景和内边距，只保留图片本身
   这里用更高优先级的选择器覆盖前面的 .msg .bubble/.msg.mine .bubble 样式 */
.msg .image-bubble,
.msg.mine .image-bubble {
  background: transparent !important;
  border: none !important;
  padding: 0 !important;
}

.msg-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e0e0e0;
  object-fit: cover;
  flex-shrink: 0;
}

.dialog-input {
  border-top: 1px solid #f0f0f0;
  padding: 10px;
  display: flex;
  align-items: stretch;
  gap: 10px;
}

.dialog-input textarea {
  flex: 1;
  height: 60px;
  padding: 8px;
  resize: none;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  outline: none;
}

.image-btn {
  padding: 0 10px;
  background: #f5f5f5;
  border: 1px solid #e0e0e0;
  cursor: pointer;
}

.send-btn {
  padding: 0 17.6px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 6.6px;
  cursor: pointer;
}

/* 合作邀请按钮 */
.cooperation-invite-btn {
  padding: 0 13.2px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.cooperation-invite-btn:hover:not(:disabled) {
  background: #555;
}

.cooperation-invite-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 合作卡片消息样式 */
.cooperation-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 20px;
  background: #fafafa;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  min-width: 240px;
  max-width: 336px;
}

.cooperation-card.invite {
  background: #fafafa;
  border-color: #e0e0e0;
}

.cooperation-card.confirm {
  background: #f7f7f7;
  border-color: #e0e0e0;
}

.cooperation-card-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.cooperation-card-text {
  font-size: 14px;
  color: #333;
  text-align: center;
  line-height: 1.5;
  margin-bottom: 12px;
}

.cooperation-card-actions {
  display: flex;
  gap: 12px;
}

.cooperation-btn {
  padding: 8px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.cooperation-btn.accept {
  background: #333;
  color: #fff;
}

.cooperation-btn.accept:hover {
  background: #555;
}

.cooperation-btn.reject {
  background: #f5f5f5;
  color: #999;
  border: 1px solid #e0e0e0;
}

.cooperation-btn.reject:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.cooperation-btn.pay {
  background: #ff4d4f;
  color: #fff;
}

.cooperation-btn.pay:hover {
  background: #ff7875;
}

.cooperation-card-status {
  font-size: 12px;
  color: #999;
  padding: 4px 12px;
  background: #f0f0f0;
  border-radius: 12px;
}

/* Toast 提示框样式 */
.toast-mask {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  pointer-events: none;
}

.toast-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  min-width: 200px;
  padding: 16px 24px;
  background: rgba(0, 0, 0, 0.85);
  color: #fff;
  border-radius: 8px;
  font-size: 15px;
  line-height: 1.5;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
}

.toast-box::before {
  content: '!';
  width: 28px;
  height: 28px;
  background: #fff;
  color: #333;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 18px;
}

/* Fade 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
