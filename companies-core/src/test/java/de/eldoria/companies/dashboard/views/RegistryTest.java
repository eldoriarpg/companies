/*
 *     SPDX-License-Identifier: AGPL-3.0-only
 *
 *     Copyright (C) EldoriaRPG Team and Contributor
 */
package de.eldoria.companies.dashboard.views;

import de.eldoria.companies.components.company.CompanyPermission;
import de.eldoria.companies.components.company.JoinMode;
import de.eldoria.companies.dashboard.DashboardWorld;
import de.eldoria.companies.data.wrapper.company.CompanyDetails;
import de.eldoria.companies.data.wrapper.dashboard.StoredSession;
import de.eldoria.companies.util.Times;
import de.eldoria.companies.web.api.Actions;
import de.eldoria.companies.web.api.Protocol;
import de.eldoria.companies.web.api.action.ActionRequest;
import de.eldoria.companies.web.api.action.ActionResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The company registry and the public profile of a company, as any player reads them.
 */
class RegistryTest {
    private static final UUID NODE = UUID.fromString("00000000-0000-0000-0000-00000000000d");

    @TempDir
    Path directory;

    private DashboardWorld world;
    private UUID reader;
    private UUID orla;
    private UUID moss;
    private int miners;
    private int bakers;
    private int carvers;

    @BeforeEach
    void setUp() throws Exception {
        world = DashboardWorld.create(directory);
        reader = world.player("Ivy");
        orla = world.player("Orla");
        moss = world.player("Moss");
        var wren = world.player("Wren");
        miners = world.company(
                "Miners", Map.of(orla, List.of(CompanyPermission.OWNER), moss, List.of(), wren, List.of()));
        bakers = world.company("Bakers", Map.of(world.player("Fern"), List.of(CompanyPermission.OWNER)));
        carvers = world.company("carvers", Map.of(world.player("Hale"), List.of(CompanyPermission.OWNER)));
        details(miners, new CompanyDetails("We dig", "MIN", null, JoinMode.APPLICATIONS));
        details(bakers, new CompanyDetails(null, "BAK", null, JoinMode.OPEN));
        level(bakers, 2);
        level(miners, 3);
    }

    @AfterEach
    void tearDown() {
        world.close();
    }

    private void details(int company, CompanyDetails details) {
        var found =
                world.companies.retrieveCompanyById(company).asFuture().join().orElseThrow();
        world.companies.submitDetails(found, details).asFuture().join();
    }

    private void level(int company, int level) {
        var found =
                world.companies.retrieveCompanyById(company).asFuture().join().orElseThrow();
        world.companies.submitCompanyLevelUpdate(found, level).asFuture().join();
    }

    private ActionResult read(String action, String args) {
        var now = Times.now();
        var session = new StoredSession("session", reader, "name", NODE, now, now, now, now, null, Set.of());
        var request = new ActionRequest(
                "read",
                Protocol.VERSION,
                "session",
                reader,
                action,
                Protocol.mapper().readTree(args));
        return world.reads.answer(request, session, feature -> true);
    }

    private static List<String> names(ActionResult result) {
        var names = new ArrayList<String>();
        for (JsonNode entry : result.data().path("entries"))
            names.add(entry.path("name").asString());
        return names;
    }

    @Test
    void theRegistryListsEveryCompanyByLevelThenName() {
        var page = read(Actions.COMPANIES_LIST, "{\"page\":1,\"asc\":true}");

        assertTrue(page.ok(), page.reason());
        assertEquals(List.of("Miners", "Bakers", "carvers"), names(page));
        var miners = page.data().path("entries").get(0);
        assertEquals(3, miners.path("members").asInt());
        assertEquals(3, miners.path("level").asInt());
        assertEquals("MIN", miners.path("tag").asString());
        assertEquals("APPLICATIONS", miners.path("joinMode").asString());
        assertTrue(miners.path("maxMembers").asInt() > 0);
        assertFalse(miners.path("levelName").asString().isEmpty());
        assertEquals(1, page.data().path("pages").asInt());
    }

    @Test
    void theRegistryIsSearchedAndFiltered() {
        assertEquals(List.of("Miners"), names(read(Actions.COMPANIES_LIST, "{\"page\":1,\"search\":\"min\"}")));
        assertEquals(List.of("Bakers"), names(read(Actions.COMPANIES_LIST, "{\"page\":1,\"search\":\"bak\"}")));
        assertEquals(
                List.of("Miners", "Bakers"), names(read(Actions.COMPANIES_LIST, "{\"page\":1,\"recruiting\":true}")));
    }

    @Test
    void everySortTakesTheDirection() {
        assertEquals(
                List.of("Bakers", "carvers", "Miners"),
                names(read(Actions.COMPANIES_LIST, "{\"page\":1,\"sort\":\"name\",\"asc\":true}")));
        assertEquals(
                List.of("Miners", "carvers", "Bakers"),
                names(read(Actions.COMPANIES_LIST, "{\"page\":1,\"sort\":\"name\"}")));
        assertEquals(
                List.of("carvers", "Bakers", "Miners"),
                names(read(Actions.COMPANIES_LIST, "{\"page\":1,\"sort\":\"level\",\"asc\":true}")));
        assertEquals(
                List.of("Miners", "Bakers", "carvers"),
                names(read(Actions.COMPANIES_LIST, "{\"page\":1,\"sort\":\"members\"}")));
        assertEquals(
                3,
                read(Actions.COMPANIES_LIST, "{\"page\":1,\"sort\":\"founded\",\"asc\":true}")
                        .data()
                        .path("entries")
                        .size());
        assertEquals(
                "dashboard.invalid",
                read(Actions.COMPANIES_LIST, "{\"page\":1,\"sort\":\"wealth\"}").reason());
    }

    @Test
    void theRegistryIsPagedAndAPageTooFarShowsTheLast() {
        for (var i = 0; i < Views.COMPANY_PAGE_SIZE; i++) world.company("Guild " + i, Map.of());

        var second = read(Actions.COMPANIES_LIST, "{\"page\":2,\"sort\":\"name\",\"asc\":true}");
        var far = read(Actions.COMPANIES_LIST, "{\"page\":99,\"sort\":\"name\",\"asc\":true}");

        assertEquals(2, second.data().path("pages").asInt());
        assertEquals(3, names(second).size());
        assertEquals(2, far.data().path("page").asInt());
        assertEquals(names(second), names(far));
    }

    @Test
    void theProfileShowsWhatTheGameShowsAndWhetherTheReaderApplied() {
        var now = Times.now();
        world.memberships
                .submitApplication(miners, reader, "Hi", now, now.plusDays(1), 5)
                .join();

        var profile = read(Actions.COMPANIES_PROFILE, "{\"company\":" + miners + "}");

        assertTrue(profile.ok(), profile.reason());
        var data = profile.data();
        assertEquals("Miners", data.path("name").asString());
        assertEquals("We dig", data.path("description").asString());
        assertEquals("Orla", data.path("owner").path("name").asString());
        assertEquals("Orla", data.path("memberList").get(0).path("name").asString());
        assertEquals(3, data.path("memberList").size());
        assertTrue(data.path("applied").asBoolean());
        assertFalse(data.path("invited").asBoolean());
        assertFalse(data.has("treasury"));
        assertFalse(data.has("orders"));
    }

    @Test
    void anInviteShowsOnTheProfileAndAnUnknownCompanyIsRefused() {
        var now = Times.now();
        world.memberships
                .submitInvite(carvers, reader, orla, now, now.plusDays(1))
                .join();

        assertTrue(read(Actions.COMPANIES_PROFILE, "{\"company\":" + carvers + "}")
                .data()
                .path("invited")
                .asBoolean());
        assertEquals(
                "error.unknownCompany",
                read(Actions.COMPANIES_PROFILE, "{\"company\":9999}").reason());
        assertEquals("dashboard.invalid", read(Actions.COMPANIES_PROFILE, "{}").reason());
    }
}
