/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
import {useNow} from '@vueuse/core'
import {Feature} from '~/api/generated/protocol'
import CompanyTag from '@/components/badge/CompanyTag.vue'
import ButtonLink from '@/components/button/ButtonLink.vue'
import PanelBox from '@/components/container/PanelBox.vue'
import PlainList from '@/components/container/PlainList.vue'
import ColorMark from '@/components/display/ColorMark.vue'
import FigureValue from '@/components/display/FigureValue.vue'
import Alert from '@/components/feedback/Alert.vue'
import ViewContent from '@/components/layout/ViewContent.vue'
import MutedText from '@/components/typography/MutedText.vue'
import SectionHeader from '@/components/typography/SectionHeader.vue'
import {useCompanyProfile} from '~/composables/useCompanyProfile'
import {count, when} from '~/util/format'
import {openLabel} from '~/util/labels'
import JoinActions from './companyview/JoinActions.vue'

/**
 * The public profile of one company, as `/company profile` shows another company in game: tag and name with a mark in
 * the company colour, description, join mode, level, founding date, owner and members, and its place in the default
 * ranking. A player without a company finds what the join mode allows below it; the player's own company points to the
 * Company page instead. A server that does not list company profiles shows that notice, and nothing is loaded. Once
 * the snapshot brings this company as the player's own, after joining it here or anywhere else, the page moves on to
 * the Company page. A change of the player's invites loads the profile again, so an invite shows or goes without a
 * reload.
 */
const props = defineProps<{
  company: number
}>()

const {t, te, locale} = useI18n()
const {company: own, snapshot, supports} = useDashboard()
const now = useNow({interval: 60_000})
const profile = useCompanyProfile(() => props.company)

const offered = computed(() => supports(Feature.companies))
const mine = computed(() => own.value?.id === props.company)
const joins = computed(() => !own.value && supports(Feature['company.join']))

onMounted(() => {
  if (offered.value) void profile.load()
})
watch(() => own.value?.id, (current, before) => {
  if (current === props.company && before !== props.company) void navigateTo({name: 'company'})
})
watch(() => snapshot.value?.player.invites.some(invite => invite.company === props.company), (invited, before) => {
  if (offered.value && invited !== before) void profile.load()
})
</script>

<template>
  <ViewContent :title="profile.profile.value?.name ?? t('nav.companies')">
    <ButtonLink :to="{name: 'companies'}" icon="back" class="self-start">{{ t('companies.back') }}</ButtonLink>
    <Alert v-if="!offered" variant="notice">{{ t('dashboard.unavailable') }}</Alert>
    <Alert v-else-if="profile.status.value === 'failed' || profile.status.value === 'missing'" variant="problem">{{ t('companies.profileFailed') }}</Alert>
    <MutedText v-else-if="!profile.profile.value" tag="p" role="status">{{ t('companies.loading') }}</MutedText>
    <template v-else>
      <PanelBox padded data-testid="company-profile">
        <div class="flex items-center gap-2">
          <ColorMark :color="profile.profile.value.color"/>
          <CompanyTag v-if="profile.profile.value.tag">{{ profile.profile.value.tag }}</CompanyTag>
          <SectionHeader>{{ profile.profile.value.name }}</SectionHeader>
        </div>
        <MutedText v-if="profile.profile.value.description" tag="p">{{ profile.profile.value.description }}</MutedText>
        <div class="grid grid-cols-3 gap-2">
          <FigureValue :label="t('company.level')">{{ t('companies.levelShort', {level: profile.profile.value.level, name: profile.profile.value.levelName}) }}</FigureValue>
          <FigureValue :label="t('company.rank')">{{ profile.profile.value.rank ? `#${profile.profile.value.rank}` : '-' }}</FigureValue>
          <FigureValue :label="t('companies.members')">{{ t('companies.membersOf', {members: count(profile.profile.value.members, locale), max: count(profile.profile.value.maxMembers, locale)}) }}</FigureValue>
        </div>
        <MutedText tag="p">{{ openLabel({t, te}, `company.joinMode.${profile.profile.value.joinMode}`, profile.profile.value.joinMode) }} · {{ t('company.founded', {time: when(profile.profile.value.founded, now, locale)}) }}</MutedText>
        <ButtonLink v-if="mine" :to="{name: 'company'}" class="self-start" data-testid="company-profile-own">{{ t('companies.ownCompany') }}</ButtonLink>
        <JoinActions v-else-if="joins" :profile="profile.profile.value" :busy="profile.status.value === 'loading'" @changed="profile.load()"/>
      </PanelBox>
      <PanelBox :aria-label="t('companies.members')">
        <template #head>
          <SectionHeader>{{ t('companies.members') }}</SectionHeader>
        </template>
        <PlainList data-testid="company-profile-members">
          <li v-for="member in profile.profile.value.memberList" :key="member.uuid" class="flex items-center justify-between gap-3 border-b border-line-soft px-3 py-2.5 text-sm last:border-b-0 md:px-4">
            <span class="truncate">{{ member.name }}</span>
            <MutedText v-if="member.uuid === profile.profile.value.owner.uuid">{{ t('companies.owner') }}</MutedText>
          </li>
        </PlainList>
      </PanelBox>
    </template>
  </ViewContent>
</template>
