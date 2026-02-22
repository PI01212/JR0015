<template>
  <div class="product-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="名称" prop="goodsName">
          <el-input placeholder="请输入商品名称" v-model="formInline.filterForm.goodsName" clearable @clear="findByLike"
            class="search-input">
            <template #prefix>
              <i class="el-icon-search"></i>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item label="属性" prop="goodsAttribute">
          <el-select v-model="formInline.filterForm.goodsAttribute" placeholder="选择商品属性" clearable style="width: 150px"
            @change="findByLike">
            <el-option label="人工服务" value="人工服务"></el-option>
            <el-option label="在售商品" value="在售商品"></el-option>
            <el-option label="促销商品" value="促销商品"></el-option>
            <el-option label="热销商品" value="热销商品"></el-option>
            <el-option label="新品上市" value="新品上市"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="状态" prop="goodsStatus">
          <el-select v-model="formInline.filterForm.goodsStatus" placeholder="选择商品状态" clearable style="width: 150px"
            @change="findByLike">
            <el-option label="上架" value="上架"></el-option>
            <el-option label="下架" value="下架"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="标签筛选" prop="tags">
          <el-select v-model="formInline.filterForm.tags" multiple filterable clearable placeholder="选择标签筛选"
            style="width: 200px" @change="findByLike">
            <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="匹配方式">
          <el-radio-group v-model="formInline.filterForm.tagOperator" @change="findByLike" size="small">
            <el-radio label="OR">任一标签</el-radio>
            <el-radio label="AND">所有标签</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item class="search-buttons">
          <el-button type="primary" icon="el-icon-search" @click="findByLike" :loading="listLoading" class="search-btn">
            查询
          </el-button>
          <el-button type="primary" @click="addDrawer = true" icon="el-icon-plus">
            添加商品
          </el-button>
          <el-button type="success" @click="showTagManager" icon="el-icon-collection-tag">
            标签管理
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #409EFF;">
                <i class="el-icon-goods"></i>
              </div>
              <div class="stat-info">
                <div class="stat-title">商品总数</div>
                <div class="stat-value">{{ total }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #67C23A;">
                <i class="el-icon-sold-out"></i>
              </div>
              <div class="stat-info">
                <div class="stat-title">在售商品</div>
                <div class="stat-value">{{ onSaleCount }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #E6A23C;">
                <i class="el-icon-collection-tag"></i>
              </div>
              <div class="stat-info">
                <div class="stat-title">标签总数</div>
                <div class="stat-value">{{ availableTags.length }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background-color: #F56C6C;">
                <i class="el-icon-picture-outline"></i>
              </div>
              <div class="stat-info">
                <div class="stat-title">有图商品</div>
                <div class="stat-value">{{ hasImageCount }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <!-- 表格区域 -->
      <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading"
        class="goods-table" @sort-change="handleSortChange">
        <el-table-column type="index" label="序号" width="60" align="center" :index="indexMethod"></el-table-column>

        <el-table-column prop="goodsName" label="商品名称" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <div class="goods-name-cell">
              <span class="name-text">{{ scope.row.goodsName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="goodsPrice" label="价格" width="120" align="right" sortable>
          <template #default="scope">
            <span class="price-text">¥{{ formatPrice(scope.row.goodsPrice) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="goodsAttribute" label="商品属性" width="130" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.goodsAttribute" :type="getAttributeType(scope.row.goodsAttribute)" size="small"
              class="attribute-tag">
              {{ scope.row.goodsAttribute }}
            </el-tag>
            <span v-else class="empty-text">-</span>
          </template>
        </el-table-column>

        <!-- 标签列 -->
        <el-table-column prop="tags" label="商品标签" min-width="180" align="center">
          <template #default="scope">
            <div class="tags-container">
              <el-tag v-for="tag in (scope.row.tags || [])" :key="tag" size="small" closable
                @close="handleRemoveTag(scope.row, tag)" @click="handleTagClick(tag)" class="goods-tag">
                {{ tag }}
              </el-tag>
              <el-button type="text" size="small" icon="el-icon-plus" @click="handleAddTag(scope.row)"
                class="add-tag-btn">
                添加
              </el-button>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="stockQuantity" label="库存" width="100" align="center" sortable>
          <template #default="scope">
            <el-tag :type="getStockType(scope.row.stockQuantity)" effect="light" class="stock-tag">
              {{ scope.row.stockQuantity }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="imageUrl" label="商品图片" width="120" align="center">
          <template #default="scope">
            <div class="image-cell">
              <el-image v-if="scope.row.imageUrl" :src="scope.row.imageUrl" :preview-src-list="[scope.row.imageUrl]"
                fit="cover" class="goods-image" :hide-on-click-modal="true">
                <template #error>
                  <div class="image-error">
                    <i class="el-icon-picture-outline"></i>
                    <span>加载失败</span>
                  </div>
                </template>
              </el-image>
              <div v-else class="no-image">
                <i class="el-icon-picture"></i>
                <span>无图片</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="remark" label="商品标注" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <div class="remark-cell">
              <span v-if="scope.row.remark" class="remark-text">{{ scope.row.remark }}</span>
              <span v-else class="empty-text">无标注</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="goodsStatus" label="状态" width="100" align="center" fixed="right">
          <template #default="scope">
            <el-tag :type="scope.row.goodsStatus === '上架' ? 'success' : 'info'"
              :effect="scope.row.goodsStatus === '上架' ? 'dark' : 'plain'" class="status-tag">
              {{ scope.row.goodsStatus || '未知' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <div class="action-buttons">
              <el-button type="primary" size="small" icon="el-icon-edit" @click="handleEdit(scope.row)" plain
                class="edit-btn">
                编辑
              </el-button>
              <el-button type="danger" size="small" icon="el-icon-delete" @click="handleDelete(scope.row)" plain
                class="delete-btn">
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :current-page="pageNum" :page-sizes="[10, 20, 50, 100]" :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper" :total="total"></el-pagination>
      </div>
    </el-card>

    <!-- 添加商品抽屉 -->
    <el-drawer v-model="addDrawer" title="添加商品" size="40%" :destroy-on-close="true" direction="rtl"
      class="goods-drawer">
      <template #header>
        <div class="drawer-header">
          <h3 style="margin: 0; color: #303133; font-weight: 500;">
            <i class="el-icon-goods"></i> 添加商品
          </h3>
        </div>
      </template>

      <div class="drawer-content">
        <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="100px" label-position="left"
          class="goods-form">
          <!-- 商品名称 -->
          <el-form-item label="商品名称" prop="goodsName">
            <el-input v-model="addForm.goodsName" placeholder="请输入商品名称" clearable maxlength="50"
              show-word-limit></el-input>
          </el-form-item>

          <!-- 商品价格 -->
          <el-form-item label="商品价格" prop="goodsPrice">
            <el-input-number v-model="addForm.goodsPrice" :min="0" :precision="2" :step="0.1" placeholder="请输入商品价格"
              controls-position="right" style="width: 100%">
              <template #prefix>¥</template>
            </el-input-number>
          </el-form-item>

          <!-- 商品属性 -->
          <el-form-item label="商品属性" prop="goodsAttribute">
            <el-select v-model="addForm.goodsAttribute" placeholder="请选择商品属性" style="width: 100%" clearable>
              <el-option label="人工服务" value="人工服务"></el-option>
              <el-option label="在售商品" value="在售商品"></el-option>
              <el-option label="促销商品" value="促销商品"></el-option>
              <el-option label="热销商品" value="热销商品"></el-option>
              <el-option label="新品上市" value="新品上市"></el-option>
            </el-select>
          </el-form-item>

          <!-- 商品标签 -->
          <el-form-item label="商品标签">
            <el-select v-model="addForm.tags" multiple filterable allow-create placeholder="选择或输入标签"
              style="width: 100%">
              <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag"></el-option>
            </el-select>
            <div class="tags-tips">
              <span>已选择 {{ addForm.tags.length }} 个标签</span>
            </div>
          </el-form-item>

          <!-- 商品状态 -->
          <el-form-item label="商品状态" prop="goodsStatus">
            <el-radio-group v-model="addForm.goodsStatus">
              <el-radio label="上架">上架</el-radio>
              <el-radio label="下架">下架</el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- 库存数量 -->
          <el-form-item label="库存数量" prop="stockQuantity">
            <el-input-number v-model="addForm.stockQuantity" :min="0" placeholder="请输入库存数量" controls-position="right"
              style="width: 100%"></el-input-number>
          </el-form-item>

          <!-- 商品图片上传 -->
          <el-form-item label="商品图片" prop="imageUrl">
            <div class="image-upload-container">
              <el-upload class="avatar-uploader" action="#" :show-file-list="false" :before-upload="beforeImageUpload"
                :http-request="handleImageUpload" :disabled="uploadLoading">
                <div v-if="addForm.imageUrl" class="image-preview-wrapper">
                  <el-image :src="addForm.imageUrl" fit="cover" class="preview-image"
                    :preview-src-list="[addForm.imageUrl]">
                    <template #error>
                      <div class="image-error">
                        <i class="el-icon-picture-outline"></i>
                        <div>图片加载失败</div>
                      </div>
                    </template>
                  </el-image>
                  <div class="image-overlay">
                    <div class="image-actions">
                      <el-button type="text" size="small" @click.stop="handleReplaceImage" icon="el-icon-refresh">
                        替换
                      </el-button>
                      <el-button type="text" size="small" @click.stop="addForm.imageUrl = ''" icon="el-icon-delete">
                        删除
                      </el-button>
                    </div>
                  </div>
                </div>

                <div v-else class="upload-area">
                  <div v-if="uploadLoading" class="upload-loading">
                    <i class="el-icon-loading"></i>
                    <div>上传中...</div>
                  </div>
                  <div v-else class="upload-placeholder">
                    <i class="el-icon-plus"></i>
                    <div>点击上传商品图片</div>
                    <div class="upload-tips-text">支持 JPG、PNG 格式，大小不超过 2MB</div>
                  </div>
                </div>
              </el-upload>
            </div>
          </el-form-item>

          <!-- 商品标注 -->
          <el-form-item label="商品标注" prop="remark">
            <el-input v-model="addForm.remark" type="textarea" :rows="3" placeholder="请输入商品标注信息" maxlength="200"
              show-word-limit resize="none"></el-input>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="drawer-footer">
          <el-button @click="handleAddCancel" style="width: 48%;">取消</el-button>
          <el-button type="primary" @click="handleAddSubmit" :loading="addLoading" style="width: 48%;">
            {{ addLoading ? '提交中...' : '确认添加' }}
          </el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 编辑商品对话框 -->
    <el-dialog title="编辑商品信息" v-model="updateDialog" width="50%" center class="update-dialog">
      <el-form :model="updateForm" :rules="updateRules" ref="updateFormRef" label-width="100px">
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="updateForm.goodsName" placeholder="请输入商品名称" clearable maxlength="50"
            show-word-limit></el-input>
        </el-form-item>

        <el-form-item label="商品价格" prop="goodsPrice">
          <el-input-number v-model="updateForm.goodsPrice" :min="0" :precision="2" :step="0.1" placeholder="请输入商品价格"
            controls-position="right" style="width: 100%">
            <template #prefix>¥</template>
          </el-input-number>
        </el-form-item>

        <el-form-item label="商品属性" prop="goodsAttribute">
          <el-select v-model="updateForm.goodsAttribute" placeholder="请选择商品属性" style="width: 100%" clearable>
            <el-option label="人工服务" value="人工服务"></el-option>
            <el-option label="在售商品" value="在售商品"></el-option>
            <el-option label="促销商品" value="促销商品"></el-option>
            <el-option label="热销商品" value="热销商品"></el-option>
            <el-option label="新品上市" value="新品上市"></el-option>
          </el-select>
        </el-form-item>

        <!-- 编辑标签 -->
        <el-form-item label="商品标签">
          <el-select v-model="updateForm.tags" multiple filterable allow-create placeholder="选择或输入标签"
            style="width: 100%">
            <el-option v-for="tag in availableTags" :key="tag" :label="tag" :value="tag"></el-option>
          </el-select>
          <div class="tags-tips">
            <span>已选择 {{ updateForm.tags.length }} 个标签</span>
          </div>
        </el-form-item>

        <el-form-item label="商品状态" prop="goodsStatus">
          <el-radio-group v-model="updateForm.goodsStatus">
            <el-radio label="上架">上架</el-radio>
            <el-radio label="下架">下架</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="库存数量" prop="stockQuantity">
          <el-input-number v-model="updateForm.stockQuantity" :min="0" placeholder="请输入库存数量" controls-position="right"
            style="width: 100%"></el-input-number>
        </el-form-item>

        <el-form-item label="商品图片">
          <div class="image-upload-container">
            <el-upload class="avatar-uploader" action="#" :show-file-list="false" :before-upload="beforeImageUpload"
              :http-request="handleUpdateImageUpload" :disabled="updateUploadLoading">
              <div v-if="updateForm.imageUrl" class="image-preview-wrapper">
                <el-image :src="updateForm.imageUrl" fit="cover" class="preview-image"
                  :preview-src-list="[updateForm.imageUrl]">
                  <template #error>
                    <div class="image-error">
                      <i class="el-icon-picture-outline"></i>
                      <div>图片加载失败</div>
                    </div>
                  </template>
                </el-image>
                <div class="image-overlay">
                  <div class="image-actions">
                    <el-button type="text" size="small" @click.stop="handleUpdateReplaceImage" icon="el-icon-refresh">
                      替换
                    </el-button>
                    <el-button type="text" size="small" @click.stop="updateForm.imageUrl = ''" icon="el-icon-delete">
                      删除
                    </el-button>
                  </div>
                </div>
              </div>

              <div v-else class="upload-area">
                <div v-if="updateUploadLoading" class="upload-loading">
                  <i class="el-icon-loading"></i>
                  <div>上传中...</div>
                </div>
                <div v-else class="upload-placeholder">
                  <i class="el-icon-plus"></i>
                  <div>点击上传商品图片</div>
                  <div class="upload-tips-text">支持 JPG、PNG 格式，大小不超过 2MB</div>
                </div>
              </div>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="商品标注" prop="remark">
          <el-input v-model="updateForm.remark" type="textarea" :rows="3" placeholder="请输入商品标注信息" maxlength="200"
            show-word-limit resize="none"></el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="updateDialog = false">取消</el-button>
          <el-button type="primary" @click="handleUpdateSubmit" :loading="updateLoading">立即更新</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 标签管理对话框 -->
    <el-dialog title="标签管理" v-model="tagManagerDialog" width="600px" center class="tag-manager-dialog">
      <div class="tag-manager">
        <!-- 标签统计 -->
        <div class="tag-stats">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="stat-card-sm">
                <div class="stat-icon-sm" style="background-color: #409EFF;">
                  <i class="el-icon-collection-tag"></i>
                </div>
                <div class="stat-info-sm">
                  <div class="stat-title-sm">总标签数</div>
                  <div class="stat-value-sm">{{ availableTags.length }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-card-sm">
                <div class="stat-icon-sm" style="background-color: #67C23A;">
                  <i class="el-icon-s-data"></i>
                </div>
                <div class="stat-info-sm">
                  <div class="stat-title-sm">使用次数</div>
                  <div class="stat-value-sm">{{ tagUsageCount }}</div>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="stat-card-sm">
                <div class="stat-icon-sm" style="background-color: #E6A23C;">
                  <i class="el-icon-goods"></i>
                </div>
                <div class="stat-info-sm">
                  <div class="stat-title-sm">使用商品数</div>
                  <div class="stat-value-sm">{{ goodsWithTagsCount }}</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 标签列表 -->
        <div class="tag-list-section">
          <div class="tag-list-header">
            <h3><i class="el-icon-collection"></i> 所有标签</h3>
            <el-input v-model="tagSearchKeyword" placeholder="搜索标签" clearable style="width: 200px;" @input="filterTags">
              <template #prefix>
                <i class="el-icon-search"></i>
              </template>
            </el-input>
          </div>

          <div class="tags-container-scroll">
            <el-tag v-for="tag in filteredTags" :key="tag" :type="selectedTags.includes(tag) ? 'primary' : ''" closable
              @close="handleDeleteTag(tag)" @click="handleSelectTag(tag)" class="tag-item">
              {{ tag }}
              <span class="tag-count" v-if="tagUsageMap[tag]">({{ tagUsageMap[tag] }})</span>
            </el-tag>
            <div v-if="filteredTags.length === 0" class="empty-tags">
              <i class="el-icon-collection-tag"></i>
              <p>暂无标签</p>
            </div>
          </div>
        </div>

        <!-- 新增标签 -->
        <div class="add-tag-section">
          <h3><i class="el-icon-circle-plus-outline"></i> 新增标签</h3>
          <div class="add-tag-form">
            <el-input v-model="newTagName2" placeholder="输入新标签名称" style="width: 300px; margin-right: 10px;"
              @keyup.enter="addNewTag2"></el-input>
            <el-button type="primary" @click="addNewTag2" icon="el-icon-plus">添加</el-button>
          </div>
        </div>

        <!-- 批量操作 -->
        <div class="batch-operations" v-if="selectedTags.length > 0">
          <h3><i class="el-icon-s-operation"></i> 批量操作</h3>
          <div class="batch-buttons">
            <el-button type="primary" @click="handleBatchExport" icon="el-icon-download">
              导出选中标签 ({{ selectedTags.length }})
            </el-button>
            <el-button type="danger" @click="handleBatchDelete" icon="el-icon-delete">
              批量删除 ({{ selectedTags.length }})
            </el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { uploadImage } from '@/api/upload1'
import {
  getGoodsList,
  addGoods,
  deleteGoods,
  updateGoods,
  getAllTags,
  batchUpdateTags
} from '@/api/goods'
import { useAuthStore } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  filters: {
    statusFilter(status) {
      const statusMap = {
        published: 'success',
        draft: 'gray',
        deleted: 'danger'
      }
      return statusMap[status]
    }
  },
  data() {
    return {
      list: null,
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      addDrawer: false,
      editDialog: false,
      addLoading: false,
      uploadLoading: false,
      updateDialog: false,
      updateLoading: false,
      updateUploadLoading: false,

      // 标签相关数据
      availableTags: [],
      tagManagerDialog: false,
      tagSearchKeyword: '',
      filteredTags: [],
      newTagName: '',
      newTagName2: '',
      selectedTags: [],
      tagUsageMap: {},
      tagUsageCount: 0,
      goodsWithTagsCount: 0,

      // 批量编辑相关
      batchEditDialog: false,
      selectedGoods: [],
      batchEditForm: {
        operation: 'add',
        tags: []
      },

      // 统计相关
      onSaleCount: 0,
      hasImageCount: 0,

      formInline: {
        filterForm: {
          goodsName: '',
          goodsAttribute: '',
          remark: '',
          goodsStatus: '',
          tags: [],
          tagOperator: 'OR'
        }
      },

      addForm: {
        goodsName: '',
        goodsPrice: 0,
        goodsAttribute: '',
        goodsStatus: '上架',
        stockQuantity: 0,
        imageUrl: '',
        remark: '',
        tags: []
      },

      updateForm: {
        id: '',
        goodsName: '',
        goodsPrice: 0,
        goodsAttribute: '',
        goodsStatus: '上架',
        stockQuantity: 0,
        imageUrl: '',
        remark: '',
        tags: []
      },

      addRules: {
        goodsName: [
          { required: true, message: '请输入商品名称', trigger: 'blur' },
          { min: 2, max: 50, message: '商品名称长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        goodsPrice: [
          { required: true, message: '请输入商品价格', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value < 0) {
                callback(new Error('商品价格不能为负数'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ],
        goodsAttribute: [
          { required: true, message: '请选择商品属性', trigger: 'change' }
        ],
        goodsStatus: [
          { required: true, message: '请选择商品状态', trigger: 'change' }
        ],
        stockQuantity: [
          { required: true, message: '请输入库存数量', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value < 0) {
                callback(new Error('库存数量不能为负数'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ]
      },

      updateRules: {
        goodsName: [
          { required: true, message: '请输入商品名称', trigger: 'blur' },
          { min: 2, max: 50, message: '商品名称长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        goodsPrice: [
          { required: true, message: '请输入商品价格', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value < 0) {
                callback(new Error('商品价格不能为负数'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ],
        goodsAttribute: [
          { required: true, message: '请选择商品属性', trigger: 'change' }
        ],
        goodsStatus: [
          { required: true, message: '请选择商品状态', trigger: 'change' }
        ],
        stockQuantity: [
          { required: true, message: '请输入库存数量', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value < 0) {
                callback(new Error('库存数量不能为负数'))
              } else {
                callback()
              }
            },
            trigger: 'blur'
          }
        ]
      },

      headers: {
        'Authorization': ''
      }
    }
  },

  created() {
    this.fetchData()
    this.fetchAllTags()
    const authStore = useAuthStore()
    this.headers.Authorization = authStore.userToken
  },

  methods: {
    async fetchData() {
      this.listLoading = true
      try {
        const response = await getGoodsList({
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          filterForm: this.formInline.filterForm
        })

        console.log('商品列表响应:', response)

        if (response.code === 200 && response.data) {
          this.list = response.data.rows || []
          this.total = response.data.total || 0
          this.calculateStats()
          this.calculateTagUsage()
        } else {
          this.$message.error(response.msg || '获取商品列表失败')
          this.list = []
          this.total = 0
        }
      } catch (error) {
        console.error('获取商品列表错误:', error)
        this.$message.error('数据加载失败')
        this.list = []
        this.total = 0
      } finally {
        this.listLoading = false
      }
    },

    // 计算统计数据
    calculateStats() {
      if (!this.list || !Array.isArray(this.list)) {
        this.onSaleCount = 0
        this.hasImageCount = 0
        return
      }

      this.onSaleCount = this.list.filter(item => item.goodsStatus === '上架').length
      this.hasImageCount = this.list.filter(item => item.imageUrl).length
    },

    // 计算标签使用统计
    calculateTagUsage() {
      const usageMap = {}
      let totalCount = 0
      let goodsWithTags = 0

      this.list.forEach(goods => {
        if (goods.tags && Array.isArray(goods.tags)) {
          if (goods.tags.length > 0) {
            goodsWithTags++
          }
          goods.tags.forEach(tag => {
            usageMap[tag] = (usageMap[tag] || 0) + 1
            totalCount++
          })
        }
      })

      this.tagUsageMap = usageMap
      this.tagUsageCount = totalCount
      this.goodsWithTagsCount = goodsWithTags
    },

    // 获取所有标签
    async fetchAllTags() {
      try {
        const response = await getAllTags()
        if (response.code === 200) {
          this.availableTags = response.data || []
          this.filteredTags = [...this.availableTags]
        } else {
          this.$message.error('获取标签失败')
          this.availableTags = ['闲置', '自营', '包邮', '全新', '转卖', '电子产品', '书籍', '服装', '家居']
          this.filteredTags = [...this.availableTags]
        }
      } catch (error) {
        console.error('获取标签失败:', error)
        this.availableTags = ['闲置', '自营', '包邮', '全新', '转卖', '电子产品', '书籍', '服装', '家居']
        this.filteredTags = [...this.availableTags]
      }
    },

    // 过滤标签
    filterTags() {
      if (!this.tagSearchKeyword) {
        this.filteredTags = [...this.availableTags]
        return
      }
      const keyword = this.tagSearchKeyword.toLowerCase()
      this.filteredTags = this.availableTags.filter(tag =>
        tag.toLowerCase().includes(keyword)
      )
    },

    handleSizeChange(pageSize) {
      this.pageSize = pageSize
      this.fetchData()
    },

    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.fetchData()
    },

    findByLike() {
      this.pageNum = 1
      this.fetchData()
    },

    // 图片上传相关方法
    beforeImageUpload(file) {
      const isImage = file.type.startsWith('image/')
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        this.$message.error('只能上传图片文件')
        return false
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB')
        return false
      }
      return true
    },

    // 添加商品的图片上传
    async handleImageUpload(params) {
      this.uploadLoading = true
      try {
        const formData = new FormData()
        formData.append('file', params.file)

        // 直接传递 formData
        const response = await uploadImage(formData)

        if (response.code === 200) {
          this.addForm.imageUrl = response.data || ''
          this.$message.success('图片上传成功')
        } else {
          this.$message.error(response.msg || '图片上传失败')
        }
      } catch (error) {
        console.error('图片上传失败:', error)
        this.$message.error('图片上传失败')
      } finally {
        this.uploadLoading = false
      }
    },

    // 编辑商品的图片上传
    async handleUpdateImageUpload(params) {
      this.updateUploadLoading = true
      try {
        const formData = new FormData()
        formData.append('file', params.file)

        const response = await uploadImage(formData)
        if (response.code === 200) {
          this.updateForm.imageUrl = response.data || ''
          this.$message.success('图片上传成功')
        } else {
          this.$message.error(response.msg || '图片上传失败')
        }
      } catch (error) {
        console.error('图片上传失败:', error)
        this.$message.error('图片上传失败')
      } finally {
        this.updateUploadLoading = false
      }
    },

    // 替换图片
    handleReplaceImage() {
      const fileInput = document.createElement('input')
      fileInput.type = 'file'
      fileInput.accept = 'image/*'
      fileInput.onchange = (e) => {
        const file = e.target.files[0]
        if (file) {
          if (this.beforeImageUpload(file)) {
            this.handleImageUpload({ file })
          }
        }
      }
      fileInput.click()
    },

    // 更新图片替换
    handleUpdateReplaceImage() {
      const fileInput = document.createElement('input')
      fileInput.type = 'file'
      fileInput.accept = 'image/*'
      fileInput.onchange = (e) => {
        const file = e.target.files[0]
        if (file) {
          if (this.beforeImageUpload(file)) {
            this.handleUpdateImageUpload({ file })
          }
        }
      }
      fileInput.click()
    },

    // 标签管理相关方法
    showTagManager() {
      this.tagManagerDialog = true
      this.selectedTags = []
      this.calculateTagUsage()
    },

    handleSelectTag(tag) {
      const index = this.selectedTags.indexOf(tag)
      if (index > -1) {
        this.selectedTags.splice(index, 1)
      } else {
        this.selectedTags.push(tag)
      }
    },

    handleDeleteTag(tag) {
      ElMessageBox.confirm(`确定要删除标签 "${tag}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const index = this.availableTags.indexOf(tag)
        if (index > -1) {
          this.availableTags.splice(index, 1)
          this.filteredTags = this.filteredTags.filter(t => t !== tag)
          this.$message.success('标签删除成功')
        }
      }).catch(() => { })
    },

    addNewTag2() {
      if (!this.newTagName2.trim()) {
        this.$message.warning('请输入标签名称')
        return
      }

      if (this.availableTags.includes(this.newTagName2)) {
        this.$message.warning('该标签已存在')
        return
      }

      this.availableTags.push(this.newTagName2)
      this.filteredTags.push(this.newTagName2)
      this.newTagName2 = ''
      this.$message.success('标签添加成功')
    },

    handleBatchExport() {
      if (this.selectedTags.length === 0) {
        this.$message.warning('请先选择要导出的标签')
        return
      }

      const content = this.selectedTags.join('\n')
      const blob = new Blob([content], { type: 'text/plain' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = 'tags_export.txt'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)

      this.$message.success('标签导出成功')
    },

    handleBatchDelete() {
      if (this.selectedTags.length === 0) {
        this.$message.warning('请先选择要删除的标签')
        return
      }

      ElMessageBox.confirm(`确定要删除选中的 ${this.selectedTags.length} 个标签吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.availableTags = this.availableTags.filter(tag => !this.selectedTags.includes(tag))
        this.filteredTags = this.filteredTags.filter(tag => !this.selectedTags.includes(tag))
        this.selectedTags = []
        this.$message.success('批量删除成功')
      }).catch(() => { })
    },

    // 商品标签操作
    handleTagClick(tag) {
      if (!this.formInline.filterForm.tags.includes(tag)) {
        this.formInline.filterForm.tags.push(tag)
        this.findByLike()
      }
    },

    handleAddTag(goods) {
      ElMessageBox.prompt('请输入新标签', '添加标签', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(({ value }) => {
        if (value && value.trim()) {
          const newTag = value.trim()
          const goodsTags = goods.tags || []

          if (goodsTags.includes(newTag)) {
            this.$message.warning('该标签已存在')
            return
          }

          goodsTags.push(newTag)
          this.updateGoodsTags(goods.id, goodsTags)
        }
      }).catch(() => { })
    },

    handleRemoveTag(goods, tag) {
      const goodsTags = goods.tags || []
      const newTags = goodsTags.filter(t => t !== tag)
      this.updateGoodsTags(goods.id, newTags)
    },

    updateGoodsTags(goodsId, tags) {
      const goodsTagsMap = {}
      goodsTagsMap[goodsId] = tags

      batchUpdateTags(goodsTagsMap).then(response => {
        if (response.code === 200) {
          this.$message.success('标签更新成功')
          this.fetchData()

          // 更新可用标签列表
          tags.forEach(tag => {
            if (!this.availableTags.includes(tag)) {
              this.availableTags.push(tag)
            }
          })
        } else {
          this.$message.error(response.msg || '标签更新失败')
        }
      }).catch(error => {
        console.error('更新标签失败:', error)
        this.$message.error('标签更新失败')
      })
    },

    // 商品操作
    handleEdit(row) {
      this.updateForm = {
        id: row.id,
        goodsName: row.goodsName || '',
        goodsPrice: row.goodsPrice || 0,
        goodsAttribute: row.goodsAttribute || '',
        goodsStatus: row.goodsStatus || '上架',
        stockQuantity: row.stockQuantity || 0,
        imageUrl: row.imageUrl || '',
        remark: row.remark || '',
        tags: row.tags || []
      }
      this.updateDialog = true
      this.$nextTick(() => {
        this.$refs.updateFormRef?.clearValidate()
      })
    },

    handleUpdateSubmit() {
      this.$refs.updateFormRef.validate((valid) => {
        if (valid) {
          this.updateLoading = true

          const submitData = {
            id: this.updateForm.id,
            goodsName: this.updateForm.goodsName,
            goodsPrice: this.updateForm.goodsPrice,
            goodsAttribute: this.updateForm.goodsAttribute,
            goodsStatus: this.updateForm.goodsStatus,
            stockQuantity: this.updateForm.stockQuantity,
            imageUrl: this.updateForm.imageUrl || '',
            remark: this.updateForm.remark || '',
            tags: this.updateForm.tags || []
          }

          updateGoods(submitData).then(response => {
            if (response.code === 200) {
              this.$message.success('商品更新成功')
              this.updateDialog = false
              this.fetchData()
            } else {
              this.$message.error(response.msg || '更新失败')
            }
          }).catch(error => {
            console.error('更新商品错误:', error)
            this.$message.error('更新失败')
          }).finally(() => {
            this.updateLoading = false
          })
        } else {
          this.$message.warning('请完善表单信息')
        }
      })
    },

    handleDelete(row) {
      this.$confirm(`确定要删除商品 "${row.goodsName}" 吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        customClass: 'delete-confirm-dialog'
      }).then(() => {
        deleteGoods(row.id).then(response => {
          if (response.code === 200) {
            this.$message.success('删除成功')
            this.fetchData()
          } else {
            this.$message.error(response.msg || '删除失败')
          }
        }).catch(error => {
          console.error('删除商品错误:', error)
          this.$message.error('删除失败')
        })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },

    handleAddSubmit() {
      this.$refs.addFormRef.validate((valid) => {
        if (valid) {
          this.addLoading = true

          const submitData = {
            goodsName: this.addForm.goodsName,
            goodsPrice: this.addForm.goodsPrice,
            goodsAttribute: this.addForm.goodsAttribute,
            goodsStatus: this.addForm.goodsStatus,
            stockQuantity: this.addForm.stockQuantity,
            imageUrl: this.addForm.imageUrl || '',
            remark: this.addForm.remark || '',
            tags: this.addForm.tags || []
          }

          addGoods(submitData).then(response => {
            if (response.code === 200) {
              this.$message.success('商品添加成功')
              this.addDrawer = false
              this.fetchData()
              this.resetAddForm()
            } else {
              this.$message.error(response.msg || '添加失败')
            }
          }).catch(error => {
            console.error('添加商品错误:', error)
            this.$message.error('添加失败')
          }).finally(() => {
            this.addLoading = false
          })
        } else {
          this.$message.warning('请完善表单信息')
        }
      })
    },

    // 重置表单
    resetAddForm() {
      this.addForm = {
        goodsName: '',
        goodsPrice: 0,
        goodsAttribute: '',
        goodsStatus: '上架',
        stockQuantity: 0,
        imageUrl: '',
        remark: '',
        tags: []
      }
      this.$refs.addFormRef?.clearValidate()
    },

    handleAddCancel() {
      this.addDrawer = false
      this.resetAddForm()
    },

    // 其他方法
    indexMethod(index) {
      return (this.pageNum - 1) * this.pageSize + index + 1
    },

    formatPrice(price) {
      if (!price && price !== 0) return '0.00'
      return parseFloat(price).toFixed(2)
    },

    getStockType(stock) {
      if (stock > 50) return 'success'
      if (stock > 10) return 'warning'
      return 'danger'
    },

    getAttributeType(attribute) {
      const typeMap = {
        '人工服务': 'primary',
        '在售商品': 'success',
        '促销商品': 'danger',
        '热销商品': 'warning',
        '新品上市': 'info'
      }
      return typeMap[attribute] || 'info'
    },

    handleSortChange({ prop, order }) {
      console.log('排序:', prop, order)
      // 这里可以添加排序逻辑
    }
  }
}
</script>

<style lang="scss" scoped>
.product-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;

  .search-card {
    margin-bottom: 20px;
    border-radius: 8px;
    border: 1px solid #ebeef5;

    ::v-deep .el-card__body {
      padding: 20px;
    }

    .el-form-item {
      margin-bottom: 0;
      margin-right: 10px;
    }

    .search-input {
      width: 200px;
    }

    .search-buttons {
      margin-left: auto;
    }

    .search-btn {
      min-width: 80px;
    }
  }

  .stats-cards {
    margin-bottom: 20px;

    .stat-card {
      border-radius: 8px;
      border: none;
      transition: all 0.3s ease;
      cursor: pointer;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }

      .stat-content {
        display: flex;
        align-items: center;
      }

      .stat-icon {
        width: 48px;
        height: 48px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;

        i {
          font-size: 24px;
          color: white;
        }
      }

      .stat-info {
        flex: 1;

        .stat-title {
          font-size: 12px;
          color: #909399;
          margin-bottom: 4px;
        }

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #303133;
        }
      }
    }
  }

  .table-card {
    border-radius: 8px;
    border: 1px solid #ebeef5;
    overflow: hidden;

    ::v-deep .el-card__body {
      padding: 0;
    }

    .goods-table {
      font-size: 14px;

      ::v-deep th {
        background-color: #f5f7fa;
        color: #303133;
        font-weight: 600;
        padding: 12px 0;
      }

      ::v-deep td {
        padding: 12px 0;
      }

      .goods-name-cell {
        .name-text {
          color: #303133;
          font-weight: 500;
        }
      }

      .price-text {
        color: #e6a23c;
        font-weight: 600;
      }

      .attribute-tag {
        border-radius: 4px;
      }

      .goods-tag {
        margin: 2px;
        border-radius: 4px;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          opacity: 0.8;
          transform: translateY(-1px);
        }
      }

      .add-tag-btn {
        color: #409eff;
        font-size: 12px;
      }

      .stock-tag {
        border-radius: 4px;
        min-width: 60px;
      }

      .image-cell {
        .goods-image {
          width: 60px;
          height: 60px;
          border-radius: 4px;
          cursor: pointer;
        }

        .no-image {
          width: 60px;
          height: 60px;
          border: 1px dashed #dcdfe6;
          border-radius: 4px;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          color: #909399;

          i {
            font-size: 24px;
            margin-bottom: 4px;
          }
        }
      }

      .remark-cell {
        .remark-text {
          color: #606266;
        }

        .empty-text {
          color: #c0c4cc;
        }
      }

      .status-tag {
        border-radius: 4px;
        min-width: 60px;
      }

      .action-buttons {
        .edit-btn {
          margin-right: 8px;
        }
      }
    }

    .pagination-container {
      padding: 16px;
      text-align: center;
      background-color: #fafafa;
      border-top: 1px solid #ebeef5;
    }
  }

  .goods-drawer {
    ::v-deep .el-drawer__header {
      margin-bottom: 0;
      padding-bottom: 20px;
      border-bottom: 1px solid #ebeef5;
    }

    .drawer-header {
      padding: 0 20px;
    }

    .drawer-content {
      padding: 20px;
      height: calc(100% - 100px);
      overflow-y: auto;
    }

    .goods-form {
      .el-form-item {
        margin-bottom: 20px;

        &:last-child {
          margin-bottom: 0;
        }
      }

      .tags-tips {
        margin-top: 8px;
        color: #909399;
        font-size: 12px;
      }
    }

    .drawer-footer {
      display: flex;
      justify-content: space-between;
      padding: 0 20px 20px;
    }
  }

  .update-dialog {
    border-radius: 8px;

    ::v-deep .el-dialog__body {
      padding: 20px;
      max-height: 70vh;
      overflow-y: auto;
    }

    .tags-tips {
      margin-top: 8px;
      color: #909399;
      font-size: 12px;
    }
  }

  .tag-manager-dialog {
    border-radius: 8px;

    ::v-deep .el-dialog__body {
      padding: 20px;
    }

    .tag-stats {
      margin-bottom: 20px;

      .stat-card-sm {
        background: #fafafa;
        border-radius: 8px;
        padding: 16px;
        display: flex;
        align-items: center;
        border: 1px solid #ebeef5;

        .stat-icon-sm {
          width: 40px;
          height: 40px;
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 12px;

          i {
            font-size: 20px;
            color: white;
          }
        }

        .stat-info-sm {
          .stat-title-sm {
            font-size: 12px;
            color: #909399;
            margin-bottom: 2px;
          }

          .stat-value-sm {
            font-size: 20px;
            font-weight: bold;
            color: #303133;
          }
        }
      }
    }

    .tag-list-section {
      margin-bottom: 20px;

      .tag-list-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;

        h3 {
          margin: 0;
          color: #303133;
          font-weight: 500;
          display: flex;
          align-items: center;

          i {
            margin-right: 8px;
          }
        }
      }

      .tags-container-scroll {
        max-height: 200px;
        overflow-y: auto;
        border: 1px solid #e4e7ed;
        border-radius: 4px;
        padding: 15px;

        .tag-item {
          margin: 5px;
          cursor: pointer;
          border-radius: 4px;
          transition: all 0.3s;

          &:hover {
            transform: translateY(-1px);
          }

          .tag-count {
            margin-left: 4px;
            color: #909399;
            font-size: 12px;
          }
        }

        .empty-tags {
          text-align: center;
          color: #909399;
          padding: 30px;

          i {
            font-size: 40px;
            margin-bottom: 10px;
            display: block;
          }

          p {
            margin: 0;
          }
        }
      }
    }

    .add-tag-section {
      margin-bottom: 20px;
      padding-top: 20px;
      border-top: 1px solid #e4e7ed;

      h3 {
        margin: 0 0 15px 0;
        color: #303133;
        font-weight: 500;
        display: flex;
        align-items: center;

        i {
          margin-right: 8px;
        }
      }

      .add-tag-form {
        display: flex;
        align-items: center;
      }
    }

    .batch-operations {
      padding-top: 20px;
      border-top: 1px solid #e4e7ed;

      h3 {
        margin: 0 0 15px 0;
        color: #303133;
        font-weight: 500;
        display: flex;
        align-items: center;

        i {
          margin-right: 8px;
        }
      }

      .batch-buttons {
        display: flex;
        gap: 10px;
      }
    }
  }

  .image-upload-container {
    .avatar-uploader {
      width: 150px;
      height: 150px;

      .image-preview-wrapper {
        position: relative;
        width: 100%;
        height: 100%;
        border-radius: 4px;
        overflow: hidden;
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

        .preview-image {
          width: 100%;
          height: 100%;
        }

        .image-overlay {
          position: absolute;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background: rgba(0, 0, 0, 0.5);
          display: flex;
          align-items: center;
          justify-content: center;
          opacity: 0;
          transition: opacity 0.3s;

          &:hover {
            opacity: 1;
          }

          .image-actions {
            display: flex;
            gap: 10px;

            .el-button {
              color: white;
              background: rgba(255, 255, 255, 0.2);
              border: none;

              &:hover {
                background: rgba(255, 255, 255, 0.3);
              }
            }
          }
        }
      }

      .upload-area {
        width: 100%;
        height: 100%;
        border: 2px dashed #dcdfe6;
        border-radius: 4px;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: border-color 0.3s;
        background-color: #fafafa;

        &:hover {
          border-color: #409eff;
        }

        .upload-loading,
        .upload-placeholder {
          text-align: center;
          color: #8c939d;

          i {
            font-size: 28px;
            margin-bottom: 8px;
            display: block;
          }

          div {
            font-size: 12px;
          }
        }

        .upload-loading {
          i {
            color: #409eff;
            animation: rotate 2s linear infinite;
          }
        }

        .upload-placeholder {
          .upload-tips-text {
            margin-top: 4px;
            color: #c0c4cc;
            font-size: 11px;
          }
        }
      }
    }

    .image-error {
      color: #c0c4cc;
      text-align: center;
      padding: 20px;

      i {
        font-size: 24px;
        margin-bottom: 8px;
        display: block;
      }
    }
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 768px) {
  .product-container {
    padding: 10px;

    .search-card {
      ::v-deep .el-card__body {
        padding: 15px;
      }

      .el-form-item {
        margin-bottom: 10px;
        margin-right: 0;
        width: 100%;
      }
    }

    .stats-cards {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}
</style>