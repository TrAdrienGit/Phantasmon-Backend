package com.mystaria.phantasmon_backend.replay;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Battle replays (specifications/replays-cahier-des-charges.md): recorded by the host, listed, shared, played back. */
@RestController
public class ReplayController {

	private final ReplayService replays;

	public ReplayController(ReplayService replays) {
		this.replays = replays;
	}

	@PostMapping("/replays")
	public ResponseEntity<ReplayService.ReplayView> upload(@RequestBody ReplayService.UploadRequest request,
			Authentication authentication) {
		return ResponseEntity.status(HttpStatus.CREATED).body(replays.upload(caller(authentication), request));
	}

	@GetMapping("/replays")
	public ReplayService.ReplayList list(@RequestParam(name = "kind", required = false) String kind,
			Authentication authentication) {
		return replays.list(caller(authentication), kind);
	}

	@GetMapping(value = "/replays/{uuid}/data", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
	public byte[] recording(@PathVariable UUID uuid, Authentication authentication) {
		return replays.recording(caller(authentication), uuid);
	}

	public record UpdateRequest(Boolean favourite, String title, Boolean seen) {
	}

	@PatchMapping("/replay-entries/{uuid}")
	public ReplayService.ReplayView update(@PathVariable UUID uuid, @RequestBody UpdateRequest request,
			Authentication authentication) {
		return replays.update(caller(authentication), uuid, request.favourite(), request.title(), request.seen());
	}

	@DeleteMapping("/replay-entries/{uuid}")
	public ResponseEntity<Void> delete(@PathVariable UUID uuid, Authentication authentication) {
		replays.delete(caller(authentication), uuid);
		return ResponseEntity.noContent().build();
	}

	public record ShareRequest(String playerName) {
	}

	@PostMapping("/replay-entries/{uuid}/share")
	public ReplayService.ShareResult share(@PathVariable UUID uuid, @RequestBody ShareRequest request,
			Authentication authentication) {
		return replays.share(caller(authentication), uuid, request.playerName());
	}

	private static UUID caller(Authentication authentication) {
		return (UUID) authentication.getPrincipal();
	}
}
