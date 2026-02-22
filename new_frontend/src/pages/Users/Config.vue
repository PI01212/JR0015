<template>
    <div class="product-container">
        <!-- 顶部卡片式搜索框 -->
        <el-card shadow="hover" class="search-card">
            <el-form :inline="true" :model="formInline" class="demo-form-inline">
                <el-form-item label="车名" prop="carName">
                    <el-input placeholder="请输入汽车名" v-model="formInline.filterForm.carName" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>
                <el-form-item label="类型" prop="type">
                    <el-input placeholder="请输入配置类型" v-model="formInline.filterForm.type" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>

                <el-form-item label="描述" prop="decription">
                    <el-input placeholder="请输入配置描述" v-model="formInline.filterForm.decription" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>

                <el-form-item label="状态" prop="status">
                    <el-select v-model="formInline.filterForm.status" placeholder="请选择状态" clearable @change="findByLike"
                        @clear="findByLike">
                        <el-option label="已启用" :value="1"></el-option>
                        <el-option label="已禁用" :value="0"></el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="销售数据键名">
                    <el-input placeholder="请输入销售数据键名" v-model="formInline.filterForm.salesDataKey" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>
                <el-form-item label="销售数据键值">
                    <el-input placeholder="请输入销售数据键值" v-model="formInline.filterForm.salesDataValue" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>

                <el-form-item>
                    <el-button type="primary" icon="el-icon-search" @click="findByLike"
                        :loading="listLoading">查询</el-button>
                    <el-button type="primary" @click="handleAdd"> 添加 </el-button>
                </el-form-item>
            </el-form>
        </el-card>

        <!-- 主内容区卡片 -->
        <el-card shadow="never" class="table-card">
            <!-- 表格区域 -->
            <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading"
                :height="tableHeight" class="goods-table" @sort-change="handleSortChange">

                <!-- 序号列 -->
                <el-table-column type="index" label="序号" width="60" align="center"
                    :index="indexMethod"></el-table-column>

                <el-table-column prop="carName" label="车名" min-width="100" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="title-cell">
                            <span class="title-text">{{ scope.row.carName || '无车名' }}</span>
                        </div>
                    </template>
                </el-table-column>
                <!-- 文章标题 -->
                <el-table-column prop="type" label="类型" min-width="100" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="title-cell">
                            <span class="title-text">{{ scope.row.type || '无标题' }}</span>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column prop="description" label="描述" width="400" align="center">
                    <template #default="scope">
                        <span class="author-text">{{ scope.row.description || '未知描述' }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="href" label="链接" min-width="200" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="href-cell">
                            <span class="href-text">{{ scope.row.href || '无链接' }}</span>
                        </div>
                    </template>
                </el-table-column>


                <!-- 封面图片 -->
                <el-table-column prop="imageURL" label="图片" width="120" align="center">
                    <template #default="scope">
                        <div class="image-cell">
                            <el-image v-if="scope.row.imageURL" :src="scope.row.imageURL"
                                :preview-src-list="[scope.row.imageURL]" fit="cover" class="cover-image"
                                :hide-on-click-modal="true">
                                <template #error>
                                    <div class="image-error">
                                        <i class="el-icon-picture-outline"></i>
                                        <span>加载失败</span>
                                    </div>
                                </template>
                            </el-image>
                            <div v-else class="no-image">
                                <i class="el-icon-picture"></i>
                                <span>无封面</span>
                            </div>
                        </div>
                    </template>
                </el-table-column>

                <!-- 销售数据列 -->
                <el-table-column prop="salesData" label="销售数据" min-width="200" align="center">
                    <template #default="scope">
                        <div class="sales-data-cell">
                            <el-popover
                                placement="bottom"
                                title="销售数据详情"
                                :width="400"
                                trigger="hover"
                                v-if="scope.row.salesData && Object.keys(scope.row.salesData).length > 0">
                                <template #reference>
                                    <el-tag type="info" size="small" @click="showSalesDataDetail(scope.row.salesData)">
                                        {{ Object.keys(scope.row.salesData).length }} 个字段
                                    </el-tag>
                                </template>
                                <div class="sales-data-popover">
                                    <div v-for="(value, key) in scope.row.salesData" :key="key" class="sales-data-item">
                                        <span class="sales-key">{{ key }}:</span>
                                        <span class="sales-value">{{ typeof value === 'object' ? JSON.stringify(value) : value }}</span>
                                    </div>
                                </div>
                            </el-popover>
                            <span v-else class="no-data">无销售数据</span>
                        </div>
                    </template>
                </el-table-column>

                <!-- 状态 -->
                <el-table-column prop="status" label="状态" width="100" align="center">
                    <template #default="scope">
                        <el-tag :type="getStatusType(scope.row.status)" :effect="getStatusEffect(scope.row.status)">
                            {{ getStatusText(scope.row.status) }}
                        </el-tag>
                    </template>
                </el-table-column>

                <!-- 操作 -->
                <el-table-column label="操作" width="180" fixed="right" align="center">
                    <template #default="scope">
                        <div class="action-buttons">
                            <el-button type="primary" size="small" icon="el-icon-edit" @click="handleEdit(scope.row)"
                                plain class="edit-btn">
                                编辑
                            </el-button>
                            <el-button type="danger" size="small" icon="el-icon-delete" @click="handleDelete(scope.row)"
                                plain class="delete-btn">
                                删除
                            </el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页组件 -->
            <div class="pagination-container">
                <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
                    :current-page="pageNum" :page-sizes="[10, 20, 50, 100]" :page-size="pageSize"
                    layout="total, sizes, prev, pager, next, jumper" :total="total">
                </el-pagination>
            </div>
        </el-card>

        <!-- 添加配置对话框 -->
        <el-drawer v-model="addDrawer" title="添加配置" size="50%" :destroy-on-close="true" direction="rtl">
            <template #header>
                <div class="drawer-header">
                    <h3 style="margin: 0; color: #303133;">添加配置</h3>
                    <el-button text @click="handleAddCancel">
                        <i class="el-icon-close"></i>
                    </el-button>
                </div>
            </template>

            <div class="drawer-content">
                <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="100px" label-position="left"
                    class="goods-form">
                    <el-form-item label="车名" prop="carName">
                        <el-input v-model="addForm.carName" placeholder="请输入车名" clearable maxlength="50"
                            show-word-limit></el-input>
                    </el-form-item>

                    <el-form-item label="类型" prop="type">
                        <el-input v-model="addForm.type" placeholder="请输入配置类型" clearable maxlength="50"
                            show-word-limit></el-input>
                    </el-form-item>

                    <el-form-item label="描述" prop="description">
                        <el-input v-model="addForm.description" type="textarea" :rows="3" placeholder="请输入配置描述"
                            maxlength="200" show-word-limit resize="none"></el-input>
                    </el-form-item>

                    <el-form-item label="链接" prop="href">
                        <el-input v-model="addForm.href" type="textarea" :rows="3" placeholder="请输入链接" maxlength="500"
                            show-word-limit resize="none"></el-input>
                    </el-form-item>

                    <!-- 状态 -->
                    <el-form-item label="状态" prop="status">
                        <el-radio-group v-model="addForm.status">
                            <el-radio :label="1">已启用</el-radio>
                            <el-radio :label="0">已禁用</el-radio>
                        </el-radio-group>
                    </el-form-item>

                    <!-- 封面图片上传 -->
                    <el-form-item label="图片" prop="imageURL">
                        <div class="image-upload-container">
                            <el-upload class="avatar-uploader" action="#" :show-file-list="false"
                                :before-upload="beforeImageUpload" :http-request="handleImageUpload"
                                :disabled="uploadLoading">
                                <div v-if="addForm.imageURL" class="image-preview-wrapper">
                                    <el-image :src="addForm.imageURL" fit="cover" class="preview-image"
                                        :preview-src-list="[addForm.imageURL]">
                                        <template #error>
                                            <div class="image-error">
                                                <i class="el-icon-picture-outline"></i>
                                                <div>图片加载失败</div>
                                            </div>
                                        </template>
                                    </el-image>
                                    <div class="image-overlay">
                                        <div class="image-actions">
                                            <el-button type="text" size="small" @click.stop="handleReplaceImage"
                                                icon="el-icon-refresh">
                                                替换
                                            </el-button>
                                            <el-button type="text" size="small" @click.stop="addForm.imageURL = ''"
                                                icon="el-icon-delete">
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
                                        <div>点击上传图片</div>
                                    </div>
                                </div>
                            </el-upload>

                            <div class="upload-tips">
                                <div>建议尺寸：500x500像素</div>
                                <div>支持 JPG、PNG 格式，大小不超过 2MB</div>
                            </div>
                        </div>
                    </el-form-item>

                    <!-- 销售数据编辑 -->
                    <el-form-item label="销售数据" prop="salesData">
                        <div class="sales-data-editor">
                            <div class="sales-data-header">
                                <span class="title">销售数据字段</span>
                                <el-button type="primary" size="small" @click="addSalesDataField('add')" icon="el-icon-plus">
                                    添加字段
                                </el-button>
                            </div>
                            
                            <div v-if="addSalesDataFields.length === 0" class="empty-sales-data">
                                <i class="el-icon-warning"></i>
                                <span>暂无销售数据字段，点击上方按钮添加</span>
                            </div>
                            
                            <el-table :data="addSalesDataFields" border size="small" class="sales-data-table">
                                <el-table-column label="字段名" width="150">
                                    <template #default="scope">
                                        <el-input v-model="scope.row.key" placeholder="请输入字段名" size="small" @blur="updateSalesDataFromFields('add')"></el-input>
                                    </template>
                                </el-table-column>
                                <el-table-column label="字段值" min-width="200">
                                    <template #default="scope">
                                        <el-input 
                                            v-model="scope.row.value" 
                                            placeholder="请输入字段值" 
                                            size="small"
                                            @blur="handleSalesDataValueChange(scope.row, 'add')">
                                        </el-input>
                                    </template>
                                </el-table-column>
                                <el-table-column label="操作" width="80">
                                    <template #default="scope">
                                        <el-button 
                                            type="danger" 
                                            size="small" 
                                            icon="el-icon-delete" 
                                            @click="removeSalesDataField(scope.$index, 'add')"
                                            plain>
                                        </el-button>
                                    </template>
                                </el-table-column>
                            </el-table>
                            
                            <!-- JSON 编辑器 -->
                            <div class="json-editor-container">
                                <div class="json-editor-header">
                                    <span>JSON 视图</span>
                                    <el-button 
                                        type="text" 
                                        size="small" 
                                        @click="updateSalesDataFromJson('add')"
                                        :disabled="!addSalesDataJsonValid">
                                        更新到表单
                                    </el-button>
                                </div>
                                <el-input
                                    type="textarea"
                                    v-model="addSalesDataJson"
                                    :rows="6"
                                    placeholder='输入JSON格式数据，如：{"price": 299000, "stock": 100}'
                                    @input="validateSalesDataJson('add')"
                                    :class="{ 'json-error': !addSalesDataJsonValid }">
                                </el-input>
                                <div v-if="!addSalesDataJsonValid" class="json-error-message">
                                    <i class="el-icon-error"></i>
                                    JSON格式错误，请检查
                                </div>
                            </div>
                        </div>
                    </el-form-item>
                </el-form>
            </div>

            <template #footer>
                <div style="flex: auto; padding: 20px;">
                    <el-button @click="handleAddCancel" style="width: 48%;">取消</el-button>
                    <el-button type="primary" @click="handleAddSubmit" :loading="addLoading" style="width: 48%;">
                        {{ addLoading ? '提交中...' : '确认添加' }}
                    </el-button>
                </div>
            </template>
        </el-drawer>

        <!-- 编辑配置对话框 -->
        <el-dialog title="编辑配置信息" v-model="updateDialog" width="60%" center>
            <el-form :model="updateForm" :rules="updateRules" ref="updateFormRef" label-width="100px">
                <!-- 车名 -->
                <el-form-item label="车名" prop="carName">
                    <el-input v-model="updateForm.carName" placeholder="请输入车名" clearable maxlength="50"
                        show-word-limit></el-input>
                </el-form-item>

                <!-- 类型 -->
                <el-form-item label="类型" prop="type">
                    <el-input v-model="updateForm.type" placeholder="请输入配置类型" clearable maxlength="50"
                        show-word-limit></el-input>
                </el-form-item>

                <el-form-item label="描述" prop="description">
                    <el-input v-model="updateForm.description" type="textarea" :rows="3" placeholder="请输入配置描述"
                        maxlength="200" show-word-limit resize="none"></el-input>
                </el-form-item>

                <el-form-item label="链接" prop="href">
                    <el-input v-model="updateForm.href" type="textarea" :rows="3" placeholder="请输入链接" maxlength="500"
                        show-word-limit resize="none"></el-input>
                </el-form-item>

                <el-form-item label="状态" prop="status">
                    <el-radio-group v-model="updateForm.status">
                        <el-radio :label="1">已启用</el-radio>
                        <el-radio :label="0">已禁用</el-radio>
                    </el-radio-group>
                </el-form-item>

                <!-- 封面图片上传 -->
                <el-form-item label="图片" prop="imageURL">
                    <div class="image-upload-container">
                        <el-upload class="avatar-uploader" action="#" :show-file-list="false"
                            :before-upload="beforeImageUpload" :http-request="handleUpdateImageUpload"
                            :disabled="updateUploadLoading">
                            <div v-if="updateForm.imageURL" class="image-preview-wrapper">
                                <el-image :src="updateForm.imageURL" fit="cover" class="preview-image"
                                    :preview-src-list="[updateForm.imageURL]">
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
                                        <el-button type="text" size="small" @click.stop="updateForm.imageURL = ''" icon="el-icon-delete">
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
                                    <div>点击上传图片</div>
                                </div>
                            </div>
                        </el-upload>

                        <div class="upload-tips">
                            <div>建议尺寸：500x500像素</div>
                            <div>支持 JPG、PNG 格式，大小不超过 2MB</div>
                        </div>
                    </div>
                </el-form-item>

                <!-- 销售数据编辑 -->
                <el-form-item label="销售数据" prop="salesData">
                    <div class="sales-data-editor">
                        <div class="sales-data-header">
                            <span class="title">销售数据字段</span>
                            <el-button type="primary" size="small" @click="addSalesDataField('update')" icon="el-icon-plus">
                                添加字段
                            </el-button>
                        </div>
                        
                        <div v-if="updateSalesDataFields.length === 0" class="empty-sales-data">
                            <i class="el-icon-warning"></i>
                            <span>暂无销售数据字段，点击上方按钮添加</span>
                        </div>
                        
                        <el-table :data="updateSalesDataFields" border size="small" class="sales-data-table">
                            <el-table-column label="字段名" width="150">
                                <template #default="scope">
                                    <el-input v-model="scope.row.key" placeholder="请输入字段名" size="small" @blur="updateSalesDataFromFields('update')"></el-input>
                                </template>
                            </el-table-column>
                            <el-table-column label="字段值" min-width="200">
                                <template #default="scope">
                                    <el-input 
                                        v-model="scope.row.value" 
                                        placeholder="请输入字段值" 
                                        size="small"
                                        @blur="handleSalesDataValueChange(scope.row, 'update')">
                                    </el-input>
                                </template>
                            </el-table-column>
                            <el-table-column label="操作" width="80">
                                <template #default="scope">
                                    <el-button 
                                        type="danger" 
                                        size="small" 
                                        icon="el-icon-delete" 
                                        @click="removeSalesDataField(scope.$index, 'update')"
                                        plain>
                                    </el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                        
                        <!-- JSON 编辑器 -->
                        <div class="json-editor-container">
                            <div class="json-editor-header">
                                <span>JSON 视图</span>
                                <el-button 
                                    type="text" 
                                    size="small" 
                                    @click="updateSalesDataFromJson('update')"
                                    :disabled="!updateSalesDataJsonValid">
                                    更新到表单
                                </el-button>
                            </div>
                            <el-input
                                type="textarea"
                                v-model="updateSalesDataJson"
                                :rows="6"
                                placeholder='输入JSON格式数据，如：{"price": 299000, "stock": 100}'
                                @input="validateSalesDataJson('update')"
                                :class="{ 'json-error': !updateSalesDataJsonValid }">
                            </el-input>
                            <div v-if="!updateSalesDataJsonValid" class="json-error-message">
                                <i class="el-icon-error"></i>
                                JSON格式错误，请检查
                            </div>
                        </div>
                    </div>
                </el-form-item>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="updateDialog = false">取消</el-button>
                    <el-button type="primary" @click="handleUpdateSubmit" :loading="updateLoading">立即更新</el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 销售数据详情对话框 -->
        <el-dialog v-model="salesDataDetailDialog" title="销售数据详情" width="500px">
            <div class="sales-data-detail">
                <div v-if="currentSalesData && Object.keys(currentSalesData).length > 0">
                    <div v-for="(value, key) in currentSalesData" :key="key" class="detail-item">
                        <div class="detail-key">{{ key }}</div>
                        <div class="detail-value">
                            <template v-if="typeof value === 'object'">
                                <pre>{{ JSON.stringify(value, null, 2) }}</pre>
                            </template>
                            <template v-else>
                                {{ value }}
                            </template>
                        </div>
                    </div>
                </div>
                <div v-else class="no-detail-data">
                    <i class="el-icon-info"></i>
                    <span>暂无销售数据</span>
                </div>
            </div>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="salesDataDetailDialog = false">关闭</el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import { uploadImage } from '@/api/upload'
import { useAuthStore } from '@/utils/auth'
import { getConfigList, updateConfig, addConfig, deleteConfig } from '@/api/config'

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
            salesDataDetailDialog: false,
            currentSalesData: null,

            // 销售数据相关
            addSalesDataFields: [],
            updateSalesDataFields: [],
            addSalesDataJson: '',
            updateSalesDataJson: '',
            addSalesDataJsonValid: true,
            updateSalesDataJsonValid: true,

            formInline: {
                filterForm: {
                    decription: '',
                    status: '',
                    type: '',
                    carName: '',
                    salesDataKey: '',
                    salesDataValue: ''
                }
            },
            addForm: {
                carName: '',
                type: '',
                description: '',
                href: '',
                status: 1,
                imageURL: '',
                salesData: {}
            },
            updateForm: {
                id: '',
                type: '',
                description: '',
                href: '',
                status: 1,
                imageURL: '',
                carName: '',
                salesData: {}
            },
            addRules: {
                carName: [
                    { required: false, message: '请输入车名', trigger: 'blur' }
                ],
                type: [
                    { required: true, message: '请输入配置类型', trigger: 'blur' },
                    { min: 2, max: 50, message: '配置类型长度在 2 到 50 个字符', trigger: 'blur' }
                ],
                description: [
                    { required: true, message: '请输入配置描述', trigger: 'blur' },
                    { min: 2, max: 200, message: '配置描述长度在 2 到 200 个字符', trigger: 'blur' }
                ]
            },
            updateRules: {
                carName: [
                    { required: false, message: '请输入车名', trigger: 'blur' }
                ],
                type: [
                    { required: true, message: '请输入配置类型', trigger: 'blur' },
                    { min: 2, max: 50, message: '配置类型长度在 2 到 50 个字符', trigger: 'blur' }
                ],
                description: [
                    { required: true, message: '请输入配置描述', trigger: 'blur' },
                    { min: 2, max: 200, message: '配置描述长度在 2 到 200 个字符', trigger: 'blur' }
                ]
            },
            headers: {
                'Authorization': ''
            }
        }
    },
    created() {
        this.fetchData()
        const authStore = useAuthStore()
        this.headers.Authorization = authStore.userToken
    },
    methods: {
        fetchData() {
            this.listLoading = true

            // 构建查询参数
            const queryParams = {
                pageNum: this.pageNum,
                pageSize: this.pageSize,
                filterForm: { ...this.formInline.filterForm }
            }

            // 清理空值
            Object.keys(queryParams.filterForm).forEach(key => {
                if (queryParams.filterForm[key] === '') {
                    delete queryParams.filterForm[key]
                }
            })

            getConfigList(queryParams).then(response => {
                this.list = response.data?.rows || []
                this.total = response.data?.total || 0
                
                // 确保 salesData 是 JSONObject
                this.list.forEach(item => {
                    if (item.salesData && typeof item.salesData === 'string') {
                        try {
                            item.salesData = JSON.parse(item.salesData)
                        } catch (e) {
                            item.salesData = {}
                        }
                    } else if (!item.salesData) {
                        item.salesData = {}
                    }
                })
            }).catch(error => {
                this.$message.error('数据加载失败: ' + (error.message || '未知错误'))
                console.error('错误详情:', error)
            }).finally(() => {
                this.listLoading = false
            })
        },

        // 销售数据相关方法
        initSalesDataFields(type) {
            const fields = []
            const salesData = type === 'add' ? this.addForm.salesData : this.updateForm.salesData
            
            if (salesData && typeof salesData === 'object') {
                Object.keys(salesData).forEach(key => {
                    let value = salesData[key]
                    // 如果是对象，转换为 JSON 字符串
                    if (typeof value === 'object') {
                        value = JSON.stringify(value)
                    }
                    fields.push({ key, value })
                })
            }
            
            return fields
        },

        addSalesDataField(type) {
            if (type === 'add') {
                this.addSalesDataFields.push({ key: '', value: '' })
            } else {
                this.updateSalesDataFields.push({ key: '', value: '' })
            }
        },

        removeSalesDataField(index, type) {
            if (type === 'add') {
                this.addSalesDataFields.splice(index, 1)
                this.updateSalesDataFromFields('add')
            } else {
                this.updateSalesDataFields.splice(index, 1)
                this.updateSalesDataFromFields('update')
            }
        },

        handleSalesDataValueChange(row, type) {
            // 尝试解析为 JSON 对象
            try {
                const parsed = JSON.parse(row.value)
                if (typeof parsed === 'object') {
                    row.parsedValue = parsed
                }
            } catch (e) {
                // 如果不是 JSON，保持原样
                row.parsedValue = row.value
            }
            
            this.updateSalesDataFromFields(type)
        },

        updateSalesDataFromFields(type) {
            const salesData = {}
            const fields = type === 'add' ? this.addSalesDataFields : this.updateSalesDataFields
            
            fields.forEach(field => {
                if (field.key.trim()) {
                    // 尝试使用解析后的值，如果没有则使用原始值
                    let value = field.parsedValue !== undefined ? field.parsedValue : field.value
                    
                    // 如果值是字符串且看起来像 JSON，尝试解析
                    if (typeof value === 'string') {
                        try {
                            const parsed = JSON.parse(value)
                            if (typeof parsed === 'object') {
                                value = parsed
                            }
                        } catch (e) {
                            // 保持原字符串
                        }
                    }
                    
                    salesData[field.key.trim()] = value
                }
            })
            
            if (type === 'add') {
                this.addForm.salesData = salesData
                this.updateSalesDataJsonFromObject(salesData, 'add')
            } else {
                this.updateForm.salesData = salesData
                this.updateSalesDataJsonFromObject(salesData, 'update')
            }
        },

        updateSalesDataJsonFromObject(obj, type) {
            try {
                const jsonString = JSON.stringify(obj, null, 2)
                if (type === 'add') {
                    this.addSalesDataJson = jsonString
                    this.addSalesDataJsonValid = true
                } else {
                    this.updateSalesDataJson = jsonString
                    this.updateSalesDataJsonValid = true
                }
            } catch (e) {
                if (type === 'add') {
                    this.addSalesDataJsonValid = false
                } else {
                    this.updateSalesDataJsonValid = false
                }
            }
        },

        validateSalesDataJson(type) {
            const jsonStr = type === 'add' ? this.addSalesDataJson : this.updateSalesDataJson
            
            if (!jsonStr.trim()) {
                if (type === 'add') {
                    this.addSalesDataJsonValid = true
                } else {
                    this.updateSalesDataJsonValid = true
                }
                return
            }
            
            try {
                JSON.parse(jsonStr)
                if (type === 'add') {
                    this.addSalesDataJsonValid = true
                } else {
                    this.updateSalesDataJsonValid = true
                }
            } catch (e) {
                if (type === 'add') {
                    this.addSalesDataJsonValid = false
                } else {
                    this.updateSalesDataJsonValid = false
                }
            }
        },

        updateSalesDataFromJson(type) {
            try {
                const jsonStr = type === 'add' ? this.addSalesDataJson : this.updateSalesDataJson
                const parsedData = JSON.parse(jsonStr)
                
                // 更新表单数据
                if (type === 'add') {
                    this.addForm.salesData = parsedData
                    this.addSalesDataFields = this.initSalesDataFields('add')
                } else {
                    this.updateForm.salesData = parsedData
                    this.updateSalesDataFields = this.initSalesDataFields('update')
                }
                
                this.$message.success('销售数据更新成功')
            } catch (e) {
                this.$message.error('JSON 解析失败：' + e.message)
            }
        },

        showSalesDataDetail(salesData) {
            this.currentSalesData = salesData || {}
            this.salesDataDetailDialog = true
        },

        // 优化后的数据转换方法
        transformSalesDataForSubmit(salesData) {
            if (!salesData || typeof salesData !== 'object') {
                return {}
            }
            
            // 深度复制对象，避免引用问题
            const result = JSON.parse(JSON.stringify(salesData))
            
            // 遍历对象，处理各种值类型
            Object.keys(result).forEach(key => {
                let value = result[key]
                
                // 处理数字类型：确保数值类型正确
                if (typeof value === 'string') {
                    // 如果是数字字符串，转换为数字
                    if (!isNaN(value) && value.trim() !== '') {
                        const numValue = Number(value)
                        if (!isNaN(numValue)) {
                            value = numValue
                        }
                    }
                    
                    // 处理布尔类型
                    if (value === 'true') {
                        value = true
                    } else if (value === 'false') {
                        value = false
                    }
                    
                    // 处理空字符串
                    if (value === '') {
                        delete result[key]
                        return
                    }
                }
                
                // 更新值
                result[key] = value
                
                // 处理null和undefined
                if (value === null || value === undefined) {
                    delete result[key]
                }
            })
            
            return result
        },

        // 确保销售数据格式正确
        ensureSalesDataFormat(row) {
            let salesData = row.salesData || {}
            
            // 如果 salesData 是字符串，解析为对象
            if (typeof salesData === 'string') {
                try {
                    salesData = JSON.parse(salesData)
                } catch (e) {
                    console.warn('解析 salesData 失败:', e)
                    salesData = {}
                }
            }
            
            // 确保是对象
            if (typeof salesData !== 'object' || salesData === null) {
                salesData = {}
            }
            
            return salesData
        },

        // 获取状态显示文本
        getStatusText(status) {
            const statusMap = {
                1: '已启用',
                0: '已禁用',
            }
            return statusMap[status] || '未知'
        },

        // 获取状态标签类型
        getStatusType(status) {
            const typeMap = {
                0: 'info',
                1: 'success',
            }
            return typeMap[status] || 'info'
        },

        // 获取状态标签效果
        getStatusEffect(status) {
            return status === 1 ? 'dark' : 'plain'
        },

        // 分页处理
        handleSizeChange(pageSize) {
            this.pageSize = pageSize
            this.fetchData()
        },

        handleCurrentChange(pageNum) {
            this.pageNum = pageNum
            this.fetchData()
        },

        // 查询
        findByLike() {
            this.pageNum = 1
            this.fetchData()
        },

        // 排序处理
        handleSortChange(sort) {
            console.log('排序:', sort.prop, sort.order)
        },

        // 序号计算方法
        indexMethod(index) {
            return (this.pageNum - 1) * this.pageSize + index + 1
        },

        // 图片上传相关方法
        beforeImageUpload(file) {
            const isImage = file.type.startsWith('image/')
            const isLt2M = file.size / 1024 / 1024 < 2

            if (!isImage) {
                this.$message.error('只能上传图片文件')
            }
            if (!isLt2M) {
                this.$message.error('图片大小不能超过 2MB')
            }

            return isImage && isLt2M
        },

        handleImageUpload(options) {
            const { file } = options
            this.uploadLoading = true

            uploadImage(file).then(response => {
                if (response.code === 200) {
                    this.addForm.imageURL = response.data
                    this.$message.success('图片上传成功')
                } else {
                    this.$message.error(response.msg || '图片上传失败')
                }
            }).catch(error => {
                this.$message.error('上传失败: ' + (error.message || '未知错误'))
                console.error('上传错误:', error)
            }).finally(() => {
                this.uploadLoading = false
            })
        },

        handleReplaceImage() {
            const fileInput = document.createElement('input')
            fileInput.type = 'file'
            fileInput.accept = 'image/*'
            fileInput.onchange = (e) => {
                const file = e.target.files[0]
                if (file && this.beforeImageUpload(file)) {
                    this.handleImageUpload({ file })
                }
            }
            fileInput.click()
        },

        // 编辑配置
        handleEdit(row) {
            console.log('编辑行数据:', row)
            
            // 确保 salesData 格式正确
            const salesData = this.ensureSalesDataFormat(row)
            
            this.updateForm = {
                id: row.id,
                type: row.type || '',
                description: row.description || '',
                href: row.href || '',
                status: row.status || 1,
                imageURL: row.imageURL || '',
                carName: row.carName || '',
                salesData: salesData
            }
            
            // 初始化销售数据编辑字段
            this.updateSalesDataFields = this.initSalesDataFields('update')
            this.updateSalesDataJsonFromObject(this.updateForm.salesData, 'update')
            
            this.updateDialog = true
            this.$nextTick(() => {
                this.$refs.updateFormRef?.clearValidate()
            })
        },

        handleUpdateImageUpload(options) {
            const { file } = options
            this.updateUploadLoading = true

            uploadImage(file).then(response => {
                if (response.code === 200) {
                    this.updateForm.imageURL = response.data
                    this.$message.success('图片上传成功')
                } else {
                    this.$message.error(response.msg || '图片上传失败')
                }
            }).catch(error => {
                this.$message.error('上传失败: ' + (error.message || '未知错误'))
                console.error('上传错误:', error)
            }).finally(() => {
                this.updateUploadLoading = false
            })
        },

        handleUpdateReplaceImage() {
            const fileInput = document.createElement('input')
            fileInput.type = 'file'
            fileInput.accept = 'image/*'
            fileInput.onchange = (e) => {
                const file = e.target.files[0]
                if (file && this.beforeImageUpload(file)) {
                    this.handleUpdateImageUpload({ file })
                }
            }
            fileInput.click()
        },

        // // 提交编辑 - 优化后的方法
        // handleUpdateSubmit() {
        //     this.$refs.updateFormRef.validate((valid) => {
        //         if (valid) {
        //             this.updateLoading = true
                    
        //             // 转换销售数据格式
        //             const transformedSalesData = this.transformSalesDataForSubmit(this.updateForm.salesData)
                    
        //             // 构建提交数据
        //             const submitData = {
        //                 id: this.updateForm.id,
        //                 carName: this.updateForm.carName,
        //                 type: this.updateForm.type,
        //                 description: this.updateForm.description,
        //                 href: this.updateForm.href,
        //                 status: this.updateForm.status,
        //                 imageURL: this.updateForm.imageURL,
        //                 // 传递处理后的销售数据
        //                 salesData: transformedSalesData
        //             }
                    
        //             console.log('提交的编辑数据:', JSON.stringify(submitData, null, 2))
                    
        //             updateConfig(submitData).then(response => {
        //                 console.log('编辑配置响应:', response)
        //                 if (response.code === 200) {
        //                     this.$message.success('配置更新成功')
        //                     this.updateDialog = false
        //                     this.fetchData()
        //                 } else {
        //                     this.$message.error(response.msg || '更新失败')
        //                 }
        //             }).catch(error => {
        //                 console.error('编辑配置错误:', error)
        //                 this.$message.error('更新失败: ' + (error.message || '未知错误'))
        //             }).finally(() => {
        //                 this.updateLoading = false
        //             })
        //         } else {
        //             this.$message.warning('请完善表单信息')
        //         }
        //     })
        // },
handleUpdateSubmit() {
    this.$refs.updateFormRef.validate((valid) => {
        if (valid) {
            this.updateLoading = true
            
            // 转换销售数据格式
            const transformedSalesData = this.transformSalesDataForSubmit(this.updateForm.salesData)
            
            // 构建提交数据
            const submitData = {
                id: this.updateForm.id,
                carName: this.updateForm.carName,
                type: this.updateForm.type,
                description: this.updateForm.description,
                href: this.updateForm.href,
                status: this.updateForm.status,
                imageURL: this.updateForm.imageURL,
                // 传递处理后的销售数据
                salesData: transformedSalesData
            }
            
            // 调试输出
            console.log('=== 前端提交数据调试 ===')
            console.log('原始 salesData:', this.updateForm.salesData)
            console.log('转换后 salesData:', transformedSalesData)
            console.log('完整提交数据:', JSON.stringify(submitData, null, 2))
            console.log('salesData 类型:', typeof transformedSalesData)
            console.log('salesData 值:', transformedSalesData)
            console.log('salesData 长度:', Object.keys(transformedSalesData).length)
            
            updateConfig(submitData).then(response => {
                console.log('编辑配置响应:', response)
                if (response.code === 200) {
                    this.$message.success('配置更新成功')
                    this.updateDialog = false
                    this.fetchData()
                } else {
                    this.$message.error(response.msg || '更新失败')
                }
            }).catch(error => {
                console.error('编辑配置错误:', error)
                this.$message.error('更新失败: ' + (error.message || '未知错误'))
            }).finally(() => {
                this.updateLoading = false
            })
        } else {
            this.$message.warning('请完善表单信息')
        }
    })
},
        // 删除配置
        handleDelete(row) {
            this.$confirm(`确定要删除配置 "${row.type}" 吗?`, '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
                customClass: 'delete-confirm-dialog'
            }).then(() => {
                deleteConfig(row.id).then(response => {
                    if (response.code === 200) {
                        this.$message.success('删除成功')
                        this.fetchData()
                    } else {
                        this.$message.error(response.msg || '删除失败')
                    }
                }).catch(error => {
                    this.$message.error('删除失败: ' + (error.message || '未知错误'))
                })
            }).catch(() => {
                this.$message.info('已取消操作')
            })
        },

        // 添加相关方法
        handleAdd() {
            this.addDrawer = true
            this.$nextTick(() => {
                this.resetAddForm()
            })
        },

        resetAddForm() {
            this.addForm = {
                carName: '',
                type: '',
                description: '',
                href: '',
                status: 1,
                imageURL: '',
                salesData: {}
            }
            this.addSalesDataFields = []
            this.addSalesDataJson = ''
            this.addSalesDataJsonValid = true
            this.uploadLoading = false
            this.addLoading = false
            this.$refs.addFormRef?.clearValidate()
        },

        handleAddCancel() {
            this.addDrawer = false
            this.resetAddForm()
        },

        // 提交添加 - 优化后的方法
        handleAddSubmit() {
            this.$refs.addFormRef.validate((valid) => {
                if (valid) {
                    this.addLoading = true
                    
                    // 转换销售数据格式
                    const transformedSalesData = this.transformSalesDataForSubmit(this.addForm.salesData)
                    
                    // 构建提交数据
                    const submitData = {
                        carName: this.addForm.carName,
                        type: this.addForm.type,
                        description: this.addForm.description,
                        href: this.addForm.href,
                        status: this.addForm.status,
                        imageURL: this.addForm.imageURL,
                        // 传递处理后的销售数据
                        salesData: transformedSalesData
                    }
                    
                    console.log('提交的添加数据:', JSON.stringify(submitData, null, 2))
                    
                    addConfig(submitData).then(response => {
                        console.log('添加配置响应:', response)
                        if (response.code === 200) {
                            this.$message.success('配置添加成功')
                            this.addDrawer = false
                            this.fetchData()
                            this.resetAddForm()
                        } else {
                            this.$message.error(response.msg || '添加失败')
                        }
                    }).catch(error => {
                        console.error('添加配置错误:', error)
                        this.$message.error('添加失败: ' + (error.message || '未知错误'))
                    }).finally(() => {
                        this.addLoading = false
                    })
                } else {
                    this.$message.warning('请完善表单信息')
                }
            })
        }
    }
}
</script>

<style lang="scss" scoped>
.product-container {
    padding: 20px;

    .search-card {
        margin-bottom: 20px;

        ::v-deep .el-card__body {
            padding: 20px;
        }

        .el-form-item {
            margin-bottom: 0;
        }
    }

    .table-card {
        ::v-deep .el-card__body {
            padding: 0;
        }

        .el-table {
            font-size: 14px;

            th {
                background-color: #f5f7fa;
            }
            
            // 销售数据单元格样式
            .sales-data-cell {
                .el-tag {
                    cursor: pointer;
                    transition: all 0.3s;
                    
                    &:hover {
                        transform: scale(1.05);
                        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
                    }
                }
                
                .no-data {
                    color: #909399;
                    font-size: 12px;
                }
            }
        }

        .pagination-container {
            padding: 16px;
            text-align: right;
        }
    }
}

// 销售数据相关样式
.sales-data-popover {
    max-height: 300px;
    overflow-y: auto;
    
    .sales-data-item {
        display: flex;
        padding: 8px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
            border-bottom: none;
        }
        
        .sales-key {
            font-weight: bold;
            min-width: 100px;
            color: #303133;
        }
        
        .sales-value {
            flex: 1;
            color: #606266;
            word-break: break-all;
            padding-left: 10px;
        }
    }
}

.sales-data-editor {
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    padding: 15px;
    background: #fafafa;
    
    .sales-data-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
        
        .title {
            font-weight: bold;
            color: #303133;
        }
    }
    
    .empty-sales-data {
        text-align: center;
        padding: 20px;
        color: #909399;
        
        i {
            font-size: 20px;
            margin-bottom: 8px;
            display: block;
        }
    }
    
    .sales-data-table {
        margin-bottom: 15px;
        
        ::v-deep .el-table__row {
            background: #fff;
        }
    }
    
    .json-editor-container {
        margin-top: 15px;
        
        .json-editor-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 8px;
            
            span {
                font-weight: bold;
                color: #303133;
            }
        }
        
        .json-error {
            ::v-deep .el-textarea__inner {
                border-color: #f56c6c;
            }
        }
        
        .json-error-message {
            color: #f56c6c;
            font-size: 12px;
            margin-top: 5px;
            
            i {
                margin-right: 5px;
            }
        }
    }
}

.sales-data-detail {
    max-height: 400px;
    overflow-y: auto;
    
    .detail-item {
        display: flex;
        margin-bottom: 12px;
        padding: 8px;
        background: #f5f7fa;
        border-radius: 4px;
        
        .detail-key {
            font-weight: bold;
            min-width: 120px;
            color: #303133;
        }
        
        .detail-value {
            flex: 1;
            color: #606266;
            
            pre {
                margin: 0;
                white-space: pre-wrap;
                word-break: break-word;
                background: #fff;
                padding: 8px;
                border-radius: 4px;
                border: 1px solid #e4e7ed;
            }
        }
    }
    
    .no-detail-data {
        text-align: center;
        padding: 40px;
        color: #909399;
        
        i {
            font-size: 24px;
            margin-bottom: 12px;
            display: block;
        }
    }
}

.drawer-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    border-bottom: 1px solid #e8e8e8;
}

.drawer-content {
    padding: 20px;
    height: calc(100% - 140px);
    overflow-y: auto;
}

.goods-form {
    .el-form-item {
        margin-bottom: 20px;

        &:last-child {
            margin-bottom: 0;
        }
    }
}

.image-upload-container {
    .avatar-uploader {
        width: 100%;
    }

    .image-preview-wrapper {
        position: relative;
        width: 150px;
        height: 150px;
        border: 1px solid #e8e8e8;
        border-radius: 6px;
        overflow: hidden;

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

                    &:hover {
                        background: rgba(255, 255, 255, 0.3);
                    }
                }
            }
        }
    }

    .upload-area {
        width: 150px;
        height: 150px;
        border: 1px dashed #dcdfe6;
        border-radius: 6px;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: border-color 0.3s;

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
            }
        }
    }

    .upload-tips {
        margin-top: 8px;
        color: #909399;
        font-size: 12px;
        line-height: 1.4;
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

/* 表格单元格样式优化 */
.title-cell,
.summary-cell {
    padding: 4px 0;
}

.title-text,
.summary-text {
    font-size: 14px;
    line-height: 1.4;
}

.author-text {
    font-size: 14px;
    color: #606266;
}

/* 封面图片样式 */
.cover-image {
    width: 60px;
    height: 40px;
    border-radius: 4px;
    cursor: pointer;
}

.image-cell {
    display: flex;
    justify-content: center;
    align-items: center;
}

.image-error,
.no-image {
    display: flex;
    flex-direction: column;
    align-items: center;
    color: #909399;
    font-size: 12px;
}

.image-error i,
.no-image i {
    font-size: 20px;
    margin-bottom: 4px;
}

/* 操作按钮样式 */
.action-buttons {
    display: flex;
    justify-content: center;
    gap: 8px;
}

.edit-btn,
.delete-btn {
    min-width: 60px;
}

.delete-confirm-dialog {
    .el-message-box__headerbtn {
        display: none;
    }

    .el-message-box__btns {
        text-align: center;

        .el-button {
            min-width: 100px;
            padding: 10px 20px;

            &--danger {
                background-color: #f56c6c;
                border-color: #f56c6c;
                color: white;

                &:hover {
                    background-color: #f78989;
                    border-color: #f78989;
                }
            }
        }
    }
}

// 响应式调整
@media (max-width: 768px) {
    .drawer-content {
        padding: 15px;
    }

    .goods-form {
        .el-form-item {
            margin-bottom: 15px;
        }
    }
    
    .sales-data-editor {
        padding: 10px;
    }
    
    .sales-data-detail {
        .detail-item {
            flex-direction: column;
            
            .detail-key {
                min-width: auto;
                margin-bottom: 5px;
            }
        }
    }
}
</style>