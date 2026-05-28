import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import {
  createTicket,
  deleteTicket,
  fetchStatuses,
  fetchTickets,
  fetchUsers,
  updateTicket,
  updateTicketAssignee,
  updateTicketStatus,
} from '@/services/ticketApi'

const fieldLabels = {
  title: 'Titre',
  repository: 'Dépôt GitHub',
  link: 'Lien GitHub',
  status: 'Statut',
  assigneeId: 'Assigné',
  request: 'Requête',
}

export const useTicketStore = defineStore('tickets', () => {
  const tickets = ref([])
  const statuses = ref([])
  const users = ref([])
  const loading = ref(false)
  const saving = ref(false)
  const error = ref('')

  const statusCounts = computed(() =>
    statuses.value.map((status) => ({
      ...status,
      count: tickets.value.filter((ticket) => ticket.status === status.value).length,
    })),
  )

  const assignedCount = computed(() => tickets.value.filter((ticket) => ticket.assignee).length)

  async function loadAll() {
    loading.value = true
    error.value = ''

    try {
      const [ticketData, statusData, userData] = await Promise.all([fetchTickets(), fetchStatuses(), fetchUsers()])
      tickets.value = ticketData
      statuses.value = statusData
      users.value = userData
    } catch (exception) {
      error.value = toMessage(exception)
    } finally {
      loading.value = false
    }
  }

  async function add(ticket) {
    return save(() => createTicket(ticket), (created) => tickets.value.push(created))
  }

  async function update(id, ticket) {
    return save(
      () => updateTicket(id, ticket),
      (updated) => {
        tickets.value = tickets.value.map((item) => (item.id === updated.id ? updated : item))
      },
    )
  }

  async function changeStatus(ticket, status) {
    return save(
      () => updateTicketStatus(ticket.id, status),
      (updated) => {
        tickets.value = tickets.value.map((item) => (item.id === updated.id ? updated : item))
      },
    )
  }

  async function changeAssignee(ticket, assigneeId) {
    return save(
      () => updateTicketAssignee(ticket.id, assigneeId),
      (updated) => {
        tickets.value = tickets.value.map((item) => (item.id === updated.id ? updated : item))
      },
    )
  }

  async function remove(ticket) {
    saving.value = true
    error.value = ''

    try {
      await deleteTicket(ticket.id)
      tickets.value = tickets.value.filter((item) => item.id !== ticket.id)
    } catch (exception) {
      error.value = toMessage(exception)
    } finally {
      saving.value = false
    }
  }

  async function save(action, onSuccess) {
    saving.value = true
    error.value = ''

    try {
      const result = await action()
      onSuccess(result)
      return result
    } catch (exception) {
      error.value = toMessage(exception)
      throw exception
    } finally {
      saving.value = false
    }
  }

  function toMessage(exception) {
    const validationErrors = exception.details?.errors
    if (Array.isArray(validationErrors) && validationErrors.length > 0) {
      return validationErrors.map((item) => `${fieldLabelFor(item.field)} : ${item.message}`).join(', ')
    }

    return exception.message ?? 'Une erreur est survenue'
  }

  function fieldLabelFor(field) {
    return fieldLabels[field] ?? field
  }

  return {
    tickets,
    statuses,
    users,
    loading,
    saving,
    error,
    statusCounts,
    assignedCount,
    loadAll,
    add,
    update,
    changeStatus,
    changeAssignee,
    remove,
  }
})
