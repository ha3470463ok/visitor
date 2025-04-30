<template>
    <div class="app-container">
        <el-tabs v-model="activeName" @tab-click="handleClick">
            <el-tab-pane label="访客申请详情" name="applyDetail">
                <ApplyDetail></ApplyDetail>
            </el-tab-pane>
            <el-tab-pane label="历史审批记录" name="historyAuditDetail">
                <HistoryAuditDetail></HistoryAuditDetail>
            </el-tab-pane>
            <el-tab-pane label="访客进出记录" name="applyRecordDetail">
                <ApplyRecordDetail></ApplyRecordDetail>
            </el-tab-pane>
        </el-tabs>
    </div>
</template>

<script>
import ApplyDetail from './applyDetail.vue';
import ApplyRecordDetail from './applyRecordDetail.vue';
import HistoryAuditDetail from '../../components/historyAuditDetail.vue';

export default {
    components: {
        ApplyDetail,
        ApplyRecordDetail,
        HistoryAuditDetail
    },
    created() {

    },
    data() {
        return {
            activeName: "applyDetail",
        }

    },
    methods: {
        handleClick(tab, event) {

        }

    }


};

</script>