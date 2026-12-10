package com.mystaria.phantasmon_backend.addon;

import java.util.UUID;

/**
 * What an add-on keeps about a player, erased with their account (D-45). An account is deleted at the player's request
 * or by an admin: what is theirs alone goes; what other players took part in stays, under an anonymous player.
 */
public interface PlayerDataEraser {

	/** Throws an {@code ApiException} when the account cannot be deleted now (the player is in a running game...). */
	default void checkErasable(UUID playerUuid) {
	}

	/**
	 * Erases or anonymises everything about {@code playerUuid}, in the transaction that deletes the account.
	 * {@code anonymousUuid} is a player created for that: nothing links it to the old one.
	 */
	void erase(UUID playerUuid, UUID anonymousUuid, String anonymousName);
}
