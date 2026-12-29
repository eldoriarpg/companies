/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
import type {ComponentPublicInstance} from 'vue'
import {useElementSize, useNow, usePreferredReducedMotion, useTimeoutFn} from '@vueuse/core'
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
 * hidden from assistive technology and out of the tab order but clickable, and the strip moves by one copy before it
 * starts over. One round takes a multiple of ten seconds, so a label that changes its width does not make the strip
 * jump. Hovering with a mouse holds it in place, and so does a touch, for a few seconds after the finger lifts, so a
 * tap lands on the entry under the finger. Focusing an entry with the keyboard turns it back into the still strip, with
 * the focused entry scrolled into view, until the focus leaves. A reader who asks for reduced motion gets the still
 * strip only.
 */
withDefaults(defineProps<{
  items: readonly MarketItemView[]
  offers?: readonly EventRow[]
  serverEvents?: readonly ServerEventView[]
}>(), {offers: () => [], serverEvents: () => []})

const PIXELS_PER_SECOND = 40
const ROUND_STEP_SECONDS = 10
const RESUME_AFTER_MS = 5_000

const {t, locale} = useI18n()
const now = useNow({interval: 60_000})

const strip = useTemplateRef<HTMLElement>('strip')
const firstCopy = shallowRef<HTMLElement>()
const {width: stripWidth} = useElementSize(strip)
const {width: entriesWidth} = useElementSize(firstCopy)
const {width: copyWidth} = useElementSize(firstCopy, undefined, {box: 'border-box'})
const motion = usePreferredReducedMotion()
const touched = ref(false)
const focused = ref(false)
const resume = useTimeoutFn(() => {
  touched.value = false
}, RESUME_AFTER_MS, {immediate: false})

const running = computed(() => !focused.value && motion.value !== 'reduce' && entriesWidth.value > stripWidth.value)
const duration = computed(() => {
  const rounds = Math.ceil(copyWidth.value / PIXELS_PER_SECOND / ROUND_STEP_SECONDS)
  return `${Math.max(1, rounds) * ROUND_STEP_SECONDS}s`
})
const copies = computed(() => running.value ? [0, 1] : [0])

watch(running, async starts => {
  if (starts) {
    if (strip.value) strip.value.scrollLeft = 0
    return
  }
  await nextTick()
  if (strip.value?.contains(document.activeElement)) document.activeElement?.scrollIntoView({inline: 'nearest', block: 'nearest'})
})

/** Stops the strip for an entry focused with the keyboard; a tap also focuses a link, and that only holds it. */
function focus(event: FocusEvent): void {
  if (event.target instanceof Element && event.target.matches(':focus-visible')) focused.value = true
}

/** Lets the strip run again once the focus has left it. */
function blur(event: FocusEvent): void {
  if (!(event.relatedTarget instanceof Node && strip.value?.contains(event.relatedTarget))) focused.value = false
}

/** Holds the strip in place for a touch or a pen, not for a mouse, which hovering already holds. */
function holdForTouch(event: PointerEvent): void {
  if (event.pointerType === 'mouse') return
  resume.stop()
  touched.value = true
}

/** Lets the strip run again a few seconds after a touch or a pen lifted. */
function releaseAfterTouch(event: PointerEvent): void {
  if (event.pointerType !== 'mouse') resume.start()
}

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
      @focusin="focus"
      @focusout="blur"
      @pointerdown="holdForTouch"
      @pointerup="releaseAfterTouch"
      @pointercancel="releaseAfterTouch"
  >
    <div
        :class="running && ['animate-ticker hover:[animation-play-state:paused]', touched && '[animation-play-state:paused]']"
        :style="running ? {animationDuration: duration} : undefined"
        class="flex w-max"
        data-testid="ticker-track"
    >
      <div
          v-for="copy in copies"
          :key="copy"
          :ref="element => keepFirstCopy(element, copy)"
          :aria-hidden="copy > 0 || undefined"
          class="flex gap-6 pr-6"
      >
        <NuxtLink
            v-for="event in serverEvents"
            :key="`server-event-${event.id}`"
            :data-testid="copy === 0 ? 'ticker-server-event' : undefined"
            :tabindex="copy > 0 ? -1 : undefined"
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
            :tabindex="copy > 0 ? -1 : undefined"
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
