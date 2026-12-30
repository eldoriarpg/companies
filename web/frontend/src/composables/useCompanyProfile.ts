/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
import {type CompanyProfileView, gatewayApi, type GatewayApi} from '~/api/gateway'
import {useLatest} from './useLatest'

/**
 * The public profile of one company, loaded again after the player joined, applied, withdrew or answered an invite,
 * since no patch carries it.
 *
 * @param company the company id
 * @param api     the gateway's calls, for tests
 * @returns the profile, its state and the loader
 */
export function useCompanyProfile(company: MaybeRefOrGetter<number>, api: GatewayApi = gatewayApi()) {
    const profile = shallowRef<CompanyProfileView | null>(null)
    const status = ref<'loading' | 'ready' | 'missing' | 'failed'>('loading')
    const latest = useLatest()

    /** Loads the profile; an answer overtaken by a newer request is dropped. */
    async function load(): Promise<void> {
        const ticket = latest.next()
        const id = toValue(company)
        if (!Number.isInteger(id) || id <= 0) {
            profile.value = null
            status.value = 'missing'
            return
        }
        status.value = 'loading'
        try {
            const answer = await api.read('companies.profile', {company: id})
            if (!latest.is(ticket)) return
            profile.value = answer
            status.value = 'ready'
        } catch {
            if (latest.is(ticket)) status.value = 'failed'
        }
    }

    watch(() => toValue(company), () => void load())

    return {profile, status: readonly(status), load}
}
