import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import {
  createTicket,
  deleteTicket,
  fetchStatuses,
  fetchTickets,
  updateTicket,
  updateTicketStatus,
} from '@/services/ticketApi'

const fieldLabels = {
  title: 'Titre',
  repository: 'Dépôt GitHub',
  link: 'Lien GitHub',
  status: 'Statut',
  request: 'Requête',
}

export const useTicketStore = defineStore('tickets', () => {
  const tickets = ref([])
  const statuses = ref([])
  const loading = ref(false)
  const saving = ref(false)
  const error = ref('')

  const statusCounts = computed(() =>
    statuses.value.map((status) => ({
      ...status,
      count: tickets.value.filter((ticket) => ticket.status === status.value).length,
    })),
  )

  async function loadAll() {
    loading.value = true
    error.value = ''

    try {
      const [ticketData, statusData] = await Promise.all([fetchTickets(), fetchStatuses()])
      tickets.value = ticketData
      statuses.value = statusData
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
    loading,
    saving,
    error,
    statusCounts,
    loadAll,
    add,
    update,
    changeStatus,
    remove,
  }
})
