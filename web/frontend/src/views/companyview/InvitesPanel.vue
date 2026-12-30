/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
import type {InviteView} from '~/api/generated/protocol'
import ButtonRow from '@/components/button/ButtonRow.vue'
import PrimaryButton from '@/components/button/PrimaryButton.vue'
import SecondaryButton from '@/components/button/SecondaryButton.vue'
import PanelBox from '@/components/container/PanelBox.vue'
import PlainList from '@/components/container/PlainList.vue'
import ActionNotice from '@/components/feedback/ActionNotice.vue'
import RowTitle from '@/components/typography/RowTitle.vue'
import SectionHeader from '@/components/typography/SectionHeader.vue'

/**
 * The invites of a player without a company, each with its company's profile, to accept or decline. An accepted invite
 * brings the company with the next patch of the snapshot; an answered invite leaves the list at once, whether or not
 * a patch of the invites follows.
 */
const props = defineProps<{
  invites: readonly InviteView[]
  /** Whether the server lists the profiles of companies. */
  profiles: boolean
}>()

const {t} = useI18n()
const action = useAction()
const answered = ref<number[]>([])
const open = computed(() => props.invites.filter(invite => !answered.value.includes(invite.company)))

/** Accepts the invite of a company. */
async function accept(company: number): Promise<void> {
  if (await action.run('company.join.invite.accept', {company})) answered.value = [...answered.value, company]
}

/** Declines the invite of a company. */
async function decline(company: number): Promise<void> {
  if (await action.run('company.join.invite.deny', {company})) answered.value = [...answered.value, company]
}
</script>

<template>
  <PanelBox v-if="open.length > 0 || action.problem.value" :aria-label="t('companies.invites.title')" data-testid="invites">
    <template #head>
      <SectionHeader>{{ t('companies.invites.title') }}</SectionHeader>
    </template>
    <PlainList>
      <li v-for="invite in open" :key="invite.company" class="flex flex-wrap items-center justify-between gap-3 border-b border-line-soft px-3 py-2.5 last:border-b-0 md:px-4">
        <NuxtLink v-if="profiles" :to="{name: 'company-profile', params: {id: String(invite.company)}}" class="truncate text-sm font-semibold text-accent">{{ invite.name }}</NuxtLink>
        <RowTitle v-else>{{ invite.name }}</RowTitle>
        <ButtonRow>
          <PrimaryButton :disabled="action.busy.value" :data-testid="`invite-accept-${invite.company}`" @click="accept(invite.company)">{{ t('companies.join.accept') }}</PrimaryButton>
          <SecondaryButton :disabled="action.busy.value" :data-testid="`invite-decline-${invite.company}`" @click="decline(invite.company)">{{ t('companies.join.decline') }}</SecondaryButton>
        </ButtonRow>
      </li>
    </PlainList>
    <div class="px-3 pb-2.5 md:px-4">
      <ActionNotice :problem="action.problem.value"/>
    </div>
  </PanelBox>
</template>
