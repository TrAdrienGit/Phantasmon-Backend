package com.mystaria.phantasmon_backend.replay;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.mystaria.phantasmon_backend.TestcontainersConfiguration;
import com.mystaria.phantasmon_backend.auth.JwtService;
import com.mystaria.phantasmon_backend.battle.BattleRepository;
import com.mystaria.phantasmon_backend.battle.BattleSession;
import com.mystaria.phantasmon_backend.battle.BattleStatus;
import com.mystaria.phantasmon_backend.player.PlayerService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Battle replays: the host sends the battle once it is over, both players own a copy, lists keep 20 entries besides
 * favourites, a replay is shared by player name, and nobody else may read it.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = { "phantasmon.logging.enabled=false" })
@AutoConfigureMockMvc
class ReplayControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private PlayerService playerService;

	@Autowired
	private BattleRepository battleRepository;

	@Autowired
	private BattleReplayRepository replayRepository;

	private final ObjectMapper json = new ObjectMapper();

	private Account host;
	private Account guest;
	private Account friend;

	private record Account(UUID uuid, String name, String token) {
	}

	@BeforeEach
	void setUp() {
		host = account("Ho");
		guest = account("Gu");
		friend = account("Fr");
	}

	private Account account(String prefix) {
		UUID uuid = UUID.randomUUID();
		String name = prefix + uuid.toString().substring(0, 8);
		playerService.recordConnection(uuid, name);
		return new Account(uuid, name, "Bearer " + jwtService.issueAccessToken(uuid, name));
	}

	/** A live battle between the host and the guest, over ({@code status} FINISHED) or still on (ACTIVE). */
	private UUID battle(BattleStatus status, String reason) {
		BattleSession session = BattleSession.hosted(UUID.randomUUID(), host.uuid(), guest.uuid(), List.of(), List.of());
		session.setStatus(status);
		if (status != BattleStatus.ACTIVE) {
			Map<String, Object> result = new HashMap<>();
			result.put("winner_uuid", host.uuid().toString());
			result.put("reason", reason);
			session.setResult(result);
		}
		battleRepository.save(session);
		return session.getUuid();
	}

	private static byte[] gzip(String text) throws Exception {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (GZIPOutputStream zip = new GZIPOutputStream(out)) {
			zip.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
		}
		return out.toByteArray();
	}

	private ResultActions upload(Account caller, UUID battle, byte[] data) throws Exception {
		String body = """
				{"battle_uuid":"%s","format":"phantasmon:singles","scene":"cobblemon_battle_showtime:stadium|none",
				 "teams":{"a":[{"species":"gardevoir"}],"b":[{"species":"garchomp"}]},"turns":12,"duration_ms":245000,
				 "versions":{"cobblemon":"1.8.1"},"data":"%s"}""".formatted(battle, Base64.getEncoder().encodeToString(data));
		return mockMvc.perform(post("/replays").header("Authorization", caller.token()).contentType(MediaType.APPLICATION_JSON)
				.content(body));
	}

	private JsonNode list(Account caller, String kind) throws Exception {
		String body = mockMvc.perform(get("/replays").param("kind", kind).header("Authorization", caller.token()))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
		return json.readTree(body);
	}

	@Test
	void hostSendsTheBattleOnceItIsOverAndBothPlayersOwnIt() throws Exception {
		byte[] recording = gzip("PHR1 frames");

		upload(host, battle(BattleStatus.ACTIVE, null), recording).andExpect(status().isConflict())
				.andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_BATTLE_NOT_OVER"));
		UUID battle = battle(BattleStatus.FINISHED, "FINISHED");
		upload(guest, battle, recording).andExpect(status().isForbidden())
				.andExpect(jsonPath("$.error_code").value("ERROR_BATTLE_NOT_HOST"));
		upload(host, battle, "not gzip".getBytes()).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_INVALID"));
		upload(host, battle, recording).andExpect(status().isCreated())
				.andExpect(jsonPath("$.kind").value("OWN"))
				.andExpect(jsonPath("$.player_a_name").value(host.name()))
				.andExpect(jsonPath("$.player_b_name").value(guest.name()))
				.andExpect(jsonPath("$.winner_uuid").value(host.uuid().toString()))
				.andExpect(jsonPath("$.interrupted").value(false))
				.andExpect(jsonPath("$.turns").value(12));
		upload(host, battle, recording).andExpect(status().isConflict())
				.andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_DUPLICATE"));

		JsonNode guestList = list(guest, "OWN");
		assertThat(guestList.get("limit").asInt()).isEqualTo(20);
		assertThat(guestList.get("entries")).hasSize(1);
		String replay = guestList.get("entries").get(0).get("replay_uuid").asString();
		byte[] downloaded = mockMvc.perform(get("/replays/" + replay + "/data").header("Authorization", guest.token()))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
		assertThat(downloaded).isEqualTo(recording);
		mockMvc.perform(get("/replays/" + replay + "/data").header("Authorization", friend.token()))
				.andExpect(status().isNotFound()).andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_NOT_FOUND"));
		assertThat(list(friend, "OWN").get("entries")).isEmpty();
	}

	@Test
	void anInterruptedBattleIsMarkedSo() throws Exception {
		upload(host, battle(BattleStatus.ABORTED, "PARTNER_DISCONNECTED"), gzip("x")).andExpect(status().isCreated())
				.andExpect(jsonPath("$.interrupted").value(true));
	}

	@Test
	void sharedLikeAMailByPlayerName() throws Exception {
		upload(host, battle(BattleStatus.FINISHED, "FINISHED"), gzip("x")).andExpect(status().isCreated());
		String entry = list(host, "OWN").get("entries").get(0).get("entry_uuid").asString();

		share(host, entry, "Nobody" + UUID.randomUUID().toString().substring(0, 6)).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_PLAYER_UNKNOWN"));
		share(host, entry, host.name()).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_SHARE_SELF"));
		share(host, entry, guest.name()).andExpect(status().isConflict())
				.andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_ALREADY_OWNED"));
		share(friend, entry, guest.name()).andExpect(status().isNotFound());
		share(host, entry, friend.name().toLowerCase()).andExpect(status().isOk())
				.andExpect(jsonPath("$.recipient_name").value(friend.name()));

		JsonNode shared = list(friend, "SHARED").get("entries");
		assertThat(shared).hasSize(1);
		assertThat(shared.get(0).get("shared_by_name").asString()).isEqualTo(host.name());
		assertThat(shared.get(0).get("seen").asBoolean()).isFalse();
		// A shared replay may be shared again.
		share(friend, shared.get(0).get("entry_uuid").asString(), account("Re").name()).andExpect(status().isOk());
	}

	private ResultActions share(Account caller, String entry, String name) throws Exception {
		return mockMvc.perform(post("/replay-entries/" + entry + "/share").header("Authorization", caller.token())
				.contentType(MediaType.APPLICATION_JSON).content("{\"player_name\":\"" + name + "\"}"));
	}

	@Test
	void favouriteTitleAndSeen() throws Exception {
		upload(host, battle(BattleStatus.FINISHED, "FINISHED"), gzip("x")).andExpect(status().isCreated());
		String entry = list(host, "OWN").get("entries").get(0).get("entry_uuid").asString();
		mockMvc.perform(patch("/replay-entries/" + entry).header("Authorization", host.token())
						.contentType(MediaType.APPLICATION_JSON).content("{\"favourite\":true,\"title\":\"  Finale  \"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.favourite").value(true))
				.andExpect(jsonPath("$.title").value("Finale"));
		mockMvc.perform(patch("/replay-entries/" + entry).header("Authorization", host.token())
						.contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"" + "x".repeat(41) + "\"}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.error_code").value("ERROR_REPLAY_INVALID"));
		mockMvc.perform(patch("/replay-entries/" + entry).header("Authorization", guest.token())
						.contentType(MediaType.APPLICATION_JSON).content("{\"favourite\":true}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void listsKeepTwentyBesidesFavourites() throws Exception {
		upload(host, battle(BattleStatus.FINISHED, "FINISHED"), gzip("first")).andExpect(status().isCreated());
		JsonNode first = list(host, "OWN").get("entries").get(0);
		mockMvc.perform(patch("/replay-entries/" + first.get("entry_uuid").asString()).header("Authorization", host.token())
				.contentType(MediaType.APPLICATION_JSON).content("{\"favourite\":true}")).andExpect(status().isOk());
		upload(host, battle(BattleStatus.FINISHED, "FINISHED"), gzip("second")).andExpect(status().isCreated());
		String second = list(host, "OWN").get("entries").get(0).get("replay_uuid").asString();
		for (int i = 0; i < 20; i++) {
			upload(host, battle(BattleStatus.FINISHED, "FINISHED"), gzip("more " + i)).andExpect(status().isCreated());
		}

		// The host: the favourite and the 20 newest; the second battle, oldest non-favourite, is gone from the list.
		JsonNode entries = list(host, "OWN").get("entries");
		assertThat(entries).hasSize(21);
		assertThat(entries.valueStream().map(e -> e.get("replay_uuid").asString()))
				.contains(first.get("replay_uuid").asString()).doesNotContain(second);
		// The guest never made it a favourite: 20 only, and the first two are gone from their list.
		assertThat(list(guest, "OWN").get("entries")).hasSize(20);
		// The second battle is in nobody's list any more: deleted; the first stays for the host.
		assertThat(replayRepository.existsById(UUID.fromString(second))).isFalse();
		assertThat(replayRepository.existsById(UUID.fromString(first.get("replay_uuid").asString()))).isTrue();
	}

	@Test
	void deletedOnceInNobodysList() throws Exception {
		upload(host, battle(BattleStatus.FINISHED, "FINISHED"), gzip("x")).andExpect(status().isCreated());
		JsonNode hostEntry = list(host, "OWN").get("entries").get(0);
		UUID replay = UUID.fromString(hostEntry.get("replay_uuid").asString());
		mockMvc.perform(delete("/replay-entries/" + hostEntry.get("entry_uuid").asString()).header("Authorization", host.token()))
				.andExpect(status().isNoContent());
		assertThat(replayRepository.existsById(replay)).isTrue();
		String guestEntry = list(guest, "OWN").get("entries").get(0).get("entry_uuid").asString();
		mockMvc.perform(delete("/replay-entries/" + guestEntry).header("Authorization", host.token()))
				.andExpect(status().isNotFound());
		mockMvc.perform(delete("/replay-entries/" + guestEntry).header("Authorization", guest.token()))
				.andExpect(status().isNoContent());
		assertThat(replayRepository.existsById(replay)).isFalse();
	}
}
