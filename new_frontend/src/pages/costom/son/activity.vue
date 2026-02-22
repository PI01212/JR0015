<template>
  <div class="activity-masonry">
    <!-- <h1 class="masonry-title">活动墙</h1> -->
    
    <div class="masonry-container" v-if="activityList.length > 0">
      <div 
        v-for="activity in activityList" 
        :key="activity.id" 
        class="masonry-item"
      >
        <div class="masonry-card">
          <div class="masonry-image" v-if="activity.imageUrl">
            <img :src="activity.imageUrl" :alt="activity.name">
          </div>
          <div class="masonry-content">
            <h3>{{ activity.name }}</h3>
            <p>{{ formatDescription(activity.description) }}</p>
            <div class="masonry-meta">
              <span class="date">{{ formatDate(activity.startTime) }}</span>
              <span class="status" :class="`status-${activity.status}`">
                {{ getStatusText(activity.status) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-else class="no-data">
      <div class="no-data-content">
        <i class="el-icon-files"></i>
        <p>暂无活动</p>
      </div>
    </div>
  </div>
</template>

<script>
import { getAllActivity } from '@/api/activity'

export default {
  name: 'ActivityMasonry',
  
  data() {
    return {
      activityList: [],
    }
  },

  created() {
    this.fetchActivityList()
  },

  methods: {
    async fetchActivityList() {
      try {
        const response = await getAllActivity()
        if (response.code === 200) {
          this.activityList = response.data || []
        }
      } catch (error) {
        console.error('获取活动列表失败:', error)
      }
    },
    
    formatDescription(desc) {
      if (!desc) return '暂无描述'
      return desc.length > 60 ? desc.substring(0, 60) + '...' : desc
    },
    
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleDateString('zh-CN')
    },
    
    getStatusText(status) {
      const map = { 0: '未开始', 1: '进行中', 2: '已结束', 3: '已取消' }
      return map[status] || '未知'
    }
  }
}
</script>

<style scoped>
.activity-masonry {
  padding: 20px;
  background: none;
  min-height: 100vh;
}

.masonry-title {
  color: rgb(0, 0, 0);
  text-align: center;
  margin-bottom: 30px;
  font-size: 2rem;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.2);
}

.masonry-container {
  columns: 4;
  column-gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.masonry-item {
  break-inside: avoid;
  margin-bottom: 20px;
}

.masonry-card {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  transition: all 0.3s ease;
}

.masonry-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0,0,0,0.15);
}

.masonry-image {
  height: 200px;
  overflow: hidden;
}

.masonry-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.masonry-card:hover .masonry-image img {
  transform: scale(1.05);
}

.masonry-content {
  padding: 20px;
}

.masonry-content h3 {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #333;
}

.masonry-content p {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 15px;
}

.masonry-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.masonry-meta .date {
  color: #999;
  font-size: 12px;
}

.masonry-meta .status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: white;
}

.status-0 { background: #909399; }
.status-1 { background: #67c23a; }
.status-2 { background: #e6a23c; }
.status-3 { background: #f56c6c; }

.no-data {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.no-data-content {
  text-align: center;
  color: white;
}

.no-data-content i {
  font-size: 60px;
  margin-bottom: 20px;
  opacity: 0.8;
}

.no-data-content p {
  font-size: 18px;
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .masonry-container {
    columns: 3;
  }
}

@media (max-width: 768px) {
  .masonry-container {
    columns: 2;
  }
}

@media (max-width: 480px) {
  .masonry-container {
    columns: 1;
  }
}
</style>