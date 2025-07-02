<template>
  <div class="dashboard-editor-container">

    <panel-group />
    <el-row :gutter="20">
      <el-col :span="24">
        <div class="chart-wrapper" style="height: 24.5vw">
          <div style="display: flex; width: 100%; position: relative">
            <div style="font-weight: bold">访客申请统计</div>
            <div style="position: absolute; right: 0px; display: flex; align-items: center;">
              <div style="display: flex; margin-right: 0.7vw;">
                <el-button style="padding: 10px 1px; width: 3vw" autofocus @click="countByMonth">本月</el-button>
                <el-button style="padding: 10px 1px; width: 3vw; margin: 1" @click="countByWeek">近一周</el-button>
                <el-button style="padding: 10px 1px; width: 3vw; margin: 1" @click="customize">自定义</el-button>
              </div>
              <div style="width: 350px; overflow: hidden;">
                <el-date-picker v-if="customizeFlag" v-model="timeList" type="daterange" range-separator="至"
                  start-placeholder="开始日期" end-placeholder="结束日期" @change="countBySelf"></el-date-picker>
              </div>
            </div>
          </div>
          <month-chart style="height: 100%" :chart-data="lineChartData" />
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <div class="chart-wrapper" style="height: 24.5vw">
          <div style="display: flex; width: 100%; position: relative">
            <div style="font-weight: bold">访客人数统计</div>
            <div style="position: absolute; right: 0px; display: flex; align-items: center;">
              <div style="display: flex; margin-right: 0.7vw;">
                <el-button style="padding: 10px 1px; width: 3vw" autofocus @click="countVisitorsByMonth">本月</el-button>
                <el-button style="padding: 10px 1px; width: 3vw; margin: 1" @click="countVisitorsByWeek">近一周</el-button>
                <el-button style="padding: 10px 1px; width: 3vw; margin: 1" @click="visitorscustomize">自定义</el-button>
              </div>
              <div style="width: 350px; overflow: hidden;">
                <el-date-picker v-if="visitorCustomizeFlag" v-model="visitorsList" type="daterange" range-separator="至"
                  start-placeholder="开始日期" end-placeholder="结束日期" @change="countVisitorsBySelf"></el-date-picker>
              </div>
            </div>
          </div>
          <month-chart style="height: 100%" :chart-data="visitorChartData" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import PanelGroup from './dashboard/PanelGroup'
import LineChart from './dashboard/LineChart'
import RaddarChart from './dashboard/RaddarChart'
import PieChart from './dashboard/PieChart'
import BarChart from './dashboard/BarChart'
import MonthChart from './dashboard/MonthChart.vue'
import { tjDailyNum,tjDailyVisitor, tjWeeklyNum,tjWeeklyVisitor, tjNumBetweenDate,tjVisitorsBetweenDate } from "@/api/statistics/dashboard"
import { getFullTime } from "@/utils/dateTime"

const lineChartData = {
  newVisitis: {
    dateIndex: ['1', '2', '3', '4', '5', '6', '7', '8', '9', '10'],
    actualData: [120, 82, 91, 154, 162, 140, 145, 120, 130, 140]
  },
  visitors: {
    dateIndex: ['1', '2', '3', '4', '5', '6', '7', '8', '9', '10'],
    actualData: [120, 82, 91, 154, 162, 140, 145, 120, 130, 140]
  },
  messages: {
    expectedData: [200, 192, 120, 144, 160, 130, 140],
    actualData: [180, 160, 151, 106, 145, 150, 130]
  },
  purchases: {
    expectedData: [80, 100, 121, 104, 105, 90, 100],
    actualData: [120, 90, 100, 138, 142, 130, 130]
  },
  shoppings: {
    expectedData: [130, 140, 141, 142, 145, 150, 160],
    actualData: [120, 82, 91, 154, 162, 140, 130]
  }
}

export default {
  name: 'Index',
  components: {
    PanelGroup,
    LineChart,
    RaddarChart,
    PieChart,
    BarChart,
    MonthChart
  },
  data() {
    return {
      lineChartData: lineChartData.newVisitis,
      visitorChartData: lineChartData.visitors,
      timeList: [],
      visitorsList: [],
      customizeFlag: false,
      visitorCustomizeFlag: false
    }
  },
  mounted() {
    this.startVisitorTask();
  },
  methods: {
    customize() {
      this.customizeFlag = !this.customizeFlag;
    },
    startVisitorTask() {
      this.VisitorTodoCount();
      this.visitorsCount();
      setInterval(() => {
        this.VisitorTodoCount();
        this.visitorsCount();
      }, 3600000)
    },
    // 统计本月预约的每天数量
    VisitorTodoCount() {
      tjDailyNum().then((res) => {
        this.lineChartData = res.data;
      });
    },
    //点击本月，本周切换
    countByMonth() {
      this.VisitorTodoCount();
      this.customizeFlag = false;
    },
    countByWeek() {
      tjWeeklyNum().then((res) => {
        this.lineChartData.dateIndex = res.data.categories;
        this.lineChartData.actualData = res.data.dataList;
        this.customizeFlag = false;
      });
    },
    //自定义查询
    countBySelf() {
      const end = this.timeList[1];
      const start = this.timeList[0];
      let startTime = getFullTime(start);
      let endTime = getFullTime(end);
      tjNumBetweenDate({ startTime, endTime }).then((res) => {
        this.lineChartData.dateIndex = res.data.categories;
        this.lineChartData.actualData = res.data.dataList;
      });
    },
    /********************************** 访客人数统计 ****************************/
    visitorsCount() { 
      tjDailyVisitor().then((res) => {
        this.visitorChartData = res.data;
      });
    },
    countVisitorsByMonth() {
      this.visitorsCount();
      this.visitorCustomizeFlag = false;
    },
    countVisitorsByWeek() {
      tjWeeklyVisitor().then((res) => {
        this.visitorChartData.dateIndex = res.data.categories;
        this.visitorChartData.actualData = res.data.dataList;
        this.visitorCustomizeFlag = false;
      });
    },
    visitorscustomize() {
      this.visitorCustomizeFlag = !this.visitorCustomizeFlag;
    },
    countVisitorsBySelf() {
      const end = this.visitorsList[1];
      const start = this.visitorsList[0];
      let startTime = getFullTime(start);
      let endTime = getFullTime(end);
      tjVisitorsBetweenDate({ startTime, endTime }).then((res) => {
        this.visitorChartData.dateIndex = res.data.categories;
        this.visitorChartData.actualData = res.data.dataList;
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard-editor-container {
  padding: 32px;
  background-color: rgb(240, 242, 245);
  position: relative;

  .chart-wrapper {
    background: #fff;
    padding: 16px 16px 0;
    box-shadow: 0px 0px 10px rgb(224, 222, 222);
    margin-bottom: 32px;
  }
}

@media (max-width:1024px) {
  .chart-wrapper {
    padding: 8px;
  }
}
</style>
