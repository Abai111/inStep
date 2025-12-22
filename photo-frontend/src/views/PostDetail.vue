<template>
  <div class="detail-wrapper">
    <!-- 消息提示 Toast (模态框样式) -->
    <transition name="toast-fade">
      <div v-if="toast.visible" class="toast-overlay">
        <div class="toast-content">
          <div class="toast-icon">
            <span>!</span>
          </div>
          <div class="toast-message">{{ toast.message }}</div>
        </div>
      </div>
    </transition>

    <!-- 顶部固定栏：返回 + 分享 -->
    <div class="detail-top-bar">
      <button class="top-btn back-btn" @click="handleBack">
        <span>‹</span>
        <span>返回</span>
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
          <img :src="getAvatarUrl(detail?.postInfoVO?.avatar)" class="author-avatar" style="cursor: pointer"
               @click="goProfile(detail?.postInfoVO?.userId)" @error="handleAvatarError"/>
          <div class="author-meta">
            <div class="author-name" style="cursor: pointer" @click="goProfile(detail?.postInfoVO?.userId)">
              {{ detail?.postInfoVO?.nickName }}
            </div>
          </div>
          <button v-if="showFollowBtn" :class="['follow-btn', { followed: isFocused }]" @click="handleFollow">
            {{ focusStatus === 2 ? '互相关注' : (isFocused ? '已关注' : (focusStatus === 3 ? '回关' : '+ 关注')) }}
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
          <div v-for="parent in comments" :key="parent.commentId" :data-comment-id="parent.commentId"
               class="comment-card" @click.self="replyToComment(parent)">
            <div class="comment-top">
              <img :src="getAvatarUrl(parent.avatar)" class="c-avatar" @error="handleAvatarError"/>
              <div class="c-meta">
                <div class="c-name">{{ parent.nickName }}</div>
                <div class="c-time">{{ parent.postTime }}</div>
              </div>
              <div :class="{ active: commentLikeMap[parent.commentId] }" class="c-like"
                   @click.stop="toggleCommentLike(parent)">
                <span class="stat-icon icon-like"></span>
                <span>{{ parent.likeCount || 0 }}</span>
              </div>
            </div>
            <div class="c-content" @click="replyToComment(parent)">{{ parent.content }}</div>

            <div v-if="parent.children && parent.children.length" class="child-list">
              <div v-for="child in parent.children" :key="child.commentId" :data-comment-id="child.commentId"
                   class="child-item" @click="replyToComment(child, parent)">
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

        <!-- 加载状态 -->
        <div v-if="commentLoading" class="loading-more">加载中...</div>
        <div v-if="!commentLoading && commentNoMore && comments.length > 0" class="no-more">没有更多评论了</div>
      </section>
    </div>

    <!-- 底部固定栏：评论输入 + 操作按钮 -->
    <div :class="{ 'input-active': isInputActive }" class="detail-bottom-bar">
      <div :class="{ 'expanded': isInputActive }" class="input-container">
        <div :class="{ 'active': isInputActive }" class="comment-input-wrapper">
          <div v-if="replyTo" class="reply-info">
            <span class="reply-text">回复 <span class="reply-name">{{ replyTo.nickName }}</span>: <span
                class="reply-content">{{ replyTo.content }}</span></span>
            <button class="close-reply" @click="cancelReply">×</button>
          </div>
          <textarea
              ref="commentInput"
              v-model="commentText"
              :placeholder="replyTo ? '请输入回复' : '参与讨论'"
              class="comment-input"
              rows="1"
              @blur="handleInputBlur"
              @focus="activateInput"
              @input="adjustHeight"
          ></textarea>
          <div v-show="isInputActive" class="input-actions">
            <button class="action-btn cancel" @click="deactivateInput">取消</button>
            <button class="action-btn send" @click="sendComment">发送</button>
          </div>
        </div>
      </div>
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
import {computed, onMounted, onUnmounted, ref, watch} from 'vue'
import {getPostDetail} from '../api/post'
import {loadComment, loadMoreChildComments, postComment} from '../api/comment'
import {cancelFocus, focusUser, isFocus} from '../api/userCenter'
import {doAction} from '../api/userAction'

export default {
  name: 'PostDetail',
  props: {
    postId: {type: Number, required: true}
  },
  setup(props, {emit}) {
    const detail = ref(null)
    const images = ref([])
    const currentIndex = ref(0)
    const tags = computed(() => (detail.value?.postInfoVO?.tags || '').split(/[，,]/).filter(t => t.trim()))

    const commentTotal = ref(0)
    const comments = ref([])
    const orderType = ref(0) // 0 热度，1 时间
    const commentPageNo = ref(1)
    const commentLoading = ref(false)
    const commentNoMore = ref(false)

    const scrollAreaRef = ref(null)
    const isFocused = ref(false) // 是否已关注
    const focusStatus = ref(0) // 0: None, 1: Followed, 2: Mutual, 3: Fan
    const showFollowBtn = ref(true) // 是否显示关注按钮（自己的帖子不显示）

    // 用户行为状态
    const isPostLiked = ref(false) // 是否点赞帖子
    const isPostCollected = ref(false) // 是否收藏帖子
    const commentLikeMap = ref({}) // 评论点赞状态映射 { commentId: true/false }

    // Toast 状态
    const toast = ref({
      visible: false,
      message: ''
    })

    const showToast = (message) => {
      toast.value.visible = true
      toast.value.message = message
      setTimeout(() => {
        toast.value.visible = false
      }, 3000)
    }

    // 评论输入相关
    const commentInput = ref(null)
    const isInputActive = ref(false) // 评论输入框是否激活
    const commentText = ref('') // 评论内容
    const replyTo = ref(null) // 回复的评论
    const parentComment = ref(null) // 父评论（如果回复的是子评论）

    const getImageUrl = (path) => (path ? `/web/file/getResource/${path}` : '')
    const getAvatarUrl = (avatar) => avatar ? `/web/file/getResource/${avatar}` : '/web/file/getResource/image/avatar/default.jpg'
    const handleAvatarError = (e) => {
      e.target.src = '/web/file/getResource/image/avatar/default.jpg'
    }
    const handleImageError = (e) => {
      e.target.src = ''
    }

    const goProfile = (userId) => {
      if (!userId) return
      const postId = props.postId
      try {
        const url = new URL(window.location.origin + '/')
        url.searchParams.set('userId', String(userId))
        if (postId) {
          url.searchParams.set('postId', String(postId))
        }
        window.location.href = url.toString()
      } catch (e) {
        let href = `/?userId=${userId}`
        if (postId) href += `&postId=${postId}`
        window.location.href = href
      }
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
        const status = (res !== null && typeof res === 'object' && res.data !== undefined) ? res.data : res

        if (status === null) {
          // 自己的帖子，不显示关注按钮
          showFollowBtn.value = false
        } else {
          showFollowBtn.value = true
          focusStatus.value = Number(status)
          isFocused.value = (focusStatus.value === 1 || focusStatus.value === 2)
        }
      } catch (error) {
        console.error('检查关注状态失败:', error)
        showFollowBtn.value = true
        isFocused.value = false
        focusStatus.value = 0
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
          focusStatus.value = (focusStatus.value === 2) ? 3 : 0
        } else {
          // 关注
          await focusUser(userId)
          isFocused.value = true
          focusStatus.value = (focusStatus.value === 3) ? 2 : 1
        }
      } catch (error) {
        console.error('关注操作失败:', error)
      }
    }

    const fetchComments = async (isRefresh = true) => {
      if (commentLoading.value) return
      commentLoading.value = true

      try {
        const pageNo = isRefresh ? 1 : commentPageNo.value
        const res = await loadComment({postId: props.postId, pageNo, orderType: orderType.value})
        const data = res?.data || res

        if (data && data.commentData) {
          commentTotal.value = data.commentData.totalCount || 0
          const newComments = (data.commentData.list || []).map(it => ({...it}))

          if (isRefresh) {
            comments.value = newComments
            commentPageNo.value = 2 // 下一页从第2页开始
            commentNoMore.value = false
          } else {
            comments.value = comments.value.concat(newComments)
            commentPageNo.value += 1 // 加载完成后指向下一页
          }

          // 检查是否还有更多
          const pageTotal = data.commentData.pageTotal || 1
          commentNoMore.value = pageNo >= pageTotal

          // 解析评论的点赞状态
          parseCommentActions(data.userActionList || [])

          // 尝试定位评论
          if (isRefresh) {
            checkAndScrollToComment()
          }
        }
      } finally {
        commentLoading.value = false
      }
    }

    // 检查并滚动到目标评论
    const checkAndScrollToComment = () => {
      const hash = window.location.hash
      if (!hash || !hash.startsWith('#comment-')) return

      const targetId = hash.replace('#comment-', '')
      if (!targetId) return

      // 使用 setTimeout 确保 DOM 已更新
      setTimeout(() => {
        const el = document.querySelector(`[data-comment-id="${targetId}"]`)
        if (el) {
          el.scrollIntoView({behavior: 'smooth', block: 'center'})
          // 添加高亮样式
          el.classList.add('highlight-comment')
          // 2秒后移除高亮
          setTimeout(() => el.classList.remove('highlight-comment'), 2000)
        } else {
          console.log('未找到目标评论元素:', targetId)
        }
      }, 500)
    }

    const loadMoreComments = () => {
      if (commentLoading.value || commentNoMore.value) return
      fetchComments(false)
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
      commentPageNo.value = 1
      commentNoMore.value = false
      fetchComments(true)
    }

    const handleScroll = () => {
      const container = scrollAreaRef.value
      if (!container) return

      const scrollTop = container.scrollTop
      const scrollHeight = container.scrollHeight
      const clientHeight = container.clientHeight

      // 距离底部100px时触发加载
      if (scrollTop + clientHeight >= scrollHeight - 100) {
        loadMoreComments()
      }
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
      fetchComments(true)

      // 添加滚动监听
      if (scrollAreaRef.value) {
        scrollAreaRef.value.addEventListener('scroll', handleScroll)
      }
    })

    onUnmounted(() => {
      // 移除滚动监听
      if (scrollAreaRef.value) {
        scrollAreaRef.value.removeEventListener('scroll', handleScroll)
      }
    })

    watch(() => props.postId, () => {
      commentPageNo.value = 1
      commentNoMore.value = false
      fetchDetail()
      fetchComments(true)
      if (scrollAreaRef.value) scrollAreaRef.value.scrollTo({top: 0})
    })

    // 激活输入框
    const activateInput = () => {
      isInputActive.value = true
      // 稍后调整高度，确保元素已经得到了正确渲染
      setTimeout(adjustHeight, 10)
    }

    // 处理输入框失焦事件
    const handleInputBlur = (e) => {
      // 如果点击的是输入框内的按钮，不要关闭输入框
      if (e.relatedTarget && e.relatedTarget.classList.contains('action-btn')) {
        return
      }
      // 如果没有输入内容，则关闭输入框
      if (!commentText.value.trim()) {
        deactivateInput()
      }
    }

    // 回复评论
    const replyToComment = (comment, parent = null) => {
      replyTo.value = comment
      parentComment.value = parent
      activateInput()
      // 将焦点设置到输入框
      setTimeout(() => {
        commentInput.value?.focus()
      }, 100)
    }

    // 取消回复
    const cancelReply = () => {
      replyTo.value = null
      parentComment.value = null
    }

    // 关闭输入框
    const deactivateInput = () => {
      isInputActive.value = false
      commentText.value = ''
      replyTo.value = null
      parentComment.value = null
      // 重置输入框高度
      if (commentInput.value) {
        commentInput.value.style.height = '42px'
      }
    }

    // 发送评论
    const sendComment = async () => {
      if (!commentText.value.trim()) return
      try {
        const data = await postComment({
          postId: props.postId,
          content: commentText.value,
          replyCommentId: replyTo.value ? replyTo.value.commentId : undefined
        })
        if (data) {
          addNewCommentToList(data)
          if (detail.value?.postInfoVO) {
            detail.value.postInfoVO.commentCount++
          }
          showToast('评论成功')
        }
      } catch (e) {
        console.error('发送评论失败:', e)
        const errorMessage = e.response?.data?.info || e.message || '发送评论失败，请重试'
        showToast(errorMessage)
      } finally {
        commentText.value = ''
        deactivateInput()
      }
    }

    // 添加新评论到列表
    const addNewCommentToList = (newComment) => {
      // 目标父评论（用于展示子评论的位置判断）
      const targetParent = parentComment.value || replyTo.value
      if (targetParent) {
        // 回复主/子评论 => 作为该主评论的子评论插入
        if (!targetParent.children) targetParent.children = []
        // 插入到子评论最前面
        targetParent.children.unshift(newComment)
        // 更新子评论总数
        targetParent.childCommentCount = (targetParent.childCommentCount || 0) + 1
        // 若当前仅展示首批（未翻页），最多展示2条
        const pageNo = targetParent.childCommentPageNo || 1
        if (pageNo === 1 && targetParent.children.length > 2) {
          targetParent.children = targetParent.children.slice(0, 2)
        }
        scrollToComment(targetParent)
        return
      }
      // 新的主评论 => 插入到最顶
      comments.value.unshift(newComment)
      if (scrollAreaRef.value) {
        const commentSection = document.querySelector('.comment-section')
        if (commentSection) {
          scrollAreaRef.value.scrollTo({top: commentSection.offsetTop, behavior: 'smooth'})
        }
      }
    }

    // 滚动到评论位置
    const scrollToComment = (comment) => {
      if (!scrollAreaRef.value) return

      // 等待DOM更新
      setTimeout(() => {
        // 找到评论元素
        const commentElement = document.querySelector(`[data-comment-id="${comment.commentId}"]`)
        if (commentElement) {
          scrollAreaRef.value.scrollTo({
            top: commentElement.offsetTop - 100, // 偏移量留出一些空间
            behavior: 'smooth'
          })
        }
      }, 100)
    }

    // 自动调整输入框高度
    const adjustHeight = () => {
      if (!commentInput.value || !isInputActive.value) return

      // 先将高度设为自动，让浏览器计算出实际内容高度
      commentInput.value.style.height = 'auto'

      // 然后设置高度为实际内容高度
      const scrollHeight = commentInput.value.scrollHeight

      // 确保最小高度为42px
      const minHeight = 42
      const newHeight = Math.max(scrollHeight, minHeight)
      commentInput.value.style.height = newHeight + 'px'
    }

    // 返回处理
    const handleBack = () => {
      // 检查 URL 是否包含 postId 参数
      const params = new URLSearchParams(window.location.search)
      if (params.get('postId')) {
        // 如果 URL 中包含 postId，说明是通过直接访问 URL 进入的详情页（如从通知跳转）
        // 此时应该返回上一页（如系统消息列表）
        window.history.back()
      } else {
        // 否则是在当前页面内打开的详情，触发 back 事件关闭详情
        emit('back')
      }
    }

    return {
      handleBack,
      detail,
      images,
      currentIndex,
      tags,
      commentTotal,
      comments,
      orderType,
      commentLoading,
      commentNoMore,
      scrollAreaRef,
      isFocused,
      focusStatus,
      showFollowBtn,
      isPostLiked,
      isPostCollected,
      commentLikeMap,
      isInputActive,
      commentInput,
      commentText,
      getImageUrl,
      getAvatarUrl,
      handleAvatarError,
      handleImageError,
      goProfile,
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
      toggleCommentLike,
      activateInput,
      handleInputBlur,
      deactivateInput,
      sendComment,
      adjustHeight,
      replyToComment,
      cancelReply,
      replyTo,
      parentComment,
      toast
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
  padding: 12px 16px;
  background: #fff;
  z-index: 100;
}

.top-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border: none;
  background: transparent;
  color: #333;
  cursor: pointer;
  font-size: 14px;
}

.back-btn {
  padding: 6px 14px;
  background-color: #f5f5f5;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
}

.back-btn:hover {
  background-color: #ececec;
}

.share-btn {
  padding: 6px;
  border-radius: 50%;
  background-color: #f5f5f5;
  border: 1px solid #e0e0e0;
}

.share-btn:hover {
  background-color: #ececec;
}

/* 中间可滚动区域 */
.detail-scroll-area {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  background: #f5f5f5;
  /* 隐藏滚动条 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE/Edge */
}

.detail-scroll-area::-webkit-scrollbar {
  display: none; /* Chrome/Safari/Webkit */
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

.meta-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.category {
  color: #4A90E2;
  font-size: 14px;
  font-weight: 500;
  background: #E8F4FD;
  padding: 4px 10px;
  border-radius: 4px;
  border: 1px solid #B3D9F2;
}

.tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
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

.loading-more {
  padding: 16px;
  text-align: center;
  color: #999;
  font-size: 14px;
}

.no-more {
  padding: 16px;
  text-align: center;
  color: #999;
  font-size: 14px;
}

.comment-card {
  padding: 16px 0;
  background: #fff;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.2s ease;
  border-radius: 4px;
}

.comment-card:hover {
  background-color: #f9f9f9;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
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
  transition: all 0.2s ease;
  padding: 6px;
  margin: -6px;
  border-radius: 4px;
}

.child-item:hover {
  background-color: #f0f0f0;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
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
  transition: all 0.3s ease;
}

.input-container {
  position: relative;
  flex: 1;
  transition: all 0.3s ease;
}

.comment-input-wrapper {
  position: relative;
  width: 100%;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.comment-input-wrapper.active {
  background: #f7f7f7;
  /* 移除边框，添加轻微阴影效果替代 */
  border: none;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.comment-input {
  width: 100%;
  border: 1px solid #eee;
  border-radius: 8px;
  background: #f7f7f7;
  font-size: 14px;
  transition: all 0.3s ease;
  resize: none;
  line-height: 1.4;
  overflow: hidden; /* 隐藏滚动条 */
  outline: none; /* 移除选中时的黑色轮廓 */
}

.input-container:not(.expanded) .comment-input {
  height: 42px; /* 增加初始高度 */
  padding: 10px 12px;
}

/* 激活状态下的输入框样式 */
.reply-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px 4px;
  font-size: 13px;
  color: #666;
  border-bottom: 1px solid #eee;
}

.reply-text {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 90%;
}

.reply-name {
  color: #0958d9;
  font-weight: 500;
}

.reply-content {
  color: #666;
}

.close-reply {
  background: none;
  border: none;
  color: #999;
  font-size: 16px;
  cursor: pointer;
  padding: 0;
  margin: 0;
  line-height: 1;
}

.close-reply:hover {
  color: #333;
}

.comment-input-wrapper.active .comment-input {
  border: none;
  border-radius: 0;
  padding: 10px 12px 4px; /* 减少底部内边距 */
  background: transparent;
}

/* 按钮区域 */
.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 4px 10px 6px; /* 减少顶部内边距 */
  animation: slideIn 0.3s ease forwards;
  background: #f7f7f7;
  border-radius: 0 0 8px 8px;
}

.action-btn {
  border: none;
  padding: 4px 10px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
  line-height: 1.2;
}

.action-btn.cancel {
  background: #f0f0f0;
  color: #666;
}

.action-btn.send {
  background: #333;
  color: #fff;
}

/* 输入框激活状态 */
.detail-bottom-bar.input-active {
  padding: 10px 16px;
}

.detail-bottom-bar.input-active .bottom-actions {
  max-width: 0;
  opacity: 0;
  margin-right: -24px;
  pointer-events: none;
  overflow: hidden;
}

.bottom-actions {
  display: flex;
  gap: 20px;
  transition: all 0.3s ease;
  max-width: 300px;
  opacity: 1;
  overflow: hidden;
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

/* 动画 */
@keyframes slideIn {
  from {
    transform: translateX(20px);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

/* 评论高亮动画 */
.highlight-comment {
  animation: highlight-fade 2s ease-out;
}

@keyframes highlight-fade {
  0% {
    background-color: rgba(255, 247, 230, 1);
  }
  70% {
    background-color: rgba(255, 247, 230, 0.8);
  }
  100% {
    background-color: transparent;
  }
}

/* Toast 弹窗样式 */
.toast-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5); /* 遮罩层 */
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.toast-content {
  background-color: white;
  padding: 24px 32px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 280px;
  max-width: 80%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.toast-icon {
  width: 40px;
  height: 40px;
  background-color: #333;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
}

.toast-icon span {
  color: white;
  font-size: 24px;
  font-weight: bold;
  font-family: serif;
}

.toast-message {
  color: #333;
  font-size: 16px;
  text-align: center;
  line-height: 1.5;
  font-weight: 500;
}

.toast-fade-enter-active,
.toast-fade-leave-active {
  transition: opacity 0.3s;
}

.toast-fade-enter-from,
.toast-fade-leave-to {
  opacity: 0;
}
</style>
