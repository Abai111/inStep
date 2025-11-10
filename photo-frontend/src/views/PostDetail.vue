<template>
  <div class="detail-wrapper">
    <!-- 顶部固定栏：返回 + 分享 -->
    <div class="detail-top-bar">
      <button class="top-btn back-btn" @click="$emit('back')">
        <span>‹</span>
        <span>返回</span>
      </button>
      <button aria-label="分享" class="top-btn share-btn">
        <svg fill="none" height="18" viewBox="0 0 24 24" width="18" xmlns="http://www.w3.org/2000/svg">
          <path d="M12 16v-8m0 0l-4 4m4-4l4 4" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                stroke-width="1.8"/>
          <path d="M6 20h12a2 2 0 0 0 2-2v-3" stroke="currentColor" stroke-linecap="round" stroke-width="1.8"/>
        </svg>
      </button>
    </div>

    <!-- 中间可滚动区域：帖子详情 + 评论 -->
    <div ref="scrollAreaRef" class="detail-scroll-area">
      <!-- 图片轮播（仅在有图片时显示） -->
      <div v-if="images.length > 0" class="image-slider" @touchstart.passive="onTouchStart"
           @touchend.passive="onTouchEnd">
        <button v-if="images.length > 1" class="nav-btn prev" @click="prevImage">‹</button>
        <img :src="getImageUrl(images[currentIndex]?.imagePath)" class="slider-image" @error="handleImageError"/>
        <button v-if="images.length > 1" class="nav-btn next" @click="nextImage">›</button>
        <div v-if="images.length > 1" class="image-indicator">{{ currentIndex + 1 }}/{{ images.length }}</div>
      </div>

      <!-- 帖子信息 -->
      <section class="post-info">
        <div class="author-row">
          <img :src="getAvatarUrl(detail?.postInfoVO?.avatar)" class="author-avatar" @error="handleAvatarError"/>
          <div class="author-meta">
            <div class="author-name">{{ detail?.postInfoVO?.nickName }}</div>
          </div>
          <button v-if="showFollowBtn" :class="['follow-btn', { followed: isFocused }]" @click="handleFollow">
            {{ isFocused ? '已关注' : '+ 关注' }}
          </button>
        </div>
        <h1 class="post-title">{{ detail?.postInfoVO?.title }}</h1>
        <div class="post-content">{{ detail?.postInfoVO?.content }}</div>
        <div class="meta-row">
          <div class="meta-left">
            <span class="category">{{ detail?.postInfoVO?.categoryName }}</span>
            <span v-if="tags.length" class="tags">
              <span v-for="tag in tags" :key="tag" class="tag">{{ tag }}</span>
            </span>
          </div>
        </div>
        <div class="post-time">{{ detail?.postInfoVO?.postTime }}</div>
      </section>

      <!-- 评论区 -->
      <section class="comment-section">
        <div class="comment-header">
          <div class="total">全部评论 {{ detail?.postInfoVO?.commentCount || 0 }}</div>
          <div class="order">
            <button :class="['order-btn', {active: orderType===0}]" @click="switchOrder(0)">热度</button>
            <button :class="['order-btn', {active: orderType===1}]" @click="switchOrder(1)">时间</button>
          </div>
        </div>

        <div class="comment-list">
          <div v-for="parent in comments" :key="parent.commentId" class="comment-card">
            <div class="comment-top">
              <img :src="getAvatarUrl(parent.avatar)" class="c-avatar" @error="handleAvatarError"/>
              <div class="c-meta">
                <div class="c-name">{{ parent.nickName }}</div>
                <div class="c-time">{{ parent.postTime }}</div>
              </div>
              <div :class="{ active: commentLikeMap[parent.commentId] }" class="c-like"
                   @click="toggleCommentLike(parent)">
                <span class="stat-icon icon-like"></span>
                <span>{{ parent.likeCount || 0 }}</span>
              </div>
            </div>
            <div class="c-content">{{ parent.content }}</div>

            <div v-if="parent.children && parent.children.length" class="child-list">
              <div v-for="child in parent.children" :key="child.commentId" class="child-item">
                <span class="child-name">{{ child.nickName }}</span>
                <span v-if="child.replyNickName" class="child-reply"> 回复 {{ child.replyNickName }}</span>
                <span class="child-reply">：</span>
                <span class="child-text">{{ child.content }}</span>
                <span class="child-time"> · {{ child.postTime }}</span>
              </div>
              <div v-if="hasMoreChild(parent)" class="child-more" @click="loadMoreChild(parent)">
                <span v-if="(parent.childCommentPageNo || 1) === 1">全部 {{ parent.childCommentCount }} 条回复 ▼</span>
                <span v-else>查看更多回复 ▼</span>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <!-- 底部固定栏：评论输入 + 操作按钮 -->
    <div class="detail-bottom-bar">
      <input class="comment-input" placeholder="参与讨论"/>
      <div class="bottom-actions">
        <div :class="{ active: isPostLiked }" class="action-item" @click="togglePostLike">
          <span class="action-icon icon-like"></span>
          <span class="action-count">{{ detail?.postInfoVO?.likeCount || 0 }}</span>
        </div>
        <div :class="{ active: isPostCollected }" class="action-item" @click="togglePostCollect">
          <span class="action-icon icon-collect"></span>
          <span class="action-count">{{ detail?.postInfoVO?.collectCount || 0 }}</span>
        </div>
        <div class="action-item">
          <span class="action-icon icon-comment"></span>
          <span class="action-count">{{ detail?.postInfoVO?.commentCount || 0 }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {computed, onMounted, ref, watch} from 'vue'
import {getPostDetail} from '../api/post'
import {loadComment, loadMoreChildComments} from '../api/comment'
import {cancelFocus, focusUser, isFocus} from '../api/userCenter'
import {doAction} from '../api/userAction'

export default {
  name: 'PostDetail',
  props: {
    postId: {type: Number, required: true}
  },
  setup(props) {
    const detail = ref(null)
    const images = ref([])
    const currentIndex = ref(0)
    const tags = computed(() => (detail.value?.postInfoVO?.tags || '').split('，').filter(t => t.trim()))

    const commentTotal = ref(0)
    const comments = ref([])
    const orderType = ref(0) // 0 热度，1 时间

    const scrollAreaRef = ref(null)
    const isFocused = ref(false) // 是否已关注
    const showFollowBtn = ref(true) // 是否显示关注按钮（自己的帖子不显示）

    // 用户行为状态
    const isPostLiked = ref(false) // 是否点赞帖子
    const isPostCollected = ref(false) // 是否收藏帖子
    const commentLikeMap = ref({}) // 评论点赞状态映射 { commentId: true/false }

    const getImageUrl = (path) => (path ? `/web/file/getResource/${path}` : '')
    const getAvatarUrl = (avatar) => avatar ? `/web/file/getResource/${avatar}` : '/web/file/getResource/image/avatar/default.jpg'
    const handleAvatarError = (e) => {
      e.target.src = '/web/file/getResource/image/avatar/default.jpg'
    }
    const handleImageError = (e) => {
      e.target.src = ''
    }

    const fetchDetail = async () => {
      const res = await getPostDetail(props.postId)
      if (res && res.postInfoVO) {
        detail.value = res
        images.value = res.postInfoVO.imagePath || []
        currentIndex.value = 0
        // 检查关注状态
        checkFollowStatus(res.postInfoVO.userId)
        // 解析用户行为
        parseUserActions(res.userActionList || [])
      } else if (res && res.data && res.data.postInfoVO) {
        // 某些后端适配 data 包裹
        detail.value = res.data
        images.value = res.data.postInfoVO.imagePath || []
        currentIndex.value = 0
        // 检查关注状态
        checkFollowStatus(res.data.postInfoVO.userId)
        // 解析用户行为
        parseUserActions(res.data.userActionList || [])
      }
    }

    // 解析用户行为列表
    const parseUserActions = (actionList) => {
      isPostLiked.value = false
      isPostCollected.value = false

      actionList.forEach(action => {
        if (action.actionType === 2) {
          // 帖子点赞
          isPostLiked.value = true
        } else if (action.actionType === 3) {
          // 帖子收藏
          isPostCollected.value = true
        }
      })
    }

    const checkFollowStatus = async (userId) => {
      try {
        const res = await isFocus(userId)
        if (res === null || res.data === null) {
          // 自己的帖子，不显示关注按钮
          showFollowBtn.value = false
        } else {
          showFollowBtn.value = true
          isFocused.value = res === true || res.data === true
        }
      } catch (error) {
        console.error('检查关注状态失败:', error)
        showFollowBtn.value = true
        isFocused.value = false
      }
    }

    const handleFollow = async () => {
      const userId = detail.value?.postInfoVO?.userId
      if (!userId) return

      try {
        if (isFocused.value) {
          // 取消关注
          await cancelFocus(userId)
          isFocused.value = false
        } else {
          // 关注
          await focusUser(userId)
          isFocused.value = true
        }
      } catch (error) {
        console.error('关注操作失败:', error)
      }
    }

    const fetchComments = async () => {
      const res = await loadComment({postId: props.postId, pageNo: 1, orderType: orderType.value})
      const data = res?.data || res
      if (data && data.commentData) {
        commentTotal.value = data.commentData.totalCount || 0
        comments.value = (data.commentData.list || []).map(it => ({...it}))
        // 解析评论的点赞状态
        parseCommentActions(data.userActionList || [])
      }
    }

    // 解析评论点赞状态
    const parseCommentActions = (actionList) => {
      const likeMap = {}
      actionList.forEach(action => {
        if (action.actionType === 0 && action.commentId) {
          // 评论点赞
          likeMap[action.commentId] = true
        }
      })
      commentLikeMap.value = likeMap
    }

    // 切换帖子点赞
    const togglePostLike = async () => {
      try {
        await doAction(2, String(props.postId))
        isPostLiked.value = !isPostLiked.value
        // 更新点赞数
        if (detail.value?.postInfoVO) {
          detail.value.postInfoVO.likeCount += isPostLiked.value ? 1 : -1
        }
      } catch (error) {
        console.error('点赞失败:', error)
      }
    }

    // 切换帖子收藏
    const togglePostCollect = async () => {
      try {
        await doAction(3, String(props.postId))
        isPostCollected.value = !isPostCollected.value
        // 更新收藏数
        if (detail.value?.postInfoVO) {
          detail.value.postInfoVO.collectCount += isPostCollected.value ? 1 : -1
        }
      } catch (error) {
        console.error('收藏失败:', error)
      }
    }

    // 切换评论点赞
    const toggleCommentLike = async (comment) => {
      try {
        await doAction(0, String(props.postId), comment.commentId)
        const isLiked = commentLikeMap.value[comment.commentId]
        commentLikeMap.value[comment.commentId] = !isLiked
        // 更新点赞数
        comment.likeCount += isLiked ? -1 : 1
      } catch (error) {
        console.error('评论点赞失败:', error)
      }
    }

    const hasMoreChild = (parent) => {
      const total = parent.childCommentCount || 0
      const loaded = (parent.children?.length || 0)
      return loaded < total
    }

    const loadMoreChild = async (parent) => {
      const pageNo = (parent.childCommentPageNo || 1)
      const loadCount = parent.childCommentLoadCount || 8
      const res = await loadMoreChildComments({commentId: parent.commentId, pageNo, loadCount})
      const list = res?.data || res || []
      parent.children = (parent.children || []).concat(list)
      parent.childCommentPageNo = pageNo
    }

    const nextImage = () => {
      if (!images.value.length) return
      currentIndex.value = (currentIndex.value + 1) % images.value.length
    }
    const prevImage = () => {
      if (!images.value.length) return
      currentIndex.value = (currentIndex.value - 1 + images.value.length) % images.value.length
    }

    const onImageLoad = () => {
      // reserved
    }

    const switchOrder = (type) => {
      if (orderType.value === type) return
      orderType.value = type
      fetchComments()
    }

    // 滑动切换
    const touchStartX = ref(0)
    const touchEndX = ref(0)
    const onTouchStart = (e) => {
      touchStartX.value = e.touches[0].clientX
    }
    const onTouchEnd = (e) => {
      touchEndX.value = e.changedTouches[0].clientX
      const dx = touchEndX.value - touchStartX.value
      if (Math.abs(dx) > 30) {
        dx < 0 ? nextImage() : prevImage()
      }
    }

    onMounted(() => {
      fetchDetail()
      fetchComments()
    })

    watch(() => props.postId, () => {
      fetchDetail()
      fetchComments()
      if (scrollAreaRef.value) scrollAreaRef.value.scrollTo({top: 0})
    })

    return {
      detail,
      images,
      currentIndex,
      tags,
      commentTotal,
      comments,
      orderType,
      scrollAreaRef,
      isFocused,
      showFollowBtn,
      isPostLiked,
      isPostCollected,
      commentLikeMap,
      getImageUrl,
      getAvatarUrl,
      handleAvatarError,
      handleImageError,
      nextImage,
      prevImage,
      onTouchStart,
      onTouchEnd,
      switchOrder,
      hasMoreChild,
      loadMoreChild,
      handleFollow,
      togglePostLike,
      togglePostCollect,
      toggleCommentLike
    }
  }
}
</script>

<style scoped>
/* 整体布局：固定顶栏 + 可滚动中间 + 固定底栏 */
.detail-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f5f5f5;
}

/* 顶部固定栏 */
.detail-top-bar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 20px;
  background: #fff;
  border-bottom: 1px solid #eee;
  z-index: 100;
}

.top-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border: 1px solid #eee;
  border-radius: 8px;
  background: #fff;
  color: #333;
  cursor: pointer;
  font-size: 13px;
}

.top-btn:hover {
  background: #f7f7f7;
}

/* 中间可滚动区域 */
.detail-scroll-area {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  background: #f5f5f5;
}

/* 图片轮播 */
.image-slider {
  position: relative;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 360px;
  max-height: 70vh;
}

.slider-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}

.nav-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  border: none;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(0, 0, 0, .5);
  color: #fff;
  cursor: pointer;
  font-size: 24px;
}

.prev {
  left: 12px;
}

.next {
  right: 12px;
}

.image-indicator {
  position: absolute;
  right: 12px;
  top: 12px;
  background: rgba(0, 0, 0, .5);
  color: #fff;
  border-radius: 10px;
  padding: 2px 8px;
  font-size: 12px;
}

/* 帖子信息 */
.post-info {
  background: #fff;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.author-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  background: #eee;
}

.author-meta {
  display: flex;
  flex-direction: column;
}

.author-name {
  color: #333;
  font-weight: 600;
}

.follow-btn {
  margin-left: auto;
  padding: 6px 12px;
  border: none;
  background: #333;
  color: #fff;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.follow-btn.followed {
  background: #f5f5f5;
  color: #999;
  border: 1px solid #e0e0e0;
}

.follow-btn:hover {
  opacity: 0.8;
}

.post-title {
  margin: 0 0 12px;
  font-size: 20px;
  color: #111;
  font-weight: 600;
}

.post-content {
  color: #444;
  line-height: 1.8;
  white-space: pre-wrap;
  margin-bottom: 12px;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.category {
  color: #666;
  font-size: 14px;
}

.tags {
  display: flex;
  gap: 6px;
}

.tag {
  display: inline-block;
  background: #e0e0e0;
  color: #666;
  border-radius: 4px;
  padding: 2px 6px;
  font-size: 12px;
}

.post-time {
  color: #999;
  font-size: 12px;
}

/* 评论区 */
.comment-section {
  background: #fff;
  padding: 16px;
}

.comment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.total {
  font-weight: 600;
  color: #333;
  font-size: 16px;
}

.order {
  display: flex;
  gap: 8px;
}

.order-btn {
  padding: 6px 10px;
  border: 1px solid #eee;
  background: #f7f7f7;
  border-radius: 6px;
  cursor: pointer;
  color: #666;
  font-size: 14px;
}

.order-btn.active {
  background: #333;
  color: #fff;
  border-color: #333;
}

.comment-list {
  display: flex;
  flex-direction: column;
}

.comment-card {
  padding: 16px 0;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
}

.comment-card:last-child {
  border-bottom: none;
}

.comment-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.c-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  background: #eee;
}

.c-meta {
  display: flex;
  flex-direction: column;
}

.c-name {
  color: #333;
  font-weight: 600;
  font-size: 15px;
}

.c-time {
  color: #999;
  font-size: 12px;
  margin-top: 2px;
}

.c-like {
  margin-left: auto;
  color: #999;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.3s;
}

.c-like:hover {
  color: #666;
}

.c-like.active {
  color: #333;
}

.c-content {
  margin-top: 10px;
  color: #333;
  line-height: 1.7;
  font-size: 15px;
}

.child-list {
  margin-top: 12px;
  background: #f7f7f7;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.child-item {
  color: #333;
  font-size: 14px;
  line-height: 1.6;
}

.child-name {
  color: #0958d9;
}

.child-reply {
  color: #999;
}

.child-time {
  color: #999;
  font-size: 12px;
}

.child-more {
  padding-top: 10px;
  margin-top: 10px;
  border-top: 1px solid #e5e5e5;
  color: #999;
  cursor: pointer;
  font-size: 14px;
  text-align: center;
}

/* 底部固定栏 */
.detail-bottom-bar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: #fff;
  border-top: 1px solid #eee;
  z-index: 100;
}

.comment-input {
  flex: 1;
  height: 36px;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 0 12px;
  background: #f7f7f7;
  font-size: 14px;
}

.bottom-actions {
  display: flex;
  gap: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: #999;
  cursor: pointer;
  transition: color 0.3s;
}

.action-item:hover {
  color: #666;
}

.action-item.active {
  color: #333;
}

.action-icon {
  width: 22px;
  height: 22px;
  display: inline-block;
  background-color: currentColor;
}

.action-count {
  font-size: 12px;
}

/* 图标 */
.stat-icon {
  width: 16px;
  height: 16px;
  display: inline-block;
  background-color: currentColor;
}

.icon-like {
  -webkit-mask: url('../static/icon/like.svg') no-repeat center/contain;
  mask: url('../static/icon/like.svg') no-repeat center/contain;
}

.icon-comment {
  -webkit-mask: url('../static/icon/comment.svg') no-repeat center/contain;
  mask: url('../static/icon/comment.svg') no-repeat center/contain;
}

.icon-collect {
  -webkit-mask: url('../static/icon/collection.svg') no-repeat center/contain;
  mask: url('../static/icon/collection.svg') no-repeat center/contain;
}

/* 底部操作栏图标也使用相同的mask */
.action-icon.icon-like {
  -webkit-mask: url('../static/icon/like.svg') no-repeat center/contain;
  mask: url('../static/icon/like.svg') no-repeat center/contain;
}

.action-icon.icon-comment {
  -webkit-mask: url('../static/icon/comment.svg') no-repeat center/contain;
  mask: url('../static/icon/comment.svg') no-repeat center/contain;
}

.action-icon.icon-collect {
  -webkit-mask: url('../static/icon/collection.svg') no-repeat center/contain;
  mask: url('../static/icon/collection.svg') no-repeat center/contain;
}
</style>
