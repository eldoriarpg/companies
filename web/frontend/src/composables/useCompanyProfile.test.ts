/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
import {describe, expect, it, vi} from 'vitest'
import type {CompanyProfileView, GatewayApi} from '~/api/gateway'
import {fakeApi} from '~/test/fakes'
import {useCompanyProfile} from './useCompanyProfile'

/** Loading the public profile of a company. */
describe('a company profile', () => {
    it('is marked failed when it cannot be loaded, and none is asked for an invalid id', async () => {
        const api = fakeApi()
        const read = vi.fn().mockRejectedValue(new Error('gone'))
        api.read = read as unknown as GatewayApi['read']

        const broken = useCompanyProfile(4, api)
        await broken.load()
        const invalid = useCompanyProfile(Number.NaN, api)
        await invalid.load()

        expect(broken.status.value).toBe('failed')
        expect(invalid.status.value).toBe('missing')
        expect(read).toHaveBeenCalledTimes(1)
    })

    it('loads a profile by its id', async () => {
        const api = fakeApi()
        const profile = {id: 4, name: 'Miners'} as CompanyProfileView
        const read = vi.fn().mockResolvedValue(profile)
        api.read = read as unknown as GatewayApi['read']

        const loaded = useCompanyProfile(4, api)
        await loaded.load()

        expect(read).toHaveBeenCalledWith('companies.profile', {company: 4})
        expect(loaded.profile.value?.name).toBe('Miners')
    })
})
