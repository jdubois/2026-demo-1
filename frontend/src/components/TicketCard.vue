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
  saving: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['edit', 'remove', 'status-change'])
</script>

<template>
  <article class="ticket-card">
    <div class="ticket-card-main">
      <div class="ticket-icon">
        <i class="bi bi-git"></i>
      </div>

      <div class="ticket-summary">
        <StatusBadge :status="ticket.status" :statuses="statuses" />
        <h2>{{ ticket.title }}</h2>
        <p class="repository">
          <i class="bi bi-github"></i>
          {{ ticket.repository }}
        </p>
      </div>
    </div>

    <div class="ticket-card-controls">
      <div class="status-control">
        <label :for="`ticket-status-${ticket.id}`">Statut</label>
        <select
          :id="`ticket-status-${ticket.id}`"
          class="form-select form-select-sm"
          :value="ticket.status"
          :disabled="saving"
          @change="$emit('status-change', ticket, $event.target.value)"
        >
          <option v-for="status in statuses" :key="status.value" :value="status.value">
            {{ status.label }}
          </option>
        </select>
      </div>

      <div class="ticket-actions">
        <a class="btn btn-sm btn-outline-primary" :href="ticket.link" target="_blank" rel="noreferrer">
          Ouvrir l'issue <i class="bi bi-box-arrow-up-right ms-1"></i>
        </a>

        <button class="btn btn-sm btn-outline-secondary" type="button" @click="$emit('edit', ticket)">
          <i class="bi bi-pencil-square me-1"></i>Modifier
        </button>
        <button class="btn btn-sm btn-outline-danger" type="button" @click="$emit('remove', ticket)">
          <i class="bi bi-trash3 me-1"></i>Supprimer
        </button>
      </div>
    </div>
  </article>
</template>
