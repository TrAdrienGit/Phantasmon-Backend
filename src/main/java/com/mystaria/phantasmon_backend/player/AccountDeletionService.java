package com.mystaria.phantasmon_backend.player;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.mystaria.phantasmon_backend.addon.PlayerDataEraser;
import com.mystaria.phantasmon_backend.admin.AdminService;
import com.mystaria.phantasmon_backend.auth.JwtService;
import com.mystaria.phantasmon_backend.common.ApiException;
import com.mystaria.phantasmon_backend.hub.HubAnchor;
import com.mystaria.phantasmon_backend.hub.HubAnchorRepository;
import com.mystaria.phantasmon_backend.hub.HubAnchorService;
import com.mystaria.phantasmon_backend.websocket.PhantasmonWebSocketHandler;
import com.mystaria.phantasmon_backend.websocket.SessionRegistry;
import com.mystaria.phantasmon_backend.websocket.WsMessage;

import lombok.extern.slf4j.Slf4j;

/**
 * Deletes a player's account (D-45). Gone for good: their Pokémon, profile, anchors, rewards, mute, replay lists, and
 * every replay of a battle they played, in anyone's list (their name and UUID are inside the recording). The trades and
 * battles stay for the other player, under an anonymous player of their own ({@link Player#DELETED_NAME}) made for this
 * deletion: two deleted players never merge, and nothing links the anonymous UUID to the old one.
 *
 * <p>Plain SQL rather than entities: whole tables are rewritten, and the owner columns are not updatable ones.
 */
@Service
@Slf4j
public class AccountDeletionService {

	private record ReplayOwner(UUID owner, String kind) {
	}

	private final JdbcTemplate jdbc;
	private final TransactionTemplate transaction;
	private final AdminService adminService;
	private final JwtService jwtService;
	private final PhantasmonWebSocketHandler webSockets;
	private final SessionRegistry sessions;
	private final HubAnchorRepository anchors;
	private final HubAnchorService anchorService;
	private final ObjectProvider<PlayerDataEraser> addons;

	public AccountDeletionService(JdbcTemplate jdbc, TransactionTemplate transaction, AdminService adminService,
			JwtService jwtService, PhantasmonWebSocketHandler webSockets, SessionRegistry sessions, HubAnchorRepository anchors,
			HubAnchorService anchorService, ObjectProvider<PlayerDataEraser> addons) {
		this.jdbc = jdbc;
		this.transaction = transaction;
		this.adminService = adminService;
		this.jwtService = jwtService;
		this.webSockets = webSockets;
		this.sessions = sessions;
		this.anchors = anchors;
		this.anchorService = anchorService;
		this.addons = addons;
	}

	/** Deletes {@code player}'s account; an admin's is refused until they leave the admin list, kept by the host. */
	public void delete(UUID player) {
		if (Boolean.FALSE.equals(jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM players WHERE uuid = ?)", Boolean.class, player))) {
			throw new ApiException(HttpStatus.NOT_FOUND, "ERROR_PLAYER_NOT_FOUND", Map.of("player_uuid", player));
		}
		if (adminService.isAdmin(player)) {
			throw new ApiException(HttpStatus.CONFLICT, "ERROR_ACCOUNT_ADMIN", Map.of());
		}
		addons.orderedStream().forEach(addon -> addon.checkErasable(player));

		// Out first: their battle, trade and hub end while the account still exists, and no token of theirs works after.
		jwtService.revokeTokens(player);
		webSockets.disconnect(player);

		List<HubAnchor> removedAnchors = anchors.findByOwnerUuidOrderByNameAsc(player);
		List<ReplayOwner> replayOwners = jdbc.query("""
				SELECT DISTINCT e.owner_uuid, e.kind FROM replay_entries e JOIN battle_replays r ON r.uuid = e.replay_uuid
				WHERE (r.player_a = ? OR r.player_b = ?) AND e.owner_uuid <> ?
				""", (rs, i) -> new ReplayOwner(rs.getObject(1, UUID.class), rs.getString(2)), player, player, player);
		transaction.executeWithoutResult(status -> erase(player));
		log.info("An account was deleted");

		anchorService.afterOwnerErased(removedAnchors);
		replayOwners.forEach(each -> sessions.send(each.owner(), WsMessage.of("ReplaysChanged", Map.of("kind", each.kind()))));
	}

	private void erase(UUID player) {
		UUID anonymous = UUID.randomUUID();
		jdbc.update("INSERT INTO players (uuid, last_username) VALUES (?, ?)", anonymous, Player.DELETED_NAME);
		addons.orderedStream().forEach(addon -> addon.erase(player, anonymous, Player.DELETED_NAME));

		jdbc.update("DELETE FROM battle_replays WHERE player_a = ? OR player_b = ?", player, player);
		jdbc.update("DELETE FROM replay_entries WHERE owner_uuid = ?", player);
		jdbc.update("DELETE FROM battle_replays r WHERE NOT EXISTS (SELECT 1 FROM replay_entries e WHERE e.replay_uuid = r.uuid)");
		jdbc.update("UPDATE replay_entries SET shared_by_uuid = ?, shared_by_name = ? WHERE shared_by_uuid = ?", anonymous,
				Player.DELETED_NAME, player);

		jdbc.update("UPDATE trades SET status = 'CANCELLED', resolved_at = now() WHERE status = 'PENDING' AND (initiator_uuid = ? OR recipient_uuid = ?)",
				player, player);
		jdbc.update("UPDATE trades SET initiator_uuid = ? WHERE initiator_uuid = ?", anonymous, player);
		jdbc.update("UPDATE trades SET recipient_uuid = ? WHERE recipient_uuid = ?", anonymous, player);

		jdbc.update("UPDATE battle_sessions SET result = replace(result::text, ?, ?)::jsonb WHERE (player_a = ? OR player_b = ?) AND result IS NOT NULL",
				player.toString(), anonymous.toString(), player, player);
		jdbc.update("UPDATE battle_sessions SET player_a = ? WHERE player_a = ?", anonymous, player);
		jdbc.update("UPDATE battle_sessions SET player_b = ? WHERE player_b = ?", anonymous, player);
		jdbc.update("UPDATE battle_sessions SET host_uuid = ? WHERE host_uuid = ?", anonymous, player);

		// The stored answers of the other players' requests may name them too (a trade proposed to them).
		jdbc.update("DELETE FROM idempotency_keys WHERE player_uuid = ? OR response_snapshot::text LIKE ?", player, "%" + player + "%");
		jdbc.update("UPDATE hub_chat_mutes SET muted_by = ? WHERE muted_by = ?", anonymous, player);
		jdbc.update("UPDATE player_rewards SET granted_by = NULL WHERE granted_by = ?", player);
		jdbc.update("DELETE FROM hub_anchors WHERE owner_uuid = ?", player);
		jdbc.update("DELETE FROM pokemon WHERE owner_uuid = ?", player);
		// Their profile, mute and rewards go with them (ON DELETE CASCADE); the hubs they made stay, without an author.
		jdbc.update("DELETE FROM players WHERE uuid = ?", player);
	}
}
