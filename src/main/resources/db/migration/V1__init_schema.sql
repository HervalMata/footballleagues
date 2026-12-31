CREATE TABLE leagues (
    id UUID PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    country VARCHAR(50) NOT NULL,
    tiebreaker_rule VARCHAR(30) NOT NULL
);

CREATE TABLE seasons (
    id UUID PRIMARY KEY,
    league_id UUID NOT NULL REFERENCES leagues(id),
    year_label VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_league_season UNIQUE (league_id, year_label)
);

CREATE TABLE stages (
    id UUID PRIMARY KEY,
    season_id UUID NOT NULL REFERENCES seasons(id),
    name VARCHAR(80) NOT NULL,
    stage_order INT NOT NULL,
    stage_type VARCHAR(20) NOT NULL -- LEAGUE, GROUP, KNOCKOUT
);

CREATE TABLE clubs (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    short_name VARCHAR(10) NOT NULL,
    country VARCHAR(50) NOT NULL,
    badge_url VARCHAR(255)
);

CREATE TABLE matches (
    id UUID PRIMARY KEY,
    stage_id UUID NOT NULL REFERENCES stages(id),
    group_name VARCHAR(30),
    round_number INT NOT NULL,
    home_club_id UUID NOT NULL REFERENCES clubs(id),
    away_club_id UUID NOT NULL REFERENCES clubs(id),
    home_score INT,
    away_score INT,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED', -- SCHEDULED, FINISHED
    match_date TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE standings (
    id UUID PRIMARY KEY,
    stage_id UUID NOT NULL REFERENCES stages(id),
    group_name VARCHAR(30),
    club_id UUID NOT NULL REFERENCES clubs(id),
    position INT NOT NULL,
    points INT NOT NULL DEFAULT 0,
    played INT NOT NULL DEFAULT 0,
    won INT NOT NULL DEFAULT 0,
    drawn INT NOT NULL DEFAULT 0,
    lost INT NOT NULL DEFAULT 0,
    goals_for INT NOT NULL DEFAULT 0,
    goals_against INT NOT NULL DEFAULT 0,
    goals_difference INT NOT NULL DEFAULT 0,
    CONSTRAINT uq_stage_group_club UNIQUE (stage_id, group_name, club_id)
);

CREATE INDEX idx_matches_stage_round ON matches(stage_id, round_number);

CREATE INDEX idx_standings_stage_pos ON standings(stage_id, position);