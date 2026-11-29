package com.mystaria.phantasmon_backend.replay;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReplayEntryRepository extends JpaRepository<ReplayEntry, UUID> {

	/** A player's list of one kind, newest first. */
	List<ReplayEntry> findByOwnerUuidAndKindOrderByAddedAtDesc(UUID ownerUuid, String kind);

	Optional<ReplayEntry> findByOwnerUuidAndReplayUuid(UUID ownerUuid, UUID replayUuid);

	long countByOwnerUuidAndKindAndFavouriteTrue(UUID ownerUuid, String kind);

	long countByReplayUuid(UUID replayUuid);

	long countBySharedByUuidAndAddedAtAfter(UUID sharedByUuid, Instant since);
}
