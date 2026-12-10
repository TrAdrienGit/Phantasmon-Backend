package com.mystaria.phantasmon_backend.player;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

/**
 * Player identity lifecycle: created on first successful connection, refreshed
 * on every subsequent one (CAD Partie 4 Phase 1, reference/database-schema.md §3).
 */
@Service
@Slf4j
public class PlayerService {

	private final PlayerRepository playerRepository;

	public PlayerService(PlayerRepository playerRepository) {
		this.playerRepository = playerRepository;
	}

	@Transactional
	public Player recordConnection(UUID uuid, String username) {
		Instant now = Instant.now();
		return playerRepository.findById(uuid)
				.map(player -> {
					player.setLastUsername(username);
					player.setLastSeenAt(now);
					log.debug("Player {} ({}) last_seen_at refreshed", username, uuid);
					return player;
				})
				.orElseGet(() -> {
					log.info("New player created: {} ({})", username, uuid);
					return playerRepository.save(new Player(uuid, username, now, now));
				});
	}

	/** The player who last logged in as {@code name} (case-insensitive), if any. */
	public Optional<Player> findByName(String name) {
		return name == null || name.isBlank() ? Optional.empty()
				: playerRepository.findFirstByLastUsernameIgnoreCaseOrderByLastSeenAtDesc(name.strip())
						.filter(player -> !player.deleted());
	}

	public Optional<Player> findById(UUID uuid) {
		return playerRepository.findById(uuid);
	}
}
