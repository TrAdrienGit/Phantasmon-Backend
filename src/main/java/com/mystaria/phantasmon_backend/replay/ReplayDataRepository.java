package com.mystaria.phantasmon_backend.replay;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReplayDataRepository extends JpaRepository<ReplayData, UUID> {
}
