package com.mystaria.phantasmon_backend.replay;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A replay's recording: the host client's gzip {@code .phr} file, opaque to the backend. */
@Entity
@Table(name = "battle_replay_data")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReplayData {

	@Id
	@Column(name = "replay_uuid")
	private UUID replayUuid;

	@Column(nullable = false)
	private byte[] data;

	ReplayData(UUID replayUuid, byte[] data) {
		this.replayUuid = replayUuid;
		this.data = data;
	}
}
