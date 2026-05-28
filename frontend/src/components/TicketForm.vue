<script setup>
import { reactive, watch } from 'vue'

const props = defineProps({
  ticket: {
    type: Object,
    default: null,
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

const emit = defineEmits(['submit', 'cancel'])

const form = reactive({
  title: '',
  repository: '',
  link: '',
  status: 'NEW',
  assigneeId: null,
})

watch(
  () => props.ticket,
  (ticket) => {
    form.title = ticket?.title ?? ''
    form.repository = ticket?.repository ?? ''
    form.link = ticket?.link ?? ''
    form.status = ticket?.status ?? 'NEW'
    form.assigneeId = ticket?.assignee?.id ?? null
  },
  { immediate: true },
)

function submit() {
  emit('submit', { ...form })
}

function toAssigneeId(value) {
  return value === '' ? null : Number(value)
}
</script>

<template>
  <form class="card border-0 shadow-lg ticket-form" @submit.prevent="submit">
    <div class="card-body p-4">
      <div class="d-flex align-items-center justify-content-between mb-3">
        <div>
          <p class="eyebrow mb-1">{{ ticket ? 'Affiner le ticket' : 'Ajouter une nouvelle piste' }}</p>
          <h2 class="h4 mb-0">{{ ticket ? 'Modifier le ticket' : 'Suivre une good first issue' }}</h2>
        </div>
        <button v-if="ticket" class="btn btn-sm btn-light rounded-pill" type="button" @click="emit('cancel')">
          Annuler
        </button>
      </div>

      <div class="mb-3">
        <label class="form-label" for="title">Titre</label>
        <input id="title" v-model.trim="form.title" class="form-control" required maxlength="300" />
      </div>

      <div class="mb-3">
        <label class="form-label" for="repository">Dépôt GitHub</label>
        <input
          id="repository"
          v-model.trim="form.repository"
          class="form-control"
          placeholder="propriétaire/dépôt"
          required
          maxlength="150"
          pattern="[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"
        />
      </div>

      <div class="mb-3">
        <label class="form-label" for="link">Lien de l'issue GitHub</label>
        <input
          id="link"
          v-model.trim="form.link"
          class="form-control"
          type="url"
          placeholder="https://github.com/owner/repository/issues/123"
          required
          maxlength="500"
        />
      </div>

      <div class="mb-3">
        <label class="form-label" for="status">Statut</label>
        <select id="status" v-model="form.status" class="form-select" required>
          <option v-for="status in statuses" :key="status.value" :value="status.value">
            {{ status.label }}
          </option>
        </select>
      </div>

      <div class="mb-4">
        <label class="form-label" for="assignee">Assigné</label>
        <select
          id="assignee"
          class="form-select"
          :value="form.assigneeId ?? ''"
          @change="form.assigneeId = toAssigneeId($event.target.value)"
        >
          <option value="">Non assigné</option>
          <option v-for="user in users" :key="user.id" :value="user.id">
            {{ user.username }}
          </option>
        </select>
      </div>

      <button class="btn btn-primary w-100 rounded-pill" type="submit" :disabled="saving">
        <span v-if="saving" class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
        {{ ticket ? 'Enregistrer les modifications' : 'Ajouter le ticket' }}
      </button>
    </div>
  </form>
</template>
