<template>
    <div class="product-container">
        <!-- 顶部卡片式搜索框 -->
        <el-card shadow="hover" class="search-card">
            <el-form :inline="true" :model="formInline" class="demo-form-inline">
                <el-form-item label="品牌" prop="brand">
                    <el-input placeholder="请输入品牌" v-model="formInline.filterForm.brand" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>
                <el-form-item label="型号" prop="model">
                    <el-input placeholder="请输入型号" v-model="formInline.filterForm.model" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select v-model="formInline.filterForm.status" placeholder="请选择状态" clearable @change="findByLike"
                        @clear="findByLike">
                        <el-option label="已上架" :value="1"></el-option>
                        <el-option label="已下架" :value="0"></el-option>
                    </el-select>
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
                
                <el-table-column type="index" label="序号" width="60" align="center"
                    :index="indexMethod"></el-table-column>

                <el-table-column prop="brand" label="品牌" min-width="120" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="brand-cell">
                            <span class="brand-text">{{ scope.row.brand || '无品牌' }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="model" label="型号" min-width="120" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="model-cell">
                            <span class="model-text">{{ scope.row.model || '无型号' }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="price" label="价格" width="120" align="right">
                    <template #default="scope">
                        <span class="price-text">¥{{ formatPrice(scope.row.price) }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="year" label="生产年份" width="100" align="center">
                    <template #default="scope">
                        <span class="year-text">{{ scope.row.year || '-' }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="color" label="颜色" width="100" align="center">
                    <template #default="scope">
                        <span class="color-text">{{ scope.row.color || '无' }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="stockQuantity" label="库存" width="80" align="center">
                    <template #default="scope">
                        <el-tag :type="getStockType(scope.row.stockQuantity)" effect="plain">
                            {{ scope.row.stockQuantity || 0 }}
                        </el-tag>
                    </template>
                </el-table-column>

                <el-table-column prop="imageUrl" label="图片" width="100" align="center">
                    <template #default="scope">
                        <div class="image-cell">
                            <el-image v-if="scope.row.imageUrl" :src="scope.row.imageUrl"
                                :preview-src-list="[scope.row.imageUrl]" fit="cover" class="goods-image"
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
                                <span>无图片</span>
                            </div>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="status" label="状态" width="100" align="center">
                    <template #default="scope">
                        <el-tag :type="getStatusType(scope.row.status)" :effect="getStatusEffect(scope.row.status)">
                            {{ getStatusText(scope.row.status) }}
                        </el-tag>
                    </template>
                </el-table-column>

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

            <!-- 分页 -->
            <div class="pagination-container">
                <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
                    :current-page="pageNum" :page-sizes="[10, 20, 50, 100]" :page-size="pageSize"
                    layout="total, sizes, prev, pager, next, jumper" :total="total"></el-pagination>
            </div>
        </el-card>

        <!-- 添加车辆对话框 -->
        <el-drawer v-model="addDrawer" title="添加车辆" size="40%" :destroy-on-close="true" direction="rtl">
            <template #header>
                <div class="drawer-header">
                    <h3 style="margin: 0; color: #303133;">添加车辆</h3>
                    <el-button text @click="handleAddCancel">
                        <i class="el-icon-close"></i>
                    </el-button>
                </div>
            </template>

            <div class="drawer-content">
                <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="100px" label-position="left"
                    class="goods-form">
                    <el-form-item label="品牌" prop="brand">
                        <el-input v-model="addForm.brand" placeholder="请输入品牌" clearable maxlength="50"></el-input>
                    </el-form-item>

                    <el-form-item label="型号" prop="model">
                        <el-input v-model="addForm.model" placeholder="请输入型号" clearable maxlength="50"></el-input>
                    </el-form-item>

                    <el-form-item label="价格" prop="price">
                        <el-input-number v-model="addForm.price" :min="0" :precision="2" :step="0.1" 
                            placeholder="请输入价格" controls-position="right" style="width: 100%">
                            <template #prefix>¥</template>
                        </el-input-number>
                    </el-form-item>

                    <el-form-item label="生产年份" prop="year">
                        <el-input v-model="addForm.year" placeholder="请输入生产年份" clearable maxlength="4"></el-input>
                    </el-form-item>

                    <el-form-item label="颜色" prop="color">
                        <el-input v-model="addForm.color" placeholder="请输入颜色" clearable maxlength="20"></el-input>
                    </el-form-item>

                    <el-form-item label="库存数量" prop="stockQuantity">
                        <el-input-number v-model="addForm.stockQuantity" :min="0" :precision="0"
                            placeholder="请输入库存数量" controls-position="right" style="width: 100%"></el-input-number>
                    </el-form-item>

                    <el-form-item label="车辆状态" prop="status">
                        <el-radio-group v-model="addForm.status">
                            <el-radio :label="1">上架</el-radio>
                            <el-radio :label="0">下架</el-radio>
                        </el-radio-group>
                    </el-form-item>

                    <el-form-item label="车辆图片" prop="imageUrl">
                        <div class="image-upload-container">
                            <el-upload class="avatar-uploader" action="#" :show-file-list="false"
                                :before-upload="beforeImageUpload" :http-request="handleImageUpload"
                                :disabled="uploadLoading">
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
                                            <el-button type="text" size="small" @click.stop="handleReplaceImage"
                                                icon="el-icon-refresh">
                                                替换
                                            </el-button>
                                            <el-button type="text" size="small" @click.stop="addForm.imageUrl = ''"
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
                                        <div>点击上传车辆图片</div>
                                    </div>
                                </div>
                            </el-upload>

                            <div class="upload-tips">
                                <div>建议尺寸：500x500像素</div>
                                <div>支持 JPG、PNG 格式，大小不超过 2MB</div>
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

        <!-- 编辑车辆对话框 -->
        <el-dialog title="编辑车辆信息" v-model="updateDialog" width="50%" center>
            <el-form :model="updateForm" :rules="updateRules" ref="updateFormRef" label-width="100px">
                <el-form-item label="品牌" prop="brand">
                    <el-input v-model="updateForm.brand" placeholder="请输入品牌" clearable maxlength="50"></el-input>
                </el-form-item>
                <el-form-item label="型号" prop="model">
                    <el-input v-model="updateForm.model" placeholder="请输入型号" clearable maxlength="50"></el-input>
                </el-form-item>
                <el-form-item label="价格" prop="price">
                    <el-input-number v-model="updateForm.price" :min="0" :precision="2" :step="0.1"
                        placeholder="请输入价格" controls-position="right" style="width: 100%">
                        <template #prefix>¥</template>
                    </el-input-number>
                </el-form-item>
                <el-form-item label="生产年份" prop="year">
                    <el-input v-model="updateForm.year" placeholder="请输入生产年份" clearable maxlength="4"></el-input>
                </el-form-item>
                <el-form-item label="颜色" prop="color">
                    <el-input v-model="updateForm.color" placeholder="请输入颜色" clearable maxlength="20"></el-input>
                </el-form-item>
                <el-form-item label="库存数量" prop="stockQuantity">
                    <el-input-number v-model="updateForm.stockQuantity" :min="0" :precision="0"
                        placeholder="请输入库存数量" controls-position="right" style="width: 100%"></el-input-number>
                </el-form-item>
                <el-form-item label="车辆状态" prop="status">
                    <el-radio-group v-model="updateForm.status">
                        <el-radio :label="1">上架</el-radio>
                        <el-radio :label="0">下架</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="车辆图片">
                    <div class="image-upload-container">
                        <el-upload class="avatar-uploader" action="#" :show-file-list="false"
                            :before-upload="beforeImageUpload" :http-request="handleUpdateImageUpload"
                            :disabled="updateUploadLoading">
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
                                        <el-button type="text" size="small" @click.stop="handleUpdateReplaceImage"
                                            icon="el-icon-refresh">
                                            替换
                                        </el-button>
                                        <el-button type="text" size="small" @click.stop="updateForm.imageUrl = ''"
                                            icon="el-icon-delete">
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
                                    <div>点击上传车辆图片</div>
                                </div>
                            </div>
                        </el-upload>
                        <div class="upload-tips">
                            <div>建议尺寸：500x500像素</div>
                            <div>支持 JPG、PNG 格式，大小不超过 2MB</div>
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
    </div>
</template>

<script>
import { uploadImage } from '@/api/upload'
import { useAuthStore } from '@/utils/auth'
import { getProductList, addProduct, deleteProduct, updateProduct } from '@/api/carproduct'

export default {
    data() {
        return {
            list: null,
            listLoading: true,
            total: 0,
            pageNum: 1,
            pageSize: 10,
            addDrawer: false,
            addLoading: false,
            uploadLoading: false,
            updateDialog: false,
            updateLoading: false,
            updateUploadLoading: false,

            formInline: {
                filterForm: {
                    brand: '',
                    model: '',
                    status: ''
                }
            },
            addForm: {
                brand: '',
                model: '',
                price: 0,
                year: '',
                color: '',
                stockQuantity: 0,
                imageUrl: '',
                status: 1
            },
            updateForm: {
                id: '',
                brand: '',
                model: '',
                price: 0,
                year: '',
                color: '',
                stockQuantity: 0,
                imageUrl: '',
                status: 1
            },
            addRules: {
                brand: [
                    { required: true, message: '请输入品牌', trigger: 'blur' },
                    { min: 1, max: 50, message: '品牌长度在 1 到 50 个字符', trigger: 'blur' }
                ],
                model: [
                    { required: true, message: '请输入型号', trigger: 'blur' },
                    { min: 1, max: 50, message: '型号长度在 1 到 50 个字符', trigger: 'blur' }
                ],
                price: [
                    { required: true, message: '请输入价格', trigger: 'blur' },
                    { 
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('价格不能为负数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ],
                stockQuantity: [
                    { required: true, message: '请输入库存数量', trigger: 'blur' },
                    {
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('库存数量不能为负数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ]
            },
            updateRules: {
                brand: [
                    { required: true, message: '请输入品牌', trigger: 'blur' },
                    { min: 1, max: 50, message: '品牌长度在 1 到 50 个字符', trigger: 'blur' }
                ],
                model: [
                    { required: true, message: '请输入型号', trigger: 'blur' },
                    { min: 1, max: 50, message: '型号长度在 1 到 50 个字符', trigger: 'blur' }
                ],
                price: [
                    { required: true, message: '请输入价格', trigger: 'blur' },
                    { 
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('价格不能为负数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ],
                stockQuantity: [
                    { required: true, message: '请输入库存数量', trigger: 'blur' },
                    {
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('库存数量不能为负数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ]
            }
        }
    },
    created() {
        this.fetchData()
        const authStore = useAuthStore()
    },
    methods: {
        fetchData() {
            this.listLoading = true
            getProductList({
                pageNum: this.pageNum,
                pageSize: this.pageSize,
                filterForm: this.formInline.filterForm
            }).then(response => {
                console.log('完整响应结构:', response)
                this.list = response.data?.rows || []
                this.total = response.data?.total || 0
            }).catch(error => {
                this.$message.error('数据加载失败: ' + (error.message || '未知错误'))
                console.error('错误详情:', error)
            }).finally(() => {
                this.listLoading = false
            })
        },

        // 获取状态显示文本
        getStatusText(status) {
            const statusMap = {
                1: '已上架',
                0: '已下架',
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

        // 库存类型判断
        getStockType(stock) {
            if (stock > 10) return 'success';
            if (stock > 0) return 'warning';
            return 'danger';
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

        // 价格格式化
        formatPrice(price) {
            if (!price && price !== 0) return '0.00';
            return parseFloat(price).toFixed(2);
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
                    this.addForm.imageUrl = response.data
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

        // 编辑相关方法
        handleEdit(row) {
            this.updateForm = {
                id: row.id,
                brand: row.brand || '',
                model: row.model || '',
                price: row.price || 0,
                year: row.year || '',
                color: row.color || '',
                stockQuantity: row.stockQuantity || 0,
                imageUrl: row.imageUrl || '',
                status: row.status || 1
            }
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
                    this.updateForm.imageUrl = response.data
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

        handleUpdateSubmit() {
            this.$refs.updateFormRef.validate((valid) => {
                if (valid) {
                    this.updateLoading = true
                    updateProduct(this.updateForm).then(response => {
                        if (response.code === 200) {
                            this.$message.success('车辆更新成功')
                            this.updateDialog = false
                            this.fetchData()
                        } else {
                            this.$message.error(response.msg || '更新失败')
                        }
                    }).catch(error => {
                        this.$message.error('更新失败: ' + (error.message || '未知错误'))
                    }).finally(() => {
                        this.updateLoading = false
                    })
                } else {
                    this.$message.warning('请完善表单信息')
                }
            })
        },

        // 删除车辆
        handleDelete(row) {
            this.$confirm(`确定要删除品牌"${row.brand}"车辆 "${row.model}" 吗?`, '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
                customClass: 'delete-confirm-dialog'
            }).then(() => {
                deleteProduct(row.id).then(response => {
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
                brand: '',
                model: '',
                price: 0,
                year: '',
                color: '',
                stockQuantity: 0,
                imageUrl: '',
                status: 1
            }
            this.uploadLoading = false
            this.addLoading = false
            this.$refs.addFormRef?.clearValidate()
        },

        handleAddCancel() {
            this.addDrawer = false
            this.resetAddForm()
        },

        handleAddSubmit() {
            this.$refs.addFormRef.validate((valid) => {
                if (valid) {
                    this.addLoading = true
                    console.log('提交的添加数据:', this.addForm)
                    
                    addProduct(this.addForm).then(response => {
                        console.log('添加车辆响应:', response)
                        if (response.code === 200) {
                            this.$message.success('车辆添加成功')
                            this.addDrawer = false
                            this.fetchData()
                            this.resetAddForm()
                        } else {
                            this.$message.error(response.msg || '添加失败')
                        }
                    }).catch(error => {
                        console.error('添加车辆错误:', error)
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
        }

        .pagination-container {
            padding: 16px;
            text-align: right;
        }
    }
}

// 表格单元格样式优化
.brand-cell, .model-cell {
    padding: 4px 0;
}

.brand-text, .model-text, .year-text, .color-text {
    font-size: 14px;
    line-height: 1.4;
}

.price-text {
    font-size: 14px;
    font-weight: 600;
    color: #e6a23c;
}

// 图片样式
.goods-image {
    width: 50px;
    height: 40px;
    border-radius: 4px;
    cursor: pointer;
}

.image-cell {
    display: flex;
    justify-content: center;
    align-items: center;
}

.image-error, .no-image {
    display: flex;
    flex-direction: column;
    align-items: center;
    color: #909399;
    font-size: 12px;
}

.image-error i, .no-image i {
    font-size: 20px;
    margin-bottom: 4px;
}

// 操作按钮样式
.action-buttons {
    display: flex;
    justify-content: center;
    gap: 8px;
}

.edit-btn, .delete-btn {
    min-width: 60px;
}

// 其他样式保持不变...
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
}
</style>