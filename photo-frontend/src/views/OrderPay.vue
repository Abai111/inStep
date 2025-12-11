<template>
  <div class="order-pay-page">
    <div class="pay-container">
      <!-- 顶部导航 -->
      <div class="pay-header">
        <button class="back-btn" @click="goBack">← 返回</button>
        <h2>订单支付</h2>
      </div>

      <!-- 订单信息 -->
      <div v-if="orderInfo" class="order-info-card">
        <div class="order-title">订单详情</div>
        <div class="order-item">
          <span class="label">订单号：</span>
          <span class="value">{{ orderInfo.orderId }}</span>
        </div>
        <div class="order-item">
          <span class="label">招募标题：</span>
          <span class="value">{{ wantedInfo?.title || '加载中...' }}</span>
        </div>
        <div class="order-item">
          <span class="label">服务费用：</span>
          <span class="value price">¥{{ wantedInfo?.money || 0 }}</span>
        </div>
        <div class="order-item">
          <span class="label">创建时间：</span>
          <span class="value">{{ formatTime(orderInfo.createTime) }}</span>
        </div>
        <div class="order-item">
          <span class="label">订单状态：</span>
          <span :class="'status-' + orderInfo.orderStatus" class="value status">
            {{ getOrderStatusText(orderInfo.orderStatus) }}
          </span>
        </div>
      </div>

      <!-- 支付金额 -->
      <div class="pay-amount-card">
        <div class="amount-label">支付金额</div>
        <div class="amount-value">¥{{ wantedInfo?.money || 0 }}</div>
      </div>

      <!-- 支付方式 -->
      <div class="payment-methods">
        <div class="method-title">选择支付方式</div>
        <div
            :class="{ active: selectedMethod === 'alipay' }"
            class="payment-method"
            @click="selectedMethod = 'alipay'">
          <div class="method-icon">💳</div>
          <div class="method-info">
            <div class="method-name">支付宝支付</div>
            <div class="method-desc">推荐使用支付宝支付</div>
          </div>
          <div class="method-check">{{ selectedMethod === 'alipay' ? '✓' : '' }}</div>
        </div>
        <div
            class="payment-method disabled"
            title="微信支付暂未开通">
          <div class="method-icon">💚</div>
          <div class="method-info">
            <div class="method-name">微信支付</div>
            <div class="method-desc">暂未开通</div>
          </div>
        </div>
      </div>

      <!-- 支付按钮 -->
      <div v-if="orderInfo && orderInfo.orderStatus === 0" class="pay-actions">
        <button
            :disabled="paying || !selectedMethod"
            class="pay-btn"
            @click="handlePay">
          {{ paying ? '支付中...' : '确认支付' }}
        </button>
        <div class="pay-tips">
          *本次使用支付宝沙箱环境进行支付
        </div>
      </div>

      <!-- 已支付提示 -->
      <div v-else-if="orderInfo && orderInfo.orderStatus > 0" class="paid-notice">
        <div class="paid-icon">✓</div>
        <div class="paid-text">订单已支付</div>
        <button class="back-home-btn" @click="goBack">返回</button>
      </div>
    </div>
  </div>
</template>

<script>
import {onMounted, ref} from 'vue'
import {createAlipayOrder, getOrderDetail} from '../api/order'
import {findWantedInfoByWantedId} from '../api/wanted'

export default {
  name: 'OrderPay',
  props: {
    orderId: {
      type: Number,
      required: true
    }
  },
  setup(props) {
    const orderId = ref(props.orderId)
    const orderInfo = ref(null)
    const wantedInfo = ref(null)
    const selectedMethod = ref('alipay')
    const paying = ref(false)

    const loadOrderInfo = async () => {
      try {
        const res = await getOrderDetail(orderId.value)
        if (res) {
          orderInfo.value = res
          // 加载招募信息
          if (res.wantedId) {
            const wantedRes = await findWantedInfoByWantedId(res.wantedId)
            if (wantedRes) {
              wantedInfo.value = wantedRes
            }
          }
        }
      } catch (e) {
        alert('加载订单信息失败：' + (e.message || '未知错误'))
      }
    }

    const handlePay = async () => {
      if (!selectedMethod.value) {
        alert('请选择支付方式')
        return
      }

      // 0元订单特殊提示
      const money = wantedInfo.value?.money || 0
      const confirmMsg = money === 0
          ? '这是一个0元互勉订单，确认继续吗？'
          : `确认支付 ¥${money} 吗？`

      if (!confirm(confirmMsg)) {
        return
      }

      paying.value = true
      try {
        if (selectedMethod.value === 'alipay') {
          // 调用支付宝支付
          const payFormHtml = await createAlipayOrder(orderId.value)
          if (payFormHtml) {
            // 检查是否是0元订单
            if (payFormHtml === 'FREE_ORDER') {
              alert('0元订单已自动完成支付！')
              // 刷新订单信息
              await loadOrderInfo()
              paying.value = false
              return
            }

            // 创建一个临时div来显示支付表单
            const div = document.createElement('div')
            div.innerHTML = payFormHtml
            document.body.appendChild(div)
            // 自动提交表单跳转到支付宝
            document.forms[0].submit()
          } else {
            alert('创建支付订单失败')
            paying.value = false
          }
        } else {
          // 其他支付方式（暂未开通）
          alert('该支付方式暂未开通')
          paying.value = false
        }
      } catch (e) {
        alert('支付失败：' + (e.message || '未知错误'))
        paying.value = false
      }
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN')
    }

    const goBack = () => {
      // 如果订单已支付，直接跳转到首页，避免回退到支付宝页面
      if (orderInfo.value && orderInfo.value.orderStatus > 0) {
        window.location.href = '/'
      } else {
        // 未支付订单，正常返回上一页
        window.history.back()
      }
    }

    const getOrderStatusText = (status) => {
      const statusMap = {
        0: '待付款',
        1: '待拍摄',
        2: '拍摄中',
        3: '已完成'
      }
      return statusMap[status] || '未知状态'
    }

    onMounted(() => {
      // 检查是否是从支付宝返回
      const urlParams = new URLSearchParams(window.location.search)
      const paySuccess = urlParams.get('success')

      if (paySuccess === 'true') {
        alert('支付成功！订单状态已更新')
        // 清除URL参数，替换当前历史记录（不增加新记录）
        window.history.replaceState({}, '', window.location.pathname)
      }
      
      loadOrderInfo()
    })

    return {
      orderInfo,
      wantedInfo,
      selectedMethod,
      paying,
      handlePay,
      formatTime,
      goBack,
      getOrderStatusText
    }
  }
}
</script>

<style scoped>
.order-pay-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px;
}

.pay-container {
  max-width: 600px;
  margin: 0 auto;
}

.pay-header {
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

.pay-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}

.order-info-card,
.pay-amount-card,
.payment-methods {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 15px;
}

.order-title,
.method-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 15px;
  color: #333;
}

.order-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.order-item:last-child {
  border-bottom: none;
}

.order-item .label {
  color: #666;
  font-size: 14px;
}

.order-item .value {
  color: #333;
  font-size: 14px;
}

.order-item .price {
  color: #ff6b6b;
  font-size: 16px;
  font-weight: 500;
}

.pay-amount-card {
  text-align: center;
  padding: 30px 20px;
}

.amount-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.amount-value {
  font-size: 36px;
  font-weight: bold;
  color: #ff6b6b;
}

.payment-method {
  display: flex;
  align-items: center;
  padding: 15px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.payment-method:hover:not(.disabled) {
  border-color: #333;
}

.payment-method.active {
  border-color: #333;
  background: #fafafa;
}

.payment-method.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.method-icon {
  font-size: 32px;
  margin-right: 15px;
}

.method-info {
  flex: 1;
}

.method-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.method-desc {
  font-size: 13px;
  color: #999;
}

.method-check {
  font-size: 20px;
  color: #333;
  font-weight: bold;
}

.pay-actions {
  margin-top: 30px;
}

.pay-btn {
  width: 100%;
  padding: 15px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.pay-btn:hover:not(:disabled) {
  background: #555;
}

.pay-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.pay-tips {
  text-align: center;
  font-size: 12px;
  color: #999;
  margin-top: 15px;
}

/* 订单状态样式 */
.status {
  font-weight: 500;
}

.status-0 {
  color: #ff9800;
}

.status-1 {
  color: #2196f3;
}

.status-2 {
  color: #9c27b0;
}

.status-3 {
  color: #4caf50;
}

/* 已支付提示样式 */
.paid-notice {
  background: #fff;
  padding: 40px 20px;
  border-radius: 8px;
  text-align: center;
  margin-top: 30px;
}

.paid-icon {
  width: 60px;
  height: 60px;
  background: #4caf50;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  margin: 0 auto 20px;
}

.paid-text {
  font-size: 18px;
  color: #333;
  margin-bottom: 30px;
  font-weight: 500;
}

.back-home-btn {
  padding: 12px 40px;
  background: #333;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  cursor: pointer;
  transition: background 0.2s;
}

.back-home-btn:hover {
  background: #555;
}
</style>
