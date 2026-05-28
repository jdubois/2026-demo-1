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
          <small>Opérations de contribution</small>
        </span>
      </RouterLink>

      <nav class="sidebar-nav" aria-label="Sections de l'espace de travail">
        <a href="#overview" class="sidebar-link active">
          <i class="bi bi-speedometer2"></i>
          Vue opérationnelle
        </a>
        <a href="#pipeline" class="sidebar-link">
          <i class="bi bi-diagram-3"></i>
          Pipeline des statuts
        </a>
        <a href="#intake" class="sidebar-link">
          <i class="bi bi-plus-square"></i>
          Saisie des tickets
        </a>
        <a href="#tickets" class="sidebar-link">
          <i class="bi bi-list-check"></i>
          File de travail
        </a>
      </nav>

      <div class="sidebar-card">
        <span class="sidebar-card-label">Espace de travail</span>
        <strong>Bureau Java OSS</strong>
        <small>Issues GitHub sélectionnées pour des premières contributions fiables.</small>
      </div>
    </aside>

    <div class="enterprise-main">
      <header class="enterprise-topbar">
        <div>
          <span class="topbar-eyebrow">Opérations enterprise des issues</span>
          <h1>Centre de pilotage des good first issues</h1>
        </div>
        <div class="topbar-actions">
          <span class="system-pill"><i class="bi bi-database-check"></i> Données tickets en direct</span>
          <span class="system-pill"><i class="bi bi-shield-check"></i> File sélectionnée</span>
        </div>
      </header>

      <main class="enterprise-content">
        <RouterView />
      </main>
    </div>
  </div>
</template>
