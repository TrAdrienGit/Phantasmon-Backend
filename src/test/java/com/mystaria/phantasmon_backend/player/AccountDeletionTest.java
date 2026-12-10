package com.mystaria.phantasmon_backend.player;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.mystaria.phantasmon_backend.TestcontainersConfiguration;
import com.mystaria.phantasmon_backend.auth.JwtService;
import com.mystaria.phantasmon_backend.pokemon.Pokemon;
import com.mystaria.phantasmon_backend.pokemon.PokemonRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Account deletion (D-45): nothing of the player is left, the others keep their history with an anonymous player. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = { "phantasmon.logging.enabled=false", "phantasmon.admin.file=build/test-admins.txt" })
@AutoConfigureMockMvc
class AccountDeletionTest {

	private static final Path ADMIN_FILE = Path.of("build/test-admins.txt");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private PlayerService playerService;

	@Autowired
	private PokemonRepository pokemonRepository;

	@Autowired
	private JdbcTemplate jdbc;

	private final UUID admin = UUID.randomUUID();
	private final UUID leaver = UUID.randomUUID();
	private final UUID other = UUID.randomUUID();

	@BeforeEach
	void setUp() throws Exception {
		playerService.recordConnection(admin, name(admin));
		playerService.recordConnection(leaver, name(leaver));
		playerService.recordConnection(other, name(other));
		Files.createDirectories(ADMIN_FILE.getParent());
		Files.writeString(ADMIN_FILE, name(admin) + "\n");
		Files.setLastModifiedTime(ADMIN_FILE, FileTime.from(Instant.now().plusSeconds((long) (Math.random() * 1000) + 1)));
	}

	private static String name(UUID uuid) {
		return "Pl" + uuid.toString().substring(0, 8);
	}

	private String token(UUID uuid) {
		return "Bearer " + jwtService.issueAccessToken(uuid, name(uuid));
	}

	private void fill(UUID a, UUID b) {
		pokemonRepository.saveAndFlush(new Pokemon(UUID.randomUUID(), a, "pikachu", null, (short) 50, "timid", "static", false,
				(short) 1, (short) 1, null, "1.8.1", Map.of("ivs", Map.of(), "evs", Map.of())));
		jdbc.update("INSERT INTO trades (uuid, initiator_uuid, recipient_uuid, offered_pokemon, requested_pokemon, status) VALUES (?, ?, ?, ?, ?, 'COMPLETED')",
				UUID.randomUUID(), a, b, UUID.randomUUID(), UUID.randomUUID());
		jdbc.update("INSERT INTO trades (uuid, initiator_uuid, recipient_uuid, offered_pokemon, requested_pokemon) VALUES (?, ?, ?, ?, ?)",
				UUID.randomUUID(), b, a, UUID.randomUUID(), UUID.randomUUID());
		jdbc.update("INSERT INTO battle_sessions (uuid, player_a, player_b, host_uuid, team_a, team_b, status, result) VALUES (?, ?, ?, ?, '[]', '[]', 'FINISHED', ?::jsonb)",
				UUID.randomUUID(), a, b, a, "{\"winner_uuid\": \"" + a + "\", \"reason\": \"FINISHED\"}");
		jdbc.update("INSERT INTO idempotency_keys (request_uuid, player_uuid, endpoint, response_snapshot) VALUES (?, ?, '/trades', ?::jsonb)",
				UUID.randomUUID(), b, "{\"recipient_uuid\": \"" + a + "\"}");
		jdbc.update("INSERT INTO idempotency_keys (request_uuid, player_uuid, endpoint) VALUES (?, ?, '/pokemon')", UUID.randomUUID(), a);
		jdbc.update("INSERT INTO hub_chat_mutes (player_uuid, muted_by, muted_until) VALUES (?, ?, now())", b, a);
	}

	private UUID replay(UUID a, UUID b) {
		UUID replay = UUID.randomUUID();
		jdbc.update("""
				INSERT INTO battle_replays (uuid, player_a, player_a_name, player_b, player_b_name, teams, turns, duration_ms, played_at, versions, size_bytes)
				VALUES (?, ?, ?, ?, ?, '{}', 1, 1, now(), '{}', 1)""", replay, a, name(a), b, name(b));
		jdbc.update("INSERT INTO battle_replay_data (replay_uuid, data) VALUES (?, ?)", replay, new byte[] { 1 });
		return replay;
	}

	private void entry(UUID replay, UUID owner, UUID sharedBy) {
		jdbc.update("INSERT INTO replay_entries (uuid, replay_uuid, owner_uuid, kind, shared_by_uuid, shared_by_name) VALUES (?, ?, ?, ?, ?, ?)",
				UUID.randomUUID(), replay, owner, sharedBy == null ? "OWN" : "SHARED", sharedBy, sharedBy == null ? null : name(sharedBy));
	}

	/** Every row of every table of the database that still has {@code text} anywhere. */
	private List<String> tablesWith(String text) {
		return jdbc.queryForList("SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE'",
				String.class).stream().filter(table -> Boolean.TRUE.equals(jdbc.queryForObject(
						"SELECT EXISTS (SELECT 1 FROM \"" + table + "\" t WHERE t::text LIKE ?)", Boolean.class, "%" + text + "%"))).toList();
	}

	@Test
	void nothingOfThePlayerIsLeftAndTheOtherKeepsTheHistory() throws Exception {
		fill(leaver, other);
		UUID theirs = replay(leaver, other);
		entry(theirs, leaver, null);
		entry(theirs, other, null);
		UUID foreign = replay(other, admin);
		entry(foreign, other, leaver);
		UUID onlyInTheirList = replay(other, admin);
		entry(onlyInTheirList, leaver, other);
		assertThat(tablesWith(leaver.toString())).isNotEmpty();

		mockMvc.perform(delete("/account").header("Authorization", token(leaver)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.deleted").value(true));

		assertThat(tablesWith(leaver.toString())).isEmpty();
		assertThat(tablesWith(name(leaver))).isEmpty();
		UUID anonymous = jdbc.queryForObject("SELECT player_a FROM battle_sessions WHERE player_b = ?", UUID.class, other);
		assertThat(playerService.findById(anonymous).orElseThrow().deleted()).isTrue();
		assertThat(jdbc.queryForObject("SELECT result ->> 'winner_uuid' FROM battle_sessions WHERE player_b = ?", String.class, other))
				.isEqualTo(anonymous.toString());
		assertThat(jdbc.queryForList("SELECT status FROM trades WHERE initiator_uuid = ? OR recipient_uuid = ?", String.class, other, other))
				.containsExactlyInAnyOrder("COMPLETED", "CANCELLED");
		assertThat(jdbc.queryForList("SELECT uuid FROM battle_replays WHERE uuid IN (?, ?, ?)", UUID.class, theirs, foreign, onlyInTheirList))
				.containsExactly(foreign);
		assertThat(jdbc.queryForObject("SELECT shared_by_name FROM replay_entries WHERE replay_uuid = ?", String.class, foreign))
				.isEqualTo(Player.DELETED_NAME);
		assertThat(playerService.findByName(Player.DELETED_NAME)).isEmpty();
	}

	@Test
	void twoPlayersWhoFoughtEachOtherCanBothLeave() throws Exception {
		fill(leaver, other);

		mockMvc.perform(delete("/account").header("Authorization", token(leaver))).andExpect(status().isOk());
		mockMvc.perform(delete("/account").header("Authorization", token(other))).andExpect(status().isOk());

		assertThat(tablesWith(other.toString())).isEmpty();
	}

	@Test
	void theTokensOfADeletedAccountNoLongerWork() throws Exception {
		String token = token(leaver);
		String refresh = jwtService.issueRefreshToken(leaver);

		mockMvc.perform(delete("/account").header("Authorization", token)).andExpect(status().isOk());

		mockMvc.perform(get("/admin/me").header("Authorization", token)).andExpect(status().is4xxClientError());
		assertThat(jwtService.parseRefreshToken(refresh)).isEmpty();
		assertThat(jwtService.parseAccessToken(token(other).substring(7))).isPresent();
	}

	@Test
	void anAdminDeletesAPlayerByNameAndNobodyElseCan() throws Exception {
		mockMvc.perform(delete("/admin/players/" + name(leaver)).header("Authorization", token(other)))
				.andExpect(status().isForbidden()).andExpect(jsonPath("$.error_code").value("ERROR_ADMIN_REQUIRED"));
		mockMvc.perform(delete("/admin/players/" + name(leaver).toLowerCase()).header("Authorization", token(admin)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.player").value(name(leaver)));
		mockMvc.perform(delete("/admin/players/" + name(leaver)).header("Authorization", token(admin)))
				.andExpect(status().isNotFound()).andExpect(jsonPath("$.error_code").value("ERROR_PLAYER_NOT_FOUND"));
	}

	@Test
	void anAdminsAccountIsKeptUntilTheyLeaveTheAdminList() throws Exception {
		mockMvc.perform(delete("/account").header("Authorization", token(admin)))
				.andExpect(status().isConflict()).andExpect(jsonPath("$.error_code").value("ERROR_ACCOUNT_ADMIN"));
		assertThat(playerService.findById(admin)).isPresent();
	}
}
