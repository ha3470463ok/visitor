<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
    
          <el-form-item label="申请单编号" prop="applyCode">
            <el-input style="width: 240px" v-model="queryParams.applyCode" placeholder="请输入申请单编号" clearable
              @keyup.enter.native="handleQuery" />
          </el-form-item>
  
          <el-form-item label="来访人姓名" prop="visitorName">
            <el-input style="width: 240px" v-model="queryParams.visitorName" placeholder="请输入来访人姓名" clearable
              @keyup.enter.native="handleQuery" />
          </el-form-item>

          <el-form-item label="来访类型" prop="visitorType">
            <el-select v-model="queryParams.visitorType" placeholder="请选择来访类型" style="width: 240px">
              <el-option v-for="dict in dict.type.visitor_type" :key="dict.value" :label="dict.label" :value="dict.value">
              </el-option>
            </el-select>
          </el-form-item>
   
          <el-form-item label="来访人企业" prop="company">
            <el-input style="width: 240px" v-model="queryParams.company" placeholder="请输入来访人企业" clearable
              @keyup.enter.native="handleQuery" />
          </el-form-item>

          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker clearable v-model="queryParams.startTime" type="date" value-format="yyyy-MM-dd" style="width: 240px"
              placeholder="请选择开始时间">
            </el-date-picker>
          </el-form-item>

          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker clearable v-model="queryParams.endTime" type="date" value-format="yyyy-MM-dd" style="width: 240px"
              placeholder="请选择结束时间">
            </el-date-picker>
          </el-form-item>
  
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
          </el-form-item>
  
    </el-form>

    <el-row :gutter="10" class="mb8">
      <!-- <el-col :span="1.5">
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
      </el-col> -->
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['visitor:apply:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="applyList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="申请单编号" align="center" prop="applyCode" />
      <el-table-column label="来访人姓名" align="center" prop="visitorName" />
      <el-table-column label="来访类型" align="center" prop="visitorTypeCn" />
      <el-table-column label="手机号码" align="center" prop="mobile" />
      <el-table-column label="来访人企业" align="center" prop="company" />
      <el-table-column label="预约时间" align="center" prop="appointmentTime" width="180"/>
      <el-table-column label="来访人数" align="center" prop="visitorNumber" />
      <el-table-column label="被访人姓名" align="center" prop="intervieweeName" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
      <el-table-column label="审批状态" align="center" prop="statusCn" />
      <el-table-column label="审批人" align="center" prop="nextApprover" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row,'edit')"
            v-hasPermi="['visitor:apply:edit']"
            v-if="scope.row.status == '01' && scope.row.intervieweeFlag"
          >修改</el-button>
          <!-- <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['visitor:apply:remove']"
          >删除</el-button> -->
          <el-button size="mini" type="text" icon="el-icon-document"
            @click="handleUpdate(scope.row, 'detail')">详情</el-button>

          <el-button size="mini" type="text" icon="el-icon-s-custom" @click="handleUpdate(scope.row)"
            v-hasPermi="['visitor:apply:edit']"
            v-if="scope.row.status == '01' && scope.row.intervieweeFlag">审批</el-button>

          <el-button size="mini" type="text" icon="el-icon-s-custom" @click="handleSubmit(scope.row)"
            v-hasPermi="['visitor:apply:submit']"
            v-if="(scope.row.status == '02' && scope.row.managerFlag)||scope.row.status == '0201' && scope.row.leaderFlag">批准</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改访客申请对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="申请单编号" prop="applyCode">
          <el-input v-model="form.applyCode" placeholder="请输入申请单编号" readonly />
        </el-form-item>
        <el-form-item label="来访人姓名" prop="visitorName">
          <el-input v-model="form.visitorName" placeholder="请输入来访人姓名" readonly />
        </el-form-item>
        <el-form-item label="手机号码" prop="mobile">
          <el-input v-model="form.mobile" placeholder="请输入手机号码" readonly />
        </el-form-item>
        <el-form-item label="来访人企业" prop="company">
          <el-input v-model="form.company" placeholder="请输入来访人企业" readonly />
        </el-form-item>
        <el-form-item label="身份证号码" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号码" readonly />
        </el-form-item>
        <el-form-item label="被访人手机" prop="intervieweeMobile">
          <el-input v-model="form.intervieweeMobile" placeholder="请输入被访人手机" readonly />
        </el-form-item>
        <el-form-item label="被访人姓名" prop="intervieweeName">
          <el-input v-model="form.intervieweeName" placeholder="请输入被访人姓名" readonly />
        </el-form-item>
        <el-form-item label="被访人部门" prop="intervieweeDeptName">
          <el-input v-model="form.intervieweeDeptName" placeholder="请输入被访人部门" readonly />
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker clearable v-model="form.appointmentTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="请选择预约时间">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="来访人数" prop="visitorNumber">
          <el-input v-model="form.visitorNumber" placeholder="请输入来访人数" readonly />
        </el-form-item>
        <el-form-item label="来访类型" prop="visitorTypeCn">
          <el-input v-model="form.visitorTypeCn" placeholder="请输入来访类型" readonly />
        </el-form-item>
        <el-form-item label="是否进入车间办公室" prop="intoFlagCn">
          <el-input v-model="form.intoFlagCn" placeholder="请输入是否进入车间办公室" readonly />
        </el-form-item>
        <el-form-item label="来访事由" prop="reason">
          <el-input v-model="form.reason" placeholder="请输入来访事由" readonly />
        </el-form-item>
        <el-form-item label="携带物品" prop="belongings">
          <el-input v-model="form.belongings" placeholder="请输入携带物品" readonly />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" readonly />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="handlePass" v-if="comefrom == null">审 核</el-button>
        <el-button type="primary" @click="submitForm" v-if="comefrom == 'edit'">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>


    <el-dialog title="预约审核" :visible.sync="submitOpen" width="600px" append-to-body>
      <el-form ref="submitform" :model="submitform" :rules="submitRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="24" :offset="0">
            <el-form-item label="审核状态" prop="reviewStatus">
              <el-select v-model="submitform.reviewStatus" placeholder="请选择审核状态" style="width: 100%">
                <el-option v-for="item in flagOptions" :key="item.value" :label="item.label" :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24" :offset="0">
            <el-form-item label="审核意见" :rules="submitform.reviewStatus == false
                ? [
                  {
                    required: true,
                    message: '审核意见必填',
                    trigger: 'blur',
                  },
                ]
                : null
              ">
              <el-input type="textarea" v-model="submitform.reviewComment" placeholder="请输入审核意见" />
            </el-form-item>
          </el-col>
        </el-row>
        
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submit">确 定</el-button>
        <el-button @click="handleCancel">取 消</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import { listApply, getApply, delApply, addApply, updateApply, audit, submit } from "@/api/visitor/apply";

export default {
  name: "Apply",
  dicts: ["visitor_type"],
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
      // 审核框是否显示
      submitOpen: false,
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
        queryType: '01'
      },
      flagOptions: [
        {
          value: true,
          label: "同意",
        },
        {
          value: false,
          label: "驳回",
        },
      ],
      // 表单参数
      form: {},
      //审核表单
      submitform: {
        applyId: null,
        // 01-被访人
        type: '01',
        //审核意见
        reviewStatus: null,
        //审核意见
        reviewComment: null
      },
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
        visitorTypeCn: [
          { required: true, message: "来访类型不能为空", trigger: "blur" }
        ],
        intoFlagCn: [
          { required: true, message: "是否进入车间办公室不能为空", trigger: "blur" }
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
      },
      // 审核表单校验
      submitRules: {
        reviewStatus: [
          { required: true, message: "审核状态不能为空", trigger: "blur" },
        ],
      },
      comefrom: null,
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
      this.submitOpen = false;
      this.reset();
      this.submitReset();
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
    submitReset() {
      this.submitform = {
        applyId: null,
        type: '01',
        reviewStatus: null,
        reviewComment: null
      };
      this.resetForm("submitform");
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
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加访客申请";
    },
    /** 修改按钮操作 */
    handleUpdate(row, comefrom) {
      this.comefrom = comefrom;
      this.reset();
      const applyId = row.applyId || this.ids
      getApply(applyId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "访客申请审批";
        this.submitform.applyId = row.applyId;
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
      this.$modal.confirm('是否确认删除访客申请编号为"' + applyIds + '"的数据项？').then(function () {
        return delApply(applyIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => { });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('visitor/apply/export', {
        ...this.queryParams
      }, `apply_${new Date().getTime()}.xlsx`)
    },
    /****************审核******************/
    handlePass() {
      this.submitOpen = true;
    },
    handleCancel() {
      this.submitOpen = false;
      this.submitReset();
    },
    submit() {
      this.$refs["submitform"].validate((valid) => {
        if (valid) {
          audit(this.submitform).then(response => {
            this.$modal.msgSuccess("操作成功");
            this.cancel();
            this.submitOpen = false;
            this.getList();
          });
        }
      });
    },
    /*****************批准******************/
    handleSubmit(row) {
      this.$confirm(' 是否批准编号为' + row.applyCode + '的预约单?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        submit({ applyId: row.applyId }).then(response => {
          this.$message({
            type: 'success',
            message: '操作成功!'
          });
          this.getList();
        });
      }).catch(() => {
      });
    }
  }
};
</script>
