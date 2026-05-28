<script setup>
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  ticket: {
    type: Object,
    default: null,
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

const emit = defineEmits(['submit', 'cancel'])
const titleInput = ref(null)

const form = reactive({
  title: '',
  repository: '',
  link: '',
  status: 'NEW',
})

watch(
  () => props.ticket,
  (ticket) => {
    form.title = ticket?.title ?? ''
    form.repository = ticket?.repository ?? ''
    form.link = ticket?.link ?? ''
    form.status = ticket?.status ?? 'NEW'
  },
  { immediate: true },
)

function submit() {
  emit('submit', { ...form })
}

function focusTitle() {
  titleInput.value?.focus()
}

defineExpose({ focusTitle })
</script>

<template>
  <form class="ticket-form" @submit.prevent="submit">
    <div class="form-heading">
      <div>
        <p class="eyebrow mb-1">{{ ticket ? 'Refine ticket' : 'Intake form' }}</p>
        <h3>{{ ticket ? 'Edit tracked issue' : 'Track a good first issue' }}</h3>
      </div>
      <button v-if="ticket" class="btn btn-sm btn-outline-secondary" type="button" @click="emit('cancel')">
        Cancel
      </button>
    </div>

    <div class="mb-3">
      <label class="form-label" for="title">Issue title</label>
      <input id="title" ref="titleInput" v-model.trim="form.title" class="form-control" required maxlength="300" />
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

    <div class="mb-4">
      <label class="form-label" for="status">Status</label>
      <select id="status" v-model="form.status" class="form-select" required>
        <option v-for="status in statuses" :key="status.value" :value="status.value">
          {{ status.label }}
        </option>
      </select>
    </div>

    <button class="btn btn-primary w-100" type="submit" :disabled="saving">
      <span v-if="saving" class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
      {{ ticket ? 'Save changes' : 'Add to queue' }}
    </button>
  </form>
</template>
