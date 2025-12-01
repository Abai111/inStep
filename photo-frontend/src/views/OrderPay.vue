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
      <div class="pay-actions">
        <button
            :disabled="paying || !selectedMethod"
            class="pay-btn"
            @click="handlePay">
          {{ paying ? '支付中...' : '确认支付' }}
        </button>
        <div class="pay-tips">
          *本次为模拟支付，实际项目将接入支付宝沙箱环境
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {ref, onMounted} from 'vue'
import {payOrder, getOrderDetail} from '../api/order'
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

      if (!confirm(`确认支付 ¥${wantedInfo.value?.money || 0} 吗？`)) {
        return
      }

      paying.value = true
      try {
        await payOrder(orderId.value)
        alert('支付成功！')
        // 跳转到订单详情页
        window.location.href = `/orderDetail?orderId=${orderId.value}`
      } catch (e) {
        alert('支付失败：' + (e.message || '未知错误'))
      } finally {
        paying.value = false
      }
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN')
    }

    const goBack = () => {
      window.history.back()
    }

    onMounted(() => {
      loadOrderInfo()
    })

    return {
      orderInfo,
      wantedInfo,
      selectedMethod,
      paying,
      handlePay,
      formatTime,
      goBack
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
</style>
