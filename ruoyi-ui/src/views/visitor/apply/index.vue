<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="申请单编号" prop="applyCode">
        <el-input
          v-model="queryParams.applyCode"
          placeholder="请输入申请单编号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="来访人姓名" prop="visitorName">
        <el-input
          v-model="queryParams.visitorName"
          placeholder="请输入来访人姓名"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机号码" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          placeholder="请输入手机号码"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="来访人企业" prop="company">
        <el-input
          v-model="queryParams.company"
          placeholder="请输入来访人企业"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="身份证号码" prop="idCard">
        <el-input
          v-model="queryParams.idCard"
          placeholder="请输入身份证号码"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="被访人手机" prop="intervieweeMobile">
        <el-input
          v-model="queryParams.intervieweeMobile"
          placeholder="请输入被访人手机"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="被访人id" prop="intervieweeId">
        <el-input
          v-model="queryParams.intervieweeId"
          placeholder="请输入被访人id"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="被访人部门" prop="intervieweeDept">
        <el-input
          v-model="queryParams.intervieweeDept"
          placeholder="请输入被访人部门"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="预约时间" prop="appointmentTime">
        <el-date-picker clearable
          v-model="queryParams.appointmentTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="请选择预约时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="来访人数" prop="visitorNumber">
        <el-input
          v-model="queryParams.visitorNumber"
          placeholder="请输入来访人数"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="来访事由" prop="reason">
        <el-input
          v-model="queryParams.reason"
          placeholder="请输入来访事由"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="携带物品" prop="belongings">
        <el-input
          v-model="queryParams.belongings"
          placeholder="请输入携带物品"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['visitor:apply:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['visitor:apply:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['visitor:apply:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['visitor:apply:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="applyList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="主键id" align="center" prop="applyId" />
      <el-table-column label="申请单编号" align="center" prop="applyCode" />
      <el-table-column label="来访人姓名" align="center" prop="visitorName" />
      <el-table-column label="手机号码" align="center" prop="mobile" />
      <el-table-column label="性别，0-男，1-女" align="center" prop="sex" />
      <el-table-column label="来访人企业" align="center" prop="company" />
      <el-table-column label="身份证号码" align="center" prop="idCard" />
      <el-table-column label="被访人手机" align="center" prop="intervieweeMobile" />
      <el-table-column label="被访人id" align="center" prop="intervieweeId" />
      <el-table-column label="被访人部门" align="center" prop="intervieweeDept" />
      <el-table-column label="预约时间" align="center" prop="appointmentTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.appointmentTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="来访人数" align="center" prop="visitorNumber" />
      <el-table-column label="来访事由" align="center" prop="reason" />
      <el-table-column label="携带物品" align="center" prop="belongings" />
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="审批状态" align="center" prop="status" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['visitor:apply:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['visitor:apply:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改访客申请对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="申请单编号" prop="applyCode">
          <el-input v-model="form.applyCode" placeholder="请输入申请单编号" />
        </el-form-item>
        <el-form-item label="来访人姓名" prop="visitorName">
          <el-input v-model="form.visitorName" placeholder="请输入来访人姓名" />
        </el-form-item>
        <el-form-item label="手机号码" prop="mobile">
          <el-input v-model="form.mobile" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="来访人企业" prop="company">
          <el-input v-model="form.company" placeholder="请输入来访人企业" />
        </el-form-item>
        <el-form-item label="身份证号码" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号码" />
        </el-form-item>
        <el-form-item label="被访人手机" prop="intervieweeMobile">
          <el-input v-model="form.intervieweeMobile" placeholder="请输入被访人手机" />
        </el-form-item>
        <el-form-item label="被访人id" prop="intervieweeId">
          <el-input v-model="form.intervieweeId" placeholder="请输入被访人id" />
        </el-form-item>
        <el-form-item label="被访人部门" prop="intervieweeDept">
          <el-input v-model="form.intervieweeDept" placeholder="请输入被访人部门" />
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker clearable
            v-model="form.appointmentTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="请选择预约时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="来访人数" prop="visitorNumber">
          <el-input v-model="form.visitorNumber" placeholder="请输入来访人数" />
        </el-form-item>
        <el-form-item label="来访事由" prop="reason">
          <el-input v-model="form.reason" placeholder="请输入来访事由" />
        </el-form-item>
        <el-form-item label="携带物品" prop="belongings">
          <el-input v-model="form.belongings" placeholder="请输入携带物品" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listApply, getApply, delApply, addApply, updateApply } from "@/api/visitor/apply";

export default {
  name: "Apply",
  data() {
    return {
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
      // 访客申请表格数据
      applyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        applyCode: null,
        visitorName: null,
        mobile: null,
        sex: null,
        company: null,
        idCard: null,
        intervieweeMobile: null,
        intervieweeId: null,
        intervieweeDept: null,
        appointmentTime: null,
        visitorNumber: null,
        reason: null,
        belongings: null,
        status: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        applyCode: [
          { required: true, message: "申请单编号不能为空", trigger: "blur" }
        ],
        visitorName: [
          { required: true, message: "来访人姓名不能为空", trigger: "blur" }
        ],
        mobile: [
          { required: true, message: "手机号码不能为空", trigger: "blur" }
        ],
        company: [
          { required: true, message: "来访人企业不能为空", trigger: "blur" }
        ],
        idCard: [
          { required: true, message: "身份证号码不能为空", trigger: "blur" }
        ],
        intervieweeMobile: [
          { required: true, message: "被访人手机不能为空", trigger: "blur" }
        ],
        intervieweeId: [
          { required: true, message: "被访人id不能为空", trigger: "blur" }
        ],
        intervieweeDept: [
          { required: true, message: "被访人部门不能为空", trigger: "blur" }
        ],
        appointmentTime: [
          { required: true, message: "预约时间不能为空", trigger: "blur" }
        ],
        visitorNumber: [
          { required: true, message: "来访人数不能为空", trigger: "blur" }
        ],
        reason: [
          { required: true, message: "来访事由不能为空", trigger: "blur" }
        ],
        belongings: [
          { required: true, message: "携带物品不能为空", trigger: "blur" }
        ],
        status: [
          { required: true, message: "审批状态不能为空", trigger: "change" }
        ],
        createTime: [
          { required: true, message: "创建时间不能为空", trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询访客申请列表 */
    getList() {
      this.loading = true;
      listApply(this.queryParams).then(response => {
        this.applyList = response.rows;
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
        applyId: null,
        applyCode: null,
        visitorName: null,
        mobile: null,
        sex: null,
        company: null,
        idCard: null,
        intervieweeMobile: null,
        intervieweeId: null,
        intervieweeDept: null,
        appointmentTime: null,
        visitorNumber: null,
        reason: null,
        belongings: null,
        remark: null,
        status: null,
        createTime: null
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
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.applyId)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加访客申请";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const applyId = row.applyId || this.ids
      getApply(applyId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改访客申请";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.applyId != null) {
            updateApply(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addApply(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const applyIds = row.applyId || this.ids;
      this.$modal.confirm('是否确认删除访客申请编号为"' + applyIds + '"的数据项？').then(function() {
        return delApply(applyIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('visitor/apply/export', {
        ...this.queryParams
      }, `apply_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
