<script setup>
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="enterprise-shell">
    <aside class="enterprise-sidebar">
      <RouterLink class="brand-block" to="/tickets">
        <span class="brand-icon"><i class="bi bi-kanban"></i></span>
        <span>
          <strong>Ticket Manager</strong>
          <small>Contribution operations</small>
        </span>
      </RouterLink>

      <nav class="sidebar-nav" aria-label="Workspace sections">
        <a href="#overview" class="sidebar-link active">
          <i class="bi bi-speedometer2"></i>
          Operations overview
        </a>
        <a href="#pipeline" class="sidebar-link">
          <i class="bi bi-diagram-3"></i>
          Status pipeline
        </a>
        <a href="#intake" class="sidebar-link">
          <i class="bi bi-plus-square"></i>
          Ticket intake
        </a>
        <a href="#tickets" class="sidebar-link">
          <i class="bi bi-list-check"></i>
          Work queue
        </a>
      </nav>

      <div class="sidebar-card">
        <span class="sidebar-card-label">Workspace</span>
        <strong>Java OSS desk</strong>
        <small>GitHub issues curated for reliable first contributions.</small>
      </div>
    </aside>

    <div class="enterprise-main">
      <header class="enterprise-topbar">
        <div>
          <span class="topbar-eyebrow">Enterprise issue operations</span>
          <h1>Good first issue command center</h1>
        </div>
        <div class="topbar-actions">
          <span class="system-pill"><i class="bi bi-database-check"></i> Live ticket data</span>
          <span class="system-pill"><i class="bi bi-shield-check"></i> Curated queue</span>
        </div>
      </header>

      <main class="enterprise-content">
        <RouterView />
      </main>
    </div>
  </div>
</template>
