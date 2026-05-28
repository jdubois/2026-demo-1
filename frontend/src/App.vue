<script setup>
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="app-shell">
    <nav class="navbar navbar-expand-lg navbar-dark glass-nav">
      <div class="container">
        <RouterLink class="navbar-brand d-flex align-items-center gap-2 fw-bold" to="/tickets">
          <span class="brand-icon"><i class="bi bi-stars"></i></span>
          Sélecteur de bons premiers tickets
        </RouterLink>
        <span class="navbar-text d-none d-lg-inline">
          Sélectionnez les issues Java open source où contribuer.
        </span>
      </div>
    </nav>

    <div class="aurora aurora-one"></div>
    <div class="aurora aurora-two"></div>

    <main class="container py-4 py-lg-5">
      <RouterView />
    </main>
  </div>
</template>
