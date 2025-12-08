<template>
  <div class="admin-login-container">
    <!-- Toast 消息提示 -->
    <transition name="toast-fade">
      <div v-if="toast.visible" :class="toast.type" class="toast">
        {{ toast.message }}
      </div>
    </transition>

    <div class="login-card">
      <div class="card-left">
        <div class="brand-area">
          <img alt="logo" class="logo-icon" src="../static/icon/camera_icon_151980.svg">
        </div>
        <div class="platform-name">合拍</div>
        <div class="platform-desc">
          为摄影爱好者提供优质约拍服务，共建创作生态，让每一次快门都充满价值。
        </div>
      </div>
      <div class="card-right">
        <div class="login-title">管理员登录</div>

        <div class="form-group">
          <div class="input-wrapper">
            <span class="input-icon">
              <svg fill="none" height="20" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                   stroke-width="1.5" viewBox="0 0 24 24" width="20" xmlns="http://www.w3.org/2000/svg">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                <circle cx="12" cy="7" r="4"></circle>
              </svg>
            </span>
            <input v-model="username" class="login-input" placeholder="用户名" type="text">
          </div>
        </div>

        <div class="form-group">
          <div class="input-wrapper">
            <span class="input-icon">
              <svg fill="none" height="20" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                   stroke-width="1.5" viewBox="0 0 24 24" width="20" xmlns="http://www.w3.org/2000/svg">
                <rect height="11" rx="2" ry="2" width="18" x="3" y="11"></rect>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
              </svg>
            </span>
            <input v-model="password" class="login-input" placeholder="密码" type="password">
          </div>
        </div>

        <div class="form-group check-code-group">
          <div class="input-wrapper check-code-input">
            <span class="input-icon">
              <svg fill="none" height="20" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                   stroke-width="1.5" viewBox="0 0 24 24" width="20" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
              </svg>
            </span>
            <input v-model="checkCode" class="login-input" placeholder="验证码" type="text" @keyup.enter="handleLogin">
          </div>
          <div class="check-code-img" @click="refreshCheckCode">
            <img v-if="checkCodeUrl" :src="checkCodeUrl" alt="验证码">
            <span v-else>刷新</span>
          </div>
        </div>

        <button :disabled="loading" class="login-btn" @click="handleLogin">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import {onMounted, ref} from 'vue'
import {getCheckCode, login} from '../api/admin'

export default {
  name: 'AdminLogin',
  setup() {
    const username = ref('')
    const password = ref('')
    const checkCode = ref('')
    const checkCodeKey = ref('')
    const checkCodeUrl = ref('')
    const loading = ref(false)

    // Toast 状态
    const toast = ref({
      visible: false,
      message: '',
      type: 'info'
    })

    const showToast = (message, type = 'info') => {
      toast.value = {visible: true, message, type}
      setTimeout(() => {
        toast.value.visible = false
      }, 3000)
    }

    const refreshCheckCode = async () => {
      try {
        const res = await getCheckCode()
        if (res) {
          checkCodeUrl.value = res.checkCode
          checkCodeKey.value = res.checkCodeKey
          checkCode.value = ''
        }
      } catch (e) {
        console.error('获取验证码失败', e)
      }
    }

    onMounted(() => {
      refreshCheckCode()
    })

    const handleLogin = async () => {
      if (!username.value || !password.value || !checkCode.value) {
        showToast('请输入用户名、密码和验证码', 'error')
        return
      }

      loading.value = true
      try {
        const res = await login({
          account: username.value,
          password: password.value,
          checkCode: checkCode.value,
          checkCodeKey: checkCodeKey.value
        })

        // 保存 token 到 localStorage
        if (res && res.token) {
          localStorage.setItem('adminToken', res.token)
        }

        showToast('登录成功', 'success')
        // 登录成功后跳转到管理后台首页
        setTimeout(() => {
          window.location.href = '/adminDashboard'
        }, 500)
      } catch (e) {
        console.error(e)
        showToast(e.message || '登录失败', 'error')
        // 登录失败刷新验证码
        refreshCheckCode()
      } finally {
        loading.value = false
      }
    }

    return {
      username,
      password,
      checkCode,
      checkCodeUrl,
      loading,
      refreshCheckCode,
      handleLogin,
      toast
    }
  }
}
</script>

<style scoped>
.admin-login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: radial-gradient(ellipse at center, #5a5a5a 0%, #000000 100%);
  padding: 20px;
}

.login-card {
  display: flex;
  width: 900px;
  height: 500px;
  background: #fff;
  border-radius: 30px;
  overflow: hidden;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.6);
}

.card-left {
  flex: 1;
  background: linear-gradient(135deg, #d9d9d9 0%, #f2f2f2 100%);
  padding: 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
}

.brand-area {
  margin-bottom: 24px;
}

.logo-icon {
  width: 64px;
  height: 64px;
  /* 将 logo 转换为黑色 */
  filter: brightness(0);
}

.platform-name {
  font-size: 42px;
  font-weight: 800;
  color: #14191e;
  margin-bottom: 24px;
  letter-spacing: -1px;
}

.platform-desc {
  font-size: 16px;
  color: #555;
  line-height: 1.6;
  max-width: 320px;
}

.card-right {
  flex: 1;
  background: #fff;
  padding: 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.check-code-group {
  display: flex;
  gap: 12px;
}

.check-code-input {
  flex: 1;
}

.check-code-img {
  width: 120px;
  height: 56px;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  cursor: pointer;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9f9f9;
}

.check-code-img img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.login-title {
  font-size: 36px;
  font-weight: 900;
  color: #000;
  margin-bottom: 40px;
  letter-spacing: 2px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.form-group {
  margin-bottom: 24px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-input {
  width: 100%;
  height: 54px;
  padding: 0 20px 0 50px;
  border: 1px solid #dcdcdc;
  border-radius: 6px;
  font-size: 16px;
  color: #333;
  outline: none;
  transition: all 0.2s;
  background: #fcfcfc;
}

.login-input:focus {
  border-color: #666;
  background: #fff;
}

.login-btn {
  width: 100%;
  height: 56px;
  background: linear-gradient(to right, #9e9e9e 0%, #000000 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 20px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 16px;
  transition: opacity 0.2s, transform 0.1s;
  letter-spacing: 4px;
}

.login-btn:hover {
  opacity: 0.9;
}

.login-btn:active {
  transform: scale(0.99);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

@media (max-width: 960px) {
  .login-card {
    flex-direction: column;
    height: auto;
    width: 100%;
    max-width: 500px;
  }

  .card-left {
    padding: 40px;
    align-items: center;
    text-align: center;
  }

  .card-right {
    padding: 40px;
  }
}

/* Toast 样式 */
.toast {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 10px 20px;
  border-radius: 4px;
  font-size: 14px;
  color: #fff;
  z-index: 9999;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.toast.info {
  background-color: #3b82f6;
}

.toast.success {
  background-color: #10b981;
}

.toast.error {
  background-color: #ef4444;
}

.toast-fade-enter-active,
.toast-fade-leave-active {
  transition: opacity 0.3s, transform 0.3s;
}

.toast-fade-enter-from,
.toast-fade-leave-to {
  opacity: 0;
  transform: translate(-50%, -20px);
}
</style>
