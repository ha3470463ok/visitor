<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="24" :xs="24">
        <el-form ref="form" :model="form" label-width="120px">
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
              placeholder="请选择预约时间" readonly>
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
      </el-col>
    </el-row>
  </div>

</template>

<script>
import { listApply, getApply, delApply, addApply, updateApply, audit, scanQrForAllow } from "@/api/visitor/apply";
export default {
  name: "applyDetail",
  data() {
    return {
      applyId: sessionStorage.getItem("applyId"),
      // 表单参数
      form: {}

    }


  },
  created() {
    this.getFormId();

  },
  methods: {
    getFormId() {
      getApply(this.applyId).then(response => {
        this.form = response.data;

      });

    }


  }
};
</script>

<style lang="scss" scoped></style>
