/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
import CompanyTag from '@/components/badge/CompanyTag.vue'
import ColorMark from '@/components/display/ColorMark.vue'
import PanelBox from '@/components/container/PanelBox.vue'
import EmptyState from '@/components/feedback/EmptyState.vue'
import Alert from '@/components/feedback/Alert.vue'
import CheckboxInput from '@/components/input/CheckboxInput.vue'
import SearchInput from '@/components/input/SearchInput.vue'
import SelectInput from '@/components/input/SelectInput.vue'
import ViewContent from '@/components/layout/ViewContent.vue'
import PageSwitcher from '@/components/navigation/PageSwitcher.vue'
import MutedText from '@/components/typography/MutedText.vue'
import RowTitle from '@/components/typography/RowTitle.vue'
import {COMPANY_SORTS, useCompanyList} from '~/composables/useCompanyList'
import {count} from '~/util/format'
import {openLabel} from '~/util/labels'

/**
 * The registry of the server's companies: searched by name or tag, sorted by level, name, members or founding date in
 * either direction, and narrowed to the companies taking members. Each row opens the company's profile; the player's
 * own company is marked.
 */
const {t, te, locale} = useI18n()
const list = useCompanyList()
const {company} = useDashboard()

const sortChoices = computed(() => COMPANY_SORTS.map(({sort}) => ({value: sort, label: t(`companies.sort.${sort}`)})))
const directionChoices = computed(() => [
  {value: 'desc', label: t('companies.direction.desc')},
  {value: 'asc', label: t('companies.direction.asc')},
])
const sort = computed({
  get: () => list.sort.value,
  set: (value: string) => {
    const chosen = COMPANY_SORTS.find(entry => entry.sort === value)
    if (!chosen) return
    list.asc.value = chosen.asc
    list.sort.value = chosen.sort
  },
})
const direction = computed({
  get: () => (list.asc.value ? 'asc' : 'desc'),
  set: (value: string) => {
    list.asc.value = value === 'asc'
  },
})

onMounted(() => void list.load())
</script>

<template>
  <ViewContent :title="t('nav.companies')">
    <div class="flex flex-wrap items-end gap-3">
      <div class="w-full md:w-72">
        <SearchInput v-model="list.search.value" :label="t('companies.search')"/>
      </div>
      <SelectInput v-model="sort" :label="t('companies.sortLabel')" :options="sortChoices" data-testid="companies-sort"/>
      <SelectInput v-model="direction" :label="t('companies.direction.label')" :options="directionChoices" data-testid="companies-direction"/>
      <CheckboxInput v-model="list.recruiting.value" :label="t('companies.recruiting')" data-testid="companies-recruiting"/>
    </div>
    <Alert v-if="list.status.value === 'failed'" variant="problem">{{ t('companies.failed') }}</Alert>
    <PanelBox>
      <EmptyState v-if="(list.result.value?.entries.length ?? 0) === 0 && list.status.value !== 'failed'" :loading="list.status.value === 'loading'">{{ t('companies.empty') }}</EmptyState>
      <ul v-else-if="(list.result.value?.entries.length ?? 0) > 0" class="m-0 list-none p-0" data-testid="companies">
        <li v-for="entry in list.result.value?.entries ?? []" :key="entry.id" class="border-b border-line-soft last:border-b-0">
          <NuxtLink
              :to="{name: 'company-profile', params: {id: String(entry.id)}}"
              :aria-current="entry.id === company?.id ? 'true' : undefined"
              :class="entry.id === company?.id ? 'bg-selected' : 'hover:bg-selected'"
              class="flex min-h-11 items-center gap-3 px-3 py-2.5 text-ink no-underline md:px-4"
          >
            <ColorMark :color="entry.color"/>
            <span class="flex min-w-0 grow flex-col">
              <span class="flex min-w-0 items-center gap-2">
                <CompanyTag v-if="entry.tag">{{ entry.tag }}</CompanyTag>
                <RowTitle :class="entry.id === company?.id ? 'text-accent' : ''">{{ entry.name }}</RowTitle>
              </span>
              <MutedText>{{ openLabel({t, te}, `company.joinMode.${entry.joinMode}`, entry.joinMode) }}</MutedText>
            </span>
            <span class="flex shrink-0 flex-col items-end text-xs">
              <span>{{ t('companies.levelShort', {level: entry.level, name: entry.levelName}) }}</span>
              <span class="tabular text-ink-muted">{{ t('companies.membersOf', {members: count(entry.members, locale), max: count(entry.maxMembers, locale)}) }}</span>
            </span>
          </NuxtLink>
        </li>
      </ul>
    </PanelBox>
    <PageSwitcher v-model:page="list.page.value" :pages="list.result.value?.pages ?? 1"/>
  </ViewContent>
</template>
