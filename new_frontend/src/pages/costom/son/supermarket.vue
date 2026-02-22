<template>
  <div class="goods-container">
    <el-container>
      <!-- 头部搜索区域 -->
      <el-header class="header-section">
        <div class="search-container">
          <el-input v-model="searchKeyword" placeholder="请输入商品名称" class="search-input" clearable
            @keyup.enter="handleSearch" @clear="handleSearch">
            <template #prefix>
              <el-icon>
                <Search />
              </el-icon>
            </template>
          </el-input>

          <!-- 标签选择器 -->
          <el-select v-model="selectedTags" multiple filterable clearable placeholder="选择标签进行筛选" class="tag-select"
            @change="handleTagChange" @clear="handleSearch">
            <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag" />
          </el-select>

          <!-- 标签操作符选择 -->
          <el-select v-model="operator" placeholder="匹配方式" class="operator-select" @change="handleSearch">
            <el-option label="包含任意标签（OR）" value="OR" />
            <el-option label="包含所有标签（AND）" value="AND" />
          </el-select>

          <el-button type="primary" @click="handleSearch" class="search-btn">
            搜索
          </el-button>
          <el-button @click="resetSearch" class="reset-btn">
            重置
          </el-button>
        </div>
      </el-header>

      <!-- 主体内容区域 -->
      <el-main class="main-section">
        <!-- 快速标签筛选 -->
        <div class="quick-tags-section" v-if="availableTags.length > 0">
          <div class="section-title">快速筛选</div>
          <div class="tags-container">
            <el-tag v-for="tag in availableTags" :key="tag" :type="selectedTags.includes(tag) ? 'primary' : 'info'"
              class="quick-tag" effect="plain" @click="toggleTag(tag)">
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <!-- 已选标签展示 -->
        <div class="selected-tags-section" v-if="selectedTags.length > 0">
          <div class="section-title">已选标签</div>
          <div class="selected-tags">
            <el-tag v-for="tag in selectedTags" :key="tag" closable type="primary" @close="removeTag(tag)"
              class="selected-tag">
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <!-- 商品展示部分 -->
        <div class="goods-list">
          <!-- 分页控件 -->
          <div class="pagination-wrapper" v-if="total > 0">
            <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 30, 50]" layout="total, sizes, prev, pager, next, jumper" :total="total"
              @size-change="handleSizeChange" @current-change="handleCurrentChange" />
          </div>

          <el-row :gutter="20">
            <el-col v-for="goods in filteredGoods" :key="goods.id" :xs="24" :sm="12" :md="8" :lg="6" :xl="4"
              class="goods-col">
              <div class="goods-card" @click="goToGoodsDetail(goods.id)">
                <div class="goods-image">
                  <el-image :src="goods.image_url || goods.imageUrl" fit="cover"
                    :alt="goods.goods_name || goods.goodsName" class="image">
                    <template #error>
                      <div class="image-error">
                        <el-icon>
                          <Picture />
                        </el-icon>
                        <span>图片加载失败</span>
                      </div>
                    </template>
                  </el-image>
                </div>
                <div class="goods-info">
                  <h3 class="goods-name">{{ goods.goods_name || goods.goodsName }}</h3>

                  <!-- 商品信息 -->
                  <div class="goods-meta">
                    <div class="meta-item" v-if="goods.goodsPrice">
                      <span class="meta-label">价格:</span>
                      <span class="meta-value">¥{{ formatPrice(goods.goodsPrice) }}</span>
                    </div>
                    <div class="meta-item" v-if="goods.goodsAttribute">
                      <span class="meta-label">属性:</span>
                      <span class="meta-value">{{ goods.goodsAttribute }}</span>
                    </div>
                    <!-- <div class="meta-item" v-if="goods.stockQuantity !== undefined">
                      <span class="meta-label">库存:</span>
                      <span class="meta-value">{{ goods.stockQuantity }}</span>
                    </div>
                    <div class="meta-item" v-if="goods.goodsStatus">
                      <span class="meta-label">状态:</span>
                      <el-tag 
                        :type="goods.goodsStatus === '上架' ? 'success' : 'info'"
                        size="small"
                        effect="light"
                      >
                        {{ goods.goodsStatus }}
                      </el-tag>
                    </div> -->
                  </div>

                  <!-- 商品标签展示 -->
                  <div class="goods-tags" v-if="goods.tags && goods.tags.length > 0">
                    <el-tag v-for="tag in goods.tags.slice(0, 3)" :key="tag" size="small" type="info" class="goods-tag"
                      @click.stop="addTagFromGoods(tag)">
                      {{ tag }}
                    </el-tag>
                    <el-tag v-if="goods.tags.length > 3" size="small" type="info" class="goods-tag">
                      +{{ goods.tags.length - 3 }}
                    </el-tag>
                  </div>

                  <!-- 商品备注 -->
                  <div class="goods-remark" v-if="goods.remark">
                    <span class="remark-text">{{ goods.remark }}</span>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>

          <!-- 空状态 -->
          <div v-if="filteredGoods.length === 0" class="empty-state">
            <el-empty :description="emptyDescription" />
          </div>

          <!-- 分页控件 -->
          <div class="pagination-wrapper" v-if="total > 0">
            <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 30, 50]" layout="total, sizes, prev, pager, next, jumper" :total="total"
              @size-change="handleSizeChange" @current-change="handleCurrentChange" />
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { getGoodsList, getGoodsByTags, getAllTags } from '@/api/goods'
import { Search, Picture } from '@element-plus/icons-vue'

export default {
  name: 'GoodsList',
  components: {
    Search,
    Picture
  },
  data() {
    return {
      searchKeyword: '',
      selectedTags: [],
      availableTags: [], // 所有可用标签
      operator: 'OR', // 标签匹配操作符
      goodsList: [],
      filteredGoods: [],
      pagination: {
        pageNum: 1,
        pageSize: 10
      },
      total: 0,
      loading: false
    }
  },
  computed: {
    emptyDescription() {
      if (this.selectedTags.length > 0 || this.searchKeyword) {
        return '未找到符合条件的商品'
      }
      return '暂无商品数据'
    }
  },
  async mounted() {
    await this.fetchAllTags()
    await this.fetchGoods()
  },
  methods: {
    // 格式化价格
    formatPrice(price) {
      if (!price && price !== 0) return '0.00'
      return parseFloat(price).toFixed(2)
    },

    // 获取所有可用标签
    async fetchAllTags() {
      try {
        const response = await getAllTags()
        if (response.code === 200) {
          this.availableTags = response.data || []
        }
      } catch (error) {
        console.error('获取标签失败:', error)
        // 如果标签接口不存在，可以设置一些默认标签
        this.availableTags = ['闲置', '自营', '包邮', '全新', '转卖', '电子产品', '书籍', '服装', '家居']
      }
    },

    // 获取商品列表
    async fetchGoods() {
      this.loading = true
      try {
        let response

        // 如果有选中标签，使用标签查询接口
        if (this.selectedTags.length > 0) {
          // 根据您的API，getGoodsByTags需要GET请求，参数在query中
          response = await getGoodsByTags(
            this.selectedTags,
            this.operator,
            this.pagination.pageNum,
            this.pagination.pageSize
          )

          if (response.code === 200) {
            // 假设返回数据结构 { code: 200, data: { rows: [...], total: 100 } }
            if (response.data && response.data.rows) {
              this.filteredGoods = response.data.rows
              this.total = response.data.total || 0
            } else if (Array.isArray(response.data)) {
              this.filteredGoods = response.data
              this.total = response.data.length
            } else {
              this.filteredGoods = response.data || []
              this.total = this.filteredGoods.length
            }
          } else {
            this.$message.error(response.msg || '标签查询失败')
          }
        } else {
          // 否则获取所有商品，带分页和关键词筛选
          const params = {
            pageNum: this.pagination.pageNum,
            pageSize: this.pagination.pageSize,
            filterForm: {}
          }

          // 如果有搜索关键词
          if (this.searchKeyword) {
            params.filterForm.goodsName = this.searchKeyword
          }

          response = await getGoodsList(params)

          if (response.code === 200) {
            if (response.data && response.data.rows) {
              this.goodsList = response.data.rows
              this.total = response.data.total || 0
            } else if (Array.isArray(response.data)) {
              this.goodsList = response.data
              this.total = response.data.length
            } else {
              this.goodsList = response.data || []
              this.total = this.goodsList.length
            }

            // 应用本地过滤（如果有其他过滤条件）
            this.filteredGoods = this.applyKeywordFilter(this.goodsList)
          } else {
            this.$message.error(response.msg || '获取商品列表失败')
          }
        }
      } catch (error) {
        console.error('获取商品列表失败:', error)
        this.$message.error('获取商品列表失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },

    // 应用关键词过滤（本地过滤）
    applyKeywordFilter(list) {
      if (!this.searchKeyword || this.selectedTags.length > 0) {
        // 如果已经通过API筛选或有标签筛选，返回原始列表
        return list
      }
      const keyword = this.searchKeyword.toLowerCase()
      return list.filter(goods => {
        const goodsName = goods.goods_name || goods.goodsName || ''
        return goodsName.toLowerCase().includes(keyword)
      })
    },

    // 搜索处理
    async handleSearch() {
      this.pagination.pageNum = 1 // 重置到第一页
      await this.fetchGoods()
    },

    // 标签变化处理
    handleTagChange() {
      this.handleSearch()
    },

    // 切换标签（快速标签点击）
    toggleTag(tag) {
      const index = this.selectedTags.indexOf(tag)
      if (index > -1) {
        this.selectedTags.splice(index, 1)
      } else {
        this.selectedTags.push(tag)
      }
      this.handleSearch()
    },

    // 移除标签
    removeTag(tag) {
      const index = this.selectedTags.indexOf(tag)
      if (index > -1) {
        this.selectedTags.splice(index, 1)
        this.handleSearch()
      }
    },

    // 从商品标签添加筛选
    addTagFromGoods(tag) {
      if (!this.selectedTags.includes(tag)) {
        this.selectedTags.push(tag)
        this.handleSearch()
      }
    },

    // 重置搜索
    resetSearch() {
      this.searchKeyword = ''
      this.selectedTags = []
      this.operator = 'OR'
      this.pagination.pageNum = 1
      this.fetchGoods()
    },

    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.pageSize = size
      this.pagination.pageNum = 1 // 重置到第一页
      this.fetchGoods()
    },

    // 当前页改变
    handleCurrentChange(page) {
      this.pagination.pageNum = page
      this.fetchGoods()
    },

    // 查看商品详情
    goToGoodsDetail(goodsId) {
      this.$router.push({
        path: `/costom/goodsdetail/${goodsId}`
      })      // 重新加载页面
      this.goodsId = goodsId
      this.loadGoodsDetail()
      this.loadRelatedGoods()
    }
  }
}
</script>

<style scoped>
.goods-container {
  padding: 0 40px;
  max-width: 1400px;
  margin: 0 auto;
}

.header-section {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
  border-bottom: 1px solid #eaeaea;
}

.search-container {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  width: 100%;
  max-width: 1200px;
}

.search-input {
  flex: 1;
  min-width: 200px;
}

.tag-select {
  flex: 2;
  min-width: 300px;
}

.operator-select {
  width: 180px;
}

.main-section {
  padding: 20px 0;
}

.quick-tags-section,
.selected-tags-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.section-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
  font-weight: 500;
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s ease;
}

.quick-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.selected-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.selected-tag {
  cursor: default;
}

.goods-list {
  min-height: 400px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin: 20px 0;
}

.goods-col {
  margin-bottom: 20px;
}

.goods-card {
  border: 1px solid #eaeaea;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.goods-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.goods-image {
  height: 180px;
  overflow: hidden;
}

.image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  font-size: 14px;
}

.goods-info {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.goods-name {
  margin: 0 0 10px 0;
  font-size: 16px;
  line-height: 1.4;
  height: 44px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.goods-meta {
  margin-bottom: 10px;
}

.meta-item {
  display: flex;
  align-items: center;
  margin-bottom: 5px;
  font-size: 12px;
}

.meta-label {
  color: #666;
  margin-right: 5px;
  min-width: 40px;
}

.meta-value {
  color: #333;
  font-weight: 500;
}

.goods-tags {
  margin-bottom: 10px;
}

.goods-tag {
  margin-right: 5px;
  margin-bottom: 5px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.goods-tag:hover {
  background-color: #409eff;
  color: white;
}

.goods-remark {
  margin-top: auto;
  margin-bottom: 10px;
}

.remark-text {
  font-size: 14px;
  color: #888;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 300px;
}

@media (max-width: 768px) {
  .goods-container {
    padding: 0 15px;
  }

  .search-container {
    flex-direction: column;
  }

  .search-input,
  .tag-select,
  .operator-select {
    width: 100%;
    min-width: auto;
  }

  .goods-image {
    height: 150px;
  }
}
</style>