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
            <span class="page-title">发布内容</span>
          </div>
        </div>
        <div class="header-center"></div>
        <div class="header-right">
          <div v-if="currentUser" class="user-info">
            <div class="user-trigger" @click.stop="toggleUserMenu">
              <img :src="getAvatarUrl(currentUser.avatar)" class="user-avatar" @error="handleAvatarError"/>
              <span class="username">{{ currentUser.nickName || `用户${currentUser.userId}` }}</span>
            </div>
            <span class="message-icon" @click.stop="openChat">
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
          <a class="nav-item" href="#" @click.prevent="goCreatorCenter">
            <span class="nav-icon icon-edit">
              <svg fill="none" height="16" viewBox="0 0 16 16" width="16" xmlns="http://www.w3.org/2000/svg">
                <path d="M11.5 2.5L13.5 4.5M12 2L3 11V13H5L14 4L12 2Z" stroke="currentColor" stroke-linecap="round"
                      stroke-linejoin="round" stroke-width="1.5"/>
              </svg>
            </span>
            <span class="nav-text">内容管理</span>
          </a>
        </nav>
        <button class="publish-btn">
          <span class="publish-icon">+</span>
          <span>发布内容</span>
        </button>
      </aside>

      <!-- 中间内容区 - 发布表单 -->
      <main class="content-main">
        <!-- 发布类型标签 -->
        <div class="publish-tabs">
          <button :class="['publish-tab', {active: activeTab === 'post'}]" :disabled="isEdit"
                  @click="switchTab('post')">发布图文动态
          </button>
          <button :class="['publish-tab', {active: activeTab === 'wanted'}]" :disabled="isEdit"
                  @click="switchTab('wanted')">发布合作招募
          </button>
        </div>

        <!-- 发布表单 -->
        <div class="publish-form">
          <!-- 图片上传区域 -->
          <div class="upload-section">
            <div class="image-list">
              <div v-for="(img, index) in imageList" :key="index" class="image-item">
                <img :src="img.preview" alt="preview"/>
                <button class="remove-btn" @click="removeImage(index)">×</button>
              </div>
              <label v-if="imageList.length < 9" class="upload-btn">
                <input accept="image/*" hidden multiple type="file" @change="handleImageUpload"/>
                <span class="plus-icon">+</span>
              </label>
            </div>
          </div>

          <!-- 标题和正文输入区域 -->
          <div class="text-input-box">
            <!-- 标题输入 -->
            <div class="input-section title-section">
              <input v-model="form.title" class="title-input" maxlength="30" placeholder="填写标题" type="text"/>
              <span class="char-count">{{ form.title.length }}/30</span>
            </div>

            <!-- 正文文案 -->
            <div class="input-section content-section">
              <textarea v-model="form.content" class="content-input" placeholder="正文文案"></textarea>
            </div>
          </div>

          <!-- 招募专属选项 -->
          <template v-if="activeTab === 'wanted'">
            <!-- 招募类型 -->
            <div class="option-section">
              <label class="option-label">招募类型</label>
              <div class="radio-group">
                <label class="radio-item">
                  <input v-model="form.wantedType" :value="0" type="radio"/>
                  <span>互勉</span>
                </label>
                <label class="radio-item">
                  <input v-model="form.wantedType" :value="1" type="radio"/>
                  <span>接单</span>
                </label>
              </div>
            </div>

            <!-- 价格输入（仅接单时显示） -->
            <div v-if="form.wantedType === 1" class="option-section">
              <label class="option-label">接单价格</label>
              <div class="price-input-wrapper">
                <span class="price-symbol">¥</span>
                <input v-model.number="form.money" class="price-input" placeholder="请输入价格" type="number"/>
              </div>
            </div>

            <!-- 招募对象 -->
            <div class="option-section">
              <label class="option-label">招募对象</label>
              <div class="radio-group">
                <label class="radio-item">
                  <input v-model="form.needType" :value="0" type="radio"/>
                  <span>需要模特</span>
                </label>
                <label class="radio-item">
                  <input v-model="form.needType" :value="1" type="radio"/>
                  <span>需要摄影</span>
                </label>
              </div>
            </div>
          </template>

          <!-- 动态分类 -->
          <div class="option-section">
            <label class="option-label">动态分类</label>
            <button class="category-btn" @click="showCategoryModal = true">
              <span :class="{'placeholder': !selectedCategoryName}">{{ selectedCategoryName || '请选择分类' }}</span>
              <svg class="arrow-icon" fill="none" height="12" viewBox="0 0 12 12" width="12"
                   xmlns="http://www.w3.org/2000/svg">
                <path d="M3 4.5L6 7.5L9 4.5" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                      stroke-width="1.5"/>
              </svg>
            </button>
          </div>

          <!-- 关联标签 -->
          <div class="option-section">
            <label class="option-label">关联标签<span class="label-hint">（最多3个）</span></label>
            <div class="tags-input-wrapper">
              <div class="tags-list">
                <span v-for="(tag, index) in tagList" :key="index" class="tag-item">
                  {{ tag }}
                  <button class="tag-remove" @click="removeTag(index)">×</button>
                </span>
              </div>
              <input
                  v-if="tagList.length < 3"
                  v-model="tagInput"
                  class="tag-input"
                  placeholder="输入标签后按回车添加"
                  type="text"
                  @keydown.enter.prevent="addTag"
              />
            </div>
          </div>

          <!-- 发布按钮 -->
          <div class="submit-section">
            <button :disabled="submitting" class="submit-btn" @click="handleSubmit">
              {{ submitting ? '发布中...' : '发布' }}
            </button>
          </div>
        </div>
      </main>
    </div>

    <!-- 分类选择弹窗 -->
    <div v-if="showCategoryModal" class="modal-overlay" @click.self="showCategoryModal = false">
      <div class="category-modal">
        <div class="modal-header">
          <h3>选择分类</h3>
          <button class="modal-close" @click="showCategoryModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="category-grid">
            <div
                v-for="cat in categoryList"
                :key="cat.categoryId"
                :class="['category-item', {active: form.categoryId === cat.categoryId}]"
                @click="selectCategory(cat)"
            >
              {{ cat.name }}
            </div>
          </div>
        </div>
      </div>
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
import {computed, onMounted, onUnmounted, reactive, ref} from 'vue'
import {getCategoryList} from '../api/category'
import {addPost, getPostDetail, updatePost} from '../api/post'
import {addWanted, getWantedDetail, updateWanted} from '../api/wanted'
import {logout} from '../api/account'

export default {
  name: 'PublishContent',
  setup() {
    // 用户相关
    const currentUser = ref(null)
    const userMenuOpen = ref(false)
    try {
      const u = window.localStorage.getItem('tokenUserInfoDto')
      if (u) currentUser.value = JSON.parse(u)
    } catch (e) {
    }

    // 表单相关
    const activeTab = ref('post')
    const categoryList = ref([])
    const imageList = ref([])
    const tagList = ref([])
    const tagInput = ref('')
    const submitting = ref(false)
    const showCategoryModal = ref(false)

    // 编辑模式相关
    const isEdit = ref(false)
    const editId = ref(null)
    const keepImageIds = ref([])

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

    const form = reactive({
      title: '',
      content: '',
      categoryId: null,
      wantedType: 0,
      needType: 0,
      money: null
    })

    // 工具函数
    const getAvatarUrl = (path) => path ? `/web/file/getResource/${path}` : '/web/file/getResource/image/avatar/default.jpg'
    const handleAvatarError = (e) => e.target.src = '/web/file/getResource/image/avatar/default.jpg'

    const toggleUserMenu = () => userMenuOpen.value = !userMenuOpen.value
    const closeUserMenu = () => userMenuOpen.value = false

    // 导航函数
    const goHome = () => window.location.href = '/'
    const goCreatorCenter = () => window.location.href = '/creatorCenter'
    const goProfile = () => {
      if (currentUser.value) {
        window.location.href = `/?userId=${currentUser.value.userId}`
      }
    }
    const openChat = () => window.location.href = '/chat'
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

    // 切换标签
    const switchTab = (tab) => {
      if (isEdit.value) return
      activeTab.value = tab
      resetForm()
    }

    // 重置表单
    const resetForm = () => {
      form.title = ''
      form.content = ''
      form.categoryId = null
      form.wantedType = 0
      form.needType = 0
      form.money = null
      imageList.value = []
      tagList.value = []
      tagInput.value = ''
      keepImageIds.value = []
    }

    // 计算选中的分类名称
    const selectedCategoryName = computed(() => {
      if (!form.categoryId) return ''
      const cat = categoryList.value.find(c => c.categoryId === form.categoryId)
      return cat ? cat.name : ''
    })

    // 选择分类
    const selectCategory = (cat) => {
      form.categoryId = cat.categoryId
      showCategoryModal.value = false
    }

    // 图片上传
    const handleImageUpload = (e) => {
      const files = Array.from(e.target.files)
      const remaining = 9 - imageList.value.length
      const toAdd = files.slice(0, remaining)

      toAdd.forEach(file => {
        const reader = new FileReader()
        reader.onload = (event) => {
          imageList.value.push({
            file,
            preview: event.target.result,
            isNew: true
          })
        }
        reader.readAsDataURL(file)
      })
      e.target.value = ''
    }

    // 移除图片
    const removeImage = (index) => {
      const img = imageList.value[index]
      if (!img.isNew && img.imageId) {
        const idx = keepImageIds.value.indexOf(img.imageId)
        if (idx > -1) keepImageIds.value.splice(idx, 1)
      }
      imageList.value.splice(index, 1)
    }

    // 添加标签
    const addTag = () => {
      const tag = tagInput.value.trim()
      if (tag && tagList.value.length < 3 && !tagList.value.includes(tag)) {
        tagList.value.push(tag)
        tagInput.value = ''
      }
    }

    // 移除标签
    const removeTag = (index) => {
      tagList.value.splice(index, 1)
    }

    // 加载分类
    const loadCategories = async () => {
      try {
        const res = await getCategoryList()
        if (res && res.list) {
          categoryList.value = res.list
        }
      } catch (e) {
        console.error('加载分类失败', e)
      }
    }

    // 加载编辑数据
    const loadEditData = async () => {
      const params = new URLSearchParams(window.location.search)
      const type = params.get('type')
      const id = params.get('id')

      if (type && id) {
        isEdit.value = true
        editId.value = parseInt(id)
        activeTab.value = type

        try {
          if (type === 'post') {
            const res = await getPostDetail(id)
            if (res && res.postInfoVO) {
              const data = res.postInfoVO
              form.title = data.title || ''
              form.content = data.content || ''
              form.categoryId = data.categoryId
              if (data.tags) {
                tagList.value = data.tags.split(',').filter(t => t)
              }
              if (data.imagePath && data.imagePath.length > 0) {
                data.imagePath.forEach(img => {
                  imageList.value.push({
                    imageId: img.imageId,
                    preview: `/web/file/getResource/${img.imagePath}`,
                    isNew: false
                  })
                  keepImageIds.value.push(img.imageId)
                })
              }
            }
          } else if (type === 'wanted') {
            const res = await getWantedDetail(id)
            if (res) {
              form.title = res.title || ''
              form.content = res.content || ''
              form.categoryId = res.categoryId
              form.wantedType = res.wantedType || 0
              form.needType = res.needType || 0
              form.money = res.money || null
              if (res.tags) {
                tagList.value = res.tags.split(',').filter(t => t)
              }
              if (res.wantedImagesPath && res.wantedImagesPath.length > 0) {
                res.wantedImagesPath.forEach(img => {
                  imageList.value.push({
                    imageId: img.imageId,
                    preview: `/web/file/getResource/${img.imagePath}`,
                    isNew: false
                  })
                  keepImageIds.value.push(img.imageId)
                })
              }
            }
          }
        } catch (e) {
          console.error('加载编辑数据失败', e)
        }
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      if (form.content.trim().length < 4) {
        showToast('正文内容至少需要4个字')
        return
      }
      if (!form.categoryId) {
        showToast('请选择分类')
        return
      }
      // 只有合作招募的接单选项才必须上传图片
      if (activeTab.value === 'wanted' && form.wantedType === 1 && imageList.value.length === 0) {
        showToast('接单类型必须上传图片')
        return
      }

      submitting.value = true

      try {
        const formData = new FormData()
        formData.append('title', form.title)
        formData.append('content', form.content)
        formData.append('categoryId', form.categoryId)

        if (tagList.value.length > 0) {
          formData.append('tags', tagList.value.join(','))
        }

        imageList.value.forEach(img => {
          if (img.isNew && img.file) {
            formData.append('files', img.file)
          }
        })

        if (activeTab.value === 'post') {
          if (isEdit.value) {
            formData.append('postId', editId.value)
            keepImageIds.value.forEach(id => {
              formData.append('keepImageIds', id)
            })
            await updatePost(formData)
          } else {
            await addPost(formData)
          }
        } else {
          formData.append('wantedType', form.wantedType)
          formData.append('needType', form.needType)
          if (form.wantedType === 1 && form.money) {
            formData.append('money', form.money)
          }

          if (isEdit.value) {
            formData.append('wantedId', editId.value)
            keepImageIds.value.forEach(id => {
              formData.append('keepImageIds', id)
            })
            await updateWanted(formData)
          } else {
            await addWanted(formData)
          }
        }

        showToast(isEdit.value ? '修改成功' : '发布成功')
        setTimeout(() => {
          window.location.href = '/creatorCenter'
        }, 1500)
      } catch (e) {
        console.error('提交失败', e)
        // 如果后端返回了明确的错误信息（如敏感词拦截），显示具体错误
        const errorMessage = e.response?.data?.info || e.message || '提交失败，请重试'
        showToast(errorMessage)
      } finally {
        submitting.value = false
      }
    }

    onMounted(() => {
      document.addEventListener('click', closeUserMenu)
      loadCategories()
      loadEditData()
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
      getAvatarUrl,
      handleAvatarError,
      goHome,
      goCreatorCenter,
      goProfile,
      openChat,
      handleLogout,
      activeTab,
      categoryList,
      imageList,
      tagList,
      tagInput,
      submitting,
      isEdit,
      form,
      showCategoryModal,
      selectedCategoryName,
      selectCategory,
      switchTab,
      handleImageUpload,
      removeImage,
      addTag,
      removeTag,
      handleSubmit,
      toast,
      showToast
    }
  }
}
</script>

<style scoped>
.creator-center {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* Header Styles - Consistent with CreatorCenter.vue */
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

/* Main Content - Consistent with CreatorCenter.vue */
.main-content {
  max-width: 1440px;
  margin: 20px auto;
  display: flex;
  gap: 20px;
  padding: 0 20px;
}

/* Sidebar */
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

/* Publish Tabs */
.publish-tabs {
  display: flex;
  gap: 20px;
  padding-bottom: 12px;
  align-items: center;
  margin-bottom: 20px;
}

.publish-tab {
  padding: 8px 16px;
  background: none;
  border: none;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
}

.publish-tab:hover:not(:disabled) {
  color: #333;
}

.publish-tab.active {
  color: #333;
  font-weight: bold;
}

.publish-tab:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

/* Publish Form */
.publish-form {
  padding: 0 10px;
}

/* Upload Section */
.upload-section {
  margin-bottom: 24px;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.image-item {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  border: none;
  cursor: pointer;
  font-size: 14px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-btn {
  width: 100px;
  height: 100px;
  border: 1px dashed #ddd;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  background: #fafafa;
  transition: all 0.2s;
}

.upload-btn:hover {
  border-color: #999;
  background: #f5f5f5;
}

.plus-icon {
  font-size: 32px;
  color: #ccc;
}

/* Text Input Box - 灰色圆角矩形容器 */
.text-input-box {
  background-color: #fafbfc;
  border-radius: 8px;
  padding: 16px 20px;
  margin-bottom: 20px;
}

/* Input Section */
.input-section {
  position: relative;
}

.title-section {
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e8e8e8;
}

.content-section {
  margin-bottom: 0;
}

.title-input {
  width: 100%;
  padding: 8px 60px 8px 0;
  border: none;
  font-size: 15px;
  outline: none;
  background: transparent;
}

.title-input::placeholder {
  color: #999;
}

.char-count {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  font-size: 13px;
}

.content-input {
  width: 100%;
  min-height: 120px;
  padding: 8px 0;
  border: none;
  font-size: 15px;
  outline: none;
  resize: vertical;
  font-family: inherit;
  background: transparent;
}

.content-input::placeholder {
  color: #999;
}

/* Option Section */
.option-section {
  display: flex;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #e8e8e8;
}

.option-label {
  width: 90px;
  font-size: 14px;
  color: #333;
  flex-shrink: 0;
}

.label-hint {
  color: #999;
  font-size: 12px;
}

.radio-group {
  display: flex;
  gap: 30px;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
}

.radio-item input[type="radio"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.price-input-wrapper {
  display: flex;
  align-items: center;
  gap: 4px;
}

.price-symbol {
  color: #333;
  font-size: 14px;
}

.price-input {
  width: 150px;
  padding: 8px 12px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
}

.price-input:focus {
  border-color: #999;
}

/* Category Button */
.category-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: #fafbfc;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s;
}

.category-btn:hover {
  border-color: #ccc;
  background: #f5f5f5;
}

.category-btn .placeholder {
  color: #999;
}

.category-btn .arrow-icon {
  color: #999;
}

/* Modal Overlay */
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

/* Category Modal */
.category-modal {
  background: #fff;
  border-radius: 12px;
  width: 480px;
  max-width: 90%;
  max-height: 80vh;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #e8e8e8;
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.modal-close {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  font-size: 20px;
  color: #999;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.modal-close:hover {
  background: #f5f5f5;
  color: #333;
}

.modal-body {
  padding: 20px;
  max-height: 400px;
  overflow-y: auto;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.category-item {
  padding: 12px 16px;
  background: #fafbfc;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  font-size: 14px;
  color: #333;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.category-item:hover {
  border-color: #333;
  background: #f5f5f5;
}

.category-item.active {
  background: #333;
  border-color: #333;
  color: #fff;
}

.category-select {
  flex: 1;
}

.select-input {
  width: 180px;
  padding: 8px 12px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  cursor: pointer;
  background: #fff;
}

.select-input:focus {
  border-color: #999;
}

/* Tags Input */
.tags-input-wrapper {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: #f5f5f5;
  border-radius: 4px;
  font-size: 13px;
  color: #666;
}

.tag-remove {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  font-size: 14px;
  padding: 0;
  line-height: 1;
}

.tag-remove:hover {
  color: #e53935;
}

.tag-input {
  flex: 1;
  min-width: 150px;
  padding: 6px 0;
  border: none;
  font-size: 14px;
  outline: none;
  background: transparent;
}

.tag-input::placeholder {
  color: #ccc;
}

/* Submit Section */
.submit-section {
  margin-top: 30px;
  display: flex;
  justify-content: flex-end;
}

.submit-btn {
  padding: 10px 40px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  cursor: pointer;
  transition: background 0.2s;
}

.submit-btn:hover {
  background: #555;
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

/* Toast 居中遮罩与外观 */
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
  border-radius: 8px;
  font-size: 15px;
  color: #fff;
  line-height: 1.5;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
}

.toast-box::before {
  content: '!';
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  color: #333;
  border-radius: 50%;
  font-size: 18px;
  font-weight: bold;
}

/* Toast 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
