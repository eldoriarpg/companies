/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
package de.eldoria.companies.web.gateway.snapshot;

import de.eldoria.companies.web.api.Actions;
import de.eldoria.companies.web.api.action.ActionRequest;
import de.eldoria.companies.web.api.action.ActionResult;
import de.eldoria.companies.web.gateway.node.NodeLink;
import de.eldoria.companies.web.gateway.node.NodeRequestException;
import de.eldoria.companies.web.gateway.storage.StoredSession;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Forwards a browser's read requests, such as an order search or an inbox page, to a node as {@code action}s and
 * keeps successful answers per session, action and arguments for {@value #CACHE_SECONDS} seconds. Search results are
 * not live; a browser asks again to refresh them.
 * <p>
 * Patches applied to a session's snapshot drop the session's cached answers they may change, as a browser that reads
 * again after such a change, for example the treasury log after a balance change, expects to see it:
 * <ul>
 *   <li>a patch below {@code player}, {@code company} or {@code orders}, or a reloaded snapshot, drops all of
 *   them;</li>
 *   <li>a patch below {@code rankings} drops the answers of the {@code rankings.*} actions;</li>
 *   <li>any other patch keeps them.</li>
 * </ul>
 * Dropping replaces the session's answers rather than emptying them, so an answer to a request sent before the drop
 * is stored where it is never served.
 * <p>
 * Paging arguments are kept within the node's limits: {@code page} is at least 1 and {@code pageSize} (or
 * {@code size}) at most the node's {@code maxPageSize}.
 */
public final class ReadRelay {
    /**
     * The actions that only read and may be forwarded.
     */
    public static final Set<String> READ_ACTIONS = Set.of(
            Actions.ORDERS_SEARCH,
            Actions.ORDERS_DETAILS,
            Actions.ORDERS_OWN_LIST,
            Actions.APPLICATIONS_LIST,
            Actions.COMPANIES_LIST,
            Actions.COMPANIES_PROFILE,
            Actions.TREASURY_LOG,
            Actions.INBOX_PAGE,
            Actions.RANKINGS_PAGE,
            Actions.RANKINGS_OWN,
            Actions.RANKINGS_HISTORY,
            Actions.MARKET_ITEM,
            Actions.MARKET_SEARCH,
            Actions.MARKET_TOP,
            Actions.MARKET_MOVERS,
            Actions.ORDERS_QUOTE,
            Actions.ORDERS_CATALOGUE,
            Actions.ORDERS_ITEMS,
            Actions.EVENTS_LIST,
            Actions.EVENTS_INFO,
            Actions.JOBS_LIST,
            Actions.JOBS_INFO,
            Actions.JOBS_SCHEMATICS_LIST,
            Actions.JOBS_AREAS_LIST,
            Actions.JOBS_AREAS_PREVIEW,
            Actions.JOBS_AREAS_SCHEMATIC,
            Actions.JOBS_AREAS_MATERIALS);

    /**
     * The actions that change something and may be forwarded. They are never cached, and a write drops every cached
     * answer of its session, since any of them may be outdated by it.
     */
    public static final Set<String> WRITE_ACTIONS = Set.of(
            Actions.ORDERS_ACCEPT,
            Actions.ORDERS_ABORT,
            Actions.ORDERS_CREATE,
            Actions.ORDERS_OWN_CANCEL,
            Actions.ORDERS_OWN_EXTEND,
            Actions.ORDERS_OWN_RAISE,
            Actions.INBOX_READ_ALL,
            Actions.INBOX_CLEAR,
            Actions.INBOX_MUTE,
            Actions.MEMBERS_REVOKE,
            Actions.MEMBERS_KICK,
            Actions.MEMBERS_LEAVE,
            Actions.MEMBERS_PERMISSIONS,
            Actions.APPLICATIONS_ACCEPT,
            Actions.APPLICATIONS_DENY,
            Actions.APPLICATIONS_JOIN_MODE,
            Actions.PROFILE_DESCRIPTION,
            Actions.PROFILE_TAG,
            Actions.PROFILE_COLOR,
            Actions.PROFILE_RENAME,
            Actions.TREASURY_DEPOSIT,
            Actions.TREASURY_WITHDRAW,
            Actions.TREASURY_SHARE,
            Actions.PERKS_BUY,
            Actions.MEMBERS_TRANSFER,
            Actions.COMPANY_CREATE,
            Actions.COMPANY_DISBAND,
            Actions.JOIN,
            Actions.JOIN_APPLY,
            Actions.JOIN_WITHDRAW,
            Actions.JOIN_INVITE_ACCEPT,
            Actions.JOIN_INVITE_DENY,
            Actions.ADMIN_ORDERS_INFO,
            Actions.ADMIN_ORDERS_SEARCH,
            Actions.ADMIN_ORDERS_UNCLAIM,
            Actions.ADMIN_ORDERS_CANCEL,
            Actions.ADMIN_ORDERS_DELIVER,
            Actions.ADMIN_ORDERS_EXTEND,
            Actions.ADMIN_PLAYERS_LOOKUP,
            Actions.ADMIN_PLAYERS_GRANT_ITEMS,
            Actions.ADMIN_PLAYERS_GRANT_MONEY,
            Actions.ADMIN_COMPANIES_TREASURY,
            Actions.ADMIN_COMPANIES_TREASURY_GIVE,
            Actions.ADMIN_COMPANIES_TREASURY_TAKE,
            Actions.ADMIN_COMPANIES_RENAME,
            Actions.ADMIN_COMPANIES_TRANSFER_OWNER,
            Actions.ADMIN_COMPANIES_DELETE,
            Actions.ADMIN_COMPANIES_PERKS,
            Actions.ADMIN_COMPANIES_PERKS_GRANT,
            Actions.ADMIN_COMPANIES_PERKS_TAKE,
            Actions.ADMIN_LEVELS_LIST,
            Actions.ADMIN_LEVELS_INFO,
            Actions.ADMIN_LEVELS_CREATE,
            Actions.ADMIN_LEVELS_EDIT,
            Actions.ADMIN_LEVELS_MOVE,
            Actions.ADMIN_LEVELS_REMOVE,
            Actions.ADMIN_LEVELS_RECALCULATE,
            Actions.ORDERS_DELIVER_LINE,
            Actions.ORDERS_DELIVER_ALL,
            Actions.ORDERS_DELIVER_RECEIVE,
            Actions.ORDERS_DELIVER_COLLECT,
            Actions.ADMIN_BOARDS_PRESETS,
            Actions.ADMIN_BOARDS_RELOAD,
            Actions.ADMIN_BOARDS_NPC_LIST,
            Actions.ADMIN_BOARDS_NPC_LINK,
            Actions.ADMIN_BOARDS_NPC_UNLINK,
            Actions.ADMIN_NODES_LIST,
            Actions.ADMIN_NODES_REMOVE,
            Actions.ADMIN_NODES_PRICES,
            Actions.ADMIN_CONFIG_SYNC,
            Actions.ADMIN_SETTINGS_GET,
            Actions.ADMIN_SETTINGS_HISTORY,
            Actions.ADMIN_SETTINGS_REVISION,
            Actions.ADMIN_SETTINGS_SAVE,
            Actions.ADMIN_SETTINGS_ROLLBACK,
            Actions.ADMIN_SETTINGS_ICON,
            Actions.ADMIN_SETUP_GET,
            Actions.ADMIN_SETUP_MARK,
            Actions.ADMIN_SYSTEM_ORDERS_LIST,
            Actions.ADMIN_SYSTEM_ORDERS_INFO,
            Actions.ADMIN_SYSTEM_ORDERS_STATS,
            Actions.ADMIN_SYSTEM_ORDERS_RULES,
            Actions.ADMIN_SYSTEM_ORDERS_RULES_SAVE,
            Actions.EVENTS_JOIN,
            Actions.EVENTS_LEAVE,
            Actions.ADMIN_OFFERS_LIST,
            Actions.ADMIN_OFFERS_INFO,
            Actions.ADMIN_OFFERS_CREATE,
            Actions.ADMIN_OFFERS_PAUSE,
            Actions.ADMIN_OFFERS_RESUME,
            Actions.ADMIN_OFFERS_CANCEL,
            Actions.ADMIN_OFFERS_OPEN,
            Actions.ADMIN_OFFERS_PRIZE,
            Actions.ADMIN_OFFERS_EDIT,
            Actions.ADMIN_EVENTS_LIST,
            Actions.ADMIN_EVENTS_CREATE,
            Actions.ADMIN_EVENTS_END,
            Actions.ADMIN_EVENTS_CANCEL,
            Actions.ADMIN_EVENTS_EXTEND,
            Actions.ADMIN_EVENTS_BUDGET,
            Actions.JOBS_CONTRACT,
            Actions.JOBS_DRAFTS_POST,
            Actions.JOBS_DRAFTS_EDIT,
            Actions.JOBS_DRAFTS_DELETE,
            Actions.JOBS_DRAFTS_SUPPLY,
            Actions.JOBS_DRAFTS_TAKE,
            Actions.JOBS_DESCRIBE,
            Actions.JOBS_APPROVE,
            Actions.JOBS_REJECT,
            Actions.JOBS_DISPUTE,
            Actions.JOBS_WITHDRAW,
            Actions.JOBS_CANCEL,
            Actions.JOBS_END,
            Actions.JOBS_TAKE,
            Actions.JOBS_GIVE_BACK,
            Actions.JOBS_DONE,
            Actions.JOBS_EXTEND,
            Actions.JOBS_EXTENSION_ASK,
            Actions.JOBS_EXTENSION_GRANT,
            Actions.JOBS_EXTENSION_REFUSE,
            Actions.JOBS_CANCEL_ACCEPT,
            Actions.JOBS_CANCEL_REFUSE,
            Actions.JOBS_COLLECT,
            Actions.JOBS_SCHEMATICS_UPLOAD,
            Actions.JOBS_SCHEMATICS_DELETE,
            Actions.JOBS_AREAS_DELETE,
            Actions.JOBS_AREAS_POST,
            Actions.JOBS_AREAS_BUILD,
            Actions.ADMIN_JOBS_DISPUTES,
            Actions.ADMIN_JOBS_SETTLE);

    /**
     * The actions on what lies on one node: the admin actions on its board signs and NPC links, and posting a job on a
     * stored area or posting a draft, which are checked in that node's world. They go to the node named in
     * {@code node}, and to the primary when none is named.
     */
    public static final Set<String> NODE_ACTIONS = Set.of(
            Actions.ADMIN_BOARDS_PRESETS,
            Actions.ADMIN_BOARDS_RELOAD,
            Actions.ADMIN_BOARDS_NPC_LIST,
            Actions.ADMIN_BOARDS_NPC_LINK,
            Actions.ADMIN_BOARDS_NPC_UNLINK,
            Actions.JOBS_AREAS_POST,
            Actions.JOBS_AREAS_PREVIEW,
            Actions.JOBS_AREAS_SCHEMATIC,
            Actions.JOBS_AREAS_MATERIALS,
            Actions.JOBS_AREAS_BUILD,
            Actions.JOBS_DRAFTS_POST);

    /**
     * The admin actions only the primary performs, as they push its files to the others. Without a ready primary
     * they reach no node.
     */
    public static final Set<String> PRIMARY_ACTIONS = Set.of(Actions.ADMIN_CONFIG_SYNC);

    /**
     * The actions that move items and so run with the player's inventory, on the node the player is online on.
     */
    public static final Set<String> PLAYER_ACTIONS = Set.of(
            Actions.ORDERS_DELIVER_LINE,
            Actions.ORDERS_DELIVER_ALL,
            Actions.ORDERS_DELIVER_RECEIVE,
            Actions.ORDERS_DELIVER_COLLECT,
            Actions.JOBS_DRAFTS_TAKE);

    private static final long CACHE_SECONDS = 30;
    private static final Set<String> SESSION_ROOTS = Set.of("player", "company", "orders");
    private static final String RANKINGS_ROOT = "rankings";
    private static final List<String> PAGE_SIZES = List.of("pageSize", "size");
    private final Map<String, Map<String, Cached>> sessions = new ConcurrentHashMap<>();
    private final Clock clock;
    private final Duration timeout;

    private record Cached(String action, ObjectNode result, Instant at) {}

    /**
     * @param clock the time
     * @param timeout how long to wait for the node's answer
     */
    public ReadRelay(Clock clock, Duration timeout) {
        this.clock = clock;
        this.timeout = timeout;
    }

    /**
     * @param session the session asking
     * @param link the node to ask
     * @param name a read action of {@link #READ_ACTIONS}
     * @param args the action's arguments, changed in place to fit the node's limits
     * @return the node's {@code action.result} as it sent it; fails with {@link NodeRequestException} when the node
     * refuses or does not answer
     */
    public CompletableFuture<ObjectNode> read(StoredSession session, NodeLink link, String name, ObjectNode args) {
        limitPaging(args, link.maxPageSize());
        String key = name + '\n' + args;
        Map<String, Cached> answers = sessions.computeIfAbsent(session.id(), id -> new ConcurrentHashMap<>());
        Cached cached = answers.get(key);
        if (cached != null && fresh(cached, clock.instant())) {
            return CompletableFuture.completedFuture(cached.result().deepCopy());
        }
        return link.request(
                        id -> new ActionRequest(
                                id, link.agreed().protocol(), session.id(), session.player(), name, args),
                        timeout)
                .thenApply(reply -> {
                    if (!(reply.message() instanceof ActionResult result)) {
                        throw new NodeRequestException(null, "The server answered with something else");
                    }
                    if (result.ok()) answers.put(key, new Cached(name, reply.raw(), clock.instant()));
                    return reply.raw().deepCopy();
                });
    }

    /**
     * Forwards an action that changes something. The answer is not cached, and the session's cached answers are
     * dropped once the request ends: performed, refused, failed or timed out, since a node may have performed an action
     * whose answer came too late.
     *
     * @param session the session asking
     * @param link the node to ask
     * @param name an action of {@link #WRITE_ACTIONS}
     * @param args the action's arguments
     * @return the node's {@code action.result} as it sent it; fails with {@link NodeRequestException} when the node
     * refuses or does not answer
     */
    public CompletableFuture<ObjectNode> write(StoredSession session, NodeLink link, String name, ObjectNode args) {
        return link.request(
                        id -> new ActionRequest(
                                id, link.agreed().protocol(), session.id(), session.player(), name, args),
                        timeout)
                .whenComplete((reply, failure) -> drop(session.id()))
                .thenApply(reply -> {
                    if (!(reply.message() instanceof ActionResult)) {
                        throw new NodeRequestException(null, "The server answered with something else");
                    }
                    return reply.raw().deepCopy();
                });
    }

    /**
     * A patch was applied to a session's snapshot; the session's answers it may change are forgotten.
     *
     * @param sessionId the session
     * @param path the patch's dotted path
     */
    public void patched(String sessionId, @Nullable String path) {
        if (path == null) return;
        String root = path.split("\\.", 2)[0];
        if (SESSION_ROOTS.contains(root)) {
            drop(sessionId);
        } else if (RANKINGS_ROOT.equals(root)) {
            sessions.computeIfPresent(sessionId, (id, answers) -> withoutRankings(answers));
        }
    }

    /**
     * Forgets the answers of a session.
     *
     * @param sessionId the session
     */
    public void drop(String sessionId) {
        sessions.remove(sessionId);
    }

    /**
     * Forgets answers older than the cache time and sessions without answers.
     */
    public void sweep() {
        Instant now = clock.instant();
        for (Map<String, Cached> answers : sessions.values()) {
            answers.values().removeIf(cached -> !fresh(cached, now));
        }
        sessions.values().removeIf(Map::isEmpty);
    }

    private static Map<String, Cached> withoutRankings(Map<String, Cached> answers) {
        Map<String, Cached> kept = new ConcurrentHashMap<>();
        answers.forEach((key, cached) -> {
            if (!cached.action().startsWith(RANKINGS_ROOT + '.')) kept.put(key, cached);
        });
        return kept;
    }

    private static boolean fresh(Cached cached, Instant now) {
        return cached.at().isAfter(now.minusSeconds(CACHE_SECONDS));
    }

    private static void limitPaging(ObjectNode args, int maxPageSize) {
        JsonNode page = args.get("page");
        if (page != null && page.isNumber() && page.asInt() < 1) args.put("page", 1);
        for (String field : PAGE_SIZES) {
            JsonNode size = args.get(field);
            if (size != null && size.isNumber()) args.put(field, Math.clamp(size.asInt(), 1, maxPageSize));
        }
    }
}
