<script setup>
import { computed, onMounted, ref } from 'vue'

import TicketCard from '@/components/TicketCard.vue'
import TicketForm from '@/components/TicketForm.vue'
import { useTicketStore } from '@/stores/tickets'

const store = useTicketStore()
const query = ref('')
const statusFilter = ref('ALL')
const assigneeFilter = ref('ALL')
const editingTicket = ref(null)

const filteredTickets = computed(() => {
  const normalizedQuery = query.value.trim().toLowerCase()

  return store.tickets.filter((ticket) => {
    const matchesStatus = statusFilter.value === 'ALL' || ticket.status === statusFilter.value
    const matchesAssignee =
      assigneeFilter.value === 'ALL' ||
      (assigneeFilter.value === 'UNASSIGNED' && !ticket.assignee) ||
      ticket.assignee?.id?.toString() === assigneeFilter.value
    const searchable = `${ticket.title} ${ticket.repository} ${ticket.assignee?.username ?? ''}`.toLowerCase()
    return matchesStatus && matchesAssignee && (!normalizedQuery || searchable.includes(normalizedQuery))
  })
})

const repositoriesCount = computed(() => new Set(store.tickets.map((ticket) => ticket.repository)).size)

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

function edit(ticket) {
  editingTicket.value = ticket
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function remove(ticket) {
  if (window.confirm(`Retirer "${ticket.title}" de votre liste de tickets ?`)) {
    await store.remove(ticket)
  }
}
</script>

<template>
  <section class="hero-card mb-4">
    <div class="row align-items-center g-4">
      <div class="col-lg-7">
        <p class="eyebrow text-white-50 mb-2">Tableau de bord des contributions Java open source</p>
        <h1 class="display-5 fw-bold text-white mb-3">Trouvez, sélectionnez et terminez des tickets GitHub utiles.</h1>
        <p class="lead text-white-75 mb-0">
          Gérez les issues « good first issue » trouvées via les recherches GitHub MCP, gardez leur statut à jour et
          ouvrez le dépôt au moment de contribuer.
        </p>
      </div>
      <div class="col-lg-5">
        <div class="stats-grid">
          <div class="stat-tile">
            <span>{{ store.tickets.length }}</span>
            <small>Tickets</small>
          </div>
          <div class="stat-tile">
            <span>{{ repositoriesCount }}</span>
            <small>Dépôts</small>
          </div>
          <div class="stat-tile">
            <span>{{ store.assignedCount }}</span>
            <small>Assignés</small>
          </div>
        </div>
      </div>
    </div>
  </section>

  <div v-if="store.error" class="alert alert-danger border-0 shadow-sm" role="alert">
    <i class="bi bi-exclamation-triangle me-2"></i>{{ store.error }}
  </div>

  <div class="row g-4">
    <aside class="col-lg-4">
      <TicketForm
        :ticket="editingTicket"
        :statuses="store.statuses"
        :users="store.users"
        :saving="store.saving"
        @submit="submit"
        @cancel="editingTicket = null"
      />
    </aside>

    <section class="col-lg-8">
      <div class="card border-0 shadow-sm mb-4 filters-card">
        <div class="card-body p-3 p-lg-4">
          <div class="row g-3 align-items-center">
            <div class="col-md-4">
              <label class="visually-hidden" for="search">Rechercher des tickets</label>
              <div class="input-group">
                <span class="input-group-text bg-white"><i class="bi bi-search"></i></span>
                <input
                  id="search"
                  v-model="query"
                  class="form-control"
                  placeholder="Rechercher par titre ou dépôt"
                />
              </div>
            </div>
            <div class="col-md-4">
              <label class="visually-hidden" for="statusFilter">Filtrer par statut</label>
              <select id="statusFilter" v-model="statusFilter" class="form-select">
                <option value="ALL">Tous les statuts</option>
                <option v-for="status in store.statuses" :key="status.value" :value="status.value">
                  {{ status.label }} ({{ store.statusCounts.find((item) => item.value === status.value)?.count ?? 0 }})
                </option>
              </select>
            </div>
            <div class="col-md-4">
              <label class="visually-hidden" for="assigneeFilter">Filtrer par assigné</label>
              <select id="assigneeFilter" v-model="assigneeFilter" class="form-select">
                <option value="ALL">Tous les assignés</option>
                <option value="UNASSIGNED">Non assignés</option>
                <option v-for="user in store.users" :key="user.id" :value="user.id.toString()">
                  {{ user.username }}
                </option>
              </select>
            </div>
          </div>
        </div>
      </div>

      <div v-if="store.loading" class="loading-state">
        <div class="spinner-border text-primary" role="status"></div>
        <span>Chargement des tickets depuis la base de données...</span>
      </div>

      <div v-else-if="filteredTickets.length === 0" class="empty-state">
        <i class="bi bi-inbox"></i>
        <h2 class="h4">Aucun ticket correspondant</h2>
        <p>Ajustez les filtres ou ajoutez une issue GitHub pour commencer le suivi.</p>
      </div>

      <div v-else class="row g-3">
        <div v-for="ticket in filteredTickets" :key="ticket.id" class="col-12">
          <TicketCard
            :ticket="ticket"
            :statuses="store.statuses"
            :users="store.users"
            :saving="store.saving"
            @edit="edit"
            @remove="remove"
            @status-change="store.changeStatus"
            @assignee-change="store.changeAssignee"
          />
        </div>
      </div>
    </section>
  </div>
</template>
