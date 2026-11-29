package com.mystaria.phantasmon_backend.replay;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One player's copy of a replay, what their list shows: their own battle ({@code OWN}) or one shared with them. */
@Entity
@Table(name = "replay_entries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReplayEntry {

	public static final String OWN = "OWN";
	public static final String SHARED = "SHARED";

	@Id
	private UUID uuid;

	@Column(name = "replay_uuid", nullable = false)
	private UUID replayUuid;

	@Column(name = "owner_uuid", nullable = false)
	private UUID ownerUuid;

	@Column(nullable = false, length = 8)
	private String kind;

	@Column(name = "shared_by_uuid")
	private UUID sharedByUuid;

	@Column(name = "shared_by_name", length = 16)
	private String sharedByName;

	@Setter
	@Column(nullable = false)
	private boolean favourite;

	@Setter
	@Column(length = 40)
	private String title;

	@Setter
	@Column(nullable = false)
	private boolean seen;

	@Column(name = "added_at", nullable = false)
	private Instant addedAt;

	ReplayEntry(UUID uuid, UUID replayUuid, UUID ownerUuid, String kind, UUID sharedByUuid, String sharedByName, boolean seen,
			Instant addedAt) {
		this.uuid = uuid;
		this.replayUuid = replayUuid;
		this.ownerUuid = ownerUuid;
		this.kind = kind;
		this.sharedByUuid = sharedByUuid;
		this.sharedByName = sharedByName;
		this.seen = seen;
		this.addedAt = addedAt;
	}
}
