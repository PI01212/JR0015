<template>
  <div class="goods-detail-container">
    <!-- 返回按钮 -->
    <div class="back-button">
      <el-button type="text" @click="goBack">
        <el-icon>
          <ArrowLeft />
        </el-icon>
        返回商品列表
      </el-button>
    </div>

    <!-- Header区域 - 商家信息 -->
    <el-card shadow="never" class="header-section">
      <div class="seller-header">
        <div class="seller-profile">
          <el-avatar :size="70" :src="goodsDetail.avatar" class="seller-avatar">
            {{ goodsDetail.costomName ? goodsDetail.costomName.charAt(0) : '商' }}
          </el-avatar>
          <div class="seller-info">
            <div class="seller-name">{{ goodsDetail.costomName || '优质商家' }}</div>
            <div class="seller-tags">
              <el-tag type="success" size="small" class="seller-tag">
                <el-icon><Star /></el-icon>
                信誉商家
              </el-tag>
              <el-tag type="warning" size="small" class="seller-tag">
                <el-icon><Medal /></el-icon>
                金牌卖家
              </el-tag>
              <el-tag type="info" size="small" class="seller-tag">
                <el-icon><Clock /></el-icon>
                在线客服
              </el-tag>
            </div>
            <div class="seller-stats">
              <div class="stat-item">
                <span class="stat-value">99%</span>
                <span class="stat-label">好评率</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-value">1000+</span>
                <span class="stat-label">成交订单</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-value">48h</span>
                <span class="stat-label">发货时效</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-value">3年</span>
                <span class="stat-label">开店时长</span>
              </div>
            </div>
          </div>
        </div>
        <div class="seller-action">
          <el-button type="primary" size="large" @click="contactSeller">
            <el-icon><ChatDotRound /></el-icon>
            联系卖家
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- Main区域 - 商品信息 -->
    <el-row :gutter="30" class="main-section">
      <!-- 左侧 - 商品图片和状态（减小到40%） -->
      <el-col :span="10">
        <el-card shadow="never" class="goods-image-card">
          <!-- 商品图片 -->
          <div class="goods-image-wrapper">
            <el-image 
              :src="goodsDetail.imageUrl" 
              fit="contain" 
              class="main-product-image"
              :preview-src-list="[]"
              @click="showImageDialog(goodsDetail.imageUrl)"
            >
              <template #error>
                <div class="image-error">
                  <el-icon size="50"><Picture /></el-icon>
                  <span>图片加载失败</span>
                </div>
              </template>
            </el-image>
            
            <!-- 图片状态栏 -->
            <div class="image-status-bar">
              <div class="hot-sale-tag">
                <el-tag type="danger" size="medium" class="hot-tag">
                  热销爆款
                </el-tag>
                <el-tag type="warning" size="medium" v-if="goodsDetail.stockQuantity < 10" class="stock-tag">
                  仅剩{{ goodsDetail.stockQuantity }}件
                </el-tag>
              </div>
              
              <div class="goods-status">
                <el-tag :type="getStatusType(goodsDetail.goodsStatus)" size="medium" class="status-tag">
                  {{ goodsDetail.goodsStatus || '在售中' }}
                </el-tag>
              </div>
            </div>

            <!-- 销售信息 -->
            <div class="sale-info-card">
              <div class="sale-stats-grid">
                <div class="sale-stat-item">
                  <span class="stat-icon">🔥</span>
                  <div class="stat-details">
                    <span class="stat-value">{{ getRandomSaleCount() }}</span>
                    <span class="stat-label">月销量</span>
                  </div>
                </div>
                <div class="sale-stat-item">
                  <span class="stat-icon">👁️</span>
                  <div class="stat-details">
                    <span class="stat-value">{{ getRandomVisitCount() }}</span>
                    <span class="stat-label">浏览量</span>
                  </div>
                </div>
                <div class="sale-stat-item">
                  <span class="stat-icon">❤️</span>
                  <div class="stat-details">
                    <span class="stat-value">{{ getRandomFavoriteCount() }}</span>
                    <span class="stat-label">收藏量</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 商品快捷信息卡片 -->
        <el-card shadow="never" class="quick-info-card">
          <div class="quick-info">
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <span class="info-text">发货地：{{ getRandomLocation() }}</span>
            </div>
            <div class="info-item">
              <el-icon><Van /></el-icon>
              <span class="info-text">快递：{{ getRandomExpress() }}</span>
            </div>
            <div class="info-item">
              <el-icon><Clock /></el-icon>
              <span class="info-text">发货：24小时内</span>
            </div>
            <div class="info-item">
              <el-icon><Money /></el-icon>
              <span class="info-text">运费：免运费</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧 - 商品详情信息（增加到60%） -->
      <el-col :span="14">
        <el-card shadow="never" class="goods-info-card">
          <!-- 商品标题 -->
          <div class="goods-title-section">
            <h1 class="goods-title">{{ goodsDetail.goodsName }}</h1>
            <div class="goods-subtitle">
              <span class="goods-id">商品ID: {{ goodsDetail.id }}</span>
              <div class="goods-tags">
                <el-tag type="success" size="small" class="title-tag">
                  <el-icon><Check /></el-icon>
                  正品保证
                </el-tag>
                <el-tag type="warning" size="small" class="title-tag">
                  <el-icon><Medal /></el-icon>
                  质量认证
                </el-tag>
                <el-tag type="info" size="small" class="title-tag">
                  <el-icon><TrendCharts /></el-icon>
                  热卖推荐
                </el-tag>
              </div>
            </div>
          </div>

          <!-- 价格区域 -->
          <div class="price-section">
            <div class="price-display">
              <div class="current-price">
                <span class="price-label">售价</span>
                <div class="price-main">
                  <span class="price-symbol">¥</span>
                  <span class="price-value">{{ formatPrice(goodsDetail.goodsPrice) }}</span>
                </div>
              </div>
              <div class="price-details">
                <div class="price-compare" v-if="hasDiscount">
                  <span class="original-price">原价：¥{{ getOriginalPrice() }}</span>
                  <span class="discount-rate">立省{{ getDiscountRate() }}%</span>
                  <span class="saved-money">节省 ¥{{ getSavedMoney() }}</span>
                </div>
                <div class="price-tax">
                  <span class="tax-text">价格已含税</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 库存和规格 -->
          <div class="spec-section">
            <div class="section-header">
              <h3>库存规格</h3>
              <div class="stock-indicator">
                <span class="indicator-label">库存状态：</span>
                <span class="indicator-value" :class="getStockClass()">
                  {{ getStockStatus() }}
                </span>
              </div>
            </div>
            
            <div class="stock-progress-section">
              <div class="stock-header">
                <span class="stock-label">库存紧张度</span>
                <span class="stock-quantity">剩余 {{ goodsDetail.stockQuantity || 0 }} 件</span>
              </div>
              <el-progress 
                :percentage="getStockPercentage()" 
                :color="getStockColor()"
                :stroke-width="12"
                class="stock-progress"
              />
              <div class="stock-tips">
                <span class="tip-item">
                  <el-icon><Warning /></el-icon>
                  库存紧张，建议尽快下单
                </span>
              </div>
            </div>
          </div>

          <!-- 商品属性详情 -->
          <div class="attribute-details-section">
            <div class="section-header">
              <h3>商品属性</h3>
            </div>
            <div class="attributes-grid">
              <div class="attribute-row">
                <span class="attribute-name">商品属性</span>
                <span class="attribute-value">{{ goodsDetail.goodsAttribute || '通用属性' }}</span>
              </div>
              <div class="attribute-row" v-if="goodsDetail.categoryId">
                <span class="attribute-name">商品分类</span>
                <span class="attribute-value">{{ getCategoryName(goodsDetail.categoryId) }}</span>
              </div>
              <div class="attribute-row">
                <span class="attribute-name">商品状态</span>
                <span class="attribute-value">{{ goodsDetail.goodsStatus || '在售中' }}</span>
              </div>
              <div class="attribute-row">
                <span class="attribute-name">上架时间</span>
                <span class="attribute-value">{{ getFormattedTime() }}</span>
              </div>
            </div>
          </div>

          <!-- 商品标签云 -->
          <div class="tags-cloud-section" v-if="goodsDetail.tags && goodsDetail.tags.length > 0">
            <div class="section-header">
              <h3>商品标签</h3>
            </div>
            <div class="tags-cloud">
              <el-tag 
                v-for="tag in goodsDetail.tags" 
                :key="tag" 
                :type="getRandomTagType()"
                size="medium" 
                class="cloud-tag"
                :effect="Math.random() > 0.7 ? 'dark' : 'light'"
              >
                {{ tag }}
              </el-tag>
              <el-tag type="info" size="medium" class="cloud-tag" effect="plain">
                + {{ goodsDetail.tags.length }} 个标签
              </el-tag>
            </div>
          </div>

          <!-- 商品详细描述 -->
          <div class="detailed-description-section">
            <div class="section-header">
              <h3>商品详情</h3>
            </div>
            <div class="description-content">
              <div class="description-header">
                <span class="description-title">商品描述</span>
                <span class="description-length">共 {{ getDescriptionLength() }} 字</span>
              </div>
              <div class="description-body">
                <pre>{{ goodsDetail.remark || '此商品暂无详细描述，但品质优良，值得信赖。商品采用优质材料制作，工艺精湛，品质保证。' }}</pre>
              </div>
              <div class="description-features">
                <div class="feature-item">
                  <el-icon><Check /></el-icon>
                  <span>正品保证，假一赔十</span>
                </div>
                <div class="feature-item">
                  <el-icon><Check /></el-icon>
                  <span>七天无理由退货</span>
                </div>
                <div class="feature-item">
                  <el-icon><Check /></el-icon>
                  <span>全国联保服务</span>
                </div>
                <div class="feature-item">
                  <el-icon><Check /></el-icon>
                  <span>官方授权销售</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 操作按钮区域 -->
          <div class="action-section">
            <div class="action-buttons">
              <el-button 
                type="danger" 
                size="large" 
                class="order-btn"
                @click="openOrderDrawer"
                :loading="orderLoading"
                :disabled="goodsDetail.stockQuantity <= 0"
              >
                <el-icon><ShoppingCart /></el-icon>
                {{ goodsDetail.stockQuantity > 0 ? '立即下单' : '已售罄' }}
              </el-button>
              <el-button 
                type="primary" 
                size="large" 
                class="favorite-btn"
                @click="handleFavorite"
              >
                <el-icon><Star /></el-icon>
                加入收藏
              </el-button>
              <el-button 
                type="info" 
                size="large" 
                class="share-btn"
                @click="handleShare"
              >
                <el-icon><Share /></el-icon>
                分享商品
              </el-button>
            </div>
            
            <!-- 购买数量选择 -->
            <div class="quantity-section">
              <span class="quantity-label">购买数量：</span>
              <el-input-number 
                v-model="quantity" 
                :min="1" 
                :max="goodsDetail.stockQuantity" 
                controls-position="right"
                size="large"
                class="quantity-input"
                :disabled="goodsDetail.stockQuantity <= 0"
              />
              <span class="quantity-hint">(最多可购买 {{ goodsDetail.stockQuantity }} 件)</span>
            </div>

            <!-- 管理员操作 -->
            <div class="admin-actions" v-if="hasEditPermission">
              <el-divider>管理员操作</el-divider>
              <el-button-group>
                <el-button type="primary" size="default" @click="handleEdit">
                  <el-icon><Edit /></el-icon>
                  编辑商品
                </el-button>
                <el-button type="warning" size="default" @click="handleUpdateStock">
                  <el-icon><Box /></el-icon>
                  更新库存
                </el-button>
                <el-button type="danger" size="default" @click="handleDelete" v-if="hasDeletePermission">
                  <el-icon><Delete /></el-icon>
                  删除商品
                </el-button>
              </el-button-group>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 相关商品推荐 -->
    <el-card shadow="never" class="related-goods-section" v-if="relatedGoods.length > 0">
      <template #header>
        <div class="section-header">
          <el-icon><Goods /></el-icon>
          <span>大家都在买</span>
          <span class="section-subtitle">同类型热销商品推荐</span>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col 
          v-for="goods in relatedGoods" 
          :key="goods.id" 
          :xs="12" 
          :sm="8" 
          :md="6" 
          class="related-goods-col"
        >
          <div class="related-goods-item" @click="goToRelatedGoods(goods.id)">
            <div class="goods-image-container">
              <el-image :src="goods.imageUrl" fit="cover" class="related-image">
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
                <div class="hot-badge">
                  热销
                </div>
              </el-image>
            </div>
            <div class="related-info">
              <div class="related-title" :title="goods.goodsName">{{ goods.goodsName }}</div>
              <div class="related-price">¥{{ formatPrice(goods.goodsPrice) }}</div>
              <div class="related-stats">
                <span class="stat-item">月销 {{ getRandomSaleCount() }}</span>
                <span class="stat-item">好评 {{ Math.floor(Math.random() * 30) + 70 }}%</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 下单抽屉 -->
    <el-drawer
      v-model="orderDrawerVisible"
      title="填写订单信息"
      size="40%"
      :before-close="handleDrawerClose"
    >
      <div class="order-drawer-container">
        <!-- 商品信息汇总 -->
        <div class="order-summary">
          <div class="order-goods-info">
            <el-image 
              :src="goodsDetail.imageUrl" 
              fit="cover" 
              class="order-goods-image"
            >
              <template #error>
                <div class="image-error-small">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="order-goods-details">
              <h4 class="order-goods-name">{{ goodsDetail.goodsName }}</h4>
              <div class="order-price-info">
                <span class="order-price-label">单价：</span>
                <span class="order-price">¥{{ formatPrice(goodsDetail.goodsPrice) }}</span>
              </div>
              <div class="order-quantity-info">
                <span class="order-quantity-label">数量：</span>
                <span class="order-quantity">{{ quantity }} 件</span>
              </div>
            </div>
          </div>
          <div class="order-total-section">
            <span class="total-label">总金额：</span>
            <span class="total-price">¥{{ formatPrice(goodsDetail.goodsPrice * quantity) }}</span>
          </div>
        </div>

        <!-- 订单表单 -->
        <el-form 
          ref="orderFormRef"
          :model="orderForm" 
          :rules="orderFormRules" 
          label-width="100px"
          class="order-form"
        >
          <el-form-item label="收货地址" prop="shippingAddress">
            <el-input 
              v-model="orderForm.shippingAddress" 
              placeholder="请输入详细收货地址"
              type="textarea"
              :rows="2"
            />
          </el-form-item>
          
          <el-form-item label="联系电话" prop="contactPhone">
            <el-input 
              v-model="orderForm.contactPhone" 
              placeholder="请输入联系电话"
            />
          </el-form-item>
          
          <el-form-item label="收货人" prop="recipientName">
            <el-input 
              v-model="orderForm.recipientName" 
              placeholder="请输入收货人姓名"
            />
          </el-form-item>
          
          <el-form-item label="支付方式" prop="paymentMethod">
            <el-select 
              v-model="orderForm.paymentMethod" 
              placeholder="请选择支付方式"
              style="width: 100%"
            >
              <el-option label="在线支付" value="ONLINE" />
              <el-option label="货到付款" value="COD" />
              <el-option label="银行转账" value="BANK_TRANSFER" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="订单备注" prop="orderRemark">
            <el-input 
              v-model="orderForm.orderRemark" 
              placeholder="请输入订单备注（选填）"
              type="textarea"
              :rows="3"
            />
          </el-form-item>
          
          <el-form-item label="总金额" prop="totalAmount">
            <el-input 
              v-model="orderForm.totalAmount" 
              readonly
              class="readonly-input"
            >
              <template #prefix>¥</template>
            </el-input>
          </el-form-item>
        </el-form>

        <!-- 操作按钮 -->
        <div class="order-actions">
          <el-button @click="orderDrawerVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="submitOrder"
            :loading="orderLoading"
          >
            确认下单
          </el-button>
        </div>
      </div>
    </el-drawer>

    <!-- 编辑商品对话框 -->
    <el-dialog title="编辑商品" v-model="editDialog" width="600px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="editForm.goodsName" placeholder="请输入商品名称"></el-input>
        </el-form-item>
        <el-form-item label="商品价格" prop="goodsPrice">
          <el-input-number v-model="editForm.goodsPrice" :min="0" :precision="2" controls-position="right"
            style="width: 100%">
            <template #prefix>¥</template>
          </el-input-number>
        </el-form-item>
        <el-form-item label="商品属性" prop="goodsAttribute">
          <el-select v-model="editForm.goodsAttribute" placeholder="请选择商品属性" style="width: 100%">
            <el-option label="人工服务" value="人工服务"></el-option>
            <el-option label="在售商品" value="在售商品"></el-option>
            <el-option label="促销商品" value="促销商品"></el-option>
            <el-option label="热销商品" value="热销商品"></el-option>
            <el-option label="新品上市" value="新品上市"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品标签">
          <el-select v-model="editForm.tags" multiple filterable allow-create placeholder="选择或输入标签" style="width: 100%">
            <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品状态" prop="goodsStatus">
          <el-radio-group v-model="editForm.goodsStatus">
            <el-radio label="上架">上架</el-radio>
            <el-radio label="下架">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="库存数量" prop="stockQuantity">
          <el-input-number v-model="editForm.stockQuantity" :min="0" controls-position="right"
            style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="商品描述" prop="remark">
          <el-input v-model="editForm.remark" type="textarea" :rows="3" placeholder="请输入商品描述"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="editLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="imageDialogVisible" :title="goodsDetail.goodsName" width="80%" top="5vh">
      <el-image :src="currentImage" fit="contain" style="width: 100%; height: 70vh;"></el-image>
    </el-dialog>
  </div>
</template>

<script>
import { useRoute, useRouter } from 'vue-router'
import { getGoodsDetail, updateGoods, deleteGoods, getGoodsByTags, getAllTags } from '@/api/goods'
import { useAuthStore } from '@/utils/auth'
import { addOrder } from '@/api/order'
import { 
  ArrowLeft,
  Star,
  ChatDotRound,
  Medal,
  Clock,
  Picture,
  Location,
  Van,
  Money,
  Check,
  TrendCharts,
  Warning,
  ShoppingCart,
  Edit,
  Delete,
  Box,
  Share,
  Goods
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'GoodsDetail',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const authStore = useAuthStore()

    return {
      route,
      router,
      authStore
    }
  },
  data() {
    // 手机号验证规则
    const validatePhone = (rule, value, callback) => {
      if (!value) {
        return callback(new Error('请输入联系电话'))
      }
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(value)) {
        return callback(new Error('请输入正确的手机号'))
      }
      callback()
    }

    return {
      goodsId: null,
      goodsDetail: {
        addDrawn: false,
        id: null,
        goodsName: '',
        goodsPrice: 0,
        goodsAttribute: '',
        goodsStatus: '',
        categoryId: null,
        stockQuantity: 0,
        imageUrl: '',
        remark: '',
        costomId: null,
        costomName: '',
        avatar: '',
        tags: []
      },
      relatedGoods: [],
      availableTags: [],
      editDialog: false,
      editLoading: false,
      imageDialogVisible: false,
      currentImage: '',
      quantity: 1,
      
      // 订单相关数据
      orderDrawerVisible: false,
      orderLoading: false,
      orderForm: {
        customId: null,
        goodsId: null,
        totalAmount: 0,
        paymentMethod: '',
        shippingAddress: '',
        contactPhone: '',
        recipientName: '',
        orderRemark: ''
      },
      orderFormRules: {
        shippingAddress: [
          { required: true, message: '请输入收货地址', trigger: 'blur' }
        ],
        contactPhone: [
          { required: true, validator: validatePhone, trigger: 'blur' }
        ],
        recipientName: [
          { required: true, message: '请输入收货人姓名', trigger: 'blur' }
        ],
        paymentMethod: [
          { required: true, message: '请选择支付方式', trigger: 'change' }
        ]
      },
      
      editForm: {
        id: '',
        goodsName: '',
        goodsPrice: 0,
        goodsAttribute: '',
        goodsStatus: '上架',
        stockQuantity: 0,
        remark: '',
        tags: []
      },
      editRules: {
        goodsName: [
          { required: true, message: '请输入商品名称', trigger: 'blur' }
        ],
        goodsPrice: [
          { required: true, message: '请输入商品价格', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value < 0) {
                callback(new Error('价格不能为负数'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ],
        stockQuantity: [
          {
            validator: (rule, value, callback) => {
              if (value < 0) {
                callback(new Error('库存不能为负数'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ]
      }
    }
  },
  computed: {
    hasEditPermission() {
      const userRole = this.authStore.userRole
      return userRole === 'admin' || userRole === 'seller'
    },
    hasDeletePermission() {
      const userRole = this.authStore.userRole
      return userRole === 'admin'
    },
    hasDiscount() {
      return Math.random() > 0.5
    },
    // 获取当前用户ID
    currentUserId() {
      return this.authStore.userInfo?.id
    }
  },
  watch: {
    // 监听数量变化，更新总金额
    quantity(newVal) {
      if (this.goodsDetail.goodsPrice) {
        this.orderForm.totalAmount = parseFloat(this.goodsDetail.goodsPrice) * newVal
      }
    },
    // 监听商品详情变化，更新总金额
    goodsDetail: {
      deep: true,
      handler(newVal) {
        if (newVal.goodsPrice) {
          this.orderForm.totalAmount = parseFloat(newVal.goodsPrice) * this.quantity
        }
      }
    }
  },
  created() {
    const path = this.$route.path
    const match = path.match(/goodsdetail\/(\d+)/)
    
    if (match && match[1]) {
      this.goodsId = match[1]
      this.loadGoodsDetail()
      this.loadRelatedGoods()
      this.loadAllTags()
    } else {
      const queryId = this.$route.query.id
      if (queryId) {
        this.goodsId = queryId
        this.loadGoodsDetail()
        this.loadRelatedGoods()
        this.loadAllTags()
      } else {
        ElMessage.error('商品ID不存在')
        this.goBack()
      }
    }
  },
  methods: {
    // 加载商品详情
    async loadGoodsDetail() {
      try {
        const response = await getGoodsDetail(this.goodsId)
        if (response.code === 200) {
          this.goodsDetail = response.data
          this.editForm = {
            id: this.goodsDetail.id,
            goodsName: this.goodsDetail.goodsName || '',
            goodsPrice: this.goodsDetail.goodsPrice || 0,
            goodsAttribute: this.goodsDetail.goodsAttribute || '',
            goodsStatus: this.goodsDetail.goodsStatus || '上架',
            stockQuantity: this.goodsDetail.stockQuantity || 0,
            remark: this.goodsDetail.remark || '',
            tags: this.goodsDetail.tags || []
          }
          // 初始化订单总金额
          this.orderForm.totalAmount = parseFloat(this.goodsDetail.goodsPrice || 0) * this.quantity
        } else {
          ElMessage.error(response.msg || '加载商品详情失败')
        }
      } catch (error) {
        console.error('加载商品详情失败:', error)
        ElMessage.error('加载商品详情失败')
      }
    },

    // 加载相关商品
    async loadRelatedGoods() {
      try {
        // 根据标签获取相关商品
        if (this.goodsDetail.tags && this.goodsDetail.tags.length > 0) {
          const response = await getGoodsByTags(
            this.goodsDetail.tags.slice(0, 3),
            'OR',
            1,
            4
          )
          if (response.code === 200) {
            // 过滤掉当前商品
            this.relatedGoods = (response.data?.rows || response.data?.list || response.data || [])
              .filter(goods => goods.id !== this.goodsId)
              .slice(0, 4)
          }
        }
      } catch (error) {
        console.error('加载相关商品失败:', error)
      }
    },

    // 加载所有标签
    async loadAllTags() {
      try {
        const response = await getAllTags()
        if (response.code === 200) {
          this.availableTags = response.data || []
        }
      } catch (error) {
        console.error('加载标签失败:', error)
      }
    },

    // 打开订单抽屉
    openOrderDrawer() {
      // 检查用户是否登录
      if (!this.currentUserId) {
        ElMessage.warning('请先登录')
        this.router.push('/login')
        return
      }
      
      // 检查库存
      if (this.goodsDetail.stockQuantity <= 0) {
        ElMessage.warning('商品已售罄')
        return
      }
      
      // 初始化订单表单
      this.orderForm = {
        customId: this.currentUserId,
        goodsId: this.goodsId,
        totalAmount: parseFloat(this.goodsDetail.goodsPrice) * this.quantity,
        paymentMethod: '',
        shippingAddress: '',
        contactPhone: '',
        recipientName: '',
        orderRemark: ''
      }
      
      // 如果用户信息中有默认收货信息，可以在这里填充
      const userInfo = this.authStore.userInfo
      if (userInfo && userInfo.phone) {
        this.orderForm.contactPhone = userInfo.phone
      }
      if (userInfo && userInfo.address) {
        this.orderForm.shippingAddress = userInfo.address
      }
      if (userInfo && userInfo.name) {
        this.orderForm.recipientName = userInfo.name
      }
      
      this.orderDrawerVisible = true
    },

    // 处理抽屉关闭
    handleDrawerClose(done) {
      ElMessageBox.confirm('确定要关闭订单填写吗？未保存的信息将会丢失', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        done()
      }).catch(() => {})
    },

    // 提交订单
    async submitOrder() {
      try {
        // 验证表单
        await this.$refs.orderFormRef.validate()
        
        this.orderLoading = true
        
        // 构建订单数据
        const orderData = {
          customId: this.orderForm.customId,
          goodsId: this.orderForm.goodsId,
          totalAmount: this.orderForm.totalAmount,
          paymentMethod: this.orderForm.paymentMethod,
          shippingAddress: this.orderForm.shippingAddress,
          contactPhone: this.orderForm.contactPhone,
          recipientName: this.orderForm.recipientName,
          orderRemark: this.orderForm.orderRemark
        }
        
        // 调用添加订单API
        const response = await addOrder(orderData)
        
        if (response.code === 200) {
          ElMessage.success('下单成功！')
          
          // 关闭抽屉
          this.orderDrawerVisible = false
          
          // 刷新商品详情，更新库存
          this.loadGoodsDetail()
          
          // 跳转到订单页面
          setTimeout(() => {
            this.router.push('/costom/supermarket')
          }, 1500)
        } else {
          ElMessage.error(response.msg || '下单失败')
        }
      } catch (error) {
        console.error('下单失败:', error)
        if (error.message) {
          ElMessage.error(error.message)
        }
      } finally {
        this.orderLoading = false
      }
    },

    // 返回上一页
    goBack() {
      this.router.go(-1)
    },

    // 显示图片对话框
    showImageDialog(imageUrl) {
      this.currentImage = imageUrl
      this.imageDialogVisible = true
    },

    // 跳转到相关商品详情
    goToRelatedGoods(goodsId) {
      this.router.push(`/costom/goodsdetail/${goodsId}`)
    },

    // 立即下单（已改为打开抽屉）
    handleOrder() {
      this.openOrderDrawer()
    },

    // 加入收藏
    handleFavorite() {
      ElMessage.success('已加入收藏夹')
    },

    // 分享商品
    handleShare() {
      ElMessage.info('分享功能即将开放')
    },

    // 联系卖家
    contactSeller() {
      ElMessage.info('联系卖家功能即将开放')
    },

    // 更新库存
    handleUpdateStock() {
      ElMessage.info('更新库存功能开发中')
    },

    // 编辑商品
    handleEdit() {
      this.editDialog = true
    },

    // 提交编辑
    async submitEdit() {
      try {
        await this.$refs.editFormRef.validate()
        this.editLoading = true

        const response = await updateGoods(this.editForm)
        if (response.code === 200) {
          ElMessage.success('商品更新成功')
          this.editDialog = false
          this.loadGoodsDetail()
        } else {
          ElMessage.error(response.msg || '更新失败')
        }
      } catch (error) {
        console.error('更新商品失败:', error)
        if (error.message) {
          ElMessage.error(error.message)
        }
      } finally {
        this.editLoading = false
      }
    },

    // 删除商品
    handleDelete() {
      ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await deleteGoods(this.goodsId)
          if (response.code === 200) {
            ElMessage.success('商品删除成功')
            this.goBack()
          } else {
            ElMessage.error(response.msg || '删除失败')
          }
        } catch (error) {
          console.error('删除商品失败:', error)
          ElMessage.error('删除失败')
        }
      }).catch(() => { })
    },

    // 辅助方法
    getStatusType(status) {
      const statusMap = {
        '上架': 'success',
        '下架': 'info',
        '售罄': 'danger',
        '促销': 'warning'
      }
      return statusMap[status] || 'success'
    },

    getCategoryName(categoryId) {
      const categories = {
        1: '电子产品',
        2: '家居用品',
        3: '服装鞋帽',
        4: '食品饮料',
        5: '美妆护肤',
        6: '图书音像',
        7: '运动户外',
        8: '数码家电'
      }
      return categories[categoryId] || '其他分类'
    },

    formatPrice(price) {
      if (!price && price !== 0) return '0.00'
      return parseFloat(price).toFixed(2)
    },

    getOriginalPrice() {
      const original = this.goodsDetail.goodsPrice * 1.2
      return original.toFixed(2)
    },

    getSavedMoney() {
      const original = this.goodsDetail.goodsPrice * 1.2
      const saved = original - this.goodsDetail.goodsPrice
      return saved.toFixed(2)
    },

    getDiscountRate() {
      return Math.floor(Math.random() * 30) + 10
    },

    getStockPercentage() {
      const stock = this.goodsDetail.stockQuantity || 0
      const maxStock = 100
      return Math.min((stock / maxStock) * 100, 100)
    },

    getStockColor() {
      const percentage = this.getStockPercentage()
      if (percentage > 50) return '#67C23A'
      if (percentage > 20) return '#E6A23C'
      return '#F56C6C'
    },

    getStockClass() {
      const percentage = this.getStockPercentage()
      if (percentage > 50) return 'stock-abundant'
      if (percentage > 20) return 'stock-normal'
      return 'stock-low'
    },

    getStockStatus() {
      const percentage = this.getStockPercentage()
      if (percentage > 50) return '库存充足'
      if (percentage > 20) return '库存一般'
      return '库存紧张'
    },

    getRandomSaleCount() {
      return Math.floor(Math.random() * 900) + 100
    },

    getRandomVisitCount() {
      return Math.floor(Math.random() * 5000) + 1000
    },

    getRandomWantCount() {
      return Math.floor(Math.random() * 200) + 50
    },

    getRandomFavoriteCount() {
      return Math.floor(Math.random() * 500) + 100
    },

    getRandomLocation() {
      const locations = ['广东广州', '浙江杭州', '江苏苏州', '北京', '上海', '深圳', '天津']
      return locations[Math.floor(Math.random() * locations.length)]
    },

    getRandomExpress() {
      const expresses = ['顺丰快递', '京东物流', '申通快递', '中通快递', '圆通速递', '邮政EMS']
      return expresses[Math.floor(Math.random() * expresses.length)]
    },

    getRandomShipping() {
      const options = ['包邮', '¥8.00', '¥12.00', '¥15.00']
      return options[Math.floor(Math.random() * options.length)]
    },

    getRandomTagType() {
      const types = ['', 'success', 'info', 'warning', 'danger']
      return types[Math.floor(Math.random() * types.length)]
    },

    getFormattedTime() {
      const now = new Date()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      return `${now.getFullYear()}-${month}-${day}`
    },

    getDescriptionLength() {
      return this.goodsDetail.remark ? this.goodsDetail.remark.length : 0
    },

    isHotProduct(goods) {
      return Math.random() > 0.7
    }
  }
}
</script>

<style lang="scss" scoped>
.goods-detail-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  background: #f8f9fa;
  min-height: 100vh;

  .back-button {
    margin-bottom: 20px;

    .el-button {
      font-size: 16px;
      color: #409eff;
      padding: 8px 0;
      font-weight: 500;

      &:hover {
        color: #66b1ff;
        transform: translateX(-4px);
        transition: all 0.3s ease;
      }
    }
  }

  .header-section {
    margin-bottom: 30px;
    border-radius: 12px;
    border: 1px solid #e4e7ed;
    background: white;

    .seller-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px;

      .seller-profile {
        display: flex;
        align-items: center;
        gap: 20px;

        .seller-avatar {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
          font-weight: bold;
          font-size: 24px;
          border: 3px solid white;
          box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
        }

        .seller-info {
          flex: 1;
          
          .seller-name {
            font-size: 22px;
            font-weight: 700;
            color: #303133;
            margin-bottom: 8px;
          }

          .seller-tags {
            display: flex;
            gap: 8px;
            margin-bottom: 12px;

            .seller-tag {
              font-size: 12px;
              border-radius: 15px;
              padding: 4px 10px;
            }
          }

          .seller-stats {
            display: flex;
            align-items: center;
            gap: 20px;

            .stat-item {
              text-align: center;

              .stat-value {
                display: block;
                font-size: 18px;
                font-weight: 700;
                color: #f56c6c;
                margin-bottom: 4px;
              }

              .stat-label {
                font-size: 12px;
                color: #909399;
              }
            }

            .stat-divider {
              width: 1px;
              height: 30px;
              background: #e4e7ed;
            }
          }
        }
      }

      .seller-action {
        .el-button {
          background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
          border: none;
          padding: 10px 20px;
          font-weight: 500;
        }
      }
    }
  }

  .main-section {
    .goods-image-card {
      border-radius: 12px;
      border: 1px solid #e4e7ed;
      margin-bottom: 20px;

      .goods-image-wrapper {
        .main-product-image {
          width: 100%;
          height: 300px; // 减小图片高度
          border-radius: 8px;
          cursor: zoom-in;
          transition: transform 0.3s ease;

          &:hover {
            transform: scale(1.02);
          }
        }

        .image-status-bar {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-top: 15px;
          padding: 0 10px;

          .hot-sale-tag {
            display: flex;
            gap: 8px;

            .hot-tag, .stock-tag {
              font-weight: bold;
              border-radius: 20px;
              padding: 6px 12px;
              font-size: 13px;
            }

            .hot-tag {
              background: #ff6b6b;
              color: white;
              border: none;
            }

            .stock-tag {
              background: #e6a23c;
              color: white;
              animation: pulse 2s infinite;
            }
          }

          .goods-status {
            .status-tag {
              font-size: 13px;
              font-weight: 600;
              padding: 6px 15px;
              border-radius: 20px;
            }
          }
        }

        .image-error {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          height: 300px;
          background: #f5f7fa;
          color: #c0c4cc;

          .el-icon {
            margin-bottom: 10px;
          }
        }

        .sale-info-card {
          margin-top: 15px;
          padding: 15px;
          background: #f9fafc;
          border-radius: 8px;

          .sale-stats-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 15px;

            .sale-stat-item {
              display: flex;
              align-items: center;
              gap: 10px;

              .stat-icon {
                font-size: 20px;
              }

              .stat-details {
                display: flex;
                flex-direction: column;

                .stat-value {
                  font-size: 16px;
                  font-weight: 700;
                  color: #303133;
                }

                .stat-label {
                  font-size: 12px;
                  color: #909399;
                }
              }
            }
          }
        }
      }
    }

    .quick-info-card {
      border-radius: 12px;
      border: 1px solid #e4e7ed;
      margin-bottom: 20px;

      .quick-info {
        .info-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 10px 15px;
          border-bottom: 1px solid #f0f0f0;

          &:last-child {
            border-bottom: none;
          }

          .el-icon {
            color: #409eff;
            font-size: 16px;
          }

          .info-text {
            font-size: 14px;
            color: #606266;
          }
        }
      }
    }

    .goods-info-card {
      border-radius: 12px;
      border: 1px solid #e4e7ed;
      padding: 25px;

      .goods-title-section {
        margin-bottom: 25px;
        padding-bottom: 20px;
        border-bottom: 1px solid #e4e7ed;

        .goods-title {
          font-size: 24px;
          font-weight: 800;
          color: #303133;
          margin: 0 0 15px 0;
          line-height: 1.4;
        }

        .goods-subtitle {
          display: flex;
          justify-content: space-between;
          align-items: center;

          .goods-id {
            font-size: 14px;
            color: #909399;
          }

          .goods-tags {
            display: flex;
            gap: 8px;

            .title-tag {
              border-radius: 12px;
              font-size: 12px;
              padding: 4px 10px;
            }
          }
        }
      }

      .price-section {
        margin-bottom: 25px;

        .price-display {
          .current-price {
            display: flex;
            align-items: center;
            gap: 20px;
            margin-bottom: 15px;

            .price-label {
              font-size: 16px;
              color: #606266;
              font-weight: 500;
            }

            .price-main {
              display: flex;
              align-items: baseline;

              .price-symbol {
                font-size: 24px;
                font-weight: 700;
                color: #f56c6c;
              }

              .price-value {
                font-size: 36px;
                font-weight: 800;
                color: #f56c6c;
                margin-left: 4px;
              }
            }
          }

          .price-details {
            .price-compare {
              display: flex;
              align-items: center;
              gap: 15px;
              margin-bottom: 10px;

              .original-price {
                font-size: 16px;
                color: #909399;
                text-decoration: line-through;
              }

              .discount-rate {
                font-size: 14px;
                color: #ff6b6b;
                background: white;
                padding: 4px 10px;
                border-radius: 12px;
                font-weight: 600;
                border: 1px solid #ff6b6b;
              }

              .saved-money {
                font-size: 14px;
                color: #67c23a;
                font-weight: 600;
              }
            }

            .price-tax {
              .tax-text {
                font-size: 14px;
                color: #909399;
                font-style: italic;
              }
            }
          }
        }
      }

      .spec-section {
        margin-bottom: 25px;
        padding: 20px;
        background: #f9fafc;
        border-radius: 10px;

        .section-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 15px;

          h3 {
            margin: 0;
            font-size: 18px;
            color: #303133;
          }

          .stock-indicator {
            display: flex;
            align-items: center;
            gap: 8px;

            .indicator-label {
              font-size: 14px;
              color: #606266;
            }

            .indicator-value {
              font-size: 14px;
              font-weight: 600;

              &.stock-abundant {
                color: #67c23a;
              }

              &.stock-normal {
                color: #e6a23c;
              }

              &.stock-low {
                color: #f56c6c;
              }
            }
          }
        }

        .stock-progress-section {
          .stock-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;

            .stock-label {
              font-size: 14px;
              color: #606266;
            }

            .stock-quantity {
              font-size: 16px;
              color: #303133;
              font-weight: 700;
            }
          }

          .stock-progress {
            margin-bottom: 15px;
          }

          .stock-tips {
            .tip-item {
              display: flex;
              align-items: center;
              gap: 8px;
              font-size: 13px;
              color: #f56c6c;

              .el-icon {
                font-size: 16px;
              }
            }
          }
        }
      }

      .attribute-details-section {
        margin-bottom: 25px;
        padding: 20px;
        background: #f9fafc;
        border-radius: 10px;

        .section-header {
          margin-bottom: 20px;

          h3 {
            margin: 0;
            font-size: 18px;
            color: #303133;
          }
        }

        .attributes-grid {
          .attribute-row {
            display: flex;
            align-items: center;
            padding: 12px 0;
            border-bottom: 1px dashed #e4e7ed;

            &:last-child {
              border-bottom: none;
            }

            .attribute-name {
              width: 120px;
              color: #606266;
              font-size: 14px;
              font-weight: 500;
            }

            .attribute-value {
              flex: 1;
              font-size: 15px;
              color: #303133;
              font-weight: 500;
            }
          }
        }
      }

      .tags-cloud-section {
        margin-bottom: 25px;
        padding: 20px;
        background: #f9fafc;
        border-radius: 10px;

        .section-header {
          margin-bottom: 20px;

          h3 {
            margin: 0;
            font-size: 18px;
            color: #303133;
          }
        }

        .tags-cloud {
          display: flex;
          flex-wrap: wrap;
          gap: 10px;

          .cloud-tag {
            font-size: 13px;
            padding: 8px 14px;
            border-radius: 20px;
            transition: all 0.3s ease;

            &:hover {
              transform: translateY(-2px);
              box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
            }
          }
        }
      }

      .detailed-description-section {
        margin-bottom: 25px;
        padding: 20px;
        background: #f9fafc;
        border-radius: 10px;

        .section-header {
          margin-bottom: 20px;

          h3 {
            margin: 0;
            font-size: 18px;
            color: #303133;
          }
        }

        .description-content {
          .description-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 15px;
            padding-bottom: 10px;
            border-bottom: 1px solid #e4e7ed;

            .description-title {
              font-size: 16px;
              color: #303133;
              font-weight: 600;
            }

            .description-length {
              font-size: 14px;
              color: #909399;
            }
          }

          .description-body {
            margin-bottom: 20px;

            pre {
              margin: 0;
              font-size: 15px;
              line-height: 1.8;
              color: #606266;
              white-space: pre-wrap;
              font-family: inherit;
            }
          }

          .description-features {
            .feature-item {
              display: flex;
              align-items: center;
              gap: 8px;
              padding: 8px 0;
              color: #67c23a;

              .el-icon {
                font-size: 16px;
              }

              span {
                font-size: 14px;
              }
            }
          }
        }
      }

      .action-section {
        .action-buttons {
          display: flex;
          gap: 15px;
          margin-bottom: 20px;

          .order-btn, .favorite-btn, .share-btn {
            flex: 1;
            height: 50px;
            font-size: 16px;
            font-weight: 500;

            .el-icon {
              margin-right: 8px;
            }
          }

          .order-btn {
            background: #ff6b6b;
            border: none;
            color: white;

            &:hover {
              background: #ff5252;
            }

            &:disabled {
              background: #c0c4cc;
              cursor: not-allowed;
            }
          }

          .favorite-btn {
            background: white;
            border-color: #409eff;
            color: #409eff;

            &:hover {
              background: #ecf5ff;
            }
          }

          .share-btn {
            background: white;
            border-color: #67c23a;
            color: #67c23a;

            &:hover {
              background: #f0f9eb;
            }
          }
        }

        .quantity-section {
          display: flex;
          align-items: center;
          gap: 15px;
          margin-bottom: 25px;
          padding: 15px;
          background: #f9fafc;
          border-radius: 8px;

          .quantity-label {
            font-size: 15px;
            color: #606266;
            font-weight: 500;
          }

          .quantity-input {
            width: 120px;
          }

          .quantity-hint {
            font-size: 13px;
            color: #909399;
          }
        }

        .admin-actions {
          .el-button-group {
            width: 100%;
            display: flex;
            gap: 10px;

            .el-button {
              flex: 1;
            }
          }
        }
      }
    }
  }

  .related-goods-section {
    border-radius: 12px;
    border: 1px solid #e4e7ed;
    margin-top: 30px;

    .section-header {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 18px;
      font-weight: 600;
      color: #303133;

      .el-icon {
        color: #ff6b6b;
      }

      .section-subtitle {
        font-size: 14px;
        color: #909399;
        font-weight: normal;
      }
    }

    .related-goods-col {
      margin-bottom: 20px;
    }

    .related-goods-item {
      border: 1px solid #e4e7ed;
      border-radius: 10px;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
        border-color: #ff6b6b;
      }

      .goods-image-container {
        position: relative;
        height: 160px;

        .related-image {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .hot-badge {
          position: absolute;
          top: 10px;
          right: 10px;
          background: #ff6b6b;
          color: white;
          padding: 4px 10px;
          border-radius: 12px;
          font-size: 12px;
          font-weight: 600;
        }

        .image-error {
          display: flex;
          align-items: center;
          justify-content: center;
          height: 100%;
          background: #f5f7fa;
          color: #c0c4cc;

          .el-icon {
            font-size: 36px;
          }
        }
      }

      .related-info {
        padding: 15px;

        .related-title {
          font-size: 14px;
          color: #303133;
          margin-bottom: 8px;
          line-height: 1.4;
          height: 40px;
          overflow: hidden;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          font-weight: 500;
        }

        .related-price {
          font-size: 18px;
          color: #f56c6c;
          font-weight: 700;
          margin-bottom: 8px;
        }

        .related-stats {
          display: flex;
          gap: 15px;

          .stat-item {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
  }

  // 订单抽屉样式
  .order-drawer-container {
    padding: 20px;
    
    .order-summary {
      background: #f9fafc;
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 20px;
      
      .order-goods-info {
        display: flex;
        gap: 15px;
        margin-bottom: 15px;
        
        .order-goods-image {
          width: 80px;
          height: 80px;
          border-radius: 8px;
          overflow: hidden;
          
          .image-error-small {
            display: flex;
            align-items: center;
            justify-content: center;
            height: 100%;
            background: #f5f7fa;
            color: #c0c4cc;
          }
        }
        
        .order-goods-details {
          flex: 1;
          
          .order-goods-name {
            margin: 0 0 8px 0;
            font-size: 16px;
            color: #303133;
            line-height: 1.4;
          }
          
          .order-price-info,
          .order-quantity-info {
            font-size: 14px;
            color: #606266;
            margin-bottom: 4px;
            
            .order-price,
            .order-quantity {
              font-weight: 600;
              color: #f56c6c;
            }
          }
        }
      }
      
      .order-total-section {
        border-top: 1px solid #e4e7ed;
        padding-top: 15px;
        text-align: right;
        
        .total-label {
          font-size: 16px;
          color: #606266;
          margin-right: 10px;
        }
        
        .total-price {
          font-size: 24px;
          font-weight: 700;
          color: #f56c6c;
        }
      }
    }
    
    .order-form {
      .el-form-item {
        margin-bottom: 20px;
        
        :deep(.el-input__inner),
        :deep(.el-textarea__inner) {
          background: #f9fafc;
        }
        
        .readonly-input {
          :deep(.el-input__inner) {
            background: #f0f0f0;
            color: #606266;
            cursor: not-allowed;
          }
        }
      }
    }
    
    .order-actions {
      display: flex;
      justify-content: flex-end;
      gap: 15px;
      padding-top: 20px;
      border-top: 1px solid #e4e7ed;
    }
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

@media (max-width: 992px) {
  .goods-detail-container {
    .main-section {
      .el-col {
        width: 100%;
      }

      .goods-image-card {
        .goods-image-wrapper {
          .main-product-image {
            height: 250px;
          }
        }
      }
    }
    
    .el-drawer {
      width: 90% !important;
    }
  }
}
</style>