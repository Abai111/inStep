<template>
  <div class="order-detail-page">
    <div class="detail-container">
      <!-- 顶部导航 -->
      <div class="detail-header">
        <button class="back-btn" @click="goBack">← 返回</button>
        <h2>订单详情</h2>
      </div>

      <!-- 订单信息卡片 -->
      <div v-if="orderInfo" class="info-card">
        <div class="card-title">订单信息</div>
        <div class="info-item">
          <span class="label">订单号：</span>
          <span class="value">{{ orderInfo.orderId }}</span>
        </div>
        <div class="info-item">
          <span class="label">订单状态：</span>
          <span :class="'status-' + orderInfo.orderStatus" class="value status">
            {{ getStatusText(orderInfo.orderStatus) }}
          </span>
        </div>
        <div class="info-item">
          <span class="label">创建时间：</span>
          <span class="value">{{ formatTime(orderInfo.createTime) }}</span>
        </div>
      </div>

      <!-- 待付款状态 -->
      <div v-if="orderInfo && orderInfo.orderStatus === 0 && isModel" class="action-card">
        <div class="card-title">待付款</div>
        <p class="tip">请尽快完成支付，以便摄影师开始准备拍摄</p>
        <button class="primary-btn" @click="goToPay">立即支付</button>
      </div>

      <!-- 待拍摄/已拍摄状态 - 摄影师上传底片 -->
      <div v-if="orderInfo && (orderInfo.orderStatus === 1 || orderInfo.orderStatus === 2) && isPhotographer"
           class="action-card">
        <div class="card-title">上传底片</div>
        <p class="tip">拍摄完成后，请上传底片供模特选择</p>

        <div class="upload-area">
          <input
              ref="photoInitInput"
              accept="image/*"
              multiple
              style="display: none"
              type="file"
              @change="handlePhotoInitUpload">
          <button class="upload-btn" @click="$refs.photoInitInput.click()">
            📷 选择底片上传
          </button>
          <div v-if="uploading" class="uploading-tip">上传中...</div>
        </div>

        <!-- 已上传的底片列表 -->
        <div v-if="photoInits.length > 0" class="photo-list">
          <div class="list-title">已上传底片 ({{ photoInits.length }}张)</div>
          <div class="photo-grid">
            <div v-for="photo in photoInits" :key="photo.photoId" class="photo-item">
              <img :src="getImageUrl(photo.filePath)" alt="底片">
              <div v-if="photo.isSelected === 1" class="selected-badge">✓ 已选</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 待拍摄/已拍摄状态 - 模特查看和选择底片 -->
      <div v-if="orderInfo && (orderInfo.orderStatus === 1 || orderInfo.orderStatus === 2) && isModel"
           class="action-card">
        <div class="card-title">选择底片</div>
        <p class="tip">请从底片中选择您满意的照片，摄影师将进行后期处理</p>

        <div v-if="photoInits.length === 0" class="empty-tip">
          摄影师还未上传底片，请耐心等待
        </div>

        <div v-else class="photo-list">
          <div class="list-title">
            底片列表 ({{ photoInits.length }}张)
            <span v-if="selectedPhotoIds.length > 0" class="selected-count">
              已选{{ selectedPhotoIds.length }}张
            </span>
          </div>
          <div class="photo-grid selectable">
            <div
                v-for="photo in photoInits"
                :key="photo.photoId"
                :class="{ selected: selectedPhotoIds.includes(photo.photoId) }"
                class="photo-item"
                @click="togglePhotoSelection(photo.photoId)">
              <img :src="getImageUrl(photo.filePath)" alt="底片">
              <div v-if="selectedPhotoIds.includes(photo.photoId)" class="select-badge">✓</div>
            </div>
          </div>
          <button
              v-if="selectedPhotoIds.length > 0"
              class="primary-btn"
              @click="confirmSelection">
            确认选择 ({{ selectedPhotoIds.length }}张)
          </button>
        </div>
      </div>

      <!-- 待拍摄/已拍摄状态 - 摄影师上传成片 -->
      <div
          v-if="orderInfo && (orderInfo.orderStatus === 1 || orderInfo.orderStatus === 2) && isPhotographer && hasSelectedPhotos"
          class="action-card">
        <div class="card-title">上传成片</div>
        <p class="tip">模特已选择底片，请完成后期处理并上传成片</p>

        <div class="upload-area">
          <input
              ref="photoFinalInput"
              accept="image/*"
              multiple
              style="display: none"
              type="file"
              @change="handlePhotoFinalUpload">
          <button class="upload-btn" @click="$refs.photoFinalInput.click()">
            🎨 选择成片上传
          </button>
          <div v-if="uploadingFinal" class="uploading-tip">上传中...</div>
        </div>

        <!-- 已上传的成片列表 -->
        <div v-if="photoFinals.length > 0" class="photo-list">
          <div class="list-title">已上传成片 ({{ photoFinals.length }}张)</div>
          <div class="photo-grid">
            <div v-for="photo in photoFinals" :key="photo.photoId" class="photo-item">
              <img :src="getImageUrl(photo.filePath)" alt="成片">
            </div>
          </div>
          <button class="primary-btn" @click="completeOrder">确认完成订单</button>
        </div>
      </div>

      <!-- 已完成状态 - 查看成片 -->
      <div v-if="orderInfo && orderInfo.orderStatus === 3" class="action-card">
        <div class="card-title">✨ 订单已完成</div>
        <p class="tip">感谢您的合作！</p>

        <div v-if="photoFinals.length > 0" class="photo-list">
          <div class="list-title">成片 ({{ photoFinals.length }}张)</div>
          <div class="photo-grid">
            <div v-for="photo in photoFinals" :key="photo.photoId" class="photo-item">
              <img :src="getImageUrl(photo.filePath)" alt="成片">
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {computed, onMounted, ref} from 'vue'
import {completeOrder as completeOrderApi, getOrderDetail} from '../api/order'
import {
  getPhotoFinalsByOrderId,
  getPhotoInitsByOrderId,
  selectPhotoInits,
  uploadPhotoFinal,
  uploadPhotoInit
} from '../api/photo'

export default {
  name: 'OrderDetail',
  props: {
    orderId: {
      type: Number,
      required: true
    }
  },
  setup(props) {
    const orderId = ref(props.orderId)
    const orderInfo = ref(null)
    const currentUser = ref(null)
    const photoInits = ref([])
    const photoFinals = ref([])
    const selectedPhotoIds = ref([])
    const uploading = ref(false)
    const uploadingFinal = ref(false)

    // 判断当前用户角色（根据needType正确判断）
    const isPhotographer = computed(() => {
      if (!orderInfo.value || !currentUser.value) return false
      const userId = currentUser.value.userId
      const order = orderInfo.value

      // needType: 0=需要模特（摄影发布），1=需要摄影（模特发布）
      if (order.needType === 0) {
        // needType=0：postId是摄影师
        return order.postId === userId
      } else if (order.needType === 1) {
        // needType=1：receiverId是摄影师
        return order.receiverId === userId
      }

      // 兼容旧数据
      return order.postId === userId
    })

    const isModel = computed(() => {
      if (!orderInfo.value || !currentUser.value) return false
      const userId = currentUser.value.userId
      const order = orderInfo.value

      // needType: 0=需要模特（摄影发布），1=需要摄影（模特发布）
      if (order.needType === 0) {
        // needType=0：receiverId是模特
        return order.receiverId === userId
      } else if (order.needType === 1) {
        // needType=1：postId是模特
        return order.postId === userId
      }

      // 兼容旧数据
      return order.receiverId === userId
    })

    // 是否有已选择的底片
    const hasSelectedPhotos = computed(() => {
      return photoInits.value.some(p => p.isSelected === 1)
    })

    const getStatusText = (status) => {
      const statusMap = {
        0: '待付款',
        1: '待拍摄',
        2: '已拍摄',
        3: '已完成',
        4: '已取消'
      }
      return statusMap[status] || '未知'
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN')
    }

    // 图片路径转换函数
    const getImageUrl = (path) => path ? `/web/file/getResource/${path}` : ''

    const loadOrderInfo = async () => {
      try {
        const res = await getOrderDetail(orderId.value)
        if (res) {
          orderInfo.value = res
        }
      } catch (e) {
        alert('加载订单信息失败：' + (e.message || '未知错误'))
      }
    }

    const loadPhotoInits = async () => {
      try {
        const res = await getPhotoInitsByOrderId(orderId.value)
        if (res) {
          photoInits.value = res
        }
      } catch (e) {
        console.error('加载底片失败：', e)
      }
    }

    const loadPhotoFinals = async () => {
      try {
        const res = await getPhotoFinalsByOrderId(orderId.value)
        if (res) {
          photoFinals.value = res
        }
      } catch (e) {
        console.error('加载成片失败：', e)
      }
    }

    const handlePhotoInitUpload = async (event) => {
      const files = event.target.files
      if (!files || files.length === 0) return

      uploading.value = true
      try {
        for (let file of files) {
          const formData = new FormData()
          formData.append('orderId', orderId.value)
          formData.append('file', file)

          await uploadPhotoInit(formData)
        }
        alert('底片上传成功！')
        await loadOrderInfo()  // 刷新订单状态
        await loadPhotoInits()
      } catch (e) {
        alert('上传失败：' + (e.message || '未知错误'))
      } finally {
        uploading.value = false
        event.target.value = ''
      }
    }

    const togglePhotoSelection = (photoId) => {
      const index = selectedPhotoIds.value.indexOf(photoId)
      if (index > -1) {
        selectedPhotoIds.value.splice(index, 1)
      } else {
        selectedPhotoIds.value.push(photoId)
      }
    }

    const confirmSelection = async () => {
      if (selectedPhotoIds.value.length === 0) {
        alert('请至少选择一张底片')
        return
      }

      try {
        await selectPhotoInits(orderId.value, selectedPhotoIds.value)
        alert('选择成功！摄影师将开始后期处理')
        await loadPhotoInits()
        selectedPhotoIds.value = []
      } catch (e) {
        alert('选择失败：' + (e.message || '未知错误'))
      }
    }

    const handlePhotoFinalUpload = async (event) => {
      const files = event.target.files
      if (!files || files.length === 0) return

      uploadingFinal.value = true
      try {
        for (let file of files) {
          const formData = new FormData()
          formData.append('orderId', orderId.value)
          formData.append('file', file)

          await uploadPhotoFinal(formData)
        }
        alert('成片上传成功！')
        await loadOrderInfo()  // 刷新订单状态
        await loadPhotoFinals()
      } catch (e) {
        alert('上传失败：' + (e.message || '未知错误'))
      } finally {
        uploadingFinal.value = false
        event.target.value = ''
      }
    }

    const completeOrder = async () => {
      if (!confirm('确认完成订单吗？订单完成后将无法再上传成片')) {
        return
      }

      try {
        await completeOrderApi(orderId.value)
        alert('订单已完成！')
        await loadOrderInfo()
      } catch (e) {
        alert('操作失败：' + (e.message || '未知错误'))
      }
    }

    const goToPay = () => {
      window.location.href = `/orderPay?orderId=${orderId.value}`
    }
    const goBack = () => {
      window.history.back()
    }

    onMounted(() => {
      // 获取当前用户信息
      try {
        const tokenUserInfo = window.localStorage.getItem('tokenUserInfoDto')
        if (tokenUserInfo) {
          currentUser.value = JSON.parse(tokenUserInfo)
        }
      } catch (e) {
        console.error('获取用户信息失败', e)
      }

      if (!currentUser.value) {
        alert('请先登录')
        window.location.href = '/'
        return
      }

      loadOrderInfo()
      loadPhotoInits()
      loadPhotoFinals()
    })

    return {
      orderInfo,
      photoInits,
      photoFinals,
      selectedPhotoIds,
      uploading,
      uploadingFinal,
      isPhotographer,
      isModel,
      hasSelectedPhotos,
      getStatusText,
      formatTime,
      getImageUrl,
      handlePhotoInitUpload,
      togglePhotoSelection,
      confirmSelection,
      handlePhotoFinalUpload,
      completeOrder,
      goToPay,
      goBack
    }
  }
}
</script>

<style scoped>
.order-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px;
}

.detail-container {
  max-width: 1000px;
  margin: 0 auto;
}

.detail-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  padding: 15px;
  border-radius: 8px;
}

.back-btn {
  background: none;
  border: none;
  font-size: 16px;
  cursor: pointer;
  padding: 5px 10px;
  margin-right: 15px;
}

.back-btn:hover {
  background: #f5f5f5;
  border-radius: 4px;
}

.detail-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}

.info-card,
.action-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 15px;
}

.card-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 15px;
  color: #333;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #666;
  font-size: 14px;
}

.info-item .value {
  color: #333;
  font-size: 14px;
}

.status {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 13px;
}

.status-0 {
  background: #fff3e0;
  color: #f57c00;
}

.status-1 {
  background: #e3f2fd;
  color: #1976d2;
}

.status-2 {
  background: #e8f5e9;
  color: #388e3c;
}

.status-3 {
  background: #fce4ec;
  color: #c2185b;
}

.tip {
  color: #666;
  font-size: 14px;
  margin: 10px 0 20px;
}

.primary-btn {
  width: 100%;
  padding: 12px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  cursor: pointer;
  transition: background 0.2s;
}

.primary-btn:hover {
  background: #555;
}

.upload-area {
  margin: 20px 0;
}

.upload-btn {
  width: 100%;
  padding: 40px;
  background: #fafafa;
  border: 2px dashed #e0e0e0;
  border-radius: 8px;
  font-size: 15px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
}

.upload-btn:hover {
  border-color: #333;
  background: #f5f5f5;
}

.uploading-tip {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.photo-list {
  margin-top: 20px;
}

.list-title {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 15px;
  color: #333;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.selected-count {
  color: #333;
  font-size: 14px;
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.photo-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f5;
}

.photo-grid.selectable .photo-item {
  cursor: pointer;
  border: 3px solid transparent;
  transition: all 0.2s;
}

.photo-grid.selectable .photo-item:hover {
  border-color: #e0e0e0;
}

.photo-grid.selectable .photo-item.selected {
  border-color: #333;
}

.photo-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.selected-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: #4caf50;
  color: #fff;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.select-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: #333;
  color: #fff;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.empty-tip {
  text-align: center;
  color: #999;
  padding: 40px;
  font-size: 14px;
}
</style>
