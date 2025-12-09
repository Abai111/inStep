<template>
  <transition name="dropdown">
    <div v-if="visible" class="search-dropdown">
      <div class="dropdown-content">
        <!-- 搜索历史 -->
        <div v-if="searchHistory.length > 0" class="section">
          <div class="section-header">
            <span class="section-title">搜索历史</span>
            <button class="clear-btn" @click="clearHistory">清空</button>
          </div>
          <div class="history-list">
            <div
                v-for="(item, index) in searchHistory"
                :key="index"
                class="history-item"
                @click="selectKeyword(item)"
            >
              <svg class="history-icon" fill="none" height="14" viewBox="0 0 14 14" width="14"
                   xmlns="http://www.w3.org/2000/svg">
                <circle cx="7" cy="7" r="5.5" stroke="currentColor" stroke-width="1"/>
                <path d="M7 4v3l2 2" stroke="currentColor" stroke-linecap="round" stroke-width="1"/>
              </svg>
              <span class="history-text">{{ item }}</span>
            </div>
          </div>
        </div>

        <!-- 热搜推荐 -->
        <div v-if="hotKeywords.length > 0" class="section">
          <div class="section-header">
            <span class="section-title">热搜推荐</span>
          </div>
          <div class="hot-list">
            <div
                v-for="(keyword, index) in hotKeywords"
                :key="index"
                :class="['hot-item', { 'top-three': index < 3 }]"
                @click="selectKeyword(keyword)"
            >
              <span class="hot-rank">{{ index + 1 }}</span>
              <span class="hot-text">{{ keyword }}</span>
            </div>
          </div>
        </div>

        <!-- 搜索建议 -->
        <div v-if="suggestions.length > 0" class="section">
          <div class="section-header">
            <span class="section-title">搜索建议</span>
          </div>
          <div class="suggestion-list">
            <div
                v-for="(item, index) in suggestions"
                :key="index"
                class="suggestion-item"
                @click="selectSuggestion(item)"
            >
              <svg class="suggestion-icon" fill="none" height="14" viewBox="0 0 14 14" width="14"
                   xmlns="http://www.w3.org/2000/svg">
                <circle cx="6" cy="6" r="4.5" stroke="currentColor" stroke-width="1"/>
                <path d="M9 9l3 3" stroke="currentColor" stroke-linecap="round" stroke-width="1"/>
              </svg>
              <span class="suggestion-text" v-html="highlightKeyword(item.text)"></span>
              <span class="suggestion-type">{{ item.type }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </transition>
</template>

<script>
import {getHotKeywords, getSearchHistory} from '../api/search'

export default {
  name: 'SearchDropdown',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    keyword: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      searchHistory: [],
      hotKeywords: [],
      suggestions: []
    }
  },
  watch: {
    visible(val) {
      if (val) {
        this.loadData()
      }
    },
    keyword(val) {
      if (val && val.trim()) {
        this.loadSuggestions(val.trim())
      } else {
        this.suggestions = []
      }
    }
  },
  methods: {
    async loadData() {
      try {
        const [historyRes, hotRes] = await Promise.all([
          getSearchHistory(),
          getHotKeywords({limit: 10})
        ])
        this.searchHistory = historyRes || []
        this.hotKeywords = hotRes || []
      } catch (e) {
        console.error('加载搜索数据失败', e)
      }
    },
    async loadSuggestions(keyword) {
      this.suggestions = []
    },
    selectKeyword(keyword) {
      this.$emit('select', keyword)
    },
    selectSuggestion(item) {
      this.$emit('select', item.text)
    },
    clearHistory() {
      this.searchHistory = []
      this.$emit('clear-history')
    },
    highlightKeyword(text) {
      if (!this.keyword) return text
      const regex = new RegExp(`(${this.keyword})`, 'gi')
      return text.replace(regex, '<span class="highlight">$1</span>')
    }
  }
}
</script>

<style scoped>
.search-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  max-height: 480px;
  overflow-y: auto;
}

.dropdown-content {
  padding: 12px 0;
}

.section {
  padding: 8px 0;
}

.section + .section {
  border-top: 1px solid #f0f0f0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
  margin-bottom: 4px;
}

.section-title {
  font-size: 13px;
  font-weight: 600;
  color: #666;
}

.clear-btn {
  background: none;
  border: none;
  color: #999;
  font-size: 12px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s;
}

.clear-btn:hover {
  background: #f5f5f5;
  color: #333;
}

.history-list,
.hot-list,
.suggestion-list {
  display: flex;
  flex-direction: column;
}

.history-item,
.suggestion-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.history-item:hover,
.suggestion-item:hover {
  background: #f7f7f7;
}

.history-icon,
.suggestion-icon {
  color: #999;
  flex-shrink: 0;
}

.history-text,
.suggestion-text {
  flex: 1;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.suggestion-type {
  font-size: 12px;
  color: #999;
  padding: 2px 6px;
  background: #f5f5f5;
  border-radius: 4px;
}

.hot-list {
  padding: 0 8px;
}

.hot-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  cursor: pointer;
  border-radius: 6px;
  transition: background-color 0.2s;
}

.hot-item:hover {
  background: #f7f7f7;
}

.hot-rank {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #999;
  flex-shrink: 0;
}

.hot-item.top-three .hot-rank {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  color: #fff;
  border-radius: 4px;
}

.hot-text {
  flex: 1;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-enter-active {
  animation: dropdown-in 0.3s ease-out;
}

.dropdown-leave-active {
  animation: dropdown-out 0.2s ease-in;
}

@keyframes dropdown-in {
  from {
    opacity: 0;
    transform: translateY(-10px);
    max-height: 0;
  }
  to {
    opacity: 1;
    transform: translateY(0);
    max-height: 480px;
  }
}

@keyframes dropdown-out {
  from {
    opacity: 1;
    transform: translateY(0);
    max-height: 480px;
  }
  to {
    opacity: 0;
    transform: translateY(-10px);
    max-height: 0;
  }
}

:deep(.highlight) {
  color: #1890ff;
  font-weight: 600;
}
</style>
