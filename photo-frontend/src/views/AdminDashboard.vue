<template>
  <div class="admin-dashboard">
    <!-- 左侧侧边栏 -->
    <aside class="admin-sidebar">
      <div class="logo-area">
        <img alt="logo" class="logo-icon" src="../static/icon/camera_icon_151980.svg">
        <span class="platform-name">合拍管理后台</span>
      </div>

      <nav class="sidebar-menu">
        <div
            :class="{ active: currentTab === 'sensitive' }"
            class="menu-item"
            @click="currentTab = 'sensitive'"
        >
          <span class="menu-icon">
            <svg fill="none" height="18" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                 stroke-width="2" viewBox="0 0 24 24" width="18" xmlns="http://www.w3.org/2000/svg"><path
                d="M18 6L6 18M6 6l12 12"/></svg>
          </span>
          <span class="menu-text">敏感词管理</span>
        </div>

        <div
            :class="{ active: currentTab === 'category' }"
            class="menu-item"
            @click="currentTab = 'category'"
        >
          <span class="menu-icon">
            <svg fill="none" height="18" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                 stroke-width="2" viewBox="0 0 24 24" width="18" xmlns="http://www.w3.org/2000/svg"><rect height="7" width="7"
                                                                                                             x="3"
                                                                                                             y="3"></rect><rect
                height="7" width="7" x="14" y="3"></rect><rect height="7" width="7" x="14" y="14"></rect><rect height="7"
                                                                                                               width="7"
                                                                                                               x="3"
                                                                                                               y="14"></rect></svg>
          </span>
          <span class="menu-text">类别管理</span>
        </div>

        <div class="menu-group">
          <div
              :class="{ active: currentTab === 'heat' || currentTab === 'heat-post' || currentTab === 'heat-comment' }"
              class="menu-item"
              @click="toggleHeatMenu"
          >
            <span class="menu-icon">
              <svg fill="none" height="18" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                   stroke-width="2" viewBox="0 0 24 24" width="18" xmlns="http://www.w3.org/2000/svg"><path
                  d="M12 2.69l5.66 5.66a8 8 0 1 1-11.31 0z"/></svg>
            </span>
            <span class="menu-text">热度管理</span>
            <span :class="{ rotated: heatMenuOpen }" class="menu-arrow">
              <svg fill="none" height="14" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                   stroke-width="2" viewBox="0 0 24 24" width="14" xmlns="http://www.w3.org/2000/svg"><polyline
                  points="6 9 12 15 18 9"></polyline></svg>
            </span>
          </div>

          <div v-if="heatMenuOpen" class="submenu">
            <div
                :class="{ active: currentTab === 'heat-post' }"
                class="submenu-item"
                @click="currentTab = 'heat-post'"
            >
              帖子热度
            </div>
            <div
                :class="{ active: currentTab === 'heat-comment' }"
                class="submenu-item"
                @click="currentTab = 'heat-comment'"
            >
              评论热度
            </div>
          </div>
        </div>
      </nav>

      <div class="logout-area" @click="handleLogout">
        <span class="menu-icon">
          <svg fill="none" height="18" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
               stroke-width="2" viewBox="0 0 24 24" width="18" xmlns="http://www.w3.org/2000/svg"><path
              d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line
              x1="21" x2="9" y1="12" y2="12"></line></svg>
        </span>
        <span class="menu-text">退出登录</span>
      </div>
    </aside>

    <!-- 消息提示 Toast -->
    <transition name="toast-fade">
      <div v-if="toast.visible" :class="toast.type" class="toast">
        {{ toast.message }}
      </div>
    </transition>

    <!-- 右侧主要内容区 -->
    <main class="admin-main">
      <header class="main-header">
        <div class="page-breadcrumb">{{ getPageTitle }}</div>
        <div class="admin-info">
          <span class="admin-name">Administrator</span>
          <div class="admin-avatar">A</div>
        </div>
      </header>

      <div class="content-body">
        <!-- 敏感词管理面板 -->
        <div v-if="currentTab === 'sensitive'" class="panel-content">
          <div class="panel-header">
            <h3>敏感词列表</h3>
            <button class="action-btn" @click="openSensitiveWordsDialog('add')">新增敏感词</button>
          </div>
          <div class="tips-box">
            <span class="tip-label">级别说明：</span>
            <span class="tip-item"><span class="badge warn">1级</span> 警告(允许发布但记录)</span>
            <span class="tip-item"><span class="badge replace">2级</span> 替换(将敏感词替换为*)</span>
            <span class="tip-item"><span class="badge forbid">3级</span> 禁止(禁止发布内容)</span>
          </div>
          <div class="table-container">
            <table class="data-table">
              <thead>
              <tr>
                <th>敏感词</th>
                <th>级别</th>
                <th>拦截次数</th>
                <th>状态</th>
                <th class="text-center">操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="item in sensitiveWordsList" :key="item.id">
                <td>{{ item.word }}</td>
                <td>{{ item.level }}</td>
                <td>{{ item.interceptionQuantity }}</td>
                <td>
                  <label class="switch">
                    <input :checked="item.sensitiveWordsStatus == 0" type="checkbox"
                           @change="handleSensitiveStatusChange(item)">
                    <span class="slider round"></span>
                  </label>
                </td>
                <td class="text-center">
                  <div class="action-buttons">
                    <button class="action-icon-btn edit" title="编辑" @click="openSensitiveWordsDialog('edit', item)">
                      <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                           stroke-width="2" viewBox="0 0 24 24" width="16" xmlns="http://www.w3.org/2000/svg">
                        <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                        <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                      </svg>
                    </button>
                    <button class="action-icon-btn delete" title="删除" @click="handleDeleteSensitiveWords(item.id)">
                      <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                           stroke-width="2" viewBox="0 0 24 24" width="16" xmlns="http://www.w3.org/2000/svg">
                        <polyline points="3 6 5 6 21 6"></polyline>
                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                        <line x1="10" x2="10" y1="11" y2="17"></line>
                        <line x1="14" x2="14" y1="11" y2="17"></line>
                      </svg>
                    </button>
                  </div>
                </td>
              </tr>
              <tr v-if="sensitiveWordsList.length === 0">
                <td class="empty-text" colspan="6">暂无数据</td>
              </tr>
              </tbody>
            </table>
          </div>
          <!-- 分页 -->
          <div v-if="sensitiveWordsPage.totalCount > 0" class="pagination">
            <button
                :disabled="sensitiveWordsPage.pageNo <= 1"
                @click="handleSensitivePageChange(sensitiveWordsPage.pageNo - 1)"
            >上一页
            </button>
            <span>第 {{ sensitiveWordsPage.pageNo }} 页</span>
            <button
                :disabled="sensitiveWordsPage.pageNo * sensitiveWordsPage.pageSize >= sensitiveWordsPage.totalCount"
                @click="handleSensitivePageChange(sensitiveWordsPage.pageNo + 1)"
            >下一页
            </button>
          </div>
        </div>

        <!-- 类别管理面板 -->
        <div v-if="currentTab === 'category'" class="panel-content">
          <div class="panel-header">
            <h3>类别列表</h3>
            <button class="action-btn" @click="openCategoryDialog('add')">新增类别</button>
          </div>
          <div v-if="categoryList.length > 0" class="category-grid">
            <div v-for="item in categoryList" :key="item.categoryId" class="category-card">
              <div class="card-image">
                <img v-if="item.imagePath" :src="getImageSrc(item.imagePath)" alt="封面"
                     @error="$event.target.style.display='none'">
                <div v-else class="no-image">
                  <span>{{ item.name.charAt(0) }}</span>
                </div>
              </div>
              <div class="card-body">
                <h4 class="category-name">{{ item.name }}</h4>
                <div class="card-actions">
                  <button class="action-icon-btn edit" title="编辑" @click="openCategoryDialog('edit', item)">
                    <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                         stroke-width="2" viewBox="0 0 24 24" width="16" xmlns="http://www.w3.org/2000/svg">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button class="action-icon-btn delete" title="删除" @click="handleDeleteCategory(item.categoryId)">
                    <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                         stroke-width="2" viewBox="0 0 24 24" width="16" xmlns="http://www.w3.org/2000/svg">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" x2="10" y1="11" y2="17"></line>
                      <line x1="14" x2="14" y1="11" y2="17"></line>
                    </svg>
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <div class="empty-icon">📂</div>
            <p>暂无类别数据</p>
          </div>

          <!-- 分页 -->
          <div v-if="categoryPage.totalCount > 0" class="pagination">
            <button
                :disabled="categoryPage.pageNo <= 1"
                @click="handleCategoryPageChange(categoryPage.pageNo - 1)"
            >上一页
            </button>
            <span>第 {{ categoryPage.pageNo }} 页</span>
            <button
                :disabled="categoryPage.pageNo * categoryPage.pageSize >= categoryPage.totalCount"
                @click="handleCategoryPageChange(categoryPage.pageNo + 1)"
            >下一页
            </button>
          </div>
        </div>

        <!-- 帖子热度管理面板 -->
        <div v-if="currentTab === 'heat-post'" class="panel-content">
          <div class="panel-header">
            <h3>帖子热度算法配置</h3>
            <button class="action-btn" @click="saveHeatConfig('post')">保存配置</button>
          </div>

          <div class="heat-config-container">
            <!-- 公式配置 -->
            <div class="config-section">
              <div class="editor-group">
                <h4>帖子热度计算公式</h4>
                <div class="editor-wrapper">
                  <textarea
                      ref="postTextarea"
                      v-model="postFormula"
                      placeholder="请输入公式，输入 @ 唤起参数提示"
                      rows="3"
                      @blur="handleBlur"
                      @focus="activeFormulaInput = 'post'"
                      @input="handleFormulaInput"
                      @keydown="handleKeydown"
                  ></textarea>
                  <!-- 自动补全提示列表 -->
                  <ul v-show="suggestionVisible && activeFormulaInput === 'post'" :style="suggestionStyle"
                      class="suggestion-list">
                    <li
                        v-for="(item, index) in suggestionList"
                        :key="item.id"
                        :class="{ active: index === suggestionIndex }"
                        @mousedown.prevent="selectSuggestion(item)"
                    >
                      <span class="s-key">{{ item.paramKey }}</span>
                      <span class="s-info">{{ item.paramInfo }}</span>
                    </li>
                  </ul>
                </div>
              </div>

              <div class="formula-reference">
                <h4>帖子热度元素参考</h4>
                <div class="table-container reference-table">
                  <table class="data-table">
                    <thead>
                    <tr>
                      <th>元素名</th>
                      <th>介绍</th>
                      <th>类别</th>
                      <th>参数个数</th>
                      <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr v-for="item in postFormulaList" :key="item.id">
                      <td><code>{{ item.paramKey }}</code></td>
                      <td>{{ item.paramInfo }}</td>
                      <td>
                          <span :class="item.paramType === 1 ? 'tag-var' : 'tag-func'" class="tag">
                            {{ item.paramType === 1 ? '变量' : '函数' }}
                          </span>
                      </td>
                      <td>{{ item.parameterCount }}</td>
                      <td>
                        <button class="mini-btn"
                                @click="() => { activeFormulaInput = 'post'; insertParam(item.paramKey) }">插入
                        </button>
                      </td>
                    </tr>
                    <tr v-if="postFormulaList.length === 0">
                      <td class="empty-text" colspan="5">无相关元素</td>
                    </tr>
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 评论热度管理面板 -->
        <div v-if="currentTab === 'heat-comment'" class="panel-content">
          <div class="panel-header">
            <h3>评论热度算法配置</h3>
            <button class="action-btn" @click="saveHeatConfig('comment')">保存配置</button>
          </div>

          <div class="heat-config-container">
            <!-- 公式配置 -->
            <div class="config-section">
              <div class="editor-group">
                <h4>评论热度计算公式</h4>
                <div class="editor-wrapper">
                  <textarea
                      ref="commentTextarea"
                      v-model="commentFormula"
                      placeholder="请输入公式，输入 @ 唤起参数提示"
                      rows="3"
                      @blur="handleBlur"
                      @focus="activeFormulaInput = 'comment'"
                      @input="handleFormulaInput"
                      @keydown="handleKeydown"
                  ></textarea>
                  <!-- 自动补全提示列表 -->
                  <ul v-show="suggestionVisible && activeFormulaInput === 'comment'" :style="suggestionStyle"
                      class="suggestion-list">
                    <li
                        v-for="(item, index) in suggestionList"
                        :key="item.id"
                        :class="{ active: index === suggestionIndex }"
                        @mousedown.prevent="selectSuggestion(item)"
                    >
                      <span class="s-key">{{ item.paramKey }}</span>
                      <span class="s-info">{{ item.paramInfo }}</span>
                    </li>
                  </ul>
                </div>
              </div>

              <div class="formula-reference">
                <h4>评论热度元素参考</h4>
                <div class="table-container reference-table">
                  <table class="data-table">
                    <thead>
                    <tr>
                      <th>元素名</th>
                      <th>介绍</th>
                      <th>类别</th>
                      <th>参数个数</th>
                      <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr v-for="item in commentFormulaList" :key="item.id">
                      <td><code>{{ item.paramKey }}</code></td>
                      <td>{{ item.paramInfo }}</td>
                      <td>
                          <span :class="item.paramType === 1 ? 'tag-var' : 'tag-func'" class="tag">
                            {{ item.paramType === 1 ? '变量' : '函数' }}
                          </span>
                      </td>
                      <td>{{ item.parameterCount }}</td>
                      <td>
                        <button class="mini-btn"
                                @click="() => { activeFormulaInput = 'comment'; insertParam(item.paramKey) }">插入
                        </button>
                      </td>
                    </tr>
                    <tr v-if="commentFormulaList.length === 0">
                      <td class="empty-text" colspan="5">无相关元素</td>
                    </tr>
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
    <!-- 类别弹窗 -->
    <div v-if="categoryDialog.visible" class="modal-overlay" @click.self="categoryDialog.visible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ categoryDialog.title }}</h3>
          <span class="close-btn" @click="categoryDialog.visible = false">&times;</span>
        </div>
        <div class="modal-body">
          <div class="form-item">
            <label>类别名称</label>
            <input v-model="categoryDialog.form.name" placeholder="请输入类别名称" type="text">
          </div>
          <div class="form-item">
            <label>图片</label>
            <div class="upload-area">
              <div v-if="categoryDialog.form.imagePath" class="preview-box">
                <img :src="getImageSrc(categoryDialog.form.imagePath)" alt="预览">
                <span class="remove-img" @click="categoryDialog.form.imagePath = ''">&times;</span>
              </div>
              <div class="upload-btn-wrapper">
                <button class="mini-btn">{{ categoryDialog.form.imagePath ? '更换图片' : '上传图片' }}</button>
                <input accept="image/*" type="file" @change="handleFileUpload">
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="categoryDialog.visible = false">取消</button>
          <button class="btn-confirm" @click="saveCategory">确定</button>
        </div>
      </div>
    </div>

    <!-- 敏感词弹窗 -->
    <div v-if="sensitiveWordsDialog.visible" class="modal-overlay" @click.self="sensitiveWordsDialog.visible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ sensitiveWordsDialog.title }}</h3>
          <span class="close-btn" @click="sensitiveWordsDialog.visible = false">&times;</span>
        </div>
        <div class="modal-body">
          <div class="form-item">
            <label>敏感词</label>
            <input v-model="sensitiveWordsDialog.form.word" placeholder="请输入敏感词" type="text">
          </div>
          <div class="form-item">
            <label>级别</label>
            <div class="input-with-tip">
              <input v-model="sensitiveWordsDialog.form.level" max="3" min="1" placeholder="请输入级别" type="number"
                     @input="handleLevelInput">
              <div class="field-tip">1:警告 2:替换 3:禁止</div>
            </div>
          </div>
          <div class="form-item">
            <label>状态</label>
            <div class="status-switch-wrapper">
              <label class="switch">
                <input :checked="sensitiveWordsDialog.form.sensitiveWordsStatus == 0" type="checkbox"
                       @change="toggleModalStatus">
                <span class="slider round"></span>
              </label>
              <span class="status-text">{{
                  sensitiveWordsDialog.form.sensitiveWordsStatus == 0 ? '生效' : '停用'
                }}</span>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="sensitiveWordsDialog.visible = false">取消</button>
          <button class="btn-confirm" @click="saveSensitiveWords">确定</button>
        </div>
      </div>
    </div>

    <!-- 确认弹窗 -->
    <div v-if="confirmDialog.visible" class="modal-overlay" @click.self="confirmDialog.visible = false">
      <div class="modal-content confirm-modal">
        <div class="modal-header">
          <h3>提示</h3>
          <span class="close-btn" @click="confirmDialog.visible = false">&times;</span>
        </div>
        <div class="modal-body">
          <p class="confirm-message">{{ confirmDialog.message }}</p>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="confirmDialog.visible = false">取消</button>
          <button class="btn-confirm" @click="handleConfirm">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {computed, onMounted, reactive, ref} from 'vue'
import {
  addCategory,
  addSensitiveWords,
  deleteCategory,
  deleteSensitiveWords,
  getBaseConfigByConfigKey,
  loadCategoryList,
  loadFormulaParams,
  loadSensitiveWordsList,
  logout,
  updateBaseConfigByConfigKey,
  updateCategory,
  updateSensitiveWords,
  uploadFile
} from '../api/admin'

export default {
  name: 'AdminDashboard',
  setup() {
    const currentTab = ref('sensitive')
    const heatMenuOpen = ref(false)

    const toggleHeatMenu = () => {
      heatMenuOpen.value = !heatMenuOpen.value
      if (heatMenuOpen.value && currentTab.value !== 'heat-post' && currentTab.value !== 'heat-comment') {
        currentTab.value = 'heat-post'
      }
    }
    const formulaList = ref([]) // 所有公式元素
    // 分类后的公式元素
    const postFormulaList = computed(() => formulaList.value.filter(item => item.countType === 1))
    const commentFormulaList = computed(() => formulaList.value.filter(item => item.countType === 2))

    const postFormula = ref('') // 帖子热度公式
    const commentFormula = ref('') // 评论热度公式
    const postFormulaConfig = ref(null) // 原始配置对象
    const commentFormulaConfig = ref(null) // 原始配置对象
    const activeFormulaInput = ref(null) // 当前激活的输入框类型 'post' | 'comment'

    // Toast 状态
    const toast = ref({
      visible: false,
      message: '',
      type: 'info' // info, success, error
    })

    const showToast = (message, type = 'info') => {
      toast.value = {visible: true, message, type}
      setTimeout(() => {
        toast.value.visible = false
      }, 3000)
    }

    // 自动补全相关状态
    const postTextarea = ref(null)
    const commentTextarea = ref(null)
    const suggestionVisible = ref(false)
    const suggestionList = ref([])
    const suggestionIndex = ref(0)
    const suggestionStyle = ref({top: '0px', left: '0px'})
    const cursorPosition = ref(0) // 记录 @ 出现的位置

    const getPageTitle = computed(() => {
      const titles = {
        sensitive: '敏感词管理',
        category: '类别管理',
        'heat-post': '帖子热度管理',
        'heat-comment': '评论热度管理'
      }
      return titles[currentTab.value]
    })

    // 类别管理相关状态
    const categoryList = ref([])
    const categoryPage = reactive({
      pageNo: 1,
      pageSize: 10,
      totalCount: 0
    })

    // 类别弹窗状态
    const categoryDialog = reactive({
      visible: false,
      title: '新增类别',
      form: {
        categoryId: null,
        name: '',
        imagePath: ''
      }
    })

    // 确认弹窗状态
    const confirmDialog = reactive({
      visible: false,
      message: '',
      onConfirm: null
    })

    const loadCategories = async () => {
      try {
        const res = await loadCategoryList({
          pageNo: categoryPage.pageNo,
          pageSize: categoryPage.pageSize
        })
        if (res) {
          categoryList.value = res.list || []
          categoryPage.totalCount = res.totalCount || 0
        }
      } catch (e) {
        console.error('加载类别列表失败', e)
        showToast('加载类别列表失败', 'error')
      }
    }

    const getImageSrc = (path) => {
      if (!path) return ''
      // 使用路径参数方式，直接访问 /admin 路径（Vite 会代理到后端）
      return `/admin/file/getResource/${path}`
    }

    const handleCategoryPageChange = (newPage) => {
      categoryPage.pageNo = newPage
      loadCategories()
    }

    const openCategoryDialog = (type, row = null) => {
      categoryDialog.visible = true
      categoryDialog.title = type === 'add' ? '新增类别' : '编辑类别'
      if (type === 'edit' && row) {
        categoryDialog.form = {...row}
      } else {
        categoryDialog.form = {categoryId: null, name: '', imagePath: ''}
      }
    }

    const handleFileUpload = async (event) => {
      const file = event.target.files[0]
      if (!file) return

      try {
        const res = await uploadFile(file, 'category')
        if (res) {
          // 后端返回的是相对路径
          categoryDialog.form.imagePath = res
          showToast('上传成功', 'success')
        }
      } catch (e) {
        console.error(e)
        showToast('图片上传失败', 'error')
      }
    }

    const saveCategory = async () => {
      try {
        if (!categoryDialog.form.name) {
          showToast('请输入类别名称', 'error')
          return
        }

        if (categoryDialog.form.categoryId) {
          // 编辑
          await updateCategory(categoryDialog.form)
          showToast('更新成功', 'success')
        } else {
          // 新增
          await addCategory(categoryDialog.form)
          showToast('新增成功', 'success')
        }
        categoryDialog.visible = false
        loadCategories()
      } catch (e) {
        console.error(e)
        showToast(e.message || '保存失败', 'error')
      }
    }

    const showConfirm = (message, onConfirm) => {
      confirmDialog.message = message
      confirmDialog.onConfirm = onConfirm
      confirmDialog.visible = true
    }

    const handleConfirm = () => {
      if (confirmDialog.onConfirm) {
        confirmDialog.onConfirm()
      }
      confirmDialog.visible = false
    }

    const handleDeleteCategory = async (id) => {
      showConfirm('确定要删除该类别吗？', async () => {
        try {
          await deleteCategory(id)
          showToast('删除成功', 'success')
          loadCategories()
        } catch (e) {
          console.error(e)
          showToast(e.message || '删除失败', 'error')
        }
      })
    }

    const fetchFormulaParams = async () => {
      try {
        const res = await loadFormulaParams({})
        if (res && res.list) {
          formulaList.value = res.list
        }
      } catch (e) {
        console.error('加载公式参数失败', e)
      }
    }

    const fetchBaseConfig = async () => {
      try {
        // 并行加载配置
        const [postRes, commentRes] = await Promise.all([
          getBaseConfigByConfigKey('帖子热度计算公式'),
          getBaseConfigByConfigKey('评论热度计算公式')
        ])

        if (postRes) {
          postFormulaConfig.value = postRes
          postFormula.value = postRes.configValue
        }
        if (commentRes) {
          commentFormulaConfig.value = commentRes
          commentFormula.value = commentRes.configValue
        }
      } catch (e) {
        console.error('加载基础配置失败', e)
      }
    }

    // --- 敏感词管理逻辑 ---
    const sensitiveWordsList = ref([])
    const sensitiveWordsPage = reactive({
      pageNo: 1,
      pageSize: 7,
      totalCount: 0
    })
    const sensitiveWordsDialog = reactive({
      visible: false,
      title: '新增敏感词',
      form: {
        id: null,
        word: '',
        level: 3,
        sensitiveWordsStatus: 0
      }
    })

    const loadSensitiveWords = async () => {
      try {
        const res = await loadSensitiveWordsList({
          pageNo: sensitiveWordsPage.pageNo,
          pageSize: sensitiveWordsPage.pageSize
        })
        if (res) {
          sensitiveWordsList.value = res.list || []
          sensitiveWordsPage.totalCount = res.totalCount || 0
        }
      } catch (e) {
        console.error('加载敏感词失败', e)
        showToast('加载敏感词失败', 'error')
      }
    }

    const handleSensitivePageChange = (newPage) => {
      sensitiveWordsPage.pageNo = newPage
      loadSensitiveWords()
    }

    const openSensitiveWordsDialog = (type, row = null) => {
      sensitiveWordsDialog.visible = true
      sensitiveWordsDialog.title = type === 'add' ? '新增敏感词' : '编辑敏感词'
      if (type === 'edit' && row) {
        sensitiveWordsDialog.form = {...row}
      } else {
        sensitiveWordsDialog.form = {id: null, word: '', level: 3, sensitiveWordsStatus: 0}
      }
    }

    const toggleModalStatus = () => {
      sensitiveWordsDialog.form.sensitiveWordsStatus = sensitiveWordsDialog.form.sensitiveWordsStatus === 0 ? 1 : 0
    }

    const handleLevelInput = (e) => {
      let val = parseInt(e.target.value)
      if (isNaN(val)) val = 1
      if (val < 1) val = 1
      if (val > 3) val = 3
      sensitiveWordsDialog.form.level = val
    }

    const saveSensitiveWords = async () => {
      try {
        if (!sensitiveWordsDialog.form.word) {
          showToast('请输入敏感词', 'error')
          return
        }
        if (sensitiveWordsDialog.form.id) {
          await updateSensitiveWords(sensitiveWordsDialog.form)
          showToast('更新成功', 'success')
        } else {
          await addSensitiveWords(sensitiveWordsDialog.form)
          showToast('新增成功', 'success')
        }
        sensitiveWordsDialog.visible = false
        loadSensitiveWords()
      } catch (e) {
        console.error(e)
        showToast(e.message || '保存失败', 'error')
      }
    }

    const handleDeleteSensitiveWords = (id) => {
      showConfirm('确定要删除该敏感词吗？', async () => {
        try {
          await deleteSensitiveWords(id)
          showToast('删除成功', 'success')
          loadSensitiveWords()
        } catch (e) {
          console.error(e)
          showToast(e.message || '删除失败', 'error')
        }
      })
    }

    const handleSensitiveStatusChange = async (item) => {
      const newStatus = item.sensitiveWordsStatus == 0 ? 1 : 0
      try {
        await updateSensitiveWords({...item, sensitiveWordsStatus: newStatus})
        item.sensitiveWordsStatus = newStatus
        showToast('状态更新成功', 'success')
      } catch (e) {
        console.error(e)
        showToast('状态更新失败', 'error')
      }
    }

    onMounted(() => {
      // 检查是否登录
      const token = localStorage.getItem('adminToken')
      if (!token) {
        showToast('请先登录', 'error')
        setTimeout(() => {
          window.location.href = '/adminLogin'
        }, 1000)
        return
      }

      fetchFormulaParams()
      fetchBaseConfig()
      loadCategories() // 初始加载类别
      loadSensitiveWords()
    })

    // 获取 Textarea 光标坐标的辅助函数
    const getCaretCoordinates = (element, position) => {
      const {
        offsetLeft: elementLeft,
        offsetTop: elementTop,
        scrollLeft: elementScrollLeft,
        scrollTop: elementScrollTop,
        lineHeight,
        paddingLeft,
        paddingTop,
        fontSize,
        fontFamily
      } = window.getComputedStyle(element)

      const div = document.createElement('div')
      const copyStyle = div.style
      copyStyle.position = 'absolute'
      copyStyle.whiteSpace = 'pre-wrap'
      copyStyle.visibility = 'hidden'
      copyStyle.left = '-9999px'
      copyStyle.top = '0px'

      // 复制 Textarea 样式
      copyStyle.fontSize = fontSize
      copyStyle.fontFamily = fontFamily
      copyStyle.lineHeight = lineHeight
      copyStyle.paddingLeft = paddingLeft
      copyStyle.paddingTop = paddingTop
      copyStyle.width = element.clientWidth + 'px'
      copyStyle.height = element.clientHeight + 'px'
      copyStyle.overflow = 'hidden'

      div.textContent = element.value.substring(0, position)

      const span = document.createElement('span')
      span.textContent = element.value.substring(position) || '.'
      div.appendChild(span)

      document.body.appendChild(div)

      const spanLeft = span.offsetLeft
      const spanTop = span.offsetTop

      document.body.removeChild(div)

      return {
        left: spanLeft,
        top: spanTop + parseInt(fontSize) // 稍微下移
      }
    }

    const handleFormulaInput = (e) => {
      const el = e.target
      const val = el.value
      const caret = el.selectionEnd

      // 查找光标前最近的一个 @
      // 这里的逻辑是：倒序查找 @，且 @ 到光标之间不能有空格（视为同一个单词）
      const lastAt = val.lastIndexOf('@', caret - 1)

      if (lastAt !== -1) {
        // 检查 @ 和光标之间是否有空格或换行，如果有，则认为不是正在输入参数
        // 但允许中文输入，所以只校验是否是常规分隔符
        const subStr = val.slice(lastAt + 1, caret)
        if (/\s/.test(subStr)) {
          suggestionVisible.value = false
          return
        }

        cursorPosition.value = lastAt
        const query = subStr.toLowerCase()

        // 根据当前输入框类型选择数据源
        const sourceList = activeFormulaInput.value === 'post' ? postFormulaList.value : commentFormulaList.value

        // 过滤
        suggestionList.value = sourceList.filter(item =>
            item.paramKey.toLowerCase().includes(query) ||
            (item.paramInfo && item.paramInfo.includes(query))
        )

        if (suggestionList.value.length > 0) {
          suggestionVisible.value = true
          suggestionIndex.value = 0

          // 计算坐标
          const coords = getCaretCoordinates(el, lastAt + 1)
          // 加上 Textarea 自身的偏移
          suggestionStyle.value = {
            top: coords.top + 'px',
            left: coords.left + 'px'
          }
        } else {
          suggestionVisible.value = false
        }
      } else {
        suggestionVisible.value = false
      }
    }

    const selectSuggestion = (item) => {
      const el = activeFormulaInput.value === 'post' ? postTextarea.value : commentTextarea.value
      if (!el) return

      const val = el.value
      const before = val.slice(0, cursorPosition.value) // 不包含 @
      const after = val.slice(el.selectionEnd)

      // 插入 paramKey (这里选择不带 @，因为后端校验可能只要 key)
      // 如果用户习惯带 @，这里可以改为 before + '@' + ...
      // 根据用户描述"输入@...跳出提示"，通常 IDE 补全后会替换掉触发符
      // 这里我选择：补全后即为参数名，用户输入的 @ 只是触发器，被替换掉
      // 也可以保留 @，但这取决于后端解析是否需要 @
      // 假设后端只认 paramKey，不认 @

      const newVal = before + item.paramKey + after

      if (activeFormulaInput.value === 'post') {
        postFormula.value = newVal
      } else {
        commentFormula.value = newVal
      }

      suggestionVisible.value = false

      // 恢复焦点并移动光标
      setTimeout(() => {
        el.focus()
        const newCursorPos = before.length + item.paramKey.length
        el.setSelectionRange(newCursorPos, newCursorPos)
      }, 0)
    }

    const handleKeydown = (e) => {
      if (!suggestionVisible.value) return

      if (e.key === 'ArrowDown') {
        e.preventDefault()
        suggestionIndex.value = (suggestionIndex.value + 1) % suggestionList.value.length
      } else if (e.key === 'ArrowUp') {
        e.preventDefault()
        suggestionIndex.value = (suggestionIndex.value - 1 + suggestionList.value.length) % suggestionList.value.length
      } else if (e.key === 'Enter') {
        e.preventDefault()
        if (suggestionList.value.length > 0) {
          selectSuggestion(suggestionList.value[suggestionIndex.value])
        }
      } else if (e.key === 'Escape') {
        suggestionVisible.value = false
      }
    }

    const handleBlur = () => {
      // 延时关闭，以便点击事件能先触发
      setTimeout(() => {
        suggestionVisible.value = false
      }, 200)
    }

    const insertParam = (paramKey) => {
      if (activeFormulaInput.value === 'post') {
        postFormula.value += paramKey
      } else if (activeFormulaInput.value === 'comment') {
        commentFormula.value += paramKey
      }
    }

    const validateFormula = (formula) => {
      if (!formula || !formula.trim()) return {valid: false, msg: '公式不能为空'}

      const trimmed = formula.trim()

      // 1. 括号配对校验
      let paren = 0
      for (let char of trimmed) {
        if (char === '(') paren++
        if (char === ')') paren--
        if (paren < 0) return {valid: false, msg: '括号不匹配: 右括号多于左括号'}
      }
      if (paren !== 0) return {valid: false, msg: '括号不匹配: 左右括号数量不一致'}

      // 2. 不能以运算符开头或结尾 (排除负号作为开头的情况，虽然后端代码似乎也禁止了，但这里我们先跟后端保持一致：禁止 +-*/ 开头)
      // 后端逻辑：firstNonBlank == '+' || '-' || '*' || '/' -> 报错。说明不允许 -5 这种写法？
      // 假设我们要严格对齐后端规则：
      if (/^[+*/]/.test(trimmed)) return {valid: false, msg: '公式不能以运算符开头'} // 允许负号开头用于负数? 后端代码似乎禁止了 '-'，这里先放宽一点只禁 +*/，或者如果用户反馈报错再改
      // 修正：后端代码明确禁止了首字符是 -，所以我也禁掉
      if (/^[\+\-\*\/]/.test(trimmed)) return {valid: false, msg: '公式不能以运算符开头'}

      if (/[\+\-\*\/]$/.test(trimmed)) return {valid: false, msg: '公式不能以运算符结尾'}

      // 3. 括号后不能直接跟运算符 (左括号后除了负号，不能跟其他)
      // 正则：( 后面紧跟 + * /
      if (/\(\s*[+*/]/.test(trimmed)) return {valid: false, msg: '左括号后不能直接跟运算符'}

      // 4. 运算符后不能直接跟右括号
      if (/[+\-*/]\s*\)/.test(trimmed)) return {valid: false, msg: '运算符后不能直接跟右括号'}

      // 5. 连续运算符校验
      // 匹配 ++, --, +- 等
      if (/[+\-*/]\s*[+\-*/]/.test(trimmed)) return {valid: false, msg: '公式中存在连续运算符'}

      // 6. 校验变量名是否合法
      // 提取所有单词，过滤掉数字
      const words = trimmed.match(/[a-zA-Z_]+/g) || []
      const validKeys = formulaList.value.map(item => item.paramKey)

      for (let word of words) {
        if (!validKeys.includes(word)) {
          return {valid: false, msg: `未知元素: ${word}`}
        }
      }

      return {valid: true}
    }

    const saveHeatConfig = async (type) => {
      try {
        if (type === 'post') {
          // 校验
          const check = validateFormula(postFormula.value)
          if (!check.valid) {
            showToast(`帖子热度公式错误: ${check.msg}`, 'error')
            return
          }

          await updateBaseConfigByConfigKey({
            configValue: postFormula.value
          }, '帖子热度计算公式')

          showToast('帖子热度配置保存成功', 'success')
        } else if (type === 'comment') {
          // 校验
          const check = validateFormula(commentFormula.value)
          if (!check.valid) {
            showToast(`评论热度公式错误: ${check.msg}`, 'error')
            return
          }

          await updateBaseConfigByConfigKey({
            configValue: commentFormula.value
          }, '评论热度计算公式')

          showToast('评论热度配置保存成功', 'success')
        }
      } catch (e) {
        console.error(e)
        showToast(e.message || '保存失败', 'error')
      }
    }

    const handleLogout = () => {
      showConfirm('确定要退出登录吗？', async () => {
        try {
          // 调用后端退出接口，清除服务端 token
          await logout()
        } catch (e) {
          console.error('退出接口调用失败', e)
        } finally {
          // 无论后端是否成功，都清除本地 token
          localStorage.removeItem('adminToken')
          showToast('退出成功', 'success')
          setTimeout(() => {
            window.location.href = '/adminLogin'
          }, 500)
        }
      })
    }

    return {
      heatMenuOpen,
      toggleHeatMenu,
      // Sensitive Words Exports
      sensitiveWordsList,
      sensitiveWordsPage,
      sensitiveWordsDialog,
      loadSensitiveWords,
      handleSensitivePageChange,
      openSensitiveWordsDialog,
      saveSensitiveWords,
      toggleModalStatus,
      handleLevelInput,
      handleDeleteSensitiveWords,
      handleSensitiveStatusChange,
      currentTab,
      getPageTitle,
      handleLogout,
      formulaList,
      postFormulaList,
      commentFormulaList,
      postFormula,
      commentFormula,
      activeFormulaInput,
      insertParam,
      saveHeatConfig,
      // 自动补全
      postTextarea,
      commentTextarea,
      suggestionVisible,
      suggestionList,
      suggestionIndex,
      suggestionStyle,
      handleFormulaInput,
      handleKeydown,
      handleBlur,
      selectSuggestion,
      toast,
      // 类别相关
      categoryList,
      categoryPage,
      categoryDialog,
      loadCategories,
      handleCategoryPageChange,
      openCategoryDialog,
      saveCategory,
      handleDeleteCategory,
      getImageSrc,
      handleFileUpload,
      confirmDialog,
      handleConfirm
    }
  }
}
</script>

<style scoped>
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

.admin-dashboard {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 侧边栏样式 */
.admin-sidebar {
  width: 240px;
  background-color: #1f2937;
  color: #e5e7eb;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.logo-area {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid #374151;
  gap: 10px;
}

.logo-icon {
  width: 32px;
  height: 32px;
  filter: brightness(0) invert(1); /* 白色 logo */
}

.platform-name {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.sidebar-menu {
  flex: 1;
  padding: 20px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 12px 24px;
  cursor: pointer;
  transition: all 0.2s;
  gap: 12px;
  color: #9ca3af;
}

.menu-item:hover {
  background-color: #374151;
  color: #fff;
}

.menu-item.active {
  background-color: #111827;
  color: #fff;
  border-right: 3px solid #3b82f6;
}

.menu-text {
  font-size: 14px;
}

.menu-arrow {
  margin-left: auto;
  transition: transform 0.2s;
}

.menu-arrow.rotated {
  transform: rotate(90deg);
}

.submenu {
  background-color: #111827;
  padding: 5px 0;
}

.submenu-item {
  padding: 10px 24px 10px 54px;
  cursor: pointer;
  font-size: 13px;
  color: #9ca3af;
  transition: all 0.2s;
}

.submenu-item:hover {
  color: #fff;
}

.submenu-item.active {
  color: #3b82f6;
  font-weight: 600;
}

.logout-area {
  padding: 20px;
  border-top: 1px solid #374151;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 12px;
  color: #9ca3af;
}

.logout-area:hover {
  color: #ef4444;
}

/* 主内容区样式 */
.admin-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.main-header {
  height: 64px;
  background-color: #fff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.page-breadcrumb {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-name {
  font-size: 14px;
  color: #4b5563;
}

.admin-avatar {
  width: 36px;
  height: 36px;
  background-color: #e5e7eb;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  font-weight: 600;
}

.content-body {
  flex: 1;
  padding: 24px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.panel-content {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  min-height: 100%; /* 这里 min-height: 100% 可能与 flex 冲突，但作为 flex item 应该会被 flex: 1 覆盖 */
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.panel-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.action-btn {
  padding: 8px 16px;
  background-color: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.2s;
}

.action-btn:hover {
  background-color: #2563eb;
}

/* 表格样式 */
.table-container {
  width: 100%;
  flex: 1;
  overflow: auto;
  min-height: 0;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 12px 16px;
  text-align: center;
  border-bottom: 1px solid #e5e7eb;
}

.data-table th {
  background-color: #f9fafb;
  font-weight: 600;
  color: #4b5563;
  font-size: 14px;
  text-align: center;
}

.data-table th:nth-child(1),
.data-table td:nth-child(1) {
  min-width: 150px; /* 元素名称列加宽 */
}

.data-table td:nth-child(2) {
  white-space: pre-wrap; /* 支持换行符 */
}

.data-table td {
  color: #374151;
  font-size: 14px;
}

.empty-text {
  text-align: center;
  padding: 40px;
  color: #9ca3af;
}

/* 表单样式 */
.form-container {
  max-width: 600px;
}

.form-item {
  margin-bottom: 20px;
}

.form-item label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.form-item input {
  width: 100%;
  padding: 10px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
}

.form-item input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}

/* 热度管理样式 */
.heat-config-container {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.section-divider {
  border: none;
  border-top: 1px dashed #e5e7eb;
  margin: 30px 0;
}

.config-section {
  background: #f9fafb;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #f3f4f6;
}

.reference-table {
  /* max-height: 300px;  Removed max-height */
  /* overflow-y: auto;  Removed scroll */
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  background: #fff;
}

.tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  display: inline-block; /* 防止文字竖排 */
  white-space: nowrap; /* 防止文字换行 */
}

.tag-var {
  background: #e0f2fe;
  color: #0284c7;
}

.tag-func {
  background: #fce7f3;
  color: #db2777;
}

.mini-btn {
  padding: 2px 8px;
  font-size: 12px;
  background: #f3f4f6;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  cursor: pointer;
}

.mini-btn:hover {
  background: #e5e7eb;
}

.editor-group {
  margin-bottom: 24px;
}

.editor-group h4 {
  margin-bottom: 12px;
  font-size: 16px;
  color: #374151;
}

.editor-wrapper {
  position: relative; /* 为 absolute 定位的提示列表提供参考 */
}

.editor-wrapper textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-family: monospace;
  font-size: 14px;
  resize: vertical;
  line-height: 1.5; /* 明确行高以便计算坐标 */
}

/* 自动补全列表样式 */
.suggestion-list {
  position: absolute;
  z-index: 1000;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  max-height: 200px;
  overflow-y: auto;
  width: 240px;
  list-style: none;
  padding: 4px 0;
  margin: 0;
}

.suggestion-list li {
  padding: 8px 12px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.suggestion-list li:hover,
.suggestion-list li.active {
  background-color: #f3f4f6;
}

.suggestion-list li .s-key {
  font-family: monospace;
  font-weight: 600;
  color: #374151;
}

.suggestion-list li .s-info {
  color: #9ca3af;
  font-size: 12px;
  max-width: 100px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.quick-insert {
  margin-top: 8px;
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.quick-label {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.insert-tag {
  padding: 2px 8px;
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  color: #1d4ed8;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  font-family: monospace;
}

.insert-tag:hover {
  background: #dbeafe;
}

/* 类别网格布局 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
  flex: 1;
  overflow-y: auto;
  min-height: 0;
  align-content: start;
}

.category-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  border: 1px solid #f3f4f6;
  display: flex;
  flex-direction: column;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

.card-image {
  height: 140px;
  background-color: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.category-card:hover .card-image img {
  transform: scale(1.05);
}

.no-image {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  color: #0284c7;
  font-size: 48px;
  font-weight: bold;
}

.card-body {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.category-name {
  margin: 0 0 12px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  text-align: center;
}

.card-actions {
  margin-top: auto;
  display: flex;
  justify-content: center;
  gap: 12px;
}

.action-icon-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  background: #f3f4f6;
  color: #6b7280;
}

.action-icon-btn:hover {
  background: #e5e7eb;
  color: #374151;
}

.action-icon-btn.edit:hover {
  background: #dbeafe;
  color: #2563eb;
}

.action-icon-btn.delete:hover {
  background: #fee2e2;
  color: #dc2626;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #9ca3af;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

/* Modal 样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.modal-content {
  background: #fff;
  border-radius: 8px;
  width: 400px;
  padding: 24px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.modal-header h3 {
  font-size: 18px;
  font-weight: 600;
}

.close-btn {
  font-size: 24px;
  cursor: pointer;
  color: #9ca3af;
}

.modal-footer {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.btn-cancel {
  padding: 8px 16px;
  border: 1px solid #d1d5db;
  background: #fff;
  border-radius: 6px;
  cursor: pointer;
}

.btn-confirm {
  padding: 8px 16px;
  background: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

/* 确认弹窗样式 */
.confirm-modal {
  max-width: 400px;
}

.confirm-message {
  font-size: 14px;
  line-height: 1.6;
  color: #374151;
  text-align: center;
  padding: 20px 0;
}

.mini-btn.danger {
  color: #ef4444;
  border-color: #fca5a5;
  background: #fef2f2;
}

.mini-btn.danger:hover {
  background: #fee2e2;
}

.pagination {
  margin-top: auto;
  padding-top: 20px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
  border-top: 1px solid #f9fafb;
}

.pagination button {
  padding: 6px 12px;
  border: 1px solid #d1d5db;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 上传相关样式 */
.upload-area {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.preview-box {
  position: relative;
  width: 100px;
  height: 100px;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
}

.preview-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* Switch Styles */
.switch {
  position: relative;
  display: inline-block;
  width: 40px;
  height: 20px;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ccc;
  -webkit-transition: .4s;
  transition: .4s;
}

.slider:before {
  position: absolute;
  content: "";
  height: 16px;
  width: 16px;
  left: 2px;
  bottom: 2px;
  background-color: white;
  -webkit-transition: .4s;
  transition: .4s;
}

input:checked + .slider {
  background-color: #2196F3;
}

input:focus + .slider {
  box-shadow: 0 0 1px #2196F3;
}

input:checked + .slider:before {
  -webkit-transform: translateX(20px);
  -ms-transform: translateX(20px);
  transform: translateX(20px);
}

/* Rounded sliders */
.slider.round {
  border-radius: 20px;
}

.slider.round:before {
  border-radius: 50%;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.remove-img {
  position: absolute;
  top: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 14px;
}

.upload-btn-wrapper {
  position: relative;
  overflow: hidden;
  display: inline-block;
}

.upload-btn-wrapper input[type=file] {
  font-size: 100px;
  position: absolute;
  left: 0;
  top: 0;
  opacity: 0;
  cursor: pointer;
  width: 100%;
  height: 100%;
}

.text-center {
  text-align: center !important;
}

.status-switch-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}

.status-text {
  font-size: 14px;
  color: #666;
}

/* 提示框样式 */
.tips-box {
  background-color: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 4px;
  padding: 10px 15px;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 15px;
  font-size: 13px;
  color: #666;
}

.tip-label {
  font-weight: 600;
  color: #333;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.badge {
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
}

.badge.warn {
  background-color: #e6a23c;
}

.badge.replace {
  background-color: #409eff;
}

.badge.forbid {
  background-color: #f56c6c;
}

/* 弹窗中的输入提示 */
.input-with-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.input-with-tip input {
  flex: 1;
}

.field-tip {
  font-size: 12px;
  color: #999;
  white-space: nowrap;
}
</style>
