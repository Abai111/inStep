<template>
  <div id="app">
    <Chat v-if="chat || chatWith" :chatAvatar="chatAvatar" :chatNick="chatNick" :chatWith="chatWith"/>
    <WantedDetail v-else-if="wantedId" :wantedId="wantedId"/>
    <Home v-else/>
  </div>
</template>

<script>
import Home from './views/Home.vue'
import WantedDetail from './views/WantedDetail.vue'
import Chat from './views/Chat.vue'

export default {
  name: 'App',
  components: {
    Home,
    WantedDetail,
    Chat
  },
  data() {
    return {wantedId: null, chat: false, chatWith: null, chatNick: '', chatAvatar: ''}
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
      const isChatPath = path === '/chat'
      if (chatWith) {
        this.chatWith = Number(chatWith)
        this.chatNick = chatNick || ''
        this.chatAvatar = chatAvatar || ''
      } else if (isChatPath || chat) {
        this.chat = true
      } else if (wid) {
        this.wantedId = Number(wid)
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

