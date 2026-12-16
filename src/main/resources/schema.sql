CREATE TABLE IF NOT EXISTS accounts (
    email VARCHAR(254) PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(40) NOT NULL,
    games VARCHAR(160) NOT NULL DEFAULT '',
    avatar VARCHAR(20) NOT NULL DEFAULT 'explorador',
    notifications BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS events (
    id BIGINT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    location VARCHAR(80) NOT NULL,
    starts_at TIMESTAMP NOT NULL,
    description VARCHAR(1500) NOT NULL,
    address VARCHAR(200) NOT NULL,
    organizers VARCHAR(200) NOT NULL,
    parking VARCHAR(200) NOT NULL,
    transport VARCHAR(200) NOT NULL,
    food VARCHAR(200) NOT NULL,
    accommodation VARCHAR(200) NOT NULL,
    exhibitors VARCHAR(300) NOT NULL,
    featured BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE IF NOT EXISTS account_roles (
    email VARCHAR(254) PRIMARY KEY,
    role VARCHAR(10) NOT NULL
);

CREATE TABLE IF NOT EXISTS event_details (
    event_id BIGINT PRIMARY KEY,
    video_game VARCHAR(100) NOT NULL,
    country VARCHAR(80) NOT NULL,
    modality VARCHAR(15) NOT NULL,
    access_url VARCHAR(300) NOT NULL,
    requirements VARCHAR(1000) NOT NULL,
    registration_info VARCHAR(1000) NOT NULL,
    published_at TIMESTAMP NOT NULL,
    popular BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (event_id) REFERENCES events(id)
);

CREATE TABLE IF NOT EXISTS event_photos (
    event_id BIGINT NOT NULL,
    photo_order INTEGER NOT NULL,
    filename VARCHAR(80) NOT NULL,
    alt VARCHAR(200) NOT NULL,
    credit VARCHAR(200) NOT NULL,
    source_url VARCHAR(400) NOT NULL,
    license_url VARCHAR(120) NOT NULL,
    PRIMARY KEY (event_id, photo_order),
    FOREIGN KEY (event_id) REFERENCES event_details(event_id)
);

CREATE TABLE IF NOT EXISTS event_id_sequence (
    sequence_name VARCHAR(255) PRIMARY KEY,
    next_value BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS event_owners (
    event_id BIGINT PRIMARY KEY,
    author_email VARCHAR(254) NOT NULL,
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (author_email) REFERENCES accounts(email)
);

CREATE TABLE IF NOT EXISTS event_media (
    id VARCHAR(36) PRIMARY KEY,
    event_id BIGINT NOT NULL,
    kind VARCHAR(5) NOT NULL,
    content_type VARCHAR(32) NOT NULL,
    caption VARCHAR(240) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    content LONGBLOB NOT NULL,
    FOREIGN KEY (event_id) REFERENCES events(id)
);

CREATE TABLE IF NOT EXISTS event_comments (
    id VARCHAR(36) PRIMARY KEY,
    event_id BIGINT NOT NULL,
    author_email VARCHAR(254) NOT NULL,
    body VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (author_email) REFERENCES accounts(email)
);

CREATE TABLE IF NOT EXISTS event_ratings (
    id VARCHAR(36) PRIMARY KEY,
    event_id BIGINT NOT NULL,
    author_email VARCHAR(254) NOT NULL,
    score INTEGER NOT NULL,
    UNIQUE (event_id, author_email),
    CHECK (score BETWEEN 1 AND 5),
    FOREIGN KEY (event_id) REFERENCES events(id),
    FOREIGN KEY (author_email) REFERENCES accounts(email)
);

CREATE TABLE IF NOT EXISTS event_shares (
    event_id BIGINT PRIMARY KEY,
    shared_at TIMESTAMP NOT NULL,
    FOREIGN KEY (event_id) REFERENCES events(id)
);


CREATE TABLE IF NOT EXISTS comment_moderation (
    comment_id VARCHAR(36) PRIMARY KEY,
    status VARCHAR(10) NOT NULL,
    reason VARCHAR(240) NOT NULL DEFAULT '',
    reviewed_by VARCHAR(254),
    reviewed_at TIMESTAMP NULL,
    CHECK (status IN ('PENDING', 'APPROVED', 'HIDDEN')),
    FOREIGN KEY (comment_id) REFERENCES event_comments(id),
    FOREIGN KEY (reviewed_by) REFERENCES accounts(email)
);

CREATE TABLE IF NOT EXISTS brands (
    id VARCHAR(36) PRIMARY KEY,
    owner_email VARCHAR(254) NOT NULL,
    name VARCHAR(80) NOT NULL,
    message VARCHAR(160) NOT NULL,
    url VARCHAR(300) NOT NULL,
    show_home BOOLEAN NOT NULL,
    show_search BOOLEAN NOT NULL,
    show_detail BOOLEAN NOT NULL,
    FOREIGN KEY (owner_email) REFERENCES accounts(email)
);

CREATE TABLE IF NOT EXISTS brand_events (
    brand_id VARCHAR(36) NOT NULL,
    event_id BIGINT NOT NULL,
    PRIMARY KEY (brand_id, event_id),
    FOREIGN KEY (brand_id) REFERENCES brands(id),
    FOREIGN KEY (event_id) REFERENCES events(id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    token_hash VARCHAR(64) PRIMARY KEY,
    email VARCHAR(254) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN NOT NULL,
    FOREIGN KEY (email) REFERENCES accounts(email)
);
