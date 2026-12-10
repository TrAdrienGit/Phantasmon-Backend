package com.mystaria.phantasmon_backend.replay;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.mystaria.phantasmon_backend.battle.BattleRepository;
import com.mystaria.phantasmon_backend.battle.BattleSession;
import com.mystaria.phantasmon_backend.battle.BattleStatus;
import com.mystaria.phantasmon_backend.common.ApiException;
import com.mystaria.phantasmon_backend.player.Player;
import com.mystaria.phantasmon_backend.player.PlayerService;
import com.mystaria.phantasmon_backend.websocket.SessionRegistry;
import com.mystaria.phantasmon_backend.websocket.WsMessage;
import lombok.extern.slf4j.Slf4j;

/**
 * Battle replays (specifications/replays-cahier-des-charges.md, 2026-11-29). The host's client records a Ghost battle
 * between two players as a spectator sees it and sends it once the battle is over; each player then owns a copy in
 * their list ({@code OWN}), and may share it with any player by name ({@code SHARED}, "like a mail"). A list keeps its
 * 20 newest entries that are not favourites; favourites (50 at most per list) stay until their owner says otherwise.
 * A replay nobody has in their list any more is deleted.
 */
@Service
@Slf4j
public class ReplayService {

	/** Entries kept per list, favourites aside. */
	public static final int LIST_LIMIT = 20;
	public static final int FAVOURITE_LIMIT = 50;
	/** Shares a player may send in 24 hours (anti-spam). */
	public static final int SHARE_LIMIT = 20;
	public static final int MAX_BYTES = 4 * 1024 * 1024;
	public static final int TITLE_MAX = 40;
	private static final Set<String> KINDS = Set.of(ReplayEntry.OWN, ReplayEntry.SHARED);
	/** Battle ends that leave a whole battle; any other reason (disconnection, admin stop, backend lost) = interrupted. */
	private static final Set<String> COMPLETE_REASONS = Set.of("FINISHED", "FORFEIT");

	private final BattleReplayRepository replays;
	private final ReplayDataRepository data;
	private final ReplayEntryRepository entries;
	private final BattleRepository battles;
	private final PlayerService players;
	private final SessionRegistry sessionRegistry;
	private final Clock clock;

	public ReplayService(BattleReplayRepository replays, ReplayDataRepository data, ReplayEntryRepository entries,
			BattleRepository battles, PlayerService players, SessionRegistry sessionRegistry, Clock clock) {
		this.replays = replays;
		this.data = data;
		this.entries = entries;
		this.battles = battles;
		this.players = players;
		this.sessionRegistry = sessionRegistry;
		this.clock = clock;
	}

	/** What the host's client sends ({@code POST /replays}); {@code data} is the base64 of the gzip {@code .phr} file. */
	public record UploadRequest(UUID battleUuid, String format, String scene, Map<String, Object> teams, Integer turns,
			Long durationMs, Map<String, Object> versions, String data) {
	}

	/** One entry of a list, with its replay's details (never its recording). */
	public record ReplayView(UUID entryUuid, UUID replayUuid, String kind, boolean favourite, String title, boolean seen,
			Instant addedAt, String sharedByName,
			// Named by hand: SNAKE_CASE would write "player_auuid" (2026-11-29, the menu showed no names).
			@com.fasterxml.jackson.annotation.JsonProperty("player_a_uuid") UUID playerAUuid,
			@com.fasterxml.jackson.annotation.JsonProperty("player_a_name") String playerAName,
			@com.fasterxml.jackson.annotation.JsonProperty("player_b_uuid") UUID playerBUuid,
			@com.fasterxml.jackson.annotation.JsonProperty("player_b_name") String playerBName,
			UUID winnerUuid, String resultReason, boolean interrupted, String format, String scene, Map<String, Object> teams,
			int turns, long durationMs, Instant playedAt, Map<String, Object> versions, int sizeBytes) {

		static ReplayView of(ReplayEntry entry, BattleReplay replay) {
			return new ReplayView(entry.getUuid(), replay.getUuid(), entry.getKind(), entry.isFavourite(), entry.getTitle(),
					entry.isSeen(), entry.getAddedAt(), entry.getSharedByName(), replay.getPlayerA(), replay.getPlayerAName(),
					replay.getPlayerB(), replay.getPlayerBName(), replay.getWinnerUuid(), replay.getResultReason(),
					replay.isInterrupted(), replay.getFormat(), replay.getScene(), replay.getTeams(), replay.getTurns(),
					replay.getDurationMs(), replay.getPlayedAt(), replay.getVersions(), replay.getSizeBytes());
		}
	}

	public record ReplayList(String kind, int limit, int favouriteLimit, List<ReplayView> entries) {
	}

	public record ShareResult(String recipientName) {
	}

	// ---- Recording ----

	@Transactional
	public ReplayView upload(UUID callerUuid, UploadRequest request) {
		if (request == null || request.battleUuid() == null) {
			throw invalid("battle_uuid");
		}
		BattleSession session = battles.findById(request.battleUuid())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ERROR_REPLAY_BATTLE_NOT_FOUND", Map.of()));
		if (!callerUuid.equals(session.getHostUuid())) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ERROR_BATTLE_NOT_HOST", Map.of());
		}
		if (session.getStatus() == BattleStatus.ACTIVE || session.getStatus() == BattleStatus.PENDING) {
			throw new ApiException(HttpStatus.CONFLICT, "ERROR_REPLAY_BATTLE_NOT_OVER", Map.of());
		}
		// Two players only: a solo mirror or an NPC (Events) has no player of its own to own a copy.
		Player a = players.findById(session.getPlayerA()).orElse(null);
		Player b = session.getPlayerA().equals(session.getPlayerB()) ? null : players.findById(session.getPlayerB()).orElse(null);
		// Nor a battle whose player deleted their account since (D-45): the recording has their name.
		if (a == null || b == null || a.deleted() || b.deleted()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "ERROR_REPLAY_NOT_ALLOWED", Map.of());
		}
		if (replays.existsByBattleSessionUuid(session.getUuid())) {
			throw new ApiException(HttpStatus.CONFLICT, "ERROR_REPLAY_DUPLICATE", Map.of());
		}
		byte[] recording = decode(request.data());
		String format = bounded(request.format(), 64, "format");
		String scene = bounded(request.scene(), 200, "scene");
		if (request.teams() == null) {
			throw invalid("teams");
		}
		int turns = request.turns() == null ? -1 : request.turns();
		long duration = request.durationMs() == null ? -1 : request.durationMs();
		if (turns < 0 || turns > 10_000) {
			throw invalid("turns");
		}
		if (duration < 0 || duration > Duration.ofDays(1).toMillis()) {
			throw invalid("duration_ms");
		}
		Map<String, Object> result = session.getResult() == null ? Map.of() : session.getResult();
		Object winner = result.get("winner_uuid");
		String reason = result.get("reason") == null ? null : String.valueOf(result.get("reason"));
		boolean interrupted = session.getStatus() == BattleStatus.ABORTED || reason == null || !COMPLETE_REASONS.contains(reason);
		BattleReplay replay = new BattleReplay(UUID.randomUUID(), session.getUuid(), a.getUuid(), name(a), b.getUuid(), name(b),
				winner == null ? null : UUID.fromString(String.valueOf(winner)), reason, format, scene, request.teams(), turns,
				duration, session.getCreatedAt() != null ? session.getCreatedAt() : Instant.now(clock),
				request.versions() == null ? Map.of() : request.versions(), interrupted, recording.length);
		replays.saveAndFlush(replay);
		data.save(new ReplayData(replay.getUuid(), recording));
		Instant now = Instant.now(clock);
		ReplayEntry callerEntry = null;
		for (Player owner : List.of(a, b)) {
			ReplayEntry entry = entries.save(new ReplayEntry(UUID.randomUUID(), replay.getUuid(), owner.getUuid(),
					ReplayEntry.OWN, null, null, true, now));
			if (owner.getUuid().equals(callerUuid)) {
				callerEntry = entry;
			}
		}
		entries.flush();
		for (Player owner : List.of(a, b)) {
			evict(owner.getUuid(), ReplayEntry.OWN);
			sessionRegistry.send(owner.getUuid(), WsMessage.of("ReplaysChanged", Map.of("kind", ReplayEntry.OWN)));
		}
		log.info("Replay {} of battle {} recorded by {} ({} turns, {} bytes)", replay.getUuid(), session.getUuid(), callerUuid,
				turns, recording.length);
		return ReplayView.of(callerEntry, replay);
	}

	// ---- Lists ----

	@Transactional(readOnly = true)
	public ReplayList list(UUID ownerUuid, String rawKind) {
		String kind = kind(rawKind);
		List<ReplayEntry> own = entries.findByOwnerUuidAndKindOrderByAddedAtDesc(ownerUuid, kind);
		Map<UUID, BattleReplay> byUuid = replays.findAllById(own.stream().map(ReplayEntry::getReplayUuid).toList()).stream()
				.collect(Collectors.toMap(BattleReplay::getUuid, Function.identity()));
		List<ReplayView> views = new ArrayList<>();
		for (ReplayEntry entry : own) {
			BattleReplay replay = byUuid.get(entry.getReplayUuid());
			if (replay != null) {
				views.add(ReplayView.of(entry, replay));
			}
		}
		return new ReplayList(kind, LIST_LIMIT, FAVOURITE_LIMIT, views);
	}

	/** The recording, for a player who has the replay in one of their lists (anyone else: not found). */
	@Transactional(readOnly = true)
	public byte[] recording(UUID callerUuid, UUID replayUuid) {
		entries.findByOwnerUuidAndReplayUuid(callerUuid, replayUuid).orElseThrow(ReplayService::notFound);
		return data.findById(replayUuid).map(ReplayData::getData).orElseThrow(ReplayService::notFound);
	}

	/** Favourite, title and seen flag of one of the caller's entries; a null field is left as it is. */
	@Transactional
	public ReplayView update(UUID callerUuid, UUID entryUuid, Boolean favourite, String title, Boolean seen) {
		ReplayEntry entry = ownEntry(callerUuid, entryUuid);
		if (favourite != null && favourite && !entry.isFavourite()
				&& entries.countByOwnerUuidAndKindAndFavouriteTrue(callerUuid, entry.getKind()) >= FAVOURITE_LIMIT) {
			throw new ApiException(HttpStatus.CONFLICT, "ERROR_REPLAY_FAVOURITE_LIMIT", Map.of("limit", FAVOURITE_LIMIT));
		}
		if (favourite != null) {
			entry.setFavourite(favourite);
		}
		if (title != null) {
			String stripped = title.strip();
			if (stripped.length() > TITLE_MAX) {
				throw invalid("title");
			}
			entry.setTitle(stripped.isEmpty() ? null : stripped);
		}
		if (seen != null) {
			entry.setSeen(seen);
		}
		entries.save(entry);
		BattleReplay replay = replays.findById(entry.getReplayUuid()).orElseThrow(ReplayService::notFound);
		return ReplayView.of(entry, replay);
	}

	/** Takes the replay out of the caller's list only; deleted for good once nobody has it. */
	@Transactional
	public void delete(UUID callerUuid, UUID entryUuid) {
		ReplayEntry entry = ownEntry(callerUuid, entryUuid);
		remove(entry);
	}

	// ---- Sharing ----

	@Transactional
	public ShareResult share(UUID callerUuid, UUID entryUuid, String playerName) {
		ReplayEntry entry = ownEntry(callerUuid, entryUuid);
		Player recipient = players.findByName(playerName).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
				"ERROR_REPLAY_PLAYER_UNKNOWN", Map.of("name", String.valueOf(playerName))));
		if (recipient.getUuid().equals(callerUuid)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "ERROR_REPLAY_SHARE_SELF", Map.of());
		}
		Instant now = Instant.now(clock);
		if (entries.countBySharedByUuidAndAddedAtAfter(callerUuid, now.minus(Duration.ofDays(1))) >= SHARE_LIMIT) {
			throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "ERROR_REPLAY_SHARE_LIMIT", Map.of("limit", SHARE_LIMIT));
		}
		if (entries.findByOwnerUuidAndReplayUuid(recipient.getUuid(), entry.getReplayUuid()).isPresent()) {
			throw new ApiException(HttpStatus.CONFLICT, "ERROR_REPLAY_ALREADY_OWNED", Map.of("name", name(recipient)));
		}
		String senderName = players.findById(callerUuid).map(ReplayService::name).orElse("?");
		ReplayEntry shared = entries.saveAndFlush(new ReplayEntry(UUID.randomUUID(), entry.getReplayUuid(), recipient.getUuid(),
				ReplayEntry.SHARED, callerUuid, senderName, false, now));
		evict(recipient.getUuid(), ReplayEntry.SHARED);
		BattleReplay replay = replays.findById(entry.getReplayUuid()).orElseThrow(ReplayService::notFound);
		Map<String, Object> notice = new HashMap<>();
		notice.put("entry_uuid", shared.getUuid());
		notice.put("replay_uuid", replay.getUuid());
		notice.put("from_name", senderName);
		notice.put("player_a_name", replay.getPlayerAName());
		notice.put("player_b_name", replay.getPlayerBName());
		sessionRegistry.send(recipient.getUuid(), WsMessage.of("ReplayShared", notice));
		log.info("Replay {} shared by {} with {}", replay.getUuid(), callerUuid, recipient.getUuid());
		return new ShareResult(name(recipient));
	}

	// ---- Helpers ----

	/** Keeps the {@link #LIST_LIMIT} newest entries of the list that are not favourites; the older ones go. */
	private void evict(UUID ownerUuid, String kind) {
		int kept = 0;
		for (ReplayEntry entry : entries.findByOwnerUuidAndKindOrderByAddedAtDesc(ownerUuid, kind)) {
			if (entry.isFavourite()) {
				continue;
			}
			if (++kept > LIST_LIMIT) {
				remove(entry);
			}
		}
	}

	private void remove(ReplayEntry entry) {
		entries.delete(entry);
		entries.flush();
		if (entries.countByReplayUuid(entry.getReplayUuid()) == 0) {
			replays.deleteById(entry.getReplayUuid()); // its recording goes with it (ON DELETE CASCADE)
			log.info("Replay {} deleted: in nobody's list any more", entry.getReplayUuid());
		}
	}

	private ReplayEntry ownEntry(UUID callerUuid, UUID entryUuid) {
		return entries.findById(entryUuid).filter(entry -> entry.getOwnerUuid().equals(callerUuid))
				.orElseThrow(ReplayService::notFound);
	}

	private static String kind(String raw) {
		String kind = raw == null ? ReplayEntry.OWN : raw.strip().toUpperCase(Locale.ROOT);
		if (!KINDS.contains(kind)) {
			throw invalid("kind");
		}
		return kind;
	}

	private static byte[] decode(String base64) {
		byte[] bytes;
		try {
			bytes = base64 == null ? new byte[0] : Base64.getDecoder().decode(base64);
		} catch (IllegalArgumentException ex) {
			throw invalid("data");
		}
		// A gzip file, as the client writes it; nothing else is kept.
		if (bytes.length < 2 || (bytes[0] & 0xFF) != 0x1F || (bytes[1] & 0xFF) != 0x8B) {
			throw invalid("data");
		}
		if (bytes.length > MAX_BYTES) {
			throw new ApiException(HttpStatus.CONTENT_TOO_LARGE, "ERROR_REPLAY_TOO_LARGE", Map.of("max_bytes", MAX_BYTES));
		}
		return bytes;
	}

	private static String bounded(String value, int max, String field) {
		if (value == null || value.isBlank()) {
			return null;
		}
		String stripped = value.strip();
		if (stripped.length() > max) {
			throw invalid(field);
		}
		return stripped;
	}

	private static String name(Player player) {
		String name = player.getLastUsername();
		return name.length() > 16 ? name.substring(0, 16) : name;
	}

	private static ApiException invalid(String field) {
		return new ApiException(HttpStatus.BAD_REQUEST, "ERROR_REPLAY_INVALID", Map.of("field", field));
	}

	private static ApiException notFound() {
		return new ApiException(HttpStatus.NOT_FOUND, "ERROR_REPLAY_NOT_FOUND", Map.of());
	}
}
