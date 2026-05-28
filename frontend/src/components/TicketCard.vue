<script setup>
import StatusBadge from '@/components/StatusBadge.vue'

defineProps({
  ticket: {
    type: Object,
    required: true,
  },
  statuses: {
    type: Array,
    required: true,
  },
  users: {
    type: Array,
    required: true,
  },
  saving: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['edit', 'remove', 'status-change', 'assignee-change'])

function toAssigneeId(value) {
  return value === '' ? null : Number(value)
}
</script>

<template>
  <article class="card ticket-card h-100 border-0 shadow-sm">
    <div class="card-body p-4">
      <div class="d-flex align-items-start justify-content-between gap-3">
        <div>
          <StatusBadge :status="ticket.status" :statuses="statuses" />
          <h2 class="h5 mt-3 mb-2">{{ ticket.title }}</h2>
          <p class="repository mb-0">
            <i class="bi bi-github me-2"></i>{{ ticket.repository }}
          </p>
          <p class="assignee mb-0 mt-2">
            <i class="bi bi-person-circle me-2"></i>{{ ticket.assignee?.username ?? 'Non assigné' }}
          </p>
        </div>
        <a class="btn btn-sm btn-outline-dark rounded-pill" :href="ticket.link" target="_blank" rel="noreferrer">
          Ouvrir <i class="bi bi-box-arrow-up-right ms-1"></i>
        </a>
      </div>

      <div class="ticket-actions mt-4">
        <select
          class="form-select form-select-sm"
          :value="ticket.status"
          :disabled="saving"
          @change="$emit('status-change', ticket, $event.target.value)"
        >
          <option v-for="status in statuses" :key="status.value" :value="status.value">
            {{ status.label }}
          </option>
        </select>

        <select
          class="form-select form-select-sm"
          :value="ticket.assignee?.id ?? ''"
          :disabled="saving"
          @change="$emit('assignee-change', ticket, toAssigneeId($event.target.value))"
        >
          <option value="">Non assigné</option>
          <option v-for="user in users" :key="user.id" :value="user.id">
            {{ user.username }}
          </option>
        </select>

        <button class="btn btn-sm btn-light" type="button" @click="$emit('edit', ticket)">
          <i class="bi bi-pencil-square me-1"></i>Modifier
        </button>
        <button class="btn btn-sm btn-outline-danger" type="button" @click="$emit('remove', ticket)">
          <i class="bi bi-trash3 me-1"></i>Supprimer
        </button>
      </div>
    </div>
  </article>
</template>
