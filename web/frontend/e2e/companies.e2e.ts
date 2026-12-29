/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
import {expect, test, type Page} from '@playwright/test'
import {logIn, openDashboard, openSection} from './session'

/**
 * Opens the profile of a company from the registry.
 *
 * @param page the page
 * @param name the company's name
 */
async function openProfile(page: Page, name: string): Promise<void> {
    await page.getByTestId('companies').getByRole('link', {name: new RegExp(name)}).click()
    await expect(page.getByTestId('company-profile').getByRole('heading', {name})).toBeVisible()
}

/** The company registry, the profiles of companies and joining one from the dashboard. */
test.describe('companies', () => {
    test('lists every company, searched, sorted and narrowed to those taking members', async ({page}, info) => {
        await openDashboard(page, 'CALM01')
        await openSection(page, info, 'Companies')

        const list = page.getByTestId('companies')
        await expect(list.getByRole('link')).toHaveCount(4)
        await expect(list.getByRole('link').first()).toContainText('Stonebridge Builders')
        await expect(list.getByRole('link').first()).toHaveAttribute('aria-current', 'true')

        await page.getByLabel('Sort by').selectOption('name')
        await expect(list.getByRole('link').first()).toContainText('Ashlight')
        await page.getByLabel('Taking members').check()
        await expect(list.getByRole('link')).toHaveCount(3)
        await page.getByLabel('Search by name or tag').fill('grn')
        await expect(list.getByRole('link')).toHaveCount(1)
        await expect(list.getByRole('link')).toContainText('Greenfield Farms')
    })

    test('shows the own company with a way to the company page and no joining', async ({page}, info) => {
        await openDashboard(page, 'CALM01')
        await openSection(page, info, 'Companies')
        await openProfile(page, 'Stonebridge Builders')

        await expect(page.getByTestId('company-profile-own')).toBeVisible()
        await expect(page.getByTestId('join-actions')).toHaveCount(0)
        await expect(page.getByTestId('company-profile-members').getByText('Hale')).toBeVisible()
    })

    test('opens a profile from the rankings', async ({page}, info) => {
        await openDashboard(page, 'CALM01')
        await openSection(page, info, 'Rankings')

        await page.getByTestId('rankings').getByRole('link', {name: 'Copperworks'}).click()

        await expect(page).toHaveURL(/\/app\/companies\/3$/)
        await expect(page.getByTestId('company-profile').getByRole('heading', {name: 'Copperworks'})).toBeVisible()
    })

    test('lets a player without a company join an open company and moves on to it', async ({page}) => {
        await logIn(page, 'LONE01')
        await page.goto('/app/company')

        await expect(page.getByTestId('invites').getByText('Copperworks')).toBeVisible()
        await page.getByTestId('company-find').click()

        await openProfile(page, 'Greenfield Farms')
        await expect(page.getByText('Wheat, carrots and a lot of bread.')).toBeVisible()
        await page.getByRole('button', {name: 'Join'}).click()
        await expect(page.getByText('Join Greenfield Farms?')).toBeVisible()
        await page.getByRole('button', {name: 'Join it'}).click()
        await expect(page).toHaveURL(/\/app\/company$/)
        await expect(page.getByRole('heading', {name: 'Greenfield Farms', level: 1})).toBeVisible()
    })

    test('lets a player without a company apply and withdraw, and shows full and invite-only companies', async ({page}) => {
        await logIn(page, 'LONE01')
        await page.goto('/app/companies')
        await openProfile(page, 'Stonebridge Builders')
        await page.getByTestId('join-apply').click()
        await expect(page.getByLabel('Your message')).toBeFocused()
        await expect(page.getByTestId('join-send')).toBeDisabled()
        await page.getByLabel('Your message').fill('I build roofs.')
        await page.getByTestId('join-send').click()
        await expect(page.getByTestId('join-applied')).toBeVisible()
        await page.getByTestId('join-withdraw').click()
        await expect(page.getByTestId('join-apply')).toBeVisible()
        await page.getByTestId('join-apply').click()
        await page.getByRole('button', {name: 'Cancel'}).click()
        await expect(page.getByTestId('join-apply')).toBeFocused()

        await page.goto('/app/companies')
        await openProfile(page, 'Ashlight')
        await expect(page.getByTestId('join-full')).toBeVisible()

        await page.goto('/app/companies')
        await openProfile(page, 'Copperworks')
        await page.getByTestId('join-decline').click()
        await expect(page.getByTestId('join-invite-only')).toBeVisible()
    })

    test('accepts an invite on the company page and shows the company joined', async ({page}) => {
        await logIn(page, 'LONE01')
        await page.goto('/app/company')

        await page.getByTestId('invite-accept-3').click()

        await expect(page.getByRole('heading', {name: 'Copperworks', level: 1})).toBeVisible()
        await expect(page.getByTestId('invites')).toHaveCount(0)
    })
})
