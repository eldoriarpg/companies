/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
import {describe, expect, it, vi} from 'vitest'
import type {CompanyListPage, GatewayApi} from '~/api/gateway'
import {fakeApi} from '~/test/fakes'
import {useCompanyList} from './useCompanyList'

const PAGE: CompanyListPage = {page: 1, pages: 3, entries: []}

/** Loading the company registry. */
describe('the company registry', () => {
    it('asks for the chosen sort and filter and starts again on the first page', async () => {
        const api = fakeApi()
        const read = vi.fn().mockResolvedValue(PAGE)
        api.read = read as unknown as GatewayApi['read']
        const list = useCompanyList(api)
        await list.load()
        list.page.value = 3
        await nextTick()

        list.sort.value = 'members'
        list.recruiting.value = true
        await nextTick()
        await nextTick()

        expect(list.page.value).toBe(1)
        expect(read).toHaveBeenLastCalledWith('companies.list', {page: 1, search: '', sort: 'members', asc: false, recruiting: true})
    })

    it('keeps only the newest answer', async () => {
        const api = fakeApi()
        let first: (page: CompanyListPage) => void = () => {}
        api.read = vi.fn()
            .mockReturnValueOnce(new Promise(resolve => {
                first = resolve
            }))
            .mockResolvedValueOnce({...PAGE, pages: 2}) as unknown as GatewayApi['read']
        const list = useCompanyList(api)

        const overtaken = list.load()
        await list.load()
        first({...PAGE, pages: 9})
        await overtaken

        expect(list.result.value?.pages).toBe(2)
        expect(list.status.value).toBe('ready')
    })
})
