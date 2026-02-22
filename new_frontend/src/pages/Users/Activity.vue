<template>
    <div class="activity-container">
        <!-- 顶部卡片式搜索框 -->
        <el-card shadow="hover" class="search-card">
            <el-form :inline="true" :model="formInline" class="demo-form-inline">
                <el-form-item label="活动名称" prop="name">
                    <el-input placeholder="请输入活动名称" v-model="formInline.filterForm.name" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>
                <el-form-item label="活动状态" prop="status">
                    <el-select v-model="formInline.filterForm.status" placeholder="请选择状态" clearable @change="findByLike"
                        @clear="findByLike">
                        <el-option label="未开始" :value="1"></el-option>
                        <el-option label="进行中" :value="2"></el-option>
                        <el-option label="已结束" :value="3"></el-option>
                        <el-option label="已取消" :value="0"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" icon="el-icon-search" @click="findByLike"
                        :loading="listLoading">查询</el-button>
                    <el-button type="primary" @click="handleAdd"> 添加活动 </el-button>
                </el-form-item>
            </el-form>
        </el-card>

        <!-- 主内容区卡片 -->
        <el-card shadow="never" class="table-card">
            <!-- 表格区域 -->
            <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading"
                :height="tableHeight" class="activity-table">

                <el-table-column type="index" label="序号" width="60" align="center"
                    :index="indexMethod"></el-table-column>

                <el-table-column prop="imageUrl" label="活动图片" width="100" align="center">
                    <template #default="scope">
                        <div class="image-cell">
                            <el-image v-if="scope.row.imageUrl" :src="scope.row.imageUrl"
                                :preview-src-list="getPreviewSrcList(scope.row)" fit="cover" class="activity-image"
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

                <el-table-column prop="name" label="活动名称" min-width="150" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="name-cell">
                            <span class="name-text">{{ scope.row.name || '无名称' }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="description" label="活动描述" min-width="180" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="description-cell">
                            <span class="description-text">{{ scope.row.description || '无描述' }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="startTime" label="开始时间" width="160" align="center">
                    <template #default="scope">
                        <span class="time-text">{{ formatTime(scope.row.startTime) }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="endTime" label="结束时间" width="160" align="center">
                    <template #default="scope">
                        <span class="time-text">{{ formatTime(scope.row.endTime) }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="location" label="活动地点" width="120" align="center" show-overflow-tooltip>
                    <template #default="scope">
                        <span class="location-text">{{ scope.row.location || '未设置' }}</span>
                    </template>
                </el-table-column>

                <el-table-column label="参与人数" width="120" align="center">
                    <template #default="scope">
                        <div class="participants-cell">
                            <el-tag
                                :type="getParticipantsType(scope.row.currentParticipants, scope.row.maxParticipants)"
                                effect="plain">
                                {{ scope.row.currentParticipants || 0 }}/{{ scope.row.maxParticipants || '∞' }}
                            </el-tag>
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

        <!-- 添加活动对话框 -->
        <el-drawer v-model="addDrawer" title="添加活动" size="45%" :destroy-on-close="true" direction="rtl">
            <template #header>
                <div class="drawer-header">
                    <h3 style="margin: 0; color: #303133;">添加活动</h3>
                    <el-button text @click="handleAddCancel">
                        <i class="el-icon-close"></i>
                    </el-button>
                </div>
            </template>

            <div class="drawer-content">
                <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="120px" label-position="right"
                    class="activity-form">
                    <el-form-item label="活动图片" prop="imageUrl">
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
                                        <i class="el-icon-plus avatar-uploader-icon"></i>
                                        <div class="upload-text">点击上传活动图片</div>
                                    </div>
                                </div>
                            </el-upload>

                            <div class="upload-tips">
                                <div>建议尺寸：800×600像素，支持JPG、PNG格式</div>
                                <div>图片大小不超过5MB，建议使用清晰的活动宣传图</div>
                            </div>
                        </div>
                    </el-form-item>

                    <el-form-item label="活动名称" prop="name">
                        <el-input v-model="addForm.name" placeholder="请输入活动名称" clearable maxlength="100"></el-input>
                    </el-form-item>

                    <el-form-item label="活动描述" prop="description">
                        <el-input type="textarea" v-model="addForm.description" placeholder="请输入活动描述" :rows="3"
                            maxlength="500" show-word-limit resize="none">
                        </el-input>
                    </el-form-item>

                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="开始时间" prop="startTime">
                                <el-date-picker v-model="addForm.startTime" type="datetime" placeholder="选择开始时间"
                                    format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"
                                    :picker-options="startTimePickerOptions" />
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="结束时间" prop="endTime">
                                <el-date-picker v-model="addForm.endTime" type="datetime" placeholder="选择结束时间"
                                    format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"
                                    :picker-options="endTimePickerOptions" />
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <el-form-item label="活动地点" prop="location">
                        <el-input v-model="addForm.location" placeholder="请输入活动地点" clearable maxlength="200"></el-input>
                    </el-form-item>

                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-form-item label="最大参与人数" prop="maxParticipants">
                                <el-input-number v-model="addForm.maxParticipants" :min="0" :max="9999" :precision="0"
                                    placeholder="请输入最大参与人数" controls-position="right" style="width: 100%">
                                </el-input-number>
                                <div class="form-tips">0表示不限制人数</div>
                            </el-form-item>
                        </el-col>
                        <el-col :span="12">
                            <el-form-item label="当前参与人数" prop="currentParticipants">
                                <el-input-number v-model="addForm.currentParticipants" :min="0"
                                    :max="addForm.maxParticipants || 9999" :precision="0" placeholder="请输入当前参与人数"
                                    controls-position="right" style="width: 100%"
                                    :disabled="addForm.maxParticipants === 0">
                                </el-input-number>
                            </el-form-item>
                        </el-col>
                    </el-row>
                </el-form>
            </div>

            <template #footer>
                <div style="flex: auto; padding: 20px; display: flex; justify-content: space-between;">
                    <el-button @click="handleAddCancel" style="width: 48%;">取消</el-button>
                    <el-button type="primary" @click="handleAddSubmit" :loading="addLoading" style="width: 48%;">
                        {{ addLoading ? '提交中...' : '确认添加' }}
                    </el-button>
                </div>
            </template>
        </el-drawer>

        <!-- 编辑活动对话框 -->
        <el-dialog title="编辑活动信息" v-model="updateDialog" width="50%" center>
            <el-form :model="updateForm" :rules="updateRules" ref="updateFormRef" label-width="120px">
                <el-form-item label="活动图片" prop="imageUrl">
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
                                    <i class="el-icon-plus avatar-uploader-icon"></i>
                                    <div class="upload-text">点击上传活动图片</div>
                                </div>
                            </div>
                        </el-upload>
                        <div class="upload-tips">
                            <div>建议尺寸：800×600像素，支持JPG、PNG格式</div>
                            <div>图片大小不超过5MB</div>
                        </div>
                    </div>
                </el-form-item>

                <el-form-item label="活动名称" prop="name">
                    <el-input v-model="updateForm.name" placeholder="请输入活动名称" clearable maxlength="100"></el-input>
                </el-form-item>

                <el-form-item label="活动描述" prop="description">
                    <el-input type="textarea" v-model="updateForm.description" placeholder="请输入活动描述" :rows="3"
                        maxlength="500" show-word-limit resize="none">
                    </el-input>
                </el-form-item>

                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="开始时间" prop="startTime">
                            <el-date-picker v-model="updateForm.startTime" type="datetime" placeholder="选择开始时间"
                                format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"
                                :picker-options="startTimePickerOptions" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="结束时间" prop="endTime">
                            <el-date-picker v-model="updateForm.endTime" type="datetime" placeholder="选择结束时间"
                                format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"
                                :picker-options="endTimePickerOptions" />
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-form-item label="活动地点" prop="location">
                    <el-input v-model="updateForm.location" placeholder="请输入活动地点" clearable maxlength="200"></el-input>
                </el-form-item>

                <el-form-item label="活动状态" prop="status">
                    <el-select v-model="updateForm.status" placeholder="请选择状态" style="width: 100%">
                        <el-option label="未开始" :value="1"></el-option>
                        <el-option label="进行中" :value="2"></el-option>
                        <el-option label="已结束" :value="3"></el-option>
                        <el-option label="已取消" :value="0"></el-option>
                    </el-select>
                </el-form-item>

                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="最大参与人数" prop="maxParticipants">
                            <el-input-number v-model="updateForm.maxParticipants" :min="0" :max="9999" :precision="0"
                                placeholder="请输入最大参与人数" controls-position="right" style="width: 100%">
                            </el-input-number>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="当前参与人数" prop="currentParticipants">
                            <el-input-number v-model="updateForm.currentParticipants" :min="0"
                                :max="updateForm.maxParticipants || 9999" :precision="0" placeholder="请输入当前参与人数"
                                controls-position="right" style="width: 100%"
                                :disabled="updateForm.maxParticipants === 0">
                            </el-input-number>
                        </el-form-item>
                    </el-col>
                </el-row>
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
import { uploadImage } from '@/api/upload1'
import { useAuthStore } from '@/utils/auth'
import { getActivityList, addActivity, deleteActivity, updateActivity } from '@/api/activity'

export default {
    data() {
        // 验证结束时间是否晚于开始时间
        const validateEndTime = (rule, value, callback) => {
            if (!value) {
                callback(new Error('请选择结束时间'));
                return;
            }
            if (this.addForm.startTime && value <= this.addForm.startTime) {
                callback(new Error('结束时间必须晚于开始时间'));
            } else {
                callback();
            }
        };

        // 验证当前参与人数是否超过最大参与人数
        const validateCurrentParticipants = (rule, value, callback) => {
            if (this.addForm.maxParticipants > 0 && value > this.addForm.maxParticipants) {
                callback(new Error('当前参与人数不能超过最大参与人数'));
            } else {
                callback();
            }
        };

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
                    name: '',
                    status: ''
                }
            },
            addForm: {
                name: '',
                description: '',
                startTime: '',
                endTime: '',
                location: '',
                maxParticipants: 0,
                currentParticipants: 0,
                imageUrl: ''
            },
            updateForm: {
                id: '',
                name: '',
                description: '',
                startTime: '',
                endTime: '',
                location: '',
                status: 1,
                maxParticipants: 0,
                currentParticipants: 0,
                imageUrl: ''
            },
            addRules: {
                name: [
                    { required: true, message: '请输入活动名称', trigger: 'blur' },
                    { min: 1, max: 100, message: '活动名称长度在 1 到 100 个字符', trigger: 'blur' }
                ],
                startTime: [
                    { required: true, message: '请选择开始时间', trigger: 'change' }
                ],
                endTime: [
                    { required: true, message: '请选择结束时间', trigger: 'change' },
                    { validator: validateEndTime, trigger: 'change' }
                ],
                maxParticipants: [
                    {
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('最大参与人数不能为负数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ],
                currentParticipants: [
                    {
                        validator: validateCurrentParticipants,
                        trigger: 'blur'
                    },
                    {
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('当前参与人数不能为负数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ]
            },
            updateRules: {
                name: [
                    { required: true, message: '请输入活动名称', trigger: 'blur' },
                    { min: 1, max: 100, message: '活动名称长度在 1 到 100 个字符', trigger: 'blur' }
                ],
                startTime: [
                    { required: true, message: '请选择开始时间', trigger: 'change' }
                ],
                endTime: [
                    { required: true, message: '请选择结束时间', trigger: 'change' }
                ],
                maxParticipants: [
                    {
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('最大参与人数不能为负数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ],
                currentParticipants: [
                    {
                        validator: (rule, value, callback) => {
                            if (value < 0) {
                                callback(new Error('当前参与人数不能为负数'));
                            } else if (this.updateForm.maxParticipants > 0 && value > this.updateForm.maxParticipants) {
                                callback(new Error('当前参与人数不能超过最大参与人数'));
                            } else {
                                callback();
                            }
                        },
                        trigger: 'blur'
                    }
                ]
            },
            // 时间选择器配置
            startTimePickerOptions: {
                disabledDate: (time) => {
                    if (this.addForm.endTime) {
                        return time.getTime() > new Date(this.addForm.endTime).getTime();
                    }
                    return false;
                }
            },
            endTimePickerOptions: {
                disabledDate: (time) => {
                    if (this.addForm.startTime) {
                        return time.getTime() < new Date(this.addForm.startTime).getTime();
                    }
                    return false;
                }
            }
        }
    },
    computed: {
        tableHeight() {
            // 根据窗口高度计算表格高度
            return window.innerHeight - 400 + 'px'
        }
    },
    created() {
        this.fetchData()
        const authStore = useAuthStore()
    },
    methods: {
        fetchData() {
            this.listLoading = true
            getActivityList({
                pageNum: this.pageNum,
                pageSize: this.pageSize,
                filterForm: this.formInline.filterForm
            }).then(response => {
                console.log('活动列表响应:', response)
                this.list = response.data?.rows || response.data?.list || []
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
                0: '已取消',
                1: '未开始',
                2: '进行中',
                3: '已结束'
            }
            return statusMap[status] || '未知'
        },

        // 获取状态标签类型
        getStatusType(status) {
            const typeMap = {
                0: 'danger',
                1: 'info',
                2: 'success',
                3: 'warning'
            }
            return typeMap[status] || 'info'
        },

        // 获取状态标签效果
        getStatusEffect(status) {
            return 'light'
        },

        // 获取参与人数标签类型
        getParticipantsType(current, max) {
            if (max === 0) return 'info'; // 不限制人数
            if (current === max) return 'danger'; // 已满员
            if (current > max * 0.8) return 'warning'; // 接近满员
            return 'success'; // 正常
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

        // 时间格式化
        formatTime(time) {
            if (!time) return '-';
            try {
                const date = new Date(time);
                return date.toLocaleString('zh-CN', {
                    year: 'numeric',
                    month: '2-digit',
                    day: '2-digit',
                    hour: '2-digit',
                    minute: '2-digit'
                }).replace(/\//g, '-');
            } catch (e) {
                return '-';
            }
        },

        // 获取预览图片列表
        getPreviewSrcList(row) {
            return row.imageUrl ? [row.imageUrl] : []
        },

        // 图片上传相关方法
        beforeImageUpload(file) {
            const isImage = file.type.startsWith('image/')
            const isLt5M = file.size / 1024 / 1024 < 5

            if (!isImage) {
                this.$message.error('只能上传图片文件!')
                return false
            }
            if (!isLt5M) {
                this.$message.error('图片大小不能超过 5MB!')
                return false
            }

            return true
        },

        async handleImageUpload(options) {
            const { file } = options
            this.uploadLoading = true

            try {
                const formData = new FormData()
                formData.append('file', file)

                const response = await uploadImage(formData)
                if (response.code === 200) {
                    this.addForm.imageUrl = response.data
                    this.$message.success('图片上传成功')
                } else {
                    this.$message.error(response.msg || '图片上传失败')
                }
            } catch (error) {
                this.$message.error('上传失败: ' + (error.message || '未知错误'))
                console.error('上传错误:', error)
            } finally {
                this.uploadLoading = false
            }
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
                name: row.name || '',
                description: row.description || '',
                startTime: this.formatDateForPicker(row.startTime),
                endTime: this.formatDateForPicker(row.endTime),
                location: row.location || '',
                status: row.status || 1,
                maxParticipants: row.maxParticipants || 0,
                currentParticipants: row.currentParticipants || 0,
                imageUrl: row.imageUrl || ''
            }
            this.updateDialog = true
            this.$nextTick(() => {
                this.$refs.updateFormRef?.clearValidate()
            })
        },

        async handleUpdateImageUpload(options) {
            const { file } = options
            this.updateUploadLoading = true

            try {
                const formData = new FormData()
                formData.append('file', file)

                const response = await uploadImage(formData)
                if (response.code === 200) {
                    this.updateForm.imageUrl = response.data
                    this.$message.success('图片上传成功')
                } else {
                    this.$message.error(response.msg || '图片上传失败')
                }
            } catch (error) {
                this.$message.error('上传失败: ' + (error.message || '未知错误'))
                console.error('上传错误:', error)
            } finally {
                this.updateUploadLoading = false
            }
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
                    // 验证结束时间是否晚于开始时间
                    if (this.updateForm.endTime && this.updateForm.startTime &&
                        new Date(this.updateForm.endTime) <= new Date(this.updateForm.startTime)) {
                        this.$message.error('结束时间必须晚于开始时间');
                        return;
                    }

                    this.updateLoading = true
                    updateActivity(this.updateForm).then(response => {
                        if (response.code === 200) {
                            this.$message.success('活动更新成功')
                            this.updateDialog = false
                            this.fetchData()
                        } else {
                            this.$message.error(response.msg || '更新失败')
                        }
                    }).catch(error => {
                        this.$message.error('更新失败: ' + (error.message || '未知错误'))
                        console.error('更新错误:', error)
                    }).finally(() => {
                        this.updateLoading = false
                    })
                } else {
                    this.$message.warning('请完善表单信息')
                }
            })
        },

        // 删除活动
        handleDelete(row) {
            this.$confirm(`确定要删除活动 "${row.name}" 吗?`, '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
                customClass: 'delete-confirm-dialog'
            }).then(() => {
                deleteActivity(row.id).then(response => {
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
                name: '',
                description: '',
                startTime: '',
                endTime: '',
                location: '',
                maxParticipants: 0,
                currentParticipants: 0,
                imageUrl: ''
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
                    // 验证结束时间是否晚于开始时间
                    if (this.addForm.endTime && this.addForm.startTime &&
                        new Date(this.addForm.endTime) <= new Date(this.addForm.startTime)) {
                        this.$message.error('结束时间必须晚于开始时间');
                        return;
                    }

                    this.addLoading = true
                    console.log('提交的添加数据:', this.addForm)

                    addActivity(this.addForm).then(response => {
                        console.log('添加活动响应:', response)
                        if (response.code === 200) {
                            this.$message.success('活动添加成功')
                            this.addDrawer = false
                            this.fetchData()
                            this.resetAddForm()
                        } else {
                            this.$message.error(response.msg || '添加失败')
                        }
                    }).catch(error => {
                        console.error('添加活动错误:', error)
                        this.$message.error('添加失败: ' + (error.message || '未知错误'))
                    }).finally(() => {
                        this.addLoading = false
                    })
                } else {
                    this.$message.warning('请完善表单信息')
                }
            })
        },

        // 格式化日期供日期选择器使用
        formatDateForPicker(time) {
            if (!time) return '';
            try {
                const date = new Date(time);
                return date.getFullYear() + '-' +
                    ('0' + (date.getMonth() + 1)).slice(-2) + '-' +
                    ('0' + date.getDate()).slice(-2) + ' ' +
                    ('0' + date.getHours()).slice(-2) + ':' +
                    ('0' + date.getMinutes()).slice(-2) + ':' +
                    ('0' + date.getSeconds()).slice(-2);
            } catch (e) {
                return '';
            }
        }
    }
}
</script>

<style lang="scss" scoped>
.activity-container {
    padding: 20px;
    height: 100%;
    box-sizing: border-box;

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
        height: calc(100% - 120px);

        ::v-deep .el-card__body {
            padding: 0;
            height: 100%;
            display: flex;
            flex-direction: column;
        }

        .el-table {
            font-size: 14px;
            flex: 1;

            th {
                background-color: #f5f7fa;
                font-weight: bold;
            }
        }

        .pagination-container {
            padding: 16px;
            text-align: right;
            border-top: 1px solid #ebeef5;
        }
    }
}

// 图片样式
.activity-image {
    width: 80px;
    height: 60px;
    border-radius: 4px;
    cursor: pointer;
    object-fit: cover;
    transition: transform 0.3s;

    &:hover {
        transform: scale(1.05);
    }
}

.image-cell {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 60px;
}

.image-error,
.no-image {
    display: flex;
    flex-direction: column;
    align-items: center;
    color: #909399;
    font-size: 12px;
    height: 60px;
    justify-content: center;

    i {
        font-size: 24px;
        margin-bottom: 4px;
    }
}

// 表格单元格样式优化
.name-cell,
.description-cell {
    padding: 4px 0;
}

.name-text {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
}

.description-text {
    font-size: 13px;
    color: #606266;
    line-height: 1.5;
}

.location-text {
    font-size: 13px;
    color: #909399;
}

.time-text {
    font-size: 13px;
    color: #666;
    white-space: nowrap;
}

// 参与人数样式
.participants-cell {
    display: flex;
    justify-content: center;

    .el-tag {
        min-width: 70px;
        font-weight: 500;
    }
}

// 操作按钮样式
.action-buttons {
    display: flex;
    justify-content: center;
    gap: 8px;

    .el-button {
        min-width: 60px;
        font-size: 12px;
    }
}

.edit-btn {
    &:hover {
        background-color: #ecf5ff;
        border-color: #b3d8ff;
        color: #409eff;
    }
}

.delete-btn {
    &:hover {
        background-color: #fef0f0;
        border-color: #fbc4c4;
        color: #f56c6c;
    }
}

// 对话框和抽屉样式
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
    background-color: #fafafa;
}

.drawer-content {
    padding: 20px;
    height: calc(100% - 140px);
    overflow-y: auto;
}

.activity-form {
    .el-form-item {
        margin-bottom: 20px;

        &:last-child {
            margin-bottom: 0;
        }

        ::v-deep .el-form-item__label {
            font-weight: 500;
            color: #606266;
        }
    }

    .form-tips {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
        line-height: 1.4;
    }
}

.image-upload-container {
    .avatar-uploader {
        width: 100%;
    }

    .image-preview-wrapper {
        position: relative;
        width: 200px;
        height: 150px;
        border: 1px solid #dcdfe6;
        border-radius: 6px;
        overflow: hidden;
        transition: border-color 0.3s;

        &:hover {
            border-color: #409eff;
        }

        .preview-image {
            width: 100%;
            height: 100%;
            object-fit: cover;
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
                    font-size: 12px;

                    &:hover {
                        background: rgba(255, 255, 255, 0.3);
                    }
                }
            }
        }
    }

    .upload-area {
        width: 200px;
        height: 150px;
        border: 2px dashed #dcdfe6;
        border-radius: 6px;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: border-color 0.3s;
        background-color: #fafafa;

        &:hover {
            border-color: #409eff;
            background-color: #f0f9ff;

            .avatar-uploader-icon {
                color: #409eff;
            }
        }

        .upload-loading,
        .upload-placeholder {
            text-align: center;
            color: #8c939d;

            i {
                font-size: 32px;
                margin-bottom: 12px;
                display: block;
            }

            div {
                font-size: 14px;
                line-height: 1.4;
            }
        }

        .upload-loading {
            i {
                color: #409eff;
                animation: rotating 2s linear infinite;
            }
        }

        .avatar-uploader-icon {
            color: #8c939d;
            font-size: 32px;
        }

        .upload-text {
            font-size: 14px;
            color: #8c939d;
            margin-top: 8px;
        }
    }

    .upload-tips {
        margin-top: 12px;
        color: #909399;
        font-size: 12px;
        line-height: 1.6;

        div {
            margin-bottom: 4px;

            &:last-child {
                margin-bottom: 0;
            }
        }
    }

    .image-error {
        color: #c0c4cc;
        text-align: center;
        padding: 20px;

        i {
            font-size: 32px;
            margin-bottom: 12px;
            display: block;
        }
    }
}

// 动画
@keyframes rotating {
    0% {
        transform: rotate(0deg);
    }

    100% {
        transform: rotate(360deg);
    }
}

// 响应式调整
@media (max-width: 768px) {
    .drawer-content {
        padding: 15px;
    }

    .activity-form {
        .el-form-item {
            margin-bottom: 15px;
        }
    }

    .image-upload-container {

        .image-preview-wrapper,
        .upload-area {
            width: 150px;
            height: 120px;
        }
    }
}

@media (max-width: 480px) {
    .activity-container {
        padding: 10px;
    }

    .search-card {
        ::v-deep .el-card__body {
            padding: 15px;
        }

        .el-form-item {
            margin-bottom: 10px;
        }
    }

    .action-buttons {
        flex-direction: column;
        gap: 4px;

        .el-button {
            width: 100%;
            min-width: auto;
        }
    }
}

// 自定义滚动条
.drawer-content::-webkit-scrollbar {
    width: 6px;
}

.drawer-content::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

.drawer-content::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;

    &:hover {
        background: #a8a8a8;
    }
}
</style>