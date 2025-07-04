<template>
  <div class="app-container">
    <el-table v-loading="loading" :data="applyRecordList">
      <el-table-column label="序号" type="index" min-width="5%" />
      <el-table-column label="进出标志" align="center" prop="typeCn" />
      <el-table-column prop="url" label="照片" align="center" width="100px" height="100px">
        <template slot-scope="scope">
          <el-image :src="scope.row.url" style="width: 50px; height: 50px;" :preview-src-list="[scope.row.url]" v-if="scope.row.url"></el-image>
        </template>
      </el-table-column>
      <el-table-column label="时间" align="center" prop="createTime" />
      <el-table-column label="操作人" align="center" prop="doormanUserName" />
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

  </div>
</template>

<script>
import { list } from "@/api/visitor/applyRecord";

export default {
  name: "ApplyRecordDetail",
  data() {
    return {
      applyId: sessionStorage.getItem("applyId"),
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 表格数据
      applyRecordList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        applyId: sessionStorage.getItem("applyId"),
      },
      // 表单参数
      form: {},
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询列表 */
    getList() {
      this.loading = true;
      list(this.queryParams).then((response) => {
        this.applyRecordList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        applyId: null,
        holderId: null,
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
  },
};
</script>

<style scoped>
  .image-dialog img {
    max-width: 100%;
    cursor: zoom-out;
    z-index: 1001; 
  }
</style>