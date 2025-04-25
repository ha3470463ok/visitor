<template>
  <div class="app-container">
    <el-tabs v-model="activeName" @tab-click="handleClick">
        <el-tab-pane
        label="访客申请详情"
        name="applyDetail"
        ><AppDetail></AppDetail>
        </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import AppDetail from './applyDetail.vue';

export default {
    components:{
        AppDetail

    },
    created(){

    },
    data(){
        return{
            activeName: "applyDetail",
        }

    },
    methods:{
        handleClick(tab, event) {
            
        }

    }


};

</script>