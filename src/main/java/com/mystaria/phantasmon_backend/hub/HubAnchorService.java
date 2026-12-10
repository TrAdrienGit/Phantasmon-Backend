package com.mystaria.phantasmon_backend.hub;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mystaria.phantasmon_backend.addon.HubKind;
import com.mystaria.phantasmon_backend.admin.AdminService;
import com.mystaria.phantasmon_backend.common.ApiException;

/**
 * Hub Anchors (network-cahier-des-charges.md §5.2, D-28, D-30, D-35): any player creates one per hub, at most; an
 * anchor is shared by all the players of its server and dimension (listed and usable by them), never seen from another
 * server; names are unique per server, ignoring case; two anchors' boxes never overlap; the owner or an admin (D-26)
 * deletes it. A hub of an add-on's kind (D-41; Phantasmon Events' mirror hubs, D-38) has its kind's own anchor
 * rules ({@link HubKind}).
 */
@Service
public class HubAnchorService {

	private final HubAnchorRepository repository;
	private final HubRepository hubRepository;
	private final AdminService adminService;
	private final HubService hubService;
	private final HubKinds hubKinds;
	private final com.mystaria.phantasmon_backend.websocket.SessionRegistry sessionRegistry;

	public HubAnchorService(HubAnchorRepository repository, HubRepository hubRepository, AdminService adminService,
			HubService hubService, HubKinds hubKinds,
			com.mystaria.phantasmon_backend.websocket.SessionRegistry sessionRegistry) {
		this.repository = repository;
		this.hubRepository = hubRepository;
		this.adminService = adminService;
		this.hubService = hubService;
		this.hubKinds = hubKinds;
		this.sessionRegistry = sessionRegistry;
	}

	@Transactional
	public HubAnchorResponse create(UUID ownerUuid, HubAnchorCreateRequest request) {
		Hub hub = hubRepository.findByNameIgnoreCase(request.hub().strip()).orElseThrow(() ->
				new ApiException(HttpStatus.NOT_FOUND, "ERROR_HUB_NOT_FOUND", Map.of("hub", request.hub())));
		// A hub of an add-on's kind (D-41; mirror hubs, D-38): its kind decides the role, the quota and the placement.
		HubKind kind = hub.isNormal() ? null : hubKinds.require(hub);
		String role = kind != null ? kind.anchorRole(ownerUuid, hub, request.role()) : normalRole(ownerUuid, hub, request.role());
		if (repository.existsByServerFingerprintAndNameIgnoreCase(request.serverFingerprint(), request.name())) {
			throw new ApiException(HttpStatus.CONFLICT, "ERROR_HUB_ANCHOR_NAME_TAKEN", Map.of("name", request.name()));
		}
		if (kind != null) {
			HubAnchor anchor = repository.saveAndFlush(kind.anchor(ownerUuid, hub, request, role));
			announce(anchor);
			return HubAnchorResponse.from(anchor, hub, hubKinds.view(hub));
		}
		short yaw = snapYaw(request.yaw());
		HubBox box = HubBox.of(request.origin().x(), request.origin().y(), request.origin().z(), yaw, hub.getSizeX(),
				hub.getSizeY(), hub.getSizeZ());
		Map<UUID, Hub> hubs = new HashMap<>();
		for (HubAnchor other : repository.findByServerFingerprintAndDimension(request.serverFingerprint(), request.dimension())) {
			Hub otherHub = hubs.computeIfAbsent(other.getHubUuid(), uuid -> hubRepository.findById(uuid).orElse(null));
			if (otherHub != null && box.intersects(HubBox.of(other, otherHub))) {
				throw new ApiException(HttpStatus.CONFLICT, "ERROR_HUB_ANCHOR_OVERLAP",
						Map.of("anchor_uuid", other.getUuid(), "name", other.getName(), "hub", otherHub.getName()));
			}
		}
		HubAnchor anchor = repository.saveAndFlush(new HubAnchor(UUID.randomUUID(), ownerUuid, hub.getUuid(), request.name(),
				request.serverFingerprint(), request.dimension(),
				request.origin().x(), request.origin().y(), request.origin().z(), yaw, role));
		announce(anchor);
		return HubAnchorResponse.from(anchor, hub, Map.of());
	}

	/** An ordinary hub's anchor: role NORMAL only, one per player and hub (D-35). */
	private String normalRole(UUID ownerUuid, Hub hub, String requested) {
		if (requested != null && !HubAnchor.ROLE_NORMAL.equals(requested)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "ERROR_HUB_ANCHOR_ROLE", Map.of("hub", hub.getName()));
		}
		repository.findByOwnerUuidAndHubUuidAndRole(ownerUuid, hub.getUuid(), HubAnchor.ROLE_NORMAL).stream().findFirst()
				.ifPresent(existing -> {
					throw new ApiException(HttpStatus.CONFLICT, "ERROR_HUB_ANCHOR_QUOTA",
							Map.of("anchor_uuid", existing.getUuid(), "name", existing.getName(), "hub", hub.getName()));
				});
		return HubAnchor.ROLE_NORMAL;
	}

	/** The anchors of one server and dimension: what its players see and may enter a hub through. */
	@Transactional(readOnly = true)
	public List<HubAnchorResponse> listForServer(String serverFingerprint, String dimension) {
		return withHubs(repository.findByServerFingerprintAndDimensionOrderByNameAsc(serverFingerprint, dimension));
	}

	/** The caller's anchors, one per hub at most. */
	@Transactional(readOnly = true)
	public List<HubAnchorResponse> findMine(UUID ownerUuid) {
		return withHubs(repository.findByOwnerUuidOrderByNameAsc(ownerUuid));
	}

	/** With their hubs; the anchors of a hub whose add-on is not loaded are left out (D-41). */
	private List<HubAnchorResponse> withHubs(List<HubAnchor> anchors) {
		Map<UUID, Hub> hubs = new HashMap<>();
		return anchors.stream()
				.map(anchor -> {
					Hub hub = hubs.computeIfAbsent(anchor.getHubUuid(), uuid -> hubRepository.findById(uuid).orElseThrow());
					return hubKinds.available(hub) ? HubAnchorResponse.from(anchor, hub, hubKinds.view(hub)) : null;
				})
				.filter(java.util.Objects::nonNull)
				.toList();
	}

	@Transactional
	public void delete(UUID callerUuid, UUID anchorUuid) {
		HubAnchor anchor = repository.findById(anchorUuid).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
				"ERROR_HUB_ANCHOR_NOT_FOUND", Map.of("anchor_uuid", anchorUuid)));
		if (!anchor.getOwnerUuid().equals(callerUuid) && !adminService.isAdmin(callerUuid)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "ERROR_HUB_ANCHOR_FORBIDDEN", Map.of("anchor_uuid", anchorUuid));
		}
		repository.delete(anchor);
		hubService.onAnchorDeleted(anchorUuid);
		announce(anchor);
	}

	/** The anchors of a deleted account (D-45), already out of the database: whoever used them is told. */
	public void afterOwnerErased(List<HubAnchor> anchors) {
		for (HubAnchor anchor : anchors) {
			hubService.onAnchorDeleted(anchor.getUuid());
			announce(anchor);
		}
	}

	/**
	 * {@code HubAnchorsChanged}: the players of that server reload its anchors at once (their builds appear or go),
	 * instead of at their next 30 s refresh (2026-11-10: a deleted anchor stayed ~20 s).
	 */
	private void announce(HubAnchor anchor) {
		sessionRegistry.broadcast(com.mystaria.phantasmon_backend.websocket.WsMessage.of("HubAnchorsChanged",
				Map.of("server_fingerprint", anchor.getServerFingerprint(), "dimension", anchor.getDimension())));
	}

	/** Any Minecraft yaw (unbounded, possibly negative) → the nearest of 0, 90, 180, 270. */
	static short snapYaw(double yaw) {
		return (short) (Math.floorMod(Math.round(yaw / 90.0), 4) * 90);
	}
}
