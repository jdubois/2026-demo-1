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
          <p class="eyebrow mb-1">{{ ticket ? 'Refine ticket' : 'Add a new lead' }}</p>
          <h2 class="h4 mb-0">{{ ticket ? 'Edit ticket' : 'Track a good first issue' }}</h2>
        </div>
        <button v-if="ticket" class="btn btn-sm btn-light rounded-pill" type="button" @click="emit('cancel')">
          Cancel
        </button>
      </div>

      <div class="mb-3">
        <label class="form-label" for="title">Title</label>
        <input id="title" v-model.trim="form.title" class="form-control" required maxlength="300" />
      </div>

      <div class="mb-3">
        <label class="form-label" for="repository">GitHub repository</label>
        <input
          id="repository"
          v-model.trim="form.repository"
          class="form-control"
          placeholder="owner/repository"
          required
          maxlength="150"
          pattern="[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+"
        />
      </div>

      <div class="mb-3">
        <label class="form-label" for="link">GitHub issue link</label>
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
        <label class="form-label" for="status">Status</label>
        <select id="status" v-model="form.status" class="form-select" required>
          <option v-for="status in statuses" :key="status.value" :value="status.value">
            {{ status.label }}
          </option>
        </select>
      </div>

      <div class="mb-4">
        <label class="form-label" for="assignee">Assignee</label>
        <select
          id="assignee"
          class="form-select"
          :value="form.assigneeId ?? ''"
          @change="form.assigneeId = toAssigneeId($event.target.value)"
        >
          <option value="">Unassigned</option>
          <option v-for="user in users" :key="user.id" :value="user.id">
            {{ user.username }}
          </option>
        </select>
      </div>

      <button class="btn btn-primary w-100 rounded-pill" type="submit" :disabled="saving">
        <span v-if="saving" class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
        {{ ticket ? 'Save changes' : 'Add ticket' }}
      </button>
    </div>
  </form>
</template>
