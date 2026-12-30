/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
import {watchDebounced} from '@vueuse/core'
import {type CompanyListPage, type CompanySort, gatewayApi, type GatewayApi} from '~/api/gateway'
import {useLatest} from './useLatest'

const SEARCH_DELAY_MILLIS = 300

/** The sorts of the registry with the direction each starts in. */
export const COMPANY_SORTS: readonly {sort: CompanySort, asc: boolean}[] = [
    {sort: 'level', asc: false},
    {sort: 'name', asc: true},
    {sort: 'members', asc: false},
    {sort: 'founded', asc: true},
]

/**
 * The company registry: every company of the server a page at a time, searched by name or tag, sorted, and narrowed to
 * those taking members. A new search, sort or filter starts again on the first page; typing waits a moment before it
 * loads.
 *
 * @param api the gateway's calls, for tests
 * @returns the choices, the page shown, its state and the loader
 */
export function useCompanyList(api: GatewayApi = gatewayApi()) {
    const search = ref('')
    const sort = ref<CompanySort>('level')
    const asc = ref(false)
    const recruiting = ref(false)
    const page = ref(1)
    const result = shallowRef<CompanyListPage | null>(null)
    const status = ref<'loading' | 'ready' | 'failed'>('loading')
    const latest = useLatest()

    /** Loads the chosen page; an answer overtaken by a newer choice is dropped. */
    async function load(): Promise<void> {
        const ticket = latest.next()
        status.value = 'loading'
        try {
            const answer = await api.read('companies.list', {
                page: page.value,
                search: search.value.trim(),
                sort: sort.value,
                asc: asc.value,
                recruiting: recruiting.value,
            })
            if (!latest.is(ticket)) return
            result.value = answer
            status.value = 'ready'
        } catch {
            if (latest.is(ticket)) status.value = 'failed'
        }
    }

    /** Loads the first page again, after a change of what is listed. */
    function restart(): void {
        if (page.value === 1) void load()
        else page.value = 1
    }

    watchDebounced(search, restart, {debounce: SEARCH_DELAY_MILLIS})
    watch([sort, asc, recruiting], restart)
    watch(page, () => void load())

    return {search, sort, asc, recruiting, page, result, status: readonly(status), load}
}
