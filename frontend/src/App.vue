<script setup>
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="app-shell">
    <nav class="navbar navbar-expand-lg navbar-dark glass-nav">
      <div class="container">
        <RouterLink class="navbar-brand d-flex align-items-center gap-2 fw-bold" to="/tickets">
          <span class="brand-icon"><i class="bi bi-stars"></i></span>
          Good First Ticket Finder
        </RouterLink>
        <span class="navbar-text d-none d-lg-inline">
          Curate Java OSS issues worth helping with.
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
