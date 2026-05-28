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
  NEW: 'status-badge--new',
  SHORTLISTED: 'status-badge--shortlisted',
  WORKING: 'status-badge--working',
  DONE: 'status-badge--done',
}

function labelFor(status) {
  return props.statuses.find((item) => item.value === status)?.label ?? status
}
</script>

<template>
  <span class="status-badge" :class="badgeClasses[status] ?? 'status-badge--default'">
    {{ labelFor(status) }}
  </span>
</template>
