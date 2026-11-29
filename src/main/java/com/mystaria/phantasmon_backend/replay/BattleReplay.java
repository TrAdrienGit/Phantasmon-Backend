package com.mystaria.phantasmon_backend.replay;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A recorded Ghost battle between two players (specifications/replays-cahier-des-charges.md), stored once whoever has
 * it in their list ({@link ReplayEntry}). Its recording lives apart ({@link ReplayData}) so lists never read it.
 * {@code teams}, {@code scene}, {@code format}, {@code turns} and {@code durationMs} come from the host's client, like
 * the battle itself (D-05); players, names and result come from the battle session.
 */
@Entity
@Table(name = "battle_replays")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BattleReplay {

	@Id
	private UUID uuid;

	@Column(name = "battle_session_uuid", unique = true)
	private UUID battleSessionUuid;

	@Column(name = "player_a", nullable = false)
	private UUID playerA;

	@Column(name = "player_a_name", nullable = false, length = 16)
	private String playerAName;

	@Column(name = "player_b", nullable = false)
	private UUID playerB;

	@Column(name = "player_b_name", nullable = false, length = 16)
	private String playerBName;

	@Column(name = "winner_uuid")
	private UUID winnerUuid;

	@Column(name = "result_reason", length = 32)
	private String resultReason;

	@Column(length = 64)
	private String format;

	@Column(length = 200)
	private String scene;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false)
	private Map<String, Object> teams;

	@Column(nullable = false)
	private int turns;

	@Column(name = "duration_ms", nullable = false)
	private long durationMs;

	@Column(name = "played_at", nullable = false)
	private Instant playedAt;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false)
	private Map<String, Object> versions;

	@Column(nullable = false)
	private boolean interrupted;

	@Column(name = "size_bytes", nullable = false)
	private int sizeBytes;

	@SuppressWarnings("java:S107") // one column each, all required
	BattleReplay(UUID uuid, UUID battleSessionUuid, UUID playerA, String playerAName, UUID playerB, String playerBName,
			UUID winnerUuid, String resultReason, String format, String scene, Map<String, Object> teams, int turns,
			long durationMs, Instant playedAt, Map<String, Object> versions, boolean interrupted, int sizeBytes) {
		this.uuid = uuid;
		this.battleSessionUuid = battleSessionUuid;
		this.playerA = playerA;
		this.playerAName = playerAName;
		this.playerB = playerB;
		this.playerBName = playerBName;
		this.winnerUuid = winnerUuid;
		this.resultReason = resultReason;
		this.format = format;
		this.scene = scene;
		this.teams = teams;
		this.turns = turns;
		this.durationMs = durationMs;
		this.playedAt = playedAt;
		this.versions = versions;
		this.interrupted = interrupted;
		this.sizeBytes = sizeBytes;
	}
}
