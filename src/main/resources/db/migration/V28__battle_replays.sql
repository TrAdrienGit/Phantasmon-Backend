-- Battle replays (2026-11-29, specifications/replays-cahier-des-charges.md): a Ghost battle between two players,
-- recorded by its host as a spectator sees it, stored once; each player who has it in their list owns an entry.
CREATE TABLE battle_replays (
    uuid                UUID PRIMARY KEY,
    battle_session_uuid UUID UNIQUE,
    player_a            UUID NOT NULL,
    player_a_name       VARCHAR(16) NOT NULL,
    player_b            UUID NOT NULL,
    player_b_name       VARCHAR(16) NOT NULL,
    winner_uuid         UUID,
    result_reason       VARCHAR(32),
    format              VARCHAR(64),
    scene               VARCHAR(200),
    teams               JSONB NOT NULL,
    turns               INTEGER NOT NULL,
    duration_ms         BIGINT NOT NULL,
    played_at           TIMESTAMPTZ NOT NULL,
    versions            JSONB NOT NULL,
    interrupted         BOOLEAN NOT NULL DEFAULT FALSE,
    size_bytes          INTEGER NOT NULL
);

-- The recording itself (the client's gzip .phr file), apart so that listing replays never reads it.
CREATE TABLE battle_replay_data (
    replay_uuid UUID PRIMARY KEY REFERENCES battle_replays(uuid) ON DELETE CASCADE,
    data        BYTEA NOT NULL
);

-- One player's copy: their own battle (OWN) or one shared with them (SHARED). Deleting the last entry of a replay
-- deletes the replay (done by the service).
CREATE TABLE replay_entries (
    uuid           UUID PRIMARY KEY,
    replay_uuid    UUID NOT NULL REFERENCES battle_replays(uuid) ON DELETE CASCADE,
    owner_uuid     UUID NOT NULL,
    kind           VARCHAR(8) NOT NULL,
    shared_by_uuid UUID,
    shared_by_name VARCHAR(16),
    favourite      BOOLEAN NOT NULL DEFAULT FALSE,
    title          VARCHAR(40),
    seen           BOOLEAN NOT NULL DEFAULT FALSE,
    added_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT replay_entries_unique UNIQUE (owner_uuid, replay_uuid)
);
CREATE INDEX replay_entries_owner ON replay_entries (owner_uuid, kind, added_at DESC);
CREATE INDEX replay_entries_shared_by ON replay_entries (shared_by_uuid, added_at);
