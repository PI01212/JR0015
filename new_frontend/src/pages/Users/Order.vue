<template>
    <div class="product-container">
        <!-- 顶部卡片式搜索框 -->
        <el-card shadow="hover" class="search-card">
            <el-form :inline="true" :model="formInline" class="demo-form-inline">
                <el-form-item label="订单号" prop="orderNumber">
                    <el-input placeholder="请输入订单号" v-model="formInline.filterForm.orderNumber" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>
                <el-form-item label="联系电话" prop="contactPhone">
                    <el-input placeholder="请输入联系电话" v-model="formInline.filterForm.contactPhone" clearable
                        @clear="findByLike"></el-input>
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select v-model="formInline.filterForm.orderStatus" placeholder="请选择状态" clearable @change="findByLike"
                        @clear="findByLike">
                        <el-option label="未发货" :value="0"></el-option>
                        <el-option label="已发货" :value="1"></el-option>
                        <el-option label="配送中" :value="2"></el-option>
                        <el-option label="已签收" :value="3"></el-option>
                        <el-option label="已取消" :value="4"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" icon="el-icon-search" @click="findByLike"
                        :loading="listLoading">查询</el-button>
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

                <el-table-column prop="orderNumber" label="订单号" min-width="120" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="orderNumber-cell">
                            <span class="orderNumber-text">{{ scope.row.orderNumber || '无订单号' }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="customName" label="客户姓名" min-width="120" show-overflow-tooltip>
                    <template #default="scope">
                        <div class="model-cell">
                            <span class="customName-text">{{ scope.row.customName || '无客户姓名' }}</span>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="goodsName" label="商品" width="120" align="right">
                    <template #default="scope">
                        <span class="goodsName-text">{{ scope.row.goodsName || '无商品' }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="totalAmount" label="订单金额" width="120" align="right">
                    <template #default="scope">
                        <span class="totalAmount-text">¥{{ formatPrice(scope.row.totalAmount) }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="paymentMethod" label="支付方式" width="100" align="center">
                    <template #default="scope">
                        <span class="paymentMethod-text">{{ scope.row.paymentMethod || '-' }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="paymentTime" label="支付时间" width="160" align="center">
                    <template #default="scope">
                        <span class="paymentTime-text">{{ formatDate(scope.row.paymentTime) }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="contactPhone" label="联系电话" width="120" align="center">
                    <template #default="scope">
                        <span class="contactPhone-text">{{ scope.row.contactPhone || '无' }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="recipientName" label="收件人姓名" width="100" align="center">
                    <template #default="scope">
                        <span class="recipientName-text">{{ scope.row.recipientName || '无' }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="orderRemark" label="订单备注" width="120" align="center" show-overflow-tooltip>
                    <template #default="scope">
                        <span class="orderRemark-text">{{ scope.row.orderRemark || '无' }}</span>
                    </template>
                </el-table-column>
                <el-table-column prop="shippingAddress" label="配送地址" width="150" align="center" show-overflow-tooltip>
                    <template #default="scope">
                        <span class="shippingAddress-text">{{ scope.row.shippingAddress || '无' }}</span>
                    </template>
                </el-table-column>

                <el-table-column prop="imageUrl" label="商品图片" width="100" align="center">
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

                <el-table-column prop="orderStatus" label="状态" width="100" align="center">
                    <template #default="scope">
                        <el-tag :type="getStatusType(scope.row.orderStatus)"
                            :effect="getStatusEffect(scope.row.orderStatus)">
                            {{ getStatusText(scope.row.orderStatus) }}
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

        <!-- 编辑订单对话框 -->
        <el-dialog title="编辑订单信息" v-model="updateDialog" width="600px" center>
            <el-form :model="updateForm" :rules="updateRules" ref="updateFormRef" label-width="100px">
                <el-form-item label="订单状态" prop="orderStatus">
                    <el-select v-model="updateForm.orderStatus" placeholder="请选择订单状态" style="width: 100%">
                        <el-option label="未发货" :value="0"></el-option>
                        <el-option label="已发货" :value="1"></el-option>
                        <el-option label="配送中" :value="2"></el-option>
                        <el-option label="已签收" :value="3"></el-option>
                        <el-option label="已取消" :value="4"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="支付方式" prop="paymentMethod">
                    <el-input v-model="updateForm.paymentMethod" placeholder="请输入支付方式" clearable maxlength="50"></el-input>
                </el-form-item>
                <el-form-item label="支付时间" prop="paymentTime">
                    <el-date-picker
                        v-model="updateForm.paymentTime"
                        type="datetime"
                        placeholder="选择支付时间"
                        style="width: 100%"
                        value-format="YYYY-MM-DD HH:mm:ss"
                        :default-time="new Date()">
                    </el-date-picker>
                </el-form-item>
                <el-form-item label="配送地址" prop="shippingAddress">
                    <el-input 
                        v-model="updateForm.shippingAddress" 
                        placeholder="请输入配送地址" 
                        type="textarea"
                        :rows="2"
                        maxlength="200"
                        show-word-limit></el-input>
                </el-form-item>
                <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model="updateForm.contactPhone" placeholder="请输入联系电话" clearable maxlength="20"></el-input>
                </el-form-item>
                <el-form-item label="收件人姓名" prop="recipientName">
                    <el-input v-model="updateForm.recipientName" placeholder="请输入收件人姓名" clearable maxlength="50"></el-input>
                </el-form-item>
                <el-form-item label="订单备注" prop="orderRemark">
                    <el-input 
                        v-model="updateForm.orderRemark" 
                        placeholder="请输入订单备注" 
                        type="textarea"
                        :rows="2"
                        maxlength="500"
                        show-word-limit></el-input>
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
import { useAuthStore } from '@/utils/auth'
import { getOrderList, updateOrder, deleteOrder } from '@/api/order'

export default {
    data() {
        return {
            list: null,
            listLoading: true,
            total: 0,
            pageNum: 1,
            pageSize: 10,
            updateDialog: false,
            updateLoading: false,

            formInline: {
                filterForm: {
                    orderStatus: '',
                    orderNumber: '',
                    contactPhone: ''
                }
            },
            updateForm: {
                id: '',
                orderStatus: '',
                paymentMethod: '',
                paymentTime: '',
                shippingAddress: '',
                contactPhone: '',
                recipientName: '',
                orderRemark: ''
            },
            updateRules: {
                orderStatus: [
                    { required: true, message: '请选择订单状态', trigger: 'change' }
                ],
                contactPhone: [
                    { required: true, message: '请输入联系电话', trigger: 'blur' },
                    { pattern: /^1[3-9]\d{9}$|^0\d{2,3}-?\d{7,8}$/, message: '请输入正确的联系电话格式', trigger: 'blur' }
                ],
                recipientName: [
                    { required: true, message: '请输入收件人姓名', trigger: 'blur' },
                    { min: 1, max: 50, message: '收件人姓名长度在 1 到 50 个字符', trigger: 'blur' }
                ],
                shippingAddress: [
                    { required: true, message: '请输入配送地址', trigger: 'blur' },
                    { min: 5, max: 200, message: '配送地址长度在 5 到 200 个字符', trigger: 'blur' }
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
            getOrderList({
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
                0: '未发货',
                1: '已发货',
                2: '配送中',
                3: '已签收'
            }
            return statusMap[status] || '未知'
        },

        // 获取状态标签类型
        getStatusType(status) {
            const typeMap = {
                0: 'info',
                1: 'warning',
                2: 'primary',
                3: 'success',
                4: 'danger'
            }
            return typeMap[status] || 'info'
        },

        // 获取状态标签效果
        getStatusEffect(status) {
            return 'light'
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

        // 日期格式化
        formatDate(date) {
            if (!date) return '-';
            return new Date(date).toLocaleString();
        },

        // 编辑订单
        handleEdit(row) {
            this.updateForm = {
                id: row.id,
                orderStatus: row.orderStatus || 0,
                paymentMethod: row.paymentMethod || '',
                paymentTime: row.paymentTime || '',
                shippingAddress: row.shippingAddress || '',
                contactPhone: row.contactPhone || '',
                recipientName: row.recipientName || '',
                orderRemark: row.orderRemark || ''
            }
            this.updateDialog = true
            this.$nextTick(() => {
                this.$refs.updateFormRef?.clearValidate()
            })
        },

        // 提交订单更新
        handleUpdateSubmit() {
            this.$refs.updateFormRef.validate((valid) => {
                if (valid) {
                    this.updateLoading = true
                    updateOrder(this.updateForm).then(response => {
                        if (response.code === 200) {
                            this.$message.success('订单更新成功')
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

        // 删除订单
        handleDelete(row) {
            this.$confirm(`确定要删除订单 "${row.orderNumber}" 吗?`, '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning',
                customClass: 'delete-confirm-dialog'
            }).then(() => {
                deleteOrder(row.id).then(response => {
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
.orderNumber-cell, .model-cell {
    padding: 4px 0;
}

.orderNumber-text, .customName-text, .goodsName-text {
    font-size: 14px;
    line-height: 1.4;
}

.totalAmount-text {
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

// 删除确认对话框样式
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
    .product-container {
        padding: 10px;
    }
    
    .action-buttons {
        flex-direction: column;
        gap: 4px;
    }
    
    .edit-btn, .delete-btn {
        min-width: 50px;
    }
}
</style>