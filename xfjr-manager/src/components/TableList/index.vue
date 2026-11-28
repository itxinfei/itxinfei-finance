<template>
  <div class="table-list">
    <!-- 错误态 -->
    <div v-if="errorText" class="state-block">
      <p class="state-title">加载失败</p>
      <p class="state-desc">{{ errorText }}</p>
      <el-button type="primary" @click="$emit('reload')">重新加载</el-button>
    </div>

    <template v-else>
      <!-- 加载态 / 列表 / 空态 -->
      <el-table
        v-loading="loading"
        :data="data"
        border
        class="tl-table"
        :highlight-current-row="highlightCurrent"
        element-loading-text="正在加载"
      >
        <slot />
        <template #empty>
          <slot name="empty">
            <div class="empty-block">
              <p class="empty-text">{{ emptyText }}</p>
              <el-button type="primary" link @click="$emit('reload')">重新加载</el-button>
            </div>
          </slot>
        </template>
      </el-table>

      <div v-if="total > 0 || !loading" class="pager">
        <el-pagination
          background
          :current-page="pageNo"
          :page-size="pageSize"
          :page-sizes="pageSizes"
          :layout="layout"
          :total="total"
          @current-change="onCurrentChange"
          @size-change="onSizeChange"
        />
      </div>
    </template>
  </div>
</template>

<script>
/**
 * 通用列表骨架：表格 + 分页 + 加载/空/错三态。
 * 页面只写 el-table-column（默认插槽）与自己的筛选区。
 */
export default {
  name: 'TableList',
  props: {
    data: { type: Array, default: () => [] },
    loading: { type: Boolean, default: false },
    errorText: { type: String, default: '' },
    total: { type: Number, default: 0 },
    pageNo: { type: Number, default: 1 },
    pageSize: { type: Number, default: 10 },
    pageSizes: { type: Array, default: () => [10, 20, 50, 100] },
    emptyText: { type: String, default: '暂无数据' },
    highlightCurrent: { type: Boolean, default: false }
  },
  computed: {
    layout() {
      return this.pageSizes.length > 0
        ? 'total, sizes, prev, pager, next'
        : 'total, prev, pager, next'
    }
  },
  methods: {
    onCurrentChange(page) {
      this.$emit('page-change', page)
    },
    onSizeChange(size) {
      this.$emit('size-change', size)
    }
  }
}
</script>

<style lang="scss" scoped>
.state-block {
  padding: var(--space-6) var(--space-4);
  text-align: center;
}

.state-title {
  margin-top: 0;
  color: var(--text-title);
  font-weight: 600;
}

.state-desc {
  margin-bottom: var(--space-4);
  color: var(--text-caption);
}

.empty-block {
  padding: var(--space-4) 0;
}

.empty-text {
  margin-bottom: var(--space-2);
  color: var(--text-caption);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: var(--space-4);
}

.tl-table {
  width: 100%;
}
</style>
