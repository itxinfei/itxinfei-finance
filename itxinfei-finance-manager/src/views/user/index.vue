<template>
  <div class="app-container">
    <!-- 筛选区 -->
    <section class="panel filter-panel">
      <el-form :model="query" inline class="filter-form" @submit.prevent>
        <el-form-item label="手机号">
          <el-input
            v-model.trim="query.mobile"
            placeholder="支持模糊搜索"
            clearable
            class="filter-input"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="用户编号">
          <el-input
            v-model.trim="query.userNo"
            placeholder="精确匹配"
            clearable
            class="filter-input"
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable class="filter-select">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
            <el-option label="异常" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item class="filter-actions">
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <!-- 列表区：表格壳/分页/三态由 TableList 统一提供 -->
    <section class="panel table-panel">
      <TableList
        :data="list"
        :loading="listLoading"
        :error-text="loadError"
        :total="total"
        :page-no="pageNo"
        :page-size="pageSize"
        empty-text="没有符合条件的用户"
        @reload="fetchData"
        @page-change="onCurrentChange"
        @size-change="onSizeChange"
      >
        <el-table-column label="用户编号" prop="userNo" min-width="150" show-overflow-tooltip>
          <template #default="scope">{{ orDash(scope.row.userNo) }}</template>
        </el-table-column>
        <el-table-column label="姓名" prop="fullname" width="110" show-overflow-tooltip>
          <template #default="scope">{{ orDash(scope.row.fullname) }}</template>
        </el-table-column>
        <el-table-column label="手机号" prop="mobile" width="130">
          <template #default="scope">{{ orDash(scope.row.mobile) }}</template>
        </el-table-column>
        <el-table-column label="角色" prop="role" width="100">
          <template #default="scope">{{ orDash(scope.row.role) }}</template>
        </el-table-column>
        <el-table-column label="状态" prop="status" width="90" align="center">
          <template #default="scope">
            <el-tag :type="statusOf(scope.row).type" disable-transitions>
              {{ statusOf(scope.row).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="绑卡" prop="isBindCard" width="90" align="center">
          <template #default="scope">
            <el-tag :type="Number(scope.row.isBindCard) === 1 ? 'success' : 'info'" disable-transitions>
              {{ bindCardText(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="可贷额度(元)" prop="loanAmount" width="130" align="right">
          <template #default="scope">
            <span class="amount">{{ formatAmount(scope.row.loanAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="center">
          <template #default="scope">
            <el-button type="primary" link @click="openDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-button v-if="hasFilter" type="primary" link @click="onReset">清空筛选条件</el-button>
        </template>
      </TableList>
    </section>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" title="用户详情" size="420px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户编号">{{ orDash(currentRow.userNo) }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ orDash(currentRow.username) }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ orDash(currentRow.fullname) }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ maskMobile(currentRow.mobile) }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ maskIdCard(currentRow.idNumber) }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ orDash(currentRow.userType) }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ orDash(currentRow.role) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusOf(currentRow).label }}</el-descriptions-item>
        <el-descriptions-item label="绑卡状态">{{ bindCardText(currentRow) }}</el-descriptions-item>
        <el-descriptions-item label="可贷额度(元)">{{ formatAmount(currentRow.loanAmount) }}</el-descriptions-item>
        <el-descriptions-item label="存管授权">{{ orDash(currentRow.authList) }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ orDash(currentRow.id) }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script>
import { getConsumerList } from '@/api/user'
import TableList from '@/components/TableList'

// 状态口径与 itxinfei-finance-common 的 StatusCode 保持一致：0 未启用 / 1 启用 / 2 失败
const STATUS_MAP = {
  0: { label: '停用', type: 'info' },
  1: { label: '正常', type: 'success' },
  2: { label: '异常', type: 'danger' }
}

const EMPTY_QUERY = { mobile: '', userNo: '', status: null }

export default {
  name: 'UserManage',
  components: { TableList },
  data() {
    return {
      query: { ...EMPTY_QUERY },
      pageNo: 1,
      pageSize: 10,
      list: [],
      total: 0,
      listLoading: false,
      loadError: '',
      detailVisible: false,
      currentRow: {}
    }
  },
  computed: {
    hasFilter() {
      return Boolean(this.query.mobile) || Boolean(this.query.userNo) || this.query.status !== null
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      this.listLoading = true
      this.loadError = ''
      getConsumerList({
        mobile: this.query.mobile || undefined,
        userNo: this.query.userNo || undefined,
        status: this.query.status === null ? undefined : this.query.status,
        pageNo: this.pageNo,
        pageSize: this.pageSize
      }).then(res => {
        const result = (res && res.result) || {}
        this.list = result.content || []
        this.total = Number(result.total) || 0
      }).catch(err => {
        this.list = []
        this.total = 0
        this.loadError = (err && err.message) || '服务异常，请稍后重试'
      }).finally(() => {
        this.listLoading = false
      })
    },
    onSearch() {
      this.pageNo = 1
      this.fetchData()
    },
    onReset() {
      this.query = { ...EMPTY_QUERY }
      this.pageNo = 1
      this.fetchData()
    },
    onCurrentChange(page) {
      this.pageNo = page
      this.fetchData()
    },
    onSizeChange(size) {
      this.pageSize = size
      this.pageNo = 1
      this.fetchData()
    },
    openDetail(row) {
      this.currentRow = row
      this.detailVisible = true
    },
    statusOf(row) {
      return STATUS_MAP[Number(row.status)] || { label: '未知', type: 'info' }
    },
    bindCardText(row) {
      return Number(row.isBindCard) === 1 ? '已绑卡' : '未绑卡'
    },
    formatAmount(amount) {
      if (amount === null || amount === undefined || amount === '') {
        return '—'
      }
      const num = Number(amount)
      return Number.isFinite(num) ? num.toFixed(2) : '—'
    },
    maskMobile(mobile) {
      if (!mobile) {
        return '—'
      }
      return mobile.length <= 7 ? mobile : `${mobile.slice(0, 3)}****${mobile.slice(-4)}`
    },
    maskIdCard(idNumber) {
      if (!idNumber) {
        return '—'
      }
      return idNumber.length <= 8 ? idNumber : `${idNumber.slice(0, 6)}********${idNumber.slice(-4)}`
    },
    orDash(value) {
      return value === null || value === undefined || value === '' ? '—' : value
    }
  }
}
</script>

<style lang="scss" scoped>
.filter-panel {
  padding: var(--space-5);
  background: var(--surface-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-3);
}

.filter-input,
.filter-select {
  width: 180px;
}

.filter-actions {
  margin-left: auto;
}

.table-panel {
  margin-top: var(--space-4);
  padding: var(--space-4);
  background: var(--surface-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}

.amount {
  font-variant-numeric: tabular-nums;
}
</style>
