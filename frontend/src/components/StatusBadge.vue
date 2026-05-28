<script setup>
const props = defineProps({
  status: {
    type: String,
    required: true,
  },
  statuses: {
    type: Array,
    required: true,
  },
})

const badgeClasses = {
  NEW: 'text-bg-primary',
  SHORTLISTED: 'text-bg-warning',
  WORKING: 'text-bg-info',
  DONE: 'text-bg-success',
}

function labelFor(status) {
  return props.statuses.find((item) => item.value === status)?.label ?? status
}
</script>

<template>
  <span class="badge rounded-pill status-badge" :class="badgeClasses[status] ?? 'text-bg-secondary'">
    {{ labelFor(status) }}
  </span>
</template>
