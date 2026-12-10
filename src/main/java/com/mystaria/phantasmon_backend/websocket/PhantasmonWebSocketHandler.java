package com.mystaria.phantasmon_backend.websocket;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.mystaria.phantasmon_backend.addon.WsMessageHandler;
import com.mystaria.phantasmon_backend.hub.HubService;
import com.mystaria.phantasmon_backend.hub.HubVoice;
import com.mystaria.phantasmon_backend.pokemon.Pokemon;
import com.mystaria.phantasmon_backend.pokemon.PokemonRepository;
import com.mystaria.phantasmon_backend.presence.PlayerPresence;
import com.mystaria.phantasmon_backend.presence.Position;
import com.mystaria.phantasmon_backend.presence.PresenceService;
import com.mystaria.phantasmon_backend.battle.LiveBattleService;
import com.mystaria.phantasmon_backend.trade.LiveTradeService;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

/**
 * Dispatches C2S presence and Ghost Entity messages (CAD Partie 2 §7/§8/§11,
 * client Phase 7). Live trade C2S messages ({@code Trade*}) are only routed
 * here — their logic lives in {@link LiveTradeService}; the asynchronous
 * {@code POST /trades} events are pushed from {@code TradeService}. Ghost
 * battle C2S messages ({@code Battle*}) are routed the same way to
 * {@link LiveBattleService}, and Global Hub ones ({@code Hub*}, Phantasmon Network) to {@link HubService}.
 *
 * <p>Ghost Entity movement deliberately has no dedicated C2S message: a
 * player's ghost follows its owner (CAD §7), so a {@code GhostEntityMove} is
 * just piggybacked onto the existing {@code PositionUpdate} heartbeat when
 * that player currently has a Ghost out — no separate timer/message needed.
 */
@Component
@Slf4j
public class PhantasmonWebSocketHandler extends TextWebSocketHandler {

	private static final int MAX_MESSAGE_BYTES = 1024 * 1024;
	/** Per-connection message budget (SEC-5): 40 per second sustained, bursts up to 200 (a battle turn's packets). */
	static final double MESSAGES_PER_SECOND = 40;
	static final double MESSAGE_BURST = 200;
	private static final String RATE_LIMITER_ATTRIBUTE = "phantasmonRateLimiter";
	/** Hub voice (D-36): a speaker sends 50 frames a second; its own budget, apart from the other messages. */
	static final double VOICE_FRAMES_PER_SECOND = 60;
	static final double VOICE_BURST = 120;
	private static final String VOICE_LIMITER_ATTRIBUTE = "phantasmonVoiceLimiter";

	private final PresenceService presenceService;
	private final SessionRegistry sessionRegistry;
	private final PokemonRepository pokemonRepository;
	private final LiveTradeService liveTradeService;
	private final LiveBattleService liveBattleService;
	private final GhostRecall ghostRecall;
	private final HubService hubService;
	/** Add-ons' message types (TODO-35): what the core does not know is offered to them. */
	private final ObjectProvider<WsMessageHandler> addonHandlers;
	private final ObjectMapper objectMapper;

	public PhantasmonWebSocketHandler(PresenceService presenceService, SessionRegistry sessionRegistry,
			PokemonRepository pokemonRepository, LiveTradeService liveTradeService, LiveBattleService liveBattleService,
			GhostRecall ghostRecall, HubService hubService, ObjectProvider<WsMessageHandler> addonHandlers,
			ObjectMapper objectMapper) {
		this.presenceService = presenceService;
		this.sessionRegistry = sessionRegistry;
		this.pokemonRepository = pokemonRepository;
		this.liveTradeService = liveTradeService;
		this.liveBattleService = liveBattleService;
		this.ghostRecall = ghostRecall;
		this.hubService = hubService;
		this.addonHandlers = addonHandlers;
		this.objectMapper = objectMapper;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) {
		UUID playerUuid = playerUuid(session);
		log.info("WebSocket connected: player {}", playerUuid);
		// Tomcat's default 8 KiB message buffer would close the connection on a bigger frame; a live battle relays
		// whole encoded Cobblemon packets (a team packet carries six full Pokémon), so allow up to 1 MiB.
		session.setTextMessageSizeLimit(MAX_MESSAGE_BYTES);
		session.setBinaryMessageSizeLimit(MAX_MESSAGE_BYTES);
		session.getAttributes().put(RATE_LIMITER_ATTRIBUTE,
				new MessageRateLimiter(MESSAGES_PER_SECOND, MESSAGE_BURST, System::nanoTime));
		session.getAttributes().put(VOICE_LIMITER_ATTRIBUTE,
				new MessageRateLimiter(VOICE_FRAMES_PER_SECOND, VOICE_BURST, System::nanoTime));
		sessionRegistry.register(playerUuid, session);
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		UUID playerUuid = playerUuid(session);
		log.info("WebSocket closed: player {} ({})", playerUuid, status);
		if (!sessionRegistry.unregister(playerUuid, session)) {
			// A newer connection of the same player replaced this one: its presence, trade and battle carry on (SEC-8).
			return;
		}
		hubService.leave(playerUuid, null);
		leaveAndDespawnGhost(playerUuid);
		liveTradeService.onDisconnect(playerUuid);
		liveBattleService.onDisconnect(playerUuid);
		addonHandlers.orderedStream().forEach(handler -> handler.onDisconnect(playerUuid));
	}

	/**
	 * TTL expiry ({@link PresenceTtlSweeper}): the same cleanup as a disconnection — leaves the group like a
	 * {@code LeaveServerGroup} (Ghost despawned for the others), ends the live trade/battle — then force-closes the
	 * session if it is still open. {@code close} unregisters it first, so the {@link #afterConnectionClosed} that
	 * follows does nothing more (SEC-8 guard).
	 */
	public void expire(UUID playerUuid) {
		hubService.leave(playerUuid, null);
		leaveAndDespawnGhost(playerUuid);
		liveTradeService.onDisconnect(playerUuid);
		liveBattleService.onDisconnect(playerUuid);
		sessionRegistry.close(playerUuid);
	}

	/** Puts the player out at once (account deleted, D-45): all a disconnection does, add-ons included. */
	public void disconnect(UUID playerUuid) {
		expire(playerUuid);
		addonHandlers.orderedStream().forEach(handler -> handler.onDisconnect(playerUuid));
	}

	/** Leaves the presence group and, if the player had a Ghost out, broadcasts its despawn first (CAD §8: abrupt disconnect must still despawn). */
	private void leaveAndDespawnGhost(UUID playerUuid) {
		List<UUID> groupMembers = presenceService.groupMembers(playerUuid);
		presenceService.leave(playerUuid).ifPresent(presence -> {
			if (presence.activeGhostPokemonUuid() != null) {
				WsMessage despawn = WsMessage.of("GhostEntityDespawn",
						Map.of("player_uuid", playerUuid, "pokemon_uuid", presence.activeGhostPokemonUuid()));
				broadcast(groupMembers, despawn);
				sessionRegistry.send(playerUuid, despawn);
			}
		});
	}

	/**
	 * Binary messages carry the hub voice only ({@link HubVoice}, D-36). Over their own budget, frames are dropped
	 * silently (voice is lossy anyway); anything else binary is ignored.
	 */
	@Override
	protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) {
		MessageRateLimiter limiter = (MessageRateLimiter) session.getAttributes().get(VOICE_LIMITER_ATTRIBUTE);
		if (limiter != null && !limiter.tryAcquire()) {
			return;
		}
		HubVoice.Frame frame = HubVoice.parse(message.getPayload());
		if (frame != null) {
			hubService.relayVoice(playerUuid(session), frame);
			return;
		}
		byte[] emote = com.mystaria.phantasmon_backend.hub.HubEmoteFrame.parse(message.getPayload());
		if (emote != null) {
			hubService.relayEmoteAnimation(playerUuid(session), emote);
		}
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
		UUID playerUuid = playerUuid(session);
		MessageRateLimiter limiter = (MessageRateLimiter) session.getAttributes().get(RATE_LIMITER_ATTRIBUTE);
		if (limiter != null && !limiter.tryAcquire()) {
			if (limiter.shouldReportRefusal()) {
				log.warn("Player {} exceeds the WebSocket message rate — messages dropped", playerUuid);
				send(session, WsMessage.error("ERROR_WS_RATE_LIMITED", Map.of()));
			}
			return;
		}
		WsMessage incoming;
		try {
			// One pass straight to the record (it was readTree + treeToValue: the payload parsed twice).
			incoming = objectMapper.readValue(message.getPayload(), WsMessage.class);
		} catch (Exception ex) {
			send(session, WsMessage.error("ERROR_WS_MALFORMED_MESSAGE", Map.of()));
			return;
		}

		switch (incoming.type()) {
			case "JoinServerGroup" -> {
				String fingerprint = stringField(incoming, "server_fingerprint");
				String dimension = stringField(incoming, "dimension");
				if (!isValidKey(fingerprint) || !isValidKey(dimension)) {
					send(session, WsMessage.error("ERROR_WS_MALFORMED_MESSAGE", Map.of()));
					return;
				}
				log.info("Player {} joined group fingerprint={} dimension={}", playerUuid, fingerprint, dimension);
				hubService.onServerGroup(playerUuid, fingerprint, dimension);
				presenceService.join(playerUuid, fingerprint, dimension);
				sendGhostCatchUp(session, playerUuid);
			}
			case "LeaveServerGroup" -> {
				hubService.leave(playerUuid, "SERVER_CHANGED");
				leaveAndDespawnGhost(playerUuid);
			}
			case "PositionUpdate" -> {
				if (!isValidKey(stringField(incoming, "dimension"))) {
					send(session, WsMessage.error("ERROR_WS_MALFORMED_MESSAGE", Map.of()));
					return;
				}
				presenceService.find(playerUuid).ifPresent(presence -> hubService.onServerGroup(playerUuid,
						presence.serverFingerprint(), stringField(incoming, "dimension")));
				presenceService.updatePosition(playerUuid,
						numberField(incoming, "x"), numberField(incoming, "y"), numberField(incoming, "z"),
						stringField(incoming, "dimension"));
				presenceService.find(playerUuid)
						.filter(presence -> presence.activeGhostPokemonUuid() != null)
						.ifPresent(presence -> broadcastToGroupAndSelf(playerUuid,
								WsMessage.of("GhostEntityMove", Map.of("player_uuid", playerUuid,
										"pokemon_uuid", presence.activeGhostPokemonUuid(), "position", presence.position()))));
			}
			case "SendOutGhost" -> handleSendOutGhost(session, playerUuid, uuidField(incoming, "pokemon_uuid"));
			case "RecallGhost" -> handleRecallGhost(playerUuid);
			case "TradeInvite" -> liveTradeService.invite(playerUuid, uuidField(incoming, "target_uuid"));
			case "TradeInviteResponse" -> liveTradeService.respond(playerUuid, uuidField(incoming, "invite_uuid"),
					Boolean.TRUE.equals(incoming.data().get("accept")));
			case "TradeSelectOffer" -> liveTradeService.selectOffer(playerUuid, uuidField(incoming, "pokemon_uuid"));
			case "TradeSetReady" -> liveTradeService.setReady(playerUuid, Boolean.TRUE.equals(incoming.data().get("ready")));
			case "TradeLeave" -> liveTradeService.leave(playerUuid);
			case "BattleInvite" -> liveBattleService.invite(playerUuid, uuidField(incoming, "target_uuid"), incoming.data());
			case "BattleInviteResponse" -> liveBattleService.respond(playerUuid, uuidField(incoming, "invite_uuid"),
					Boolean.TRUE.equals(incoming.data().get("accept")), incoming.data());
			case "BattleLobbySetTeam" -> liveBattleService.setLobbyTeam(playerUuid, uuidField(incoming, "lobby_uuid"), incoming.data());
			case "BattleLobbySetLead" -> liveBattleService.setLobbyLead(playerUuid, uuidField(incoming, "lobby_uuid"),
					incoming.data().get("index") instanceof Number index ? index.intValue() : null);
			case "BattleLobbyPick" -> liveBattleService.toggleLobbyPick(playerUuid, uuidField(incoming, "lobby_uuid"),
					incoming.data().get("index") instanceof Number index ? index.intValue() : null);
			case "BattleLobbySetReady" -> liveBattleService.setLobbyReady(playerUuid, uuidField(incoming, "lobby_uuid"),
					Boolean.TRUE.equals(incoming.data().get("ready")));
			case "BattleLobbyRandomTeam" -> liveBattleService.setLobbyRandomTeam(playerUuid, uuidField(incoming, "lobby_uuid"),
					incoming.data().get("format_id") == null ? null : incoming.data().get("format_id").toString(),
					incoming.data().get("team"));
			case "BattleLobbySetFormat" -> liveBattleService.setLobbyFormat(playerUuid, uuidField(incoming, "lobby_uuid"),
					incoming.data().get("format_id") == null ? null : incoming.data().get("format_id").toString());
			case "BattleLobbySetAmbiance" -> liveBattleService.setLobbyAmbiance(playerUuid, uuidField(incoming, "lobby_uuid"),
					incoming.data().get("ambiance") == null ? null : incoming.data().get("ambiance").toString());
			case "BattleLobbySetIntro" -> liveBattleService.setLobbyIntro(playerUuid, uuidField(incoming, "lobby_uuid"),
					incoming.data().get("intro") == null ? null : incoming.data().get("intro").toString());
			case "BattleLobbySetField" -> liveBattleService.setLobbyField(playerUuid, uuidField(incoming, "lobby_uuid"),
					incoming.data().get("field") == null ? null : incoming.data().get("field").toString());
			case "BattleLobbyTimerEnable" -> liveBattleService.enableLobbyTimer(playerUuid, uuidField(incoming, "lobby_uuid"));
			case "BattleLobbyLeave" -> liveBattleService.leaveLobby(playerUuid, uuidField(incoming, "lobby_uuid"));
			case "BattlePacket" -> liveBattleService.relayPacket(playerUuid, uuidField(incoming, "battle_uuid"), incoming.data());
			case "BattleChoice" -> liveBattleService.relayChoice(playerUuid, uuidField(incoming, "battle_uuid"), incoming.data());
			case "BattleTimerEnable" -> liveBattleService.enableTimer(playerUuid, uuidField(incoming, "battle_uuid"));
			case "BattleResult" -> liveBattleService.reportResult(playerUuid, uuidField(incoming, "battle_uuid"),
					uuidField(incoming, "winner_uuid"));
			case "BattleSoloStart" -> liveBattleService.startSolo(playerUuid);
			case "BattleNpcStart" -> liveBattleService.startNpc(playerUuid, uuidField(incoming, "npc_uuid"), incoming.data());
			case "BattleSpectate" -> liveBattleService.spectate(playerUuid, uuidField(incoming, "target_uuid"));
			case "BattleSpectatorPacket" -> liveBattleService.relaySpectatorPacket(playerUuid, uuidField(incoming, "battle_uuid"),
					incoming.data());
			case "BattleSpectateLeave" -> liveBattleService.leaveSpectating(playerUuid, uuidField(incoming, "battle_uuid"));
			case "BattleLeave" -> liveBattleService.leave(playerUuid, uuidField(incoming, "battle_uuid"));
			case "HubJoin" -> {
				UUID anchorUuid = uuidField(incoming, "anchor_uuid");
				if (anchorUuid == null) {
					send(session, WsMessage.error("ERROR_WS_MALFORMED_MESSAGE", Map.of()));
					return;
				}
				hubService.join(playerUuid, anchorUuid);
			}
			case "HubLeave" -> hubService.leave(playerUuid, "LEFT");
			case "HubMove" -> hubService.move(playerUuid, incoming.data());
			case "HubChat" -> hubService.chat(playerUuid, incoming.data().get("message"));
			case "HubEmote" -> hubService.emote(playerUuid, incoming.data().get("emote_uuid"));
			case "HubVoiceState" -> hubService.setVoice(playerUuid, Boolean.TRUE.equals(incoming.data().get("enabled")),
					Boolean.TRUE.equals(incoming.data().get("muted")), Boolean.TRUE.equals(incoming.data().get("deafened")));
			case "Heartbeat" -> {
				presenceService.heartbeat(playerUuid);
				send(session, WsMessage.of("HeartbeatAck", Map.of()));
			}
			default -> {
				WsMessageHandler handler = addonHandler(incoming.type());
				if (handler == null) {
					send(session, WsMessage.error("ERROR_WS_UNKNOWN_MESSAGE_TYPE", Map.of("type", incoming.type())));
				} else {
					handler.handle(playerUuid, incoming.type(), incoming.data());
				}
			}
		}
	}

	/** The first add-on handler taking that message type (TODO-35); null if none. */
	private WsMessageHandler addonHandler(String type) {
		return addonHandlers.orderedStream().filter(handler -> handler.handles(type)).findFirst().orElse(null);
	}

	private void handleSendOutGhost(WebSocketSession session, UUID playerUuid, UUID pokemonUuid) throws Exception {
		if (pokemonUuid == null) {
			send(session, WsMessage.error("ERROR_WS_MALFORMED_MESSAGE", Map.of()));
			return;
		}
		Pokemon pokemon = pokemonRepository.findById(pokemonUuid).orElse(null);
		if (pokemon == null) {
			send(session, WsMessage.error("ERROR_POKEMON_NOT_FOUND", Map.of("uuid", pokemonUuid)));
			return;
		}
		if (!pokemon.getOwnerUuid().equals(playerUuid)) {
			send(session, WsMessage.error("ERROR_OWNERSHIP_MISMATCH", Map.of("uuid", pokemonUuid)));
			return;
		}
		if (pokemon.getTeamSlot() == null) {
			send(session, WsMessage.error("ERROR_POKEMON_NOT_IN_TEAM", Map.of("uuid", pokemonUuid)));
			return;
		}

		boolean sentOut = liveBattleService.ifNotInBattle(playerUuid, () -> {
			presenceService.sendOutGhost(playerUuid, pokemonUuid);
			Position position = presenceService.find(playerUuid).map(PlayerPresence::position).orElse(null);
			List<UUID> groupMembers = presenceService.groupMembers(playerUuid);
			log.info("Player {} sent out Ghost {} ({}) — broadcasting to {} group member(s) + self",
					playerUuid, pokemonUuid, pokemon.getSpecies(), groupMembers.size());
			broadcastToGroupAndSelf(playerUuid, WsMessage.of("GhostEntitySpawn",
					ghostSpawnData(playerUuid, pokemon, position)));
			hubService.onGhostSentOut(playerUuid, pokemon);
		});
		if (!sentOut) {
			// Ghosts stay in for the whole battle (TODO-14).
			send(session, WsMessage.error("ERROR_GHOST_IN_BATTLE", Map.of("uuid", pokemonUuid)));
		}
	}

	private void handleRecallGhost(UUID playerUuid) {
		ghostRecall.recall(playerUuid, "RecallGhost");
	}

	/** A player who just joined a group must be told about Ghosts already out among their new group members. */
	private void sendGhostCatchUp(WebSocketSession session, UUID playerUuid) throws Exception {
		for (UUID memberUuid : presenceService.groupMembers(playerUuid)) {
			presenceService.find(memberUuid)
					.filter(presence -> presence.activeGhostPokemonUuid() != null)
					.ifPresent(presence -> pokemonRepository.findById(presence.activeGhostPokemonUuid()).ifPresent(pokemon -> {
						try {
							send(session, WsMessage.of("GhostEntitySpawn", ghostSpawnData(memberUuid, pokemon, presence.position())));
						} catch (Exception ex) {
							log.warn("Failed to send Ghost catch-up to {}", playerUuid, ex);
						}
					}));
		}
	}

	private static Map<String, Object> ghostSpawnData(UUID playerUuid, Pokemon pokemon, Position position) {
		return GhostPayloads.withPosition(playerUuid, pokemon, position);
	}

	private void broadcast(List<UUID> recipients, WsMessage message) {
		sessionRegistry.sendAll(recipients, message);
	}

	/**
	 * {@code PresenceService.groupMembers} deliberately excludes the caller
	 * (it answers "who else is in my group"), but a Ghost's owner must also see
	 * their own Ghost appear/move/disappear locally — otherwise a lone player
	 * sending their Ghost out sees nothing at all, which is indistinguishable
	 * from the feature being broken (found by manual testing, 2026-09-26).
	 */
	private void broadcastToGroupAndSelf(UUID playerUuid, WsMessage message) {
		List<UUID> recipients = new java.util.ArrayList<>(presenceService.groupMembers(playerUuid));
		recipients.add(playerUuid);
		sessionRegistry.sendAll(recipients, message);
	}

	private void send(WebSocketSession session, WsMessage message) throws Exception {
		sessionRegistry.reply(session, objectMapper.writeValueAsString(message));
	}

	private static UUID playerUuid(WebSocketSession session) {
		return (UUID) session.getAttributes().get(JwtHandshakeInterceptor.PLAYER_UUID_ATTRIBUTE);
	}

	/** Longest accepted server fingerprint / dimension id (a SHA-256 hex is 64; dimension ids are short). */
	static final int MAX_KEY_LENGTH = 128;

	/**
	 * Group keys must be present, non-blank and bounded (SEC-4): a single presence with a null fingerprint or
	 * dimension used to make every other player's group lookup throw.
	 */
	private static boolean isValidKey(String value) {
		return value != null && !value.isBlank() && value.length() <= MAX_KEY_LENGTH;
	}

	private static String stringField(WsMessage message, String key) {
		Object value = message.data().get(key);
		return value == null ? null : value.toString();
	}

	private static double numberField(WsMessage message, String key) {
		Object value = message.data().get(key);
		return value instanceof Number number ? number.doubleValue() : 0;
	}

	private static UUID uuidField(WsMessage message, String key) {
		Object value = message.data().get(key);
		try {
			return value == null ? null : UUID.fromString(value.toString());
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}
}
