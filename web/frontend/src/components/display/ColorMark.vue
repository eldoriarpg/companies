/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
/** A small square in a company's colour, empty when it has none; hidden from assistive technology. */
defineProps<{
  color?: string
}>()
</script>

<template>
  <span class="h-3 w-3 shrink-0 border border-line" :style="color ? {background: color} : undefined" aria-hidden="true"/>
</template>
