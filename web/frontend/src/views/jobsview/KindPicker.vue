/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
<script lang="ts" setup>
import RowButton from '@/components/button/RowButton.vue'
import SecondaryButton from '@/components/button/SecondaryButton.vue'
import PanelBox from '@/components/container/PanelBox.vue'
import PlainList from '@/components/container/PlainList.vue'
import RowTitle from '@/components/typography/RowTitle.vue'
import MutedText from '@/components/typography/MutedText.vue'
import SectionHeader from '@/components/typography/SectionHeader.vue'
import {JOB_CHOICES, type JobChoice} from './jobChoice'

/**
 * The first question of posting a job: what kind of work it is. A contract is described in words; dig, terraform,
 * harvest and build are done on one of the player's stored areas.
 */
defineEmits<{
  pick: [choice: JobChoice]
  close: []
}>()

const {t} = useI18n()
</script>

<template>
  <PanelBox :aria-label="t('jobs.post.title')" data-testid="job-kinds">
    <template #head>
      <SectionHeader>{{ t('jobs.post.title') }}</SectionHeader>
      <SecondaryButton data-testid="job-kinds-close" @click="$emit('close')">{{ t('jobs.post.close') }}</SecondaryButton>
    </template>
    <MutedText tag="p" class="px-3 pt-3">{{ t('jobs.post.lead') }}</MutedText>
    <PlainList>
      <li v-for="(choice, index) in JOB_CHOICES" :key="choice">
        <RowButton :data-testid="`job-kind-${choice}`" :data-autofocus="index === 0 || undefined" @click="$emit('pick', choice)">
          <span class="flex min-w-0 flex-col gap-0.5">
            <RowTitle>{{ t(`jobs.kind.${choice}`) }}</RowTitle>
            <MutedText>{{ t(`jobs.post.explain.${choice}`) }}</MutedText>
          </span>
        </RowButton>
      </li>
    </PlainList>
  </PanelBox>
</template>
