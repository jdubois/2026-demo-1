async function request(path, options = {}) {
  const response = await fetch(`/api${path}`, {
    headers: {
      Accept: 'application/json',
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  })

  const body = await response.text()
  const data = body ? JSON.parse(body) : null

  if (!response.ok) {
    const error = new Error(data?.message ?? data?.detail ?? `La requête a échoué avec le statut ${response.status}`)
    error.status = response.status
    error.details = data
    throw error
  }

  return data
}

export function fetchTickets() {
  return request('/tickets')
}

export function fetchStatuses() {
  return request('/tickets/statuses')
}

export function fetchUsers() {
  return request('/users')
}

export function createTicket(ticket) {
  return request('/tickets', {
    method: 'POST',
    body: JSON.stringify(ticket),
  })
}

export function updateTicket(id, ticket) {
  return request(`/tickets/${id}`, {
    method: 'PUT',
    body: JSON.stringify(ticket),
  })
}

export function updateTicketStatus(id, status) {
  return request(`/tickets/${id}/status`, {
    method: 'PATCH',
    body: JSON.stringify({ status }),
  })
}

export function updateTicketAssignee(id, assigneeId) {
  return request(`/tickets/${id}/assignee`, {
    method: 'PATCH',
    body: JSON.stringify({ assigneeId }),
  })
}

export function deleteTicket(id) {
  return request(`/tickets/${id}`, {
    method: 'DELETE',
  })
}
