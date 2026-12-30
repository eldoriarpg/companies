/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script setup lang="ts">
import CompanyProfileView from '~/views/CompanyProfileView.vue'

definePageMeta({
  name: 'company-profile',
  layout: 'dashboard',
})

const route = useRoute()
const company = computed(() => Number(route.params.id))
</script>

<template>
  <CompanyProfileView :company="company"/>
</template>
