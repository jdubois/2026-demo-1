<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'

import TicketCard from '@/components/TicketCard.vue'
import TicketForm from '@/components/TicketForm.vue'
import { useTicketStore } from '@/stores/tickets'

const store = useTicketStore()
const query = ref('')
const statusFilter = ref('ALL')
const editingTicket = ref(null)
const ticketForm = ref(null)
const ticketFormSection = ref(null)

const filteredTickets = computed(() => {
  const normalizedQuery = query.value.trim().toLowerCase()

  return store.tickets.filter((ticket) => {
    const matchesStatus = statusFilter.value === 'ALL' || ticket.status === statusFilter.value
    const searchable = `${ticket.title} ${ticket.repository}`.toLowerCase()
    return matchesStatus && (!normalizedQuery || searchable.includes(normalizedQuery))
  })
})

const repositoriesCount = computed(() => new Set(store.tickets.map((ticket) => ticket.repository)).size)

const activeStatusLabel = computed(() => {
  if (statusFilter.value === 'ALL') {
    return 'All statuses'
  }

  return store.statuses.find((status) => status.value === statusFilter.value)?.label ?? statusFilter.value
})

const overviewMetrics = computed(() => [
  {
    label: 'Total tickets',
    value: store.tickets.length,
    icon: 'bi-collection',
    helper: 'Tracked opportunities',
  },
  {
    label: 'Repositories',
    value: repositoriesCount.value,
    icon: 'bi-github',
    helper: 'Open source projects',
  },
  {
    label: 'Pipeline stages',
    value: store.statusCounts.length,
    icon: 'bi-diagram-3',
    helper: 'Managed workflow states',
  },
  {
    label: 'Visible queue',
    value: filteredTickets.value.length,
    icon: 'bi-funnel',
    helper: activeStatusLabel.value,
  },
])

onMounted(() => {
  store.loadAll()
})

async function submit(ticket) {
  if (editingTicket.value) {
    await store.update(editingTicket.value.id, ticket)
    editingTicket.value = null
    return
  }

  await store.add(ticket)
}

async function edit(ticket) {
  editingTicket.value = ticket
  await revealTicketForm()
}

function cancelEditing() {
  editingTicket.value = null
}

async function revealTicketForm() {
  await nextTick()
  ticketFormSection.value?.scrollIntoView({ block: 'start', behavior: 'smooth' })
  ticketForm.value?.focusTitle()
}

async function remove(ticket) {
  if (window.confirm(`Remove "${ticket.title}" from your ticket list?`)) {
    await store.remove(ticket)
  }
}
</script>

<template>
  <section id="overview" class="page-header">
    <div>
      <p class="eyebrow mb-2">Operational workspace</p>
      <h2>Manage GitHub contribution opportunities with enterprise-grade visibility.</h2>
      <p>
        Track every ticket from intake to completion, monitor status movement, and keep the active work queue focused on
        the repositories that matter.
      </p>
    </div>
    <div class="header-panel">
      <span>Current view</span>
      <strong>{{ activeStatusLabel }}</strong>
      <small>{{ filteredTickets.length }} of {{ store.tickets.length }} tickets visible</small>
    </div>
  </section>

  <section class="metrics-grid" aria-label="Ticket metrics">
    <article v-for="metric in overviewMetrics" :key="metric.label" class="metric-card">
      <span class="metric-icon"><i class="bi" :class="metric.icon"></i></span>
      <div>
        <span>{{ metric.label }}</span>
        <strong>{{ metric.value }}</strong>
        <small>{{ metric.helper }}</small>
      </div>
    </article>
  </section>

  <div v-if="store.error" class="alert alert-danger border-0 shadow-sm enterprise-alert" role="alert">
    <i class="bi bi-exclamation-triangle me-2"></i>{{ store.error }}
  </div>

  <div class="workbench-grid">
    <aside class="control-stack">
      <section id="pipeline" class="panel-card">
        <div class="panel-heading">
          <div>
            <p class="eyebrow mb-1">Pipeline controls</p>
            <h3>Status distribution</h3>
          </div>
          <span class="panel-count">{{ store.tickets.length }}</span>
        </div>

        <div class="status-filter-list">
          <button
            class="status-filter"
            :class="{ active: statusFilter === 'ALL' }"
            type="button"
            :aria-pressed="statusFilter === 'ALL'"
            @click="statusFilter = 'ALL'"
          >
            <span>
              <strong>All statuses</strong>
              <small>Complete operating queue</small>
            </span>
            <b>{{ store.tickets.length }}</b>
          </button>

          <button
            v-for="status in store.statusCounts"
            :key="status.value"
            class="status-filter"
            :class="{ active: statusFilter === status.value }"
            type="button"
            :aria-pressed="statusFilter === status.value"
            @click="statusFilter = status.value"
          >
            <span>
              <strong>{{ status.label }}</strong>
              <small>{{ status.count === 1 ? '1 ticket' : `${status.count} tickets` }}</small>
            </span>
            <b>{{ status.count }}</b>
          </button>
        </div>
      </section>

      <section id="intake" ref="ticketFormSection" class="panel-card intake-panel">
        <TicketForm
          ref="ticketForm"
          :ticket="editingTicket"
          :statuses="store.statuses"
          :saving="store.saving"
          @submit="submit"
          @cancel="cancelEditing"
        />
      </section>
    </aside>

    <section id="tickets" class="queue-section">
      <div class="toolbar-card">
        <div>
          <p class="eyebrow mb-1">Work queue</p>
          <h3>{{ filteredTickets.length }} tickets</h3>
        </div>

        <div class="queue-controls">
          <label class="visually-hidden" for="search">Search tickets</label>
          <div class="input-group search-control">
            <span class="input-group-text"><i class="bi bi-search"></i></span>
            <input
              id="search"
              v-model="query"
              class="form-control"
              type="search"
              placeholder="Search title or repository"
            />
          </div>

          <label class="visually-hidden" for="statusFilter">Filter status</label>
          <select id="statusFilter" v-model="statusFilter" class="form-select status-select">
            <option value="ALL">All statuses</option>
            <option v-for="status in store.statuses" :key="status.value" :value="status.value">
              {{ status.label }} ({{ store.statusCounts.find((item) => item.value === status.value)?.count ?? 0 }})
            </option>
          </select>
        </div>
      </div>

      <div v-if="store.loading" class="loading-state">
        <div class="spinner-border text-primary" role="status"></div>
        <span>Loading tickets from the database...</span>
      </div>

      <div v-else-if="filteredTickets.length === 0" class="empty-state">
        <i class="bi bi-inbox"></i>
        <h2>No matching tickets</h2>
        <p>Adjust the filters or add a new GitHub issue to start tracking it.</p>
      </div>

      <div v-else class="ticket-list">
        <TicketCard
          v-for="ticket in filteredTickets"
          :key="ticket.id"
          :ticket="ticket"
          :statuses="store.statuses"
          :saving="store.saving"
          @edit="edit"
          @remove="remove"
          @status-change="store.changeStatus"
        />
      </div>
    </section>
  </div>
</template>
