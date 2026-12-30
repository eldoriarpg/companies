/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
import type {CompanyProfileView} from '~/api/gateway'
import ButtonRow from '@/components/button/ButtonRow.vue'
import PrimaryButton from '@/components/button/PrimaryButton.vue'
import SecondaryButton from '@/components/button/SecondaryButton.vue'
import ActionNotice from '@/components/feedback/ActionNotice.vue'
import ConfirmStep from '@/components/feedback/ConfirmStep.vue'
import TextInput from '@/components/input/TextInput.vue'
import MutedText from '@/components/typography/MutedText.vue'

/**
 * What a player without a company can do about joining the company of a profile, as the game allows it: answer its
 * invite, join it when it is open, or apply with a message and take the application back when it takes applications.
 * A full company and one that only takes invited players offer nothing but the reason. Every answer emits
 * `changed`, and the page loads the profile again; until that is done, and for good after a join, nothing more can be
 * sent. A join brings the company with the next patch of the snapshot. Opening the application puts the focus on its
 * message, and cancelling it puts the focus back on Apply.
 */
const props = defineProps<{
  profile: CompanyProfileView
  /** Whether the profile is being loaded again, which holds every action back. */
  busy: boolean
}>()

const emit = defineEmits<{
  changed: []
}>()

const {t} = useI18n()
const action = useAction()
const applying = ref(false)
const message = ref('')
const joined = ref(false)
const held = computed(() => action.busy.value || props.busy || joined.value)

const full = computed(() => props.profile.members >= props.profile.maxMembers)
const target = computed(() => ({company: props.profile.id}))
const root = useTemplateRef<HTMLElement>('root')

watch(applying, async open => {
  await nextTick()
  root.value?.querySelector<HTMLElement>(open ? 'input' : '[data-testid="join-apply"]')?.focus()
})

/** Joins the open company. */
async function join(): Promise<void> {
  if (!(await action.run('company.join', target.value))) return
  joined.value = true
  emit('changed')
}

/** Sends the application with its message. */
async function apply(): Promise<void> {
  const text = message.value.trim()
  if (!text) return
  if (await action.run('company.join.apply', {...target.value, message: text})) {
    applying.value = false
    message.value = ''
    emit('changed')
  }
}

/** Takes the player's application back. */
async function withdraw(): Promise<void> {
  if (await action.run('company.join.withdraw', target.value)) emit('changed')
}

/** Accepts the company's invite. */
async function accept(): Promise<void> {
  if (!(await action.run('company.join.invite.accept', target.value))) return
  joined.value = true
  emit('changed')
}

/** Declines the company's invite. */
async function decline(): Promise<void> {
  if (await action.run('company.join.invite.deny', target.value)) emit('changed')
}
</script>

<template>
  <div ref="root" class="flex flex-col gap-2" data-testid="join-actions">
    <template v-if="profile.invited">
      <MutedText tag="p">{{ t('companies.join.invited') }}</MutedText>
      <ButtonRow>
        <PrimaryButton :disabled="held || full" data-testid="join-accept" @click="accept">{{ t('companies.join.accept') }}</PrimaryButton>
        <SecondaryButton :disabled="held" data-testid="join-decline" @click="decline">{{ t('companies.join.decline') }}</SecondaryButton>
      </ButtonRow>
      <MutedText v-if="full" tag="p">{{ t('companies.join.full') }}</MutedText>
    </template>
    <MutedText v-else-if="full" tag="p" data-testid="join-full">{{ t('companies.join.full') }}</MutedText>
    <ConfirmStep
        v-else-if="profile.joinMode === 'OPEN'"
        :trigger="t('companies.join.join')"
        :question="t('companies.join.joinQuestion', {company: profile.name})"
        :confirm="t('companies.join.joinConfirm')"
        :busy="held"
        @confirmed="join"
    />
    <template v-else-if="profile.joinMode === 'APPLICATIONS'">
      <template v-if="profile.applied">
        <MutedText tag="p" data-testid="join-applied">{{ t('companies.join.applied') }}</MutedText>
        <SecondaryButton class="self-start" :disabled="held" data-testid="join-withdraw" @click="withdraw">{{ t('companies.join.withdraw') }}</SecondaryButton>
      </template>
      <form v-else-if="applying" class="flex flex-col gap-2" @submit.prevent="apply">
        <TextInput v-model="message" :label="t('companies.join.message')" :hint="t('companies.join.messageHint')" data-testid="join-message"/>
        <ButtonRow>
          <PrimaryButton type="submit" :disabled="held || message.trim().length === 0" data-testid="join-send">{{ t('companies.join.send') }}</PrimaryButton>
          <SecondaryButton :disabled="held" @click="applying = false">{{ t('companies.join.cancel') }}</SecondaryButton>
        </ButtonRow>
      </form>
      <PrimaryButton v-else class="self-start" :disabled="held" data-testid="join-apply" @click="applying = true">{{ t('companies.join.apply') }}</PrimaryButton>
    </template>
    <MutedText v-else tag="p" data-testid="join-invite-only">{{ t('companies.join.inviteOnly') }}</MutedText>
    <ActionNotice :problem="action.problem.value"/>
  </div>
</template>
