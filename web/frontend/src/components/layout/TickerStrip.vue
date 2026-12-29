/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
import type {ComponentPublicInstance} from 'vue'
import {useElementSize, useNow, usePreferredReducedMotion} from '@vueuse/core'
import type {EventRow, MarketItemView, ServerEventView} from '~/api/gateway'
import TrendText from '@/components/display/TrendText.vue'
import {money, percentChange, trendOf} from '~/util/format'
import {offerTime} from '~/util/events'

/**
 * The price ticker across the top: the server events that run with their effect and time left, the event offers that
 * run, each with its progress and time left, each linking to the Events page or its own page, then the market's most
 * ordered items with their average price and, once the plugin keeps price history, their change.
 *
 * When the entries are wider than the strip, they run sideways in an endless loop: a second copy follows the first,
 * hidden from assistive technology and out of the tab order, and the strip moves by one copy before it starts over.
 * Hovering or focusing an entry holds it. A reader who asks for reduced motion gets the strip still, scrolling by
 * touch instead.
 */
withDefaults(defineProps<{
  items: readonly MarketItemView[]
  offers?: readonly EventRow[]
  serverEvents?: readonly ServerEventView[]
}>(), {offers: () => [], serverEvents: () => []})

const PIXELS_PER_SECOND = 40

const {t, locale} = useI18n()
const now = useNow({interval: 60_000})

const strip = useTemplateRef<HTMLElement>('strip')
const firstCopy = shallowRef<HTMLElement>()
const {width: stripWidth} = useElementSize(strip)
const {width: copyWidth} = useElementSize(firstCopy, undefined, {box: 'border-box'})
const motion = usePreferredReducedMotion()

const running = computed(() => motion.value !== 'reduce' && copyWidth.value > stripWidth.value)
const duration = computed(() => `${Math.round(copyWidth.value / PIXELS_PER_SECOND)}s`)
const copies = computed(() => running.value ? [0, 1] : [0])

/** Keeps the element of the first copy, whose width decides whether the strip runs and how long one round takes. */
function keepFirstCopy(element: Element | ComponentPublicInstance | null, copy: number) {
  if (copy === 0) firstCopy.value = (element as HTMLElement | null) ?? undefined
}
</script>

<template>
  <section
      ref="strip"
      :aria-label="t('ticker.label')"
      :class="running ? 'overflow-hidden' : 'overflow-x-auto'"
      class="tabular border-b border-line-soft bg-deep px-4 py-2 text-xs whitespace-nowrap md:px-6"
  >
    <div
        :class="running && 'animate-ticker hover:[animation-play-state:paused] focus-within:[animation-play-state:paused]'"
        :style="running ? {animationDuration: duration} : undefined"
        class="flex w-max"
        data-testid="ticker-track"
    >
      <div
          v-for="copy in copies"
          :key="copy"
          :ref="element => keepFirstCopy(element, copy)"
          :aria-hidden="copy > 0 || undefined"
          :inert="copy > 0"
          class="flex gap-6 pr-6"
      >
        <NuxtLink
            v-for="event in serverEvents"
            :key="`server-event-${event.id}`"
            :data-testid="copy === 0 ? 'ticker-server-event' : undefined"
            :to="{name: 'events'}"
            class="flex gap-1.5 text-ink no-underline"
        >
          <span class="font-semibold text-accent">{{ t('ticker.event') }}</span>
          <span class="text-ink-muted">{{ event.name }}</span>
          <span>{{ t(`events.server.effect.${event.kind}`, {value: event.value}) }}</span>
          <span class="text-ink-muted">{{ t(`events.time.${offerTime(event, now).key}`, {hours: offerTime(event, now).hours}) }}</span>
        </NuxtLink>
        <NuxtLink
            v-for="offer in offers"
            :key="`offer-${offer.id}`"
            :data-testid="copy === 0 ? 'ticker-offer' : undefined"
            :to="{name: 'events', query: {offer: String(offer.id)}}"
            class="flex gap-1.5 text-ink no-underline"
        >
          <span class="font-semibold text-accent">{{ t('ticker.event') }}</span>
          <span class="text-ink-muted">{{ offer.name }}</span>
          <span>{{ offer.percent }} %</span>
          <span class="text-ink-muted">{{ t(`events.time.${offerTime(offer, now).key}`, {hours: offerTime(offer, now).hours}) }}</span>
        </NuxtLink>
        <span v-for="entry in items" :key="entry.item.material" class="flex gap-1.5">
          <span class="text-ink-muted">{{ entry.item.name }}</span>
          <span>{{ entry.avg === undefined ? t('market.noPrice') : money(entry.avg, locale) }}</span>
          <TrendText v-if="entry.change !== undefined" :trend="trendOf(entry.change)">{{ percentChange(entry.change, locale) }}</TrendText>
        </span>
      </div>
    </div>
  </section>
</template>
