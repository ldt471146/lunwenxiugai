<template>
  <div class="heritage-list-page">
    <!-- 页面头部 - 背景图样式 -->
    <div class="page-header heritage-header">
      <div class="page-header-content">
        <h1 class="page-header-title">非遗作品</h1>
        <p class="page-header-subtitle">探索中华非物质文化遗产的魅力</p>
      </div>
      
      <!-- 搜索栏 -->
      <div class="search-bar">
        <a-input-search
          v-model:value="searchKeyword"
          placeholder="搜索作品名称、类别、地区..."
          size="large"
          allow-clear
          @search="handleSearch"
          @keyup.enter="handleSearch"
        />
      </div>
    </div>

    <!-- 筛选器 -->
    <div class="filter-section">
      <div class="filter-tabs">
        <a-button
          v-for="category in ['全部', ...HERITAGE_CATEGORIES]"
          :key="category"
          :type="selectedCategory === category ? 'primary' : 'default'"
          @click="handleCategoryFilter(category)"
        >
          {{ category }}
        </a-button>
      </div>
      
      <div class="filter-controls">
        <a-select
          v-model:value="selectedRegion"
          placeholder="选择地区"
          allow-clear
          style="width: 120px"
          @change="handleFilter"
        >
          <a-select-option value="">全部地区</a-select-option>
          <a-select-option
            v-for="region in regionList"
            :key="region"
            :value="region"
          >
            {{ region }}
          </a-select-option>
        </a-select>
        
        <a-select
          v-model:value="sortBy"
          style="width: 120px"
          @change="handleFilter"
        >
          <a-select-option value="publish_time">最新发布</a-select-option>
          <a-select-option value="create_time">最新创建</a-select-option>
          <a-select-option value="title">标题排序</a-select-option>
        </a-select>
      </div>
    </div>

    <!-- 作品网格 -->
    <div class="heritage-grid">
      <div v-if="loading" class="loading-container">
        <a-skeleton
          v-for="n in 12"
          :key="n"
          active
          :loading="true"
        >
          <template #default>
            <div class="skeleton-card">
              <a-skeleton-image style="width: 100%; height: 200px" />
              <div style="padding: 16px">
                <a-skeleton :paragraph="{ rows: 2 }" />
              </div>
            </div>
          </template>
        </a-skeleton>
      </div>
      
      <div v-else-if="heritageList.length > 0" class="grid-container">
        <!-- 新增动画相关的key和class，使用索引控制延迟 -->
        <HeritageItemCard
          v-for="(item, index) in heritageList"
          :key="`${item.id}-${animationKey}`"
          :item="item"
          :class="['float-in-card', `delay-${index % 12}`]"
          @click="handleItemClick"
        />
      </div>
      
      <div v-else class="empty-state">
        <i class="fas fa-search"></i>
        <p>暂无相关作品</p>
        <a-button @click="handleReset">重置筛选</a-button>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="total > 0" class="pagination-section">
      <a-pagination
        v-model:current="currentPage"
        v-model:pageSize="pageSize"
        :total="total"
        :page-size-options="['12', '24', '48']"
        show-size-changer
        show-total
        @change="handleCurrentChange"
        @showSizeChange="handleSizeChange"
      >
        <template #buildOptionText="props">
          <span>{{ props.value }} 条/页</span>
        </template>
      </a-pagination>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { 
  getHeritageItemPage, 
  searchHeritageItems,
  HERITAGE_CATEGORIES
} from '@/api/HeritageApi'
import HeritageItemCard from '@/components/common/HeritageItemCard.vue'
import '@/styles/page-header.css'

// ========== 路由 ==========
const router = useRouter()

// ========== 响应式数据 ==========
const loading = ref(false)
const searchKeyword = ref('')
const selectedCategory = ref('全部')
const selectedRegion = ref('')
const sortBy = ref('publish_time')
const currentPage = ref(1)
const pageSize = ref(12)

const heritageList = ref([])
const total = ref(0)
// 新增：动画key，用于重新触发动画
const animationKey = ref(0)

// 地区列表（可以从API获取或配置）
const regionList = ref([
  '北京', '上海', '广东', '江苏', '浙江', '山东', '河南', '湖北', '湖南', '四川',
  '陕西', '山西', '河北', '辽宁', '吉林', '黑龙江', '安徽', '江西', '福建', '广西',
  '海南', '重庆', '贵州', '云南', '西藏', '甘肃', '青海', '宁夏', '新疆', '内蒙古'
])

// ========== 计算属性 ==========
const searchParams = computed(() => {
  return {
    currentPage: currentPage.value,
    size: pageSize.value,
    title: searchKeyword.value,
    category: selectedCategory.value === '全部' ? '' : selectedCategory.value,
    region: selectedRegion.value,
    status: 2, // 只显示已发布的作品
    orderBy: sortBy.value,
    orderDirection: 'desc'
  }
})

// ========== 方法 ==========

/**
 * 获取作品列表
 */
function fetchHeritageList() {
  loading.value = true
  
  getHeritageItemPage(searchParams.value, {
    onSuccess: (res) => {
      heritageList.value = res.records || []
      total.value = res.total || 0
      loading.value = false
      // 新增：更新动画key，触发重新渲染和动画
      animationKey.value++
    },
    onError: (error) => {
      message.error('获取作品列表失败')
      loading.value = false
    }
  })
}

/**
 * 搜索处理
 */
function handleSearch() {
  if (searchKeyword.value.trim()) {
    // 使用搜索API
    loading.value = true
    searchHeritageItems({ 
      keyword: searchKeyword.value.trim(), 
      limit: pageSize.value * currentPage.value 
    }, {
      onSuccess: (res) => {
        heritageList.value = res || []
        total.value = res.length || 0
        loading.value = false
        // 新增：更新动画key，触发重新渲染和动画
        animationKey.value++
      },
      onError: (error) => {
        message.error('搜索失败')
        loading.value = false
      }
    })
  } else {
    currentPage.value = 1
    fetchHeritageList()
  }
}

/**
 * 类别筛选
 */
function handleCategoryFilter(category) {
  selectedCategory.value = category
  currentPage.value = 1
  fetchHeritageList()
}

/**
 * 筛选处理
 */
function handleFilter() {
  currentPage.value = 1
  fetchHeritageList()
}

/**
 * 重置筛选
 */
function handleReset() {
  searchKeyword.value = ''
  selectedCategory.value = '全部'
  selectedRegion.value = ''
  sortBy.value = 'publish_time'
  currentPage.value = 1
  fetchHeritageList()
}

/**
 * 页面大小改变
 */
function handleSizeChange() {
  currentPage.value = 1
  fetchHeritageList()
}

/**
 * 当前页改变
 */
function handleCurrentChange() {
  fetchHeritageList()
}

/**
 * 作品点击处理
 */
function handleItemClick(item) {
  router.push(`/heritage/${item.id}`)
}

// ========== 生命周期 ==========
onMounted(() => {
  fetchHeritageList()
})
</script>

<style scoped>
/* 新中式配色 - 优化基础色调 */
.heritage-list-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #faf8f3 0%, #f5f0e8 100%); /* 渐变宣纸白，更有层次 */
  font-family: "Microsoft Yahei", "PingFang SC", "Helvetica Neue", sans-serif;
}

/* 搜索栏样式 - 优化视觉层级 */
.search-bar {
  max-width: 700px;
  margin: 0 auto;
  position: relative;
  padding: 0 20px;
}

.search-bar :deep(.ant-input-search) {
  --antd-wave-shadow-color: #8b4513;
}

.search-bar :deep(.ant-input) {
  height: 52px;
  border-radius: 8px;
  border: 1px solid #e0d8c8;
  padding: 0 16px;
  font-size: 16px;
  background: rgba(255, 255, 255, 0.8);
}

.search-bar :deep(.ant-input:hover) {
  border-color: #8b4513;
}

.search-bar :deep(.ant-btn-primary) {
  height: 52px;
  border-radius: 0 8px 8px 0;
  background: #8b4513;
  border-color: #8b4513;
}

/* 筛选区域 - 优化质感和层次 */
.filter-section {
  background: #fff;
  padding: 28px 40px;
  margin: 0 auto 20px;
  max-width: 1280px;
  border: 1px solid #e8e0d0;
  border-radius: 12px;
  transform: translateY(-30px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  box-shadow: 0 8px 24px rgba(139, 69, 19, 0.06);
}

.filter-tabs {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.filter-tabs :deep(.ant-btn) {
  padding: 8px 20px;
  border-radius: 6px;
  font-size: 15px;
  transition: all 0.3s ease;
}

.filter-tabs :deep(.ant-btn-primary) {
  background: #8b4513; /* 使用传统棕色 */
  border-color: #8b4513;
  box-shadow: 0 4px 8px rgba(139, 69, 19, 0.15);
}

.filter-tabs :deep(.ant-btn-primary:hover) {
  background: #a0522d;
  border-color: #a0522d;
  transform: translateY(-2px);
}

.filter-tabs :deep(.ant-btn-default) {
  color: #666;
  border-color: #e0d8c8;
}

.filter-tabs :deep(.ant-btn-default:hover) {
  border-color: #8b4513;
  color: #8b4513;
}

.filter-controls {
  display: flex;
  gap: 16px;
  align-items: center;
}

.filter-controls :deep(.ant-select-selector) {
  border-radius: 6px;
  border-color: #e0d8c8;
}

.filter-controls :deep(.ant-select-selector:hover) {
  border-color: #8b4513;
}

/* 作品展示区 - 优化画轴式布局和间距 */
.heritage-grid {
  padding: 20px 0 60px;
  max-width: 1280px;
  margin: 0 auto;
  position: relative;
}

/* 优化画轴装饰 - 更精致的线条 */
.heritage-grid::before,
.heritage-grid::after {
  content: '';
  position: absolute;
  top: 40px;
  bottom: 40px;
  width: 6px;
  background: linear-gradient(to bottom, 
    transparent 0%, 
    #c18a6b 5%, 
    #8b4513 20%,
    #8b4513 80%,
    #c18a6b 95%, 
    transparent 100%);
  border-radius: 3px;
  box-shadow: 0 0 8px rgba(139, 69, 19, 0.1);
}

.heritage-grid::before {
  left: 20px;
}

.heritage-grid::after {
  right: 20px;
}

/* 加载状态 - 优化布局和间距 */
.loading-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px 28px;
  padding: 20px 60px;
}

.skeleton-card {
  background: white;
  border: 1px solid #e8e0d0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.04);
}

/* 固定布局：每行4个卡片 - 优化间距和响应式 */
.grid-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px 28px;
  padding: 20px 60px;
}

/* 卡片悬停效果 - 增强交互体验 */
.grid-container :deep(.heritage-item-card) {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 12px;
  overflow: hidden;
}

.grid-container :deep(.heritage-item-card:hover) {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(139, 69, 19, 0.12);
}

/* 空状态 - 优化视觉效果 */
.empty-state {
  text-align: center;
  padding: 120px 40px;
  color: #999;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 16px;
  margin: 0 60px;
}

.empty-state i {
  font-size: 72px;
  margin-bottom: 24px;
  color: #c1b8a8;
  transition: all 0.3s ease;
}

.empty-state:hover i {
  transform: scale(1.1);
  color: #8b4513;
}

.empty-state p {
  font-size: 20px;
  margin-bottom: 24px;
  color: #666;
}

.empty-state :deep(.ant-btn) {
  background: #8b4513;
  border-color: #8b4513;
  border-radius: 8px;
  padding: 10px 24px;
  font-size: 16px;
}

/* 分页区域 - 优化画轴收尾和样式 */
.pagination-section {
  display: flex;
  justify-content: center;
  padding: 40px 20px 80px;
  position: relative;
  max-width: 1280px;
  margin: 0 auto;
}

/* 优化画轴底部装饰 */
.pagination-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 180px;
  height: 6px;
  background: linear-gradient(90deg, transparent, #8b4513, transparent);
  border-radius: 3px;
  box-shadow: 0 2px 8px rgba(139, 69, 19, 0.2);
}

.pagination-section :deep(.ant-pagination) {
  padding: 20px 40px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(139, 69, 19, 0.08);
}

.pagination-section :deep(.ant-pagination-item) {
  border-radius: 6px;
  margin: 0 4px;
}

.pagination-section :deep(.ant-pagination-item-active) {
  border-color: #8b4513;
  background: #8b4513;
  box-shadow: 0 2px 8px rgba(139, 69, 19, 0.3);
}

.pagination-section :deep(.ant-pagination-item-active a) {
  color: #fff;
}

.pagination-section :deep(.ant-pagination-item:hover) {
  border-color: #8b4513;
  transform: translateY(-2px);
}

.pagination-section :deep(.ant-pagination-item:hover a) {
  color: #8b4513;
}

.pagination-section :deep(.ant-pagination-prev:hover),
.pagination-section :deep(.ant-pagination-next:hover) {
  color: #8b4513;
  border-color: #e0d8c8;
}

/* 响应式设计 - 优化各尺寸下的布局 */
@media (max-width: 1400px) {
  .grid-container, .loading-container {
    grid-template-columns: repeat(4, 1fr);
    gap: 32px 24px;
    padding: 20px 40px;
  }
  
  .filter-section {
    max-width: 1200px;
    padding: 24px 32px;
  }
}

@media (max-width: 1200px) {
  .grid-container, .loading-container {
    grid-template-columns: repeat(3, 1fr);
    gap: 32px 24px;
    padding: 20px 40px;
  }
  
  .heritage-grid::before,
  .heritage-grid::after {
    width: 4px;
  }
  
  .empty-state {
    margin: 0 40px;
  }
}

@media (max-width: 900px) {
  .grid-container, .loading-container {
    grid-template-columns: repeat(2, 1fr);
    gap: 28px 20px;
    padding: 20px 30px;
  }
  
  .filter-section {
    padding: 20px 24px;
  }
  
  .filter-tabs {
    gap: 12px;
  }
  
  .filter-tabs :deep(.ant-btn) {
    padding: 6px 16px;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .filter-section {
    flex-direction: column;
    align-items: stretch;
    padding: 20px 20px;
    transform: translateY(-20px);
    margin: 0 20px 20px;
  }
  
  .filter-tabs {
    justify-content: flex-start;
    overflow-x: auto;
    padding-bottom: 8px;
  }
  
  .filter-controls {
    justify-content: center;
  }
  
  .heritage-grid {
    padding: 20px 0 40px;
  }
  
  /* 优化移动端画轴装饰 */
  .heritage-grid::before,
  .heritage-grid::after {
    width: 3px;
    top: 20px;
    bottom: 20px;
    left: 10px;
    right: 10px;
  }
  
  .grid-container, .loading-container {
    padding: 10px 20px;
    gap: 24px 16px;
  }
  
  .empty-state {
    padding: 80px 20px;
    margin: 0 20px;
  }
  
  .empty-state i {
    font-size: 60px;
  }
  
  .empty-state p {
    font-size: 18px;
  }
  
  .pagination-section {
    padding: 20px 20px 60px;
  }
  
  .pagination-section::before {
    width: 120px;
    height: 4px;
  }
  
  .pagination-section :deep(.ant-pagination) {
    padding: 16px 20px;
  }
}

@media (max-width: 600px) {
  .grid-container, .loading-container {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px 12px;
  }
}

@media (max-width: 480px) {
  .grid-container, .loading-container {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .filter-tabs :deep(.ant-btn) {
    font-size: 13px;
    padding: 4px 12px;
    height: auto;
  }
  
  .search-bar {
    padding: 0 10px;
  }
  
  .search-bar :deep(.ant-input) {
    height: 48px;
    font-size: 15px;
  }
  
  .search-bar :deep(.ant-btn-primary) {
    height: 48px;
  }
  
  .pagination-section :deep(.ant-pagination) {
    padding: 12px 16px;
  }
  
  .pagination-section :deep(.ant-pagination-item) {
    margin: 0 2px;
    min-width: 32px;
    height: 32px;
    line-height: 32px;
  }
}

/* 全局动画优化 */
:deep(.ant-select-dropdown),
:deep(.ant-pagination-options-size-changer) {
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(139, 69, 19, 0.1);
}

:deep(.ant-select-item-option-active) {
  background-color: rgba(139, 69, 19, 0.1);
}

:deep(.ant-select-item-option-selected) {
  background-color: rgba(139, 69, 19, 0.2);
  color: #8b4513;
}

/* ========== 新增：浮动飞入动画样式 ========== */
.float-in-card {
  animation: floatIn 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
  opacity: 0;
  transform: translateY(50px) scale(0.95);
}

/* 为不同索引的卡片设置不同的延迟，形成错落有致的动画效果 */
.delay-0 { animation-delay: 0.05s; }
.delay-1 { animation-delay: 0.1s; }
.delay-2 { animation-delay: 0.15s; }
.delay-3 { animation-delay: 0.2s; }
.delay-4 { animation-delay: 0.25s; }
.delay-5 { animation-delay: 0.3s; }
.delay-6 { animation-delay: 0.35s; }
.delay-7 { animation-delay: 0.4s; }
.delay-8 { animation-delay: 0.45s; }
.delay-9 { animation-delay: 0.5s; }
.delay-10 { animation-delay: 0.55s; }
.delay-11 { animation-delay: 0.6s; }

/* 浮动飞入动画关键帧 */
@keyframes floatIn {
  0% {
    opacity: 0;
    transform: translateY(50px) scale(0.95);
  }
  70% {
    transform: translateY(-10px) scale(1.02);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
</style>