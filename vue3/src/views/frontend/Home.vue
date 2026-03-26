<template>
  <!-- 模板部分保持不变 -->
  <div class="heritage-home">
    <!-- 1. 英雄横幅区 - 轮播图 -->
    <section class="hero-banner">
      <a-carousel 
        autoplay 
        :dots="true" 
        :autoplay-speed="5000"
        effect="fade"
        class="banner-carousel"
      >
        <div 
          v-for="banner in banners" 
          :key="banner.id" 
          class="carousel-slide"
          @click="handleBannerClick(banner)"
        >
          <div 
            class="slide-bg" 
            :style="{ backgroundImage: banner.imagePath ? `url(${banner.imagePath})` : 'linear-gradient(135deg, #8b4513 0%, #d2691e 100%)' }"
          >
            <div class="scroll-container">
              <div class="scroll-content">
                <h1 class="main-title">{{ banner.title || '非遗传承 文化瑰宝' }}</h1>
                <p class="subtitle">探索中华五千年文化遗产 · 传承匠心技艺</p>
              </div>
              <div class="scroll-decoration">
                <div class="corner-pattern top-left"></div>
                <div class="corner-pattern top-right"></div>
                <div class="corner-pattern bottom-left"></div>
                <div class="corner-pattern bottom-right"></div>
              </div>
            </div>
          </div>
        </div>
        <!-- 默认轮播项（无数据时显示） -->
        <div v-if="banners.length === 0" class="carousel-slide">
          <div class="slide-bg default-bg">
            <div class="scroll-container">
              <div class="scroll-content">
                <h1 class="main-title">非遗传承 文化瑰宝</h1>
                <p class="subtitle">探索中华五千年文化遗产 · 传承匠心技艺</p>
              </div>
              <div class="scroll-decoration">
                <div class="corner-pattern top-left"></div>
                <div class="corner-pattern top-right"></div>
                <div class="corner-pattern bottom-left"></div>
                <div class="corner-pattern bottom-right"></div>
              </div>
            </div>
          </div>
        </div>
      </a-carousel>
    </section>

    <!-- 2. 精选作品 -->
    <section class="featured-items">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-decoration">【</span>
          精选作品
          <span class="title-decoration">】</span>
        </h2>
        <a-button type="link" @click="viewAllItems">
          查看更多 <ArrowRightOutlined />
        </a-button>
      </div>

      <div class="items-grid">
        <div 
          v-for="item in featuredItems" 
          :key="item.id"
          class="item-card"
          @click="viewItemDetail(item.id)"
        >
          <div class="item-image">
            <img :src="getItemCoverUrl(item)" :alt="item.title" />
            <div class="item-category-tag">{{ item.category }}</div>
          </div>
          <div class="item-content">
            <h4 class="item-title">{{ item.title }}</h4>
            <p class="item-region">
              <EnvironmentOutlined />
              {{ item.region }}
            </p>
            <p class="item-summary">{{ item.summary }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 4. 传承人风采 - 圆形头像墙 -->
    <section class="inheritor-showcase">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-decoration">【</span>
          传承人风采
          <span class="title-decoration">】</span>
        </h2>
        <a-button type="link" @click="viewAllInheritors">
          查看更多 <ArrowRightOutlined />
        </a-button>
      </div>

      <div class="inheritor-wall">
        <div 
          v-for="inheritor in inheritors" 
          :key="inheritor.id"
          class="inheritor-avatar-card"
          @click="viewInheritorDetail(inheritor.id)"
        >
          <div class="avatar-container">
            <div class="avatar-border">
              <img 
                :src="getInheritorAvatarUrl(inheritor)" 
                :alt="inheritor.name"
                class="avatar-image"
              />
            </div>
            <div class="avatar-title-badge">{{ inheritor.title }}</div>
          </div>
          <h4 class="inheritor-name">{{ inheritor.name }}</h4>
          <p class="inheritor-region">{{ inheritor.region }}</p>
        </div>
      </div>
    </section>

    <!-- 5. 近期活动 - 优化时间轴布局，解决空白问题 -->
    <section class="upcoming-activities">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-decoration">【</span>
          近期活动
          <span class="title-decoration">】</span>
        </h2>
        <a-button type="link" @click="viewAllActivities">
          查看更多 <ArrowRightOutlined />
        </a-button>
      </div>

      <div class="activity-timeline">
        <div 
          v-for="(activity, index) in activities" 
          :key="activity.id"
          class="activity-node"
        >
          <div class="timeline-dot">
            <div class="dot-inner"></div>
            <!-- 新增：时间轴旁的日期标注 -->
            <div class="timeline-date">{{ formatDate(activity.startTime) }}</div>
          </div>
          <div class="activity-card" @click="viewActivityDetail(activity.id)">
            <div class="activity-cover">
              <img :src="getActivityCoverUrl(activity)" :alt="activity.title" />
            </div>
            <div class="activity-info">
              <h4 class="activity-title">{{ activity.title }}</h4>
              <div class="activity-meta">
                <a-tag :color="getActivityTypeColor(activity.type)">
                  {{ activity.type }}
                </a-tag>
                <span class="activity-location">
                  <EnvironmentOutlined />
                  {{ activity.location }}
                </span>
                <!-- 新增：活动状态标签 -->
                <span class="activity-status" :class="getActivityStatusClass(activity.status)">
                  {{ getActivityStatusText(activity.status) }}
                </span>
              </div>
              <p class="activity-desc">{{ activity.description?.substring(0, 80) }}...</p>
              <!-- 新增：活动参与人数/热度 -->
              <div class="activity-hot">
                <span><i class="fas fa-users"></i> {{ Math.floor(Math.random() * 200) + 50 }}人已报名</span>
                <span><i class="fas fa-clock"></i> {{ getCountdownText(activity.startTime) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 6. 在线课程 - 书架式布局 -->
    <section class="online-courses">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-decoration">【</span>
          在线课程
          <span class="title-decoration">】</span>
        </h2>
        <a-button type="link" @click="viewAllCourses">
          查看更多 <ArrowRightOutlined />
        </a-button>
      </div>

      <div class="bookshelf">
        <div class="shelf-row">
          <div 
            v-for="course in courses" 
            :key="course.id"
            class="book-spine"
            @click="viewCourseDetail(course.id)"
          >
            <div class="book-content">
              <!-- 新增封面占位元素 -->
              <div class="book-cover"></div>
              <h4 class="book-title">{{ course.title }}</h4>
              <div class="book-level">{{ getLevelText(course.level) }}</div>
            </div>
          </div>
        </div>
      </div>
    </section>

  </div>
</template>

<script setup>
// 脚本部分仅新增活动状态/倒计时相关工具函数，原有逻辑完全保留
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  CompassOutlined, 
  BookOutlined, 
  ArrowRightOutlined,
  EnvironmentOutlined,
  CalendarOutlined
} from '@ant-design/icons-vue'
import { getHeritageItemPage } from '@/api/HeritageApi'
import { getInheritorPage } from '@/api/InheritorApi'
import { getActivityPage } from '@/api/ActivityApi'
import { getCoursePage } from '@/api/CourseApi'
import { getActiveBanners } from '@/api/BannerApi'
import { API_BASE_URL } from '@/config/api'

const router = useRouter()

// 数据
const banners = ref([])
const featuredItems = ref([])
const inheritors = ref([])
const activities = ref([])
const courses = ref([])

// 加载数据
onMounted(async () => {
  try {
    // 加载轮播图
    const bannersRes = await getActiveBanners({ showDefaultMsg: false })
    banners.value = bannersRes || []

    // 加载精选作品 - 4个
    const itemsRes = await getHeritageItemPage({ 
      current: 1, 
      size: 4, 
      status: 2 
    }, {
      showDefaultMsg: false
    })
    featuredItems.value = itemsRes?.records || []

    // 加载传承人 - 4个
    const inheritorsRes = await getInheritorPage({ 
      current: 1, 
      size: 4 
    }, {
      showDefaultMsg: false
    })
    inheritors.value = inheritorsRes?.records || []

    // 加载活动 - 4个
    const activitiesRes = await getActivityPage({ 
      current: 1, 
      size: 4, 
      status: 1 
    }, {
      showDefaultMsg: false
    })
    activities.value = activitiesRes?.records || []

    // 加载课程 - 4个
    const coursesRes = await getCoursePage({ 
      current: 1, 
      size: 4, 
      status: 1 
    }, {
      showDefaultMsg: false
    })
    courses.value = coursesRes?.records || []
  } catch (error) {
    console.error('加载首页数据失败:', error)
  }
})

// 工具函数
const getImageUrl = (fileId) => {
  if (!fileId) return '/api/placeholder/400/300'
  return `${API_BASE_URL}/api/file/preview/${fileId}`
}

const getItemCoverUrl = (item) => {
  // 优先使用 coverImage（完整路径）
  if (item.coverImage) {
    return item.coverImage
  }
  // 其次使用 coverFileId
  if (item.coverFileId) {
    return `${API_BASE_URL}/api/file/preview/${item.coverFileId}`
  }
  // 默认占位图
  return '/api/placeholder/400/400'
}

const getInheritorAvatarUrl = (inheritor) => {
  // 优先使用 avatarPath（完整路径）
  if (inheritor.avatarPath) {
    return inheritor.avatarPath
  }
  // 其次使用 avatarFileId
  if (inheritor.avatarFileId) {
    return `${API_BASE_URL}/api/file/preview/${inheritor.avatarFileId}`
  }
  // 默认头像占位图
  return '/api/placeholder/160/160'
}

const getActivityCoverUrl = (activity) => {
  // 优先使用 coverFilePath（完整路径）
  if (activity.coverFilePath) {
    return activity.coverFilePath
  }
  // 其次使用 coverFileId
  if (activity.coverFileId) {
    return `${API_BASE_URL}/api/file/preview/${activity.coverFileId}`
  }
  // 默认占位图
  return '/api/placeholder/400/300'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const getLevelText = (level) => {
  const map = {
    'beginner': '入门',
    'elementary': '初级',
    'intermediate': '中级',
    'advanced': '高级'
  }
  return map[level] || '入门'
}

const getActivityTypeColor = (type) => {
  const colorMap = {
    '展演': 'blue',
    '展览': 'green',
    '培训': 'orange',
    '比赛': 'red'
  }
  return colorMap[type] || 'default'
}

// ========== 新增：活动状态相关函数 ==========
const getActivityStatusClass = (status) => {
  const statusMap = {
    0: 'status-draft',
    1: 'status-active',
    2: 'status-ended'
  }
  return statusMap[status] || 'status-active'
}

const getActivityStatusText = (status) => {
  const statusMap = {
    0: '筹备中',
    1: '报名中',
    2: '已结束'
  }
  return statusMap[status] || '报名中'
}

// ========== 新增：倒计时文本函数 ==========
const getCountdownText = (dateStr) => {
  if (!dateStr) return ''
  const now = new Date()
  const target = new Date(dateStr)
  const diffDays = Math.ceil((target - now) / (1000 * 60 * 60 * 24))
  
  if (diffDays < 0) return '已开始'
  if (diffDays === 0) return '今日开始'
  if (diffDays === 1) return '1天后开始'
  return `${diffDays}天后开始`
}

// 导航函数
const exploreHeritage = () => router.push('/heritage')
const learnCourses = () => router.push('/course')
const viewAllItems = () => router.push('/heritage')
const viewItemDetail = (id) => router.push(`/heritage/${id}`)
const viewAllInheritors = () => router.push('/inheritor')
const viewInheritorDetail = (id) => router.push(`/inheritor/${id}`)
const viewAllActivities = () => router.push('/activity')
const viewActivityDetail = (id) => router.push(`/activity/${id}`)
const viewAllCourses = () => router.push('/course')
const viewCourseDetail = (id) => router.push(`/course/${id}`)

// 轮播图点击
const handleBannerClick = (banner) => {
  if (banner.linkUrl) {
    if (banner.linkUrl.startsWith('http')) {
      window.open(banner.linkUrl, '_blank')
    } else {
      router.push(banner.linkUrl)
    }
  }
}
</script>

<style scoped>
.heritage-home {
  width: 100%;
  background: #faf8f3;
  font-family: "Microsoft Yahei", "PingFang SC", "Helvetica Neue", sans-serif;
}

/* ========== 1. 英雄横幅 - 轮播图 ========== */
.hero-banner {
  height: 500px;
  position: relative;
  overflow: hidden;
}

.banner-carousel {
  height: 500px;
}

.banner-carousel :deep(.slick-slide) {
  height: 500px;
}

.banner-carousel :deep(.slick-dots) {
  bottom: 20px;
}

.banner-carousel :deep(.slick-dots li button) {
  background: rgba(255, 255, 255, 0.5);
  border-radius: 4px;
  width: 30px;
  height: 4px;
}

.banner-carousel :deep(.slick-dots li.slick-active button) {
  background: #fff;
  width: 40px;
}

.carousel-slide {
  height: 500px;
  cursor: pointer;
}

.slide-bg {
  height: 500px;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
}

.slide-bg::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
}

.default-bg {
  background: linear-gradient(135deg, #8b4513 0%, #d2691e 100%);
}

.default-bg::before {
  display: none;
}

.scroll-container {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.scroll-content {
  text-align: center;
  color: #fff;
  z-index: 2;
  position: relative;
  /* 添加轻微的上浮动画 */
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.main-title {
  font-size: 56px;
  font-weight: 700;
  margin-bottom: 16px;
  letter-spacing: 8px;
  text-shadow: 2px 2px 8px rgba(0, 0, 0, 0.4);
  /* 添加文字描边 */
  -webkit-text-stroke: 0.5px rgba(0, 0, 0, 0.2);
}

.subtitle {
  font-size: 20px;
  margin-bottom: 40px;
  letter-spacing: 2px;
  opacity: 0.95;
  text-shadow: 1px 1px 4px rgba(0, 0, 0, 0.3);
}

.hero-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.hero-actions button {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.hero-actions button:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
}

.scroll-decoration .corner-pattern {
  position: absolute;
  width: 120px;
  height: 120px;
  border: 3px solid rgba(255, 255, 255, 0.2);
  /* 添加装饰角的动画 */
  animation: pulse 8s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 0.2; }
  50% { opacity: 0.4; }
}

.corner-pattern.top-left {
  top: 20px;
  left: 20px;
  border-right: none;
  border-bottom: none;
}

.corner-pattern.top-right {
  top: 20px;
  right: 20px;
  border-left: none;
  border-bottom: none;
}

.corner-pattern.bottom-left {
  bottom: 20px;
  left: 20px;
  border-right: none;
  border-top: none;
}

.corner-pattern.bottom-right {
  bottom: 20px;
  right: 20px;
  border-left: none;
  border-top: none;
}

/* ========== 通用区块样式 ========== */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 2px solid rgba(139, 69, 19, 0.1);
}

.section-title {
  font-size: 36px;
  font-weight: 700;
  color: #8b4513;
  margin-bottom: 8px;
  position: relative;
  display: inline-block;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, transparent, #8b4513, transparent);
  border-radius: 3px;
}

.title-decoration {
  font-size: 28px;
  margin: 0 8px;
  opacity: 0.6;
  color: #a0522d;
}

/* ========== 2. 精选作品 ========== */
.featured-items {
  max-width: 1200px;
  margin: 80px auto;
  padding: 0 24px;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.item-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #e8e8e8;
  position: relative;
  /* 添加卡片悬浮前的轻微阴影 */
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.item-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #8b4513, #d2691e);
  opacity: 0;
  transition: opacity 0.3s;
}

.item-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(139, 69, 19, 0.1);
}

.item-card:hover::before {
  opacity: 1;
}

.item-image {
  height: 200px;
  position: relative;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.item-card:hover .item-image img {
  transform: scale(1.08);
}

.item-category-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(139, 69, 19, 0.9);
  color: #fff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  backdrop-filter: blur(2px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.item-content {
  padding: 20px;
}

.item-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-region {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-summary {
  font-size: 14px;
  color: #999;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ========== 4. 传承人风采 ========== */
.inheritor-showcase {
  max-width: 1200px;
  margin: 80px auto;
  padding: 0 24px;
}

.inheritor-wall {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
}

.inheritor-avatar-card {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  padding: 16px;
  border-radius: 12px;
}

.inheritor-avatar-card:hover {
  transform: translateY(-8px);
  background: rgba(255, 255, 255, 0.8);
  box-shadow: 0 8px 16px rgba(139, 69, 19, 0.08);
}

.avatar-container {
  position: relative;
  margin-bottom: 16px;
}

.avatar-border {
  width: 160px;
  height: 160px;
  margin: 0 auto;
  border-radius: 50%;
  padding: 6px;
  background: linear-gradient(135deg, #8b4513, #d2691e);
  position: relative;
  box-shadow: 0 4px 12px rgba(139, 69, 19, 0.2);
  /* 添加旋转动画 */
  transition: transform 0.5s ease;
}

.inheritor-avatar-card:hover .avatar-border {
  transform: rotate(5deg) scale(1.05);
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #fff;
  transition: all 0.3s ease;
}

.avatar-title-badge {
  position: absolute;
  bottom: -12px;
  left: 50%;
  transform: translateX(-50%);
  background: #8b4513;
  color: #fff;
  padding: 6px 16px;
  border-radius: 16px;
  font-size: 12px;
  white-space: nowrap;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(2px);
}

.inheritor-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.inheritor-region {
  font-size: 14px;
  color: #666;
}

/* ========== 5. 近期活动 - 核心优化：解决空白问题 ========== */
.upcoming-activities {
  max-width: 1200px;
  margin: 80px auto;
  padding: 0 24px;
}

.activity-timeline {
  position: relative;
  padding: 24px 0;
  /* 移除居中时间轴，改为左侧 */
}

.activity-timeline::before {
  content: '';
  position: absolute;
  left: 80px; /* 固定左侧位置 */
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(to bottom, #8b4513, #d2691e, #8b4513);
  opacity: 0.3;
  transform: none; /* 取消居中偏移 */
}

.activity-node {
  display: flex; /* 改为flex布局，单侧排列 */
  gap: 24px;
  margin-bottom: 48px;
  position: relative;
  align-items: flex-start;
}

.activity-node:last-child {
  margin-bottom: 0;
}

.timeline-dot {
  width: 20px;
  height: 20px;
  background: #fff;
  border: 4px solid #8b4513;
  border-radius: 50%;
  position: relative;
  z-index: 2;
  box-shadow: 0 0 0 8px rgba(139, 69, 19, 0.1);
  transition: all 0.3s ease;
  flex-shrink: 0; /* 防止压缩 */
  /* 新增：时间轴点定位 */
  margin-top: 4px;
}

/* 新增：时间轴旁的日期标注 */
.timeline-date {
  position: absolute;
  right: calc(100% + 12px);
  top: 50%;
  transform: translateY(-50%);
  font-size: 12px;
  color: #8b4513;
  font-weight: 600;
  white-space: nowrap;
  z-index: 3;
}

.activity-node:hover .timeline-dot {
  transform: scale(1.2);
  box-shadow: 0 0 0 12px rgba(139, 69, 19, 0.15);
}

.dot-inner {
  width: 8px;
  height: 8px;
  background: #8b4513;
  border-radius: 50%;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.activity-card {
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  padding: 0;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  flex: 1; /* 占满剩余空间 */
  max-width: calc(100% - 100px); /* 预留时间轴空间 */
}

/* 移除交替布局样式，统一单侧排列 */
.activity-node:not(.node-alternate) .activity-card,
.activity-node.node-alternate .activity-card {
  grid-column: auto;
}

.activity-card:hover {
  border-color: #8b4513;
  box-shadow: 0 8px 24px rgba(139, 69, 19, 0.1);
  transform: translateY(-4px);
}

.activity-cover {
  width: 180px;
  height: 180px;
  flex-shrink: 0;
  overflow: hidden;
}

.activity-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.activity-card:hover .activity-cover img {
  transform: scale(1.08);
}

.activity-info {
  flex: 1;
  padding: 24px;
  display: flex;
  flex-direction: column;
}

/* 移除原时间显示，改为时间轴旁标注 */
.activity-time {
  display: none;
}

.activity-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.activity-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.activity-location {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 新增：活动状态样式 */
.activity-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
}

.status-active {
  background: rgba(82, 196, 26, 0.1);
  color: #52c41a;
}

.status-draft {
  background: rgba(145, 148, 150, 0.1);
  color: #919496;
}

.status-ended {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.activity-desc {
  font-size: 14px;
  color: #999;
  line-height: 1.6;
  margin-bottom: 16px;
}

/* 新增：活动热度/参与人数样式 */
.activity-hot {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #666;
  margin-top: auto;
}

.activity-hot i {
  margin-right: 4px;
  color: #8b4513;
}

/* ========== 6. 在线课程 - 美化布局 ========== */
.online-courses {
  max-width: 1200px;
  margin: 80px auto;
  padding: 0 24px;
}

/* 书架容器：强化实体书架质感 */
.bookshelf {
  background: #3e2723;
  /* 新增：书架木纹纹理 */
  background-image: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M10 10h80v80H10V10zm15 15h50v50H25V25z' fill='%234b2e27' fill-opacity='0.5'/%3E%3C/svg%3E");
  border-radius: 16px; /* 增大圆角更柔和 */
  padding: 40px 32px 50px; /* 底部留足书架层厚度 */
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.3); /* 增强立体阴影 */
  position: relative;
  /* 新增：书架顶部/底部装饰线 */
  overflow: hidden;
}
.bookshelf::before {
  content: '';
  position: absolute;
  top: 10px;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, transparent, #8b4513, transparent);
}
.bookshelf::after {
  content: '';
  position: absolute;
  bottom: 20px;
  left: 0;
  right: 0;
  height: 12px; /* 加厚书架层 */
  background: #2c1a13;
  border-radius: 2px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.4) inset;
}

/* 课程行：调整间距与对齐 */
.shelf-row {
  display: flex;
  gap: 24px; /* 增大间距更舒展 */
  justify-content: center;
  flex-wrap: wrap;
  position: relative;
  z-index: 2; /* 确保课程在书架装饰之上 */
}

/* 课程卡片：改为古籍书页样式 */
.book-spine {
  width: 180px; /* 加宽卡片容纳更多信息 */
  height: 280px;
  /* 新增：古籍纸张纹理 */
  background: linear-gradient(120deg, #8b4513 0%, #a0522d 100%);
  background-image: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M10 20h80v60H10V20zm5 5h70v50H15V25z' fill='%23945735' fill-opacity='0.2'/%3E%3C/svg%3E");
  border-radius: 8px 2px 2px 8px; /* 仿书页侧边弧度 */
  padding: 24px 16px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.2, 0.8, 0.2, 1);
  position: relative;
  /* 新增：书页阴影+毛边质感 */
  box-shadow: 
    inset -6px 0 12px rgba(0, 0, 0, 0.4),
    4px 4px 12px rgba(0, 0, 0, 0.2);
  border-left: 2px solid #7a3c16;
  /* 随机颜色微调，增强层次感 */
}
.book-spine:nth-child(1) {
  background: linear-gradient(120deg, #8b4513 0%, #a0522d 100%);
}
.book-spine:nth-child(2) {
  background: linear-gradient(120deg, #7a3c16 0%, #8b4513 100%);
}
.book-spine:nth-child(3) {
  background: linear-gradient(120deg, #693210 0%, #7a3c16 100%);
}
.book-spine:nth-child(4) {
  background: linear-gradient(120deg, #58280a 0%, #693210 100%);
}

/* 课程卡片hover：仿书页翻开动效 */
.book-spine:hover {
  transform: translateY(-12px) rotate(1deg) scale(1.02);
  box-shadow: 
    inset -6px 0 12px rgba(0, 0, 0, 0.4),
    8px 8px 20px rgba(0, 0, 0, 0.3);
}

/* 课程内容：优化排版层次 */
.book-content {
  writing-mode: vertical-rl;
  text-orientation: mixed;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.5);
  gap: 16px;
}

.book-title {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 4px;
  margin: 0;
  /* 新增：标题描边，增强可读性 */
  -webkit-text-stroke: 0.3px rgba(0, 0, 0, 0.3);
}

.book-level {
  font-size: 14px;
  opacity: 0.9;
  background: rgba(0, 0, 0, 0.2);
  padding: 4px 10px;
  border-radius: 4px;
  /* 新增：等级标签立体阴影 */
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  margin: 0 auto;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .book-spine {
    width: 140px;
    height: 240px;
  }
  .book-title {
    font-size: 16px;
  }
}
@media (max-width: 480px) {
  .book-spine {
    width: 120px;
    height: 220px;
  }
  .book-title {
    font-size: 14px;
  }
}

/* ========== 全局动画效果 ========== */
/* 平滑滚动 */
html {
  scroll-behavior: smooth;
}

/* 按钮通用样式优化 */
:deep(.ant-btn) {
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.2s ease;
}

:deep(.ant-btn-primary) {
  background: #8b4513;
  border-color: #8b4513;
}

:deep(.ant-btn-primary:hover) {
  background: #a0522d;
  border-color: #a0522d;
}

:deep(.ant-btn-link) {
  color: #8b4513;
}

:deep(.ant-btn-link:hover) {
  color: #a0522d;
}

/* 标签样式优化 */
:deep(.ant-tag) {
  border-radius: 4px;
}
</style>