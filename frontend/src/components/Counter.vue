<script setup>
const emit = defineEmits([
  "add",
  "sub"
])


defineProps({
    title: String,
    number: Number
})
</script>

<template>

  <div class="card">

    <h3>{{ title }}</h3>

    <p>当前数字：{{ number }}</p>

    <el-button
      type="primary"
      @click="emit('add')"
    >
      +1
    </el-button>

    <el-button
      type="danger"
      @click="emit('sub')"
    >
      -1
    </el-button>

  </div>

</template>

<style scoped>
.card {
    padding: 20px;
    border-radius: 10px;
    background: #eafce7;
}
</style>