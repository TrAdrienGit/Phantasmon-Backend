package com.mystaria.phantasmon_backend.player;

import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.mystaria.phantasmon_backend.admin.AdminService;
import com.mystaria.phantasmon_backend.common.ApiException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;

/** Account deletion (D-45): a player's own, or any player's by an admin (one who no longer has the mod and asks). */
@RestController
@Slf4j
public class AccountController {

	private final AccountDeletionService deletion;
	private final AdminService adminService;
	private final PlayerService playerService;

	public AccountController(AccountDeletionService deletion, AdminService adminService, PlayerService playerService) {
		this.deletion = deletion;
		this.adminService = adminService;
		this.playerService = playerService;
	}

	@DeleteMapping("/account")
	public Map<String, Object> deleteOwn(Authentication authentication) {
		deletion.delete((UUID) authentication.getPrincipal());
		return Map.of("deleted", true);
	}

	@DeleteMapping("/admin/players/{name}")
	public Map<String, Object> deleteByAdmin(@PathVariable String name, Authentication authentication) {
		UUID admin = (UUID) authentication.getPrincipal();
		adminService.requireAdmin(admin);
		Player player = playerService.findByName(name).orElseThrow(() ->
				new ApiException(HttpStatus.NOT_FOUND, "ERROR_PLAYER_NOT_FOUND", Map.of("name", name)));
		deletion.delete(player.getUuid());
		log.info("Admin {} deleted an account", admin);
		return Map.of("deleted", true, "player", player.getLastUsername());
	}
}
