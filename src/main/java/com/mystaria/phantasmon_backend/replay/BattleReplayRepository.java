package com.mystaria.phantasmon_backend.replay;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BattleReplayRepository extends JpaRepository<BattleReplay, UUID> {

	boolean existsByBattleSessionUuid(UUID battleSessionUuid);
}
