<template>
  <div id="app">
    <WantedDetail v-if="wantedId" :wantedId="wantedId"/>
    <Home v-else/>
  </div>
</template>

<script>
import Home from './views/Home.vue'
import WantedDetail from './views/WantedDetail.vue'

export default {
  name: 'App',
  components: {
    Home,
    WantedDetail
  },
  data() {
    return {wantedId: null}
  },
  mounted() {
    try {
      const params = new URLSearchParams(window.location.search)
      const wid = params.get('wantedId')
      if (wid) this.wantedId = Number(wid)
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

