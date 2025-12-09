<template>
  <div id="app">
    <Chat v-if="chat || chatWith" :chatAvatar="chatAvatar" :chatNick="chatNick" :chatWith="chatWith"
          :wantedInfoId="wantedInfoId"/>
    <OrderPay v-else-if="orderPay" :orderId="orderId"/>
    <OrderDetail v-else-if="orderDetail" :orderId="orderId"/>
    <WantedDetail v-else-if="wantedId" :wantedId="wantedId"/>
    <UserProfile v-else-if="userId" :userId="userId"/>
    <CreatorCenter v-else-if="creatorCenter"/>
    <PublishContent v-else-if="publish"/>
    <SearchResult v-else-if="searchResult"/>
    <AdminLogin v-else-if="adminLogin"/>
    <AdminDashboard v-else-if="adminDashboard"/>
    <Home v-else/>
  </div>
</template>

<script>
import Home from './views/Home.vue'
import WantedDetail from './views/WantedDetail.vue'
import Chat from './views/Chat.vue'
import UserProfile from './views/UserProfile.vue'
import CreatorCenter from './views/CreatorCenter.vue'
import PublishContent from './views/PublishContent.vue'
import SearchResult from './views/SearchResult.vue'
import AdminLogin from './views/AdminLogin.vue'
import AdminDashboard from './views/AdminDashboard.vue'
import OrderPay from './views/OrderPay.vue'
import OrderDetail from './views/OrderDetail.vue'

export default {
  name: 'App',
  components: {
    Home,
    WantedDetail,
    Chat,
    UserProfile,
    CreatorCenter,
    PublishContent,
    SearchResult,
    AdminLogin,
    AdminDashboard,
    OrderPay,
    OrderDetail
  },
  data() {
    return {
      wantedId: null,
      chat: false,
      chatWith: null,
      chatNick: '',
      chatAvatar: '',
      wantedInfoId: null,
      userId: null,
      creatorCenter: false,
      publish: false,
      searchResult: false,
      adminLogin: false,
      adminDashboard: false,
      orderPay: false,
      orderDetail: false,
      orderId: null
    }
  },
  mounted() {
    try {
      const params = new URLSearchParams(window.location.search)
      const path = window.location.pathname
      const wid = params.get('wantedId')
      const chatWith = params.get('chatWith')
      const chatNick = params.get('chatNick')
      const chatAvatar = params.get('chatAvatar')
      const chat = params.get('chat')
      const wantedInfoId = params.get('wantedInfoId')
      const userId = params.get('userId')
      const orderId = params.get('orderId')
      const isChatPath = path === '/chat'
      const isCreatorPath = path === '/creatorCenter'
      const isPublishPath = path === '/publish'
      const isSearchResultPath = path === '/searchResult'
      const isAdminLoginPath = path === '/adminLogin'
      const isAdminDashboardPath = path === '/adminDashboard'
      const isOrderPayPath = path === '/orderPay'
      const isOrderDetailPath = path === '/orderDetail'

      if (chatWith) {
        this.chatWith = Number(chatWith)
        this.chatNick = chatNick || ''
        this.chatAvatar = chatAvatar || ''
        if (wantedInfoId) {
          this.wantedInfoId = Number(wantedInfoId)
        }
      } else if (isChatPath || chat) {
        this.chat = true
      } else if (wid) {
        this.wantedId = Number(wid)
      } else if (userId) {
        this.userId = Number(userId)
      } else if (isCreatorPath) {
        this.creatorCenter = true
      } else if (isPublishPath) {
        this.publish = true
      } else if (isSearchResultPath) {
        this.searchResult = true
      } else if (isAdminLoginPath) {
        this.adminLogin = true
      } else if (isAdminDashboardPath) {
        this.adminDashboard = true
      } else if (isOrderPayPath && orderId) {
        this.orderPay = true
        this.orderId = Number(orderId)
      } else if (isOrderDetailPath && orderId) {
        this.orderDetail = true
        this.orderId = Number(orderId)
      }
    } catch (e) {
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  color: #333;
  background-color: #f5f5f5;
}

#app {
  min-height: 100vh;
}
</style>

