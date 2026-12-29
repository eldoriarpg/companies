/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */

/** The kinds of job a player picks from when posting one, in the order they are offered. */
export const JOB_CHOICES = ['contract', 'dig', 'terraform', 'harvest', 'build'] as const

/** One kind of job to post: a contract described in words, or a kind of work on a stored area. */
export type JobChoice = typeof JOB_CHOICES[number]

/** The kinds of work posted on a stored area. */
export type AreaChoice = Exclude<JobChoice, 'contract'>

/**
 * Whether a choice is work on a stored area.
 *
 * @param choice the kind picked
 * @returns true for dig, terraform, harvest and build
 */
export function onArea(choice: JobChoice): choice is AreaChoice {
    return choice !== 'contract'
}
