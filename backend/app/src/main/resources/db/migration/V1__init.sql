CREATE EXTENSION IF NOT EXISTS cube;
CREATE EXTENSION IF NOT EXISTS earthdistance;

CREATE TABLE files (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_user_id    uuid,
    purpose          varchar(32)  NOT NULL CHECK (purpose IN ('AVATAR','ORG_LOGO','LISTING_IMAGE','ORG_PROOF','BACKGROUND_CHECK','AD_IMAGE')),
    storage_key      varchar(255) NOT NULL UNIQUE,
    mime_type        varchar(100) NOT NULL,
    size_bytes       bigint       NOT NULL CHECK (size_bytes > 0),
    sha256           char(64)     NOT NULL,
    encrypted        boolean      NOT NULL DEFAULT false,
    scan_status      varchar(16)  NOT NULL DEFAULT 'PENDING' CHECK (scan_status IN ('PENDING','CLEAN','INFECTED','FAILED')),
    delete_after     timestamptz,
    created_at       timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE addresses (
    id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    street        varchar(150),
    building_no   varchar(20),
    postal_code   varchar(6),
    city          varchar(100) NOT NULL,
    commune       varchar(100),
    county        varchar(100),
    voivodeship   varchar(40),
    latitude      numeric(9,6),
    longitude     numeric(9,6),
    created_at    timestamptz NOT NULL DEFAULT now(),
    CHECK ((latitude IS NULL) = (longitude IS NULL))
);
CREATE INDEX ix_addresses_geo ON addresses USING gist (ll_to_earth(latitude::float8, longitude::float8)) WHERE latitude IS NOT NULL;

CREATE TABLE users (
    id                 uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    email              varchar(254) NOT NULL,
    password_hash      varchar(255) NOT NULL,
    first_name         varchar(80)  NOT NULL,
    last_name          varchar(80)  NOT NULL,
    display_name       varchar(80),
    birth_date         date         NOT NULL,
    phone              varchar(20),
    bio                text,
    avatar_file_id     uuid REFERENCES files(id) ON DELETE SET NULL,
    city               varchar(100),
    default_area_lat   numeric(5,2),
    default_area_lon   numeric(5,2),
    platform_role      varchar(16)  NOT NULL DEFAULT 'USER' CHECK (platform_role IN ('USER','MODERATOR','ADMIN')),
    status             varchar(16)  NOT NULL DEFAULT 'PENDING_EMAIL' CHECK (status IN ('PENDING_EMAIL','ACTIVE','SUSPENDED','BANNED','DELETED')),
    email_verified_at  timestamptz,
    totp_secret_enc    bytea,
    totp_enabled       boolean      NOT NULL DEFAULT false,
    last_login_at      timestamptz,
    created_at         timestamptz  NOT NULL DEFAULT now(),
    updated_at         timestamptz  NOT NULL DEFAULT now(),
    deleted_at         timestamptz,
    CHECK (birth_date <= (created_at::date - INTERVAL '18 years'))
);
CREATE UNIQUE INDEX ux_users_email ON users (lower(email)) WHERE deleted_at IS NULL;

CREATE TABLE user_intents (
    user_id     uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    intent      varchar(16) NOT NULL CHECK (intent IN ('FOR_CHILD','FOR_MYSELF','TEACHING','SCHOOL_STAFF','ORG_STAFF')),
    sort_order  smallint    NOT NULL DEFAULT 0,
    created_at  timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, intent)
);

ALTER TABLE files ADD CONSTRAINT fk_files_owner FOREIGN KEY (owner_user_id) REFERENCES users(id) ON DELETE SET NULL;

CREATE TABLE refresh_tokens (
    id           uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash   char(64)    NOT NULL UNIQUE,
    device_name  varchar(100),
    expires_at   timestamptz NOT NULL,
    revoked_at   timestamptz,
    created_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_refresh_tokens_user ON refresh_tokens (user_id);

CREATE TABLE consents (
    id           uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type         varchar(32) NOT NULL CHECK (type IN ('TERMS','PRIVACY_POLICY','GUARDIAN_DECLARATION','MARKETING_EMAIL','BACKGROUND_CHECK_PROCESSING')),
    version      varchar(20) NOT NULL,
    granted_at   timestamptz NOT NULL DEFAULT now(),
    revoked_at   timestamptz
);
CREATE INDEX ix_consents_user ON consents (user_id, type);

CREATE TABLE child_profiles (
    id                  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name          varchar(80) NOT NULL,
    last_name           varchar(80),
    birth_year          smallint    NOT NULL CHECK (birth_year BETWEEN 2000 AND 2100),
    birth_month         smallint    CHECK (birth_month BETWEEN 1 AND 12),
    notes_for_organizer text,
    created_by_user_id  uuid        NOT NULL REFERENCES users(id),
    created_at          timestamptz NOT NULL DEFAULT now(),
    deleted_at          timestamptz
);

CREATE TABLE child_guardians (
    child_profile_id  uuid        NOT NULL REFERENCES child_profiles(id) ON DELETE CASCADE,
    user_id           uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    relation          varchar(16) NOT NULL CHECK (relation IN ('PARENT','LEGAL_GUARDIAN')),
    status            varchar(16) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('INVITED','ACTIVE','REMOVED')),
    added_at          timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (child_profile_id, user_id)
);
CREATE INDEX ix_child_guardians_user ON child_guardians (user_id);

CREATE TABLE background_checks (
    id                 uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id            uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status             varchar(16) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED','EXPIRED','REVOKED')),
    document_file_id   uuid REFERENCES files(id) ON DELETE SET NULL,
    document_issued_at date,
    submitted_at       timestamptz NOT NULL DEFAULT now(),
    reviewed_by        uuid REFERENCES users(id),
    reviewed_at        timestamptz,
    valid_until        date,
    rejection_reason   varchar(255)
);
CREATE INDEX ix_background_checks_user ON background_checks (user_id, status);

CREATE TABLE organizations (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    type             varchar(16)  NOT NULL CHECK (type IN ('SCHOOL','COMPANY','UNIVERSITY')),
    school_kind      varchar(24)  CHECK (school_kind IN ('PRIMARY','HIGH_SCHOOL','TECHNICAL','VOCATIONAL','OTHER')),
    name             varchar(255) NOT NULL,
    slug             varchar(120) NOT NULL UNIQUE,
    description      text,
    logo_file_id     uuid REFERENCES files(id) ON DELETE SET NULL,
    rspo_number      varchar(20)  UNIQUE,
    krs              varchar(10),
    nip              varchar(10),
    regon            varchar(14),
    website          varchar(255),
    contact_email    varchar(254),
    contact_phone    varchar(20),
    address_id       uuid REFERENCES addresses(id),
    status           varchar(16)  NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','VERIFIED','REJECTED','SUSPENDED')),
    verified_at      timestamptz,
    verified_by      uuid REFERENCES users(id),
    created_at       timestamptz  NOT NULL DEFAULT now(),
    updated_at       timestamptz  NOT NULL DEFAULT now(),
    CHECK (type <> 'SCHOOL' OR rspo_number IS NOT NULL),
    CHECK (type = 'SCHOOL' OR school_kind IS NULL)
);

CREATE TABLE organization_verification_requests (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id  uuid        NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    requested_by     uuid        NOT NULL REFERENCES users(id),
    requester_title  varchar(120) NOT NULL,
    proof_file_id    uuid REFERENCES files(id) ON DELETE SET NULL,
    note             text,
    registry_snapshot jsonb,
    status           varchar(16) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','APPROVED','REJECTED','NEEDS_INFO')),
    reviewed_by      uuid REFERENCES users(id),
    reviewed_at      timestamptz,
    decision_note    text,
    created_at       timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE memberships (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id  uuid        NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    user_id          uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role             varchar(16) NOT NULL CHECK (role IN ('AFFILIATED','PUBLISHER','ADMIN')),
    status           varchar(16) NOT NULL CHECK (status IN ('INVITED','REQUESTED','ACTIVE','REVOKED','LEFT')),
    title            varchar(120),
    invited_by       uuid REFERENCES users(id),
    created_at       timestamptz NOT NULL DEFAULT now(),
    activated_at     timestamptz,
    ended_at         timestamptz,
    UNIQUE (organization_id, user_id)
);
CREATE INDEX ix_memberships_user ON memberships (user_id) WHERE status = 'ACTIVE';

CREATE TABLE categories (
    id         uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    parent_id  uuid REFERENCES categories(id),
    name       varchar(80)  NOT NULL,
    slug       varchar(80)  NOT NULL UNIQUE,
    icon       varchar(40),
    sort_order integer      NOT NULL DEFAULT 0,
    active     boolean      NOT NULL DEFAULT true
);

CREATE TABLE listings (
    id                 uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    type               varchar(20)  NOT NULL CHECK (type IN ('TUTORING','INSTRUCTOR_OFFER','SCHOOL_REQUEST','EVENT')),
    author_user_id     uuid         NOT NULL REFERENCES users(id),
    organization_id    uuid REFERENCES organizations(id),
    category_id        uuid         NOT NULL REFERENCES categories(id),
    title              varchar(150) NOT NULL,
    description        text         NOT NULL,
    mode               varchar(16)  NOT NULL CHECK (mode IN ('ONLINE','STATIONARY','HYBRID','AT_CLIENT')),
    address_id         uuid REFERENCES addresses(id),
    service_radius_km  smallint CHECK (service_radius_km BETWEEN 0 AND 300),
    price_type         varchar(16)  NOT NULL DEFAULT 'TO_AGREE' CHECK (price_type IN ('FREE','PER_HOUR','PER_SESSION','PER_COURSE','TO_AGREE')),
    price_min          numeric(10,2) CHECK (price_min >= 0),
    price_max          numeric(10,2) CHECK (price_max >= 0),
    min_age            smallint CHECK (min_age BETWEEN 0 AND 120),
    max_age            smallint CHECK (max_age BETWEEN 0 AND 120),
    for_minors         boolean      NOT NULL DEFAULT false,
    status             varchar(16)  NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','PAUSED','CLOSED','EXPIRED','REMOVED')),
    published_at       timestamptz,
    expires_at         timestamptz,
    search_vector      tsvector,
    created_at         timestamptz  NOT NULL DEFAULT now(),
    updated_at         timestamptz  NOT NULL DEFAULT now(),
    CHECK (type <> 'SCHOOL_REQUEST' OR organization_id IS NOT NULL),
    CHECK (type <> 'EVENT' OR organization_id IS NOT NULL),
    CHECK (price_max IS NULL OR price_min IS NULL OR price_max >= price_min),
    CHECK (max_age IS NULL OR min_age IS NULL OR max_age >= min_age)
);
CREATE INDEX ix_listings_search ON listings USING gin (search_vector);
CREATE INDEX ix_listings_browse ON listings (type, status, category_id, published_at DESC);
CREATE INDEX ix_listings_org ON listings (organization_id) WHERE organization_id IS NOT NULL;
CREATE INDEX ix_listings_author ON listings (author_user_id);

CREATE TABLE listing_levels (
    listing_id  uuid        NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    level       varchar(16) NOT NULL CHECK (level IN ('PRESCHOOL','SP_1_3','SP_4_8','HIGH_SCHOOL','UNIVERSITY','ADULT')),
    PRIMARY KEY (listing_id, level)
);

CREATE TABLE listing_contacts (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id  uuid         NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    type        varchar(16)  NOT NULL CHECK (type IN ('PHONE','EMAIL','MESSENGER','WHATSAPP','SIGNAL','DISCORD','WEBSITE','OTHER')),
    value       varchar(255) NOT NULL,
    label       varchar(60),
    sort_order  smallint     NOT NULL DEFAULT 0
);
CREATE INDEX ix_listing_contacts_listing ON listing_contacts (listing_id);

CREATE TABLE listing_images (
    listing_id  uuid     NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    file_id     uuid     NOT NULL REFERENCES files(id) ON DELETE CASCADE,
    sort_order  smallint NOT NULL DEFAULT 0,
    PRIMARY KEY (listing_id, file_id)
);

CREATE TABLE school_request_details (
    listing_id                 uuid PRIMARY KEY REFERENCES listings(id) ON DELETE CASCADE,
    target_classes             varchar(120),
    participants_estimate      smallint CHECK (participants_estimate > 0),
    expected_start             date,
    expected_end               date,
    schedule_text              varchar(255),
    budget_text                varchar(255),
    requirements               text,
    requires_background_check  boolean NOT NULL DEFAULT true,
    application_deadline       date,
    CHECK (expected_end IS NULL OR expected_start IS NULL OR expected_end >= expected_start)
);

CREATE TABLE request_applications (
    id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    request_listing_id    uuid         NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    applicant_user_id     uuid         NOT NULL REFERENCES users(id),
    applicant_org_id      uuid REFERENCES organizations(id),
    message               text         NOT NULL,
    proposed_price_text   varchar(255),
    contact_text          varchar(255),
    status                varchar(16)  NOT NULL DEFAULT 'SUBMITTED' CHECK (status IN ('SUBMITTED','SHORTLISTED','ACCEPTED','REJECTED','WITHDRAWN')),
    decided_by            uuid REFERENCES users(id),
    decided_at            timestamptz,
    created_at            timestamptz  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_request_applications_active ON request_applications (request_listing_id, applicant_user_id) WHERE status <> 'WITHDRAWN';
CREATE UNIQUE INDEX ux_request_applications_one_accepted ON request_applications (request_listing_id) WHERE status = 'ACCEPTED';

CREATE TABLE events (
    id                      uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id              uuid UNIQUE REFERENCES listings(id),
    source_application_id   uuid UNIQUE REFERENCES request_applications(id),
    organizer_org_id        uuid REFERENCES organizations(id),
    organizer_user_id       uuid         NOT NULL REFERENCES users(id),
    lead_user_id            uuid         NOT NULL REFERENCES users(id),
    host_school_org_id      uuid REFERENCES organizations(id),
    title                   varchar(150) NOT NULL,
    location_type           varchar(16)  NOT NULL CHECK (location_type IN ('OUTSIDE_SCHOOL','IN_SCHOOL','ONLINE')),
    address_id              uuid REFERENCES addresses(id),
    capacity                integer CHECK (capacity > 0),
    allow_individual        boolean      NOT NULL DEFAULT true,
    allow_group             boolean      NOT NULL DEFAULT false,
    max_group_size          smallint CHECK (max_group_size > 0),
    requires_approval       boolean      NOT NULL DEFAULT false,
    min_age                 smallint,
    max_age                 smallint,
    enrollment_opens_at     timestamptz,
    enrollment_closes_at    timestamptz,
    status                  varchar(16)  NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED','ONGOING','FINISHED','CANCELLED')),
    created_at              timestamptz  NOT NULL DEFAULT now(),
    updated_at              timestamptz  NOT NULL DEFAULT now(),
    CHECK ((listing_id IS NOT NULL) <> (source_application_id IS NOT NULL)),
    CHECK (location_type <> 'IN_SCHOOL' OR (allow_individual = false AND host_school_org_id IS NOT NULL))
);
CREATE INDEX ix_events_org ON events (organizer_org_id);
CREATE INDEX ix_events_lead ON events (lead_user_id);

CREATE TABLE event_sessions (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id    uuid        NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    starts_at   timestamptz NOT NULL,
    ends_at     timestamptz NOT NULL,
    note        varchar(255),
    cancelled   boolean     NOT NULL DEFAULT false,
    CHECK (ends_at > starts_at)
);
CREATE INDEX ix_event_sessions_event ON event_sessions (event_id, starts_at);

CREATE TABLE enrollments (
    id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id              uuid        NOT NULL REFERENCES events(id) ON DELETE CASCADE,
    type                  varchar(16) NOT NULL CHECK (type IN ('SELF','CHILD','SCHOOL_GROUP')),
    enrolled_by_user_id   uuid        NOT NULL REFERENCES users(id),
    child_profile_id      uuid REFERENCES child_profiles(id),
    school_org_id         uuid REFERENCES organizations(id),
    group_label           varchar(60),
    seats                 smallint    NOT NULL DEFAULT 1 CHECK (seats > 0),
    caretakers_count      smallint    NOT NULL DEFAULT 0 CHECK (caretakers_count >= 0),
    status                varchar(16) NOT NULL CHECK (status IN ('PENDING','CONFIRMED','WAITLISTED','REJECTED','CANCELLED')),
    waitlist_position     integer,
    attendance            varchar(16) NOT NULL DEFAULT 'UNKNOWN' CHECK (attendance IN ('UNKNOWN','PRESENT','ABSENT')),
    created_at            timestamptz NOT NULL DEFAULT now(),
    updated_at            timestamptz NOT NULL DEFAULT now(),
    CHECK (
        (type = 'SELF'         AND child_profile_id IS NULL     AND school_org_id IS NULL     AND seats = 1) OR
        (type = 'CHILD'        AND child_profile_id IS NOT NULL AND school_org_id IS NULL     AND seats = 1) OR
        (type = 'SCHOOL_GROUP' AND child_profile_id IS NULL     AND school_org_id IS NOT NULL)
    )
);
CREATE UNIQUE INDEX ux_enrollments_self ON enrollments (event_id, enrolled_by_user_id) WHERE type = 'SELF' AND status IN ('PENDING','CONFIRMED','WAITLISTED');
CREATE UNIQUE INDEX ux_enrollments_child ON enrollments (event_id, child_profile_id) WHERE type = 'CHILD' AND status IN ('PENDING','CONFIRMED','WAITLISTED');
CREATE INDEX ix_enrollments_event_status ON enrollments (event_id, status);
CREATE INDEX ix_enrollments_user ON enrollments (enrolled_by_user_id);

CREATE TABLE engagements (
    id                 uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id         uuid        NOT NULL REFERENCES listings(id),
    provider_user_id   uuid        NOT NULL REFERENCES users(id),
    client_user_id     uuid        NOT NULL REFERENCES users(id),
    child_profile_id   uuid REFERENCES child_profiles(id),
    status             varchar(16) NOT NULL DEFAULT 'REQUESTED' CHECK (status IN ('REQUESTED','CONFIRMED','DECLINED','ENDED')),
    created_at         timestamptz NOT NULL DEFAULT now(),
    confirmed_at       timestamptz,
    ended_at           timestamptz,
    CHECK (provider_user_id <> client_user_id)
);
CREATE UNIQUE INDEX ux_engagements_active ON engagements (listing_id, client_user_id, coalesce(child_profile_id, '00000000-0000-0000-0000-000000000000'::uuid)) WHERE status IN ('REQUESTED','CONFIRMED');

CREATE TABLE reviews (
    id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    author_user_id    uuid        NOT NULL REFERENCES users(id),
    basis_type        varchar(16) NOT NULL CHECK (basis_type IN ('ENROLLMENT','ENGAGEMENT','SCHOOL_COLLAB')),
    enrollment_id     uuid REFERENCES enrollments(id),
    engagement_id     uuid REFERENCES engagements(id),
    application_id    uuid REFERENCES request_applications(id),
    subject_user_id   uuid        NOT NULL REFERENCES users(id),
    subject_org_id    uuid REFERENCES organizations(id),
    event_id          uuid REFERENCES events(id),
    rating            smallint    NOT NULL CHECK (rating BETWEEN 1 AND 5),
    content           text,
    status            varchar(16) NOT NULL DEFAULT 'VISIBLE' CHECK (status IN ('VISIBLE','HIDDEN','REMOVED')),
    created_at        timestamptz NOT NULL DEFAULT now(),
    edited_at         timestamptz,
    CHECK (
        (basis_type = 'ENROLLMENT'    AND enrollment_id  IS NOT NULL AND engagement_id IS NULL AND application_id IS NULL AND event_id IS NOT NULL) OR
        (basis_type = 'ENGAGEMENT'    AND engagement_id  IS NOT NULL AND enrollment_id IS NULL AND application_id IS NULL) OR
        (basis_type = 'SCHOOL_COLLAB' AND application_id IS NOT NULL AND enrollment_id IS NULL AND engagement_id  IS NULL AND event_id IS NOT NULL)
    ),
    CHECK (author_user_id <> subject_user_id)
);
CREATE UNIQUE INDEX ux_reviews_enrollment ON reviews (enrollment_id) WHERE enrollment_id IS NOT NULL;
CREATE UNIQUE INDEX ux_reviews_engagement ON reviews (engagement_id) WHERE engagement_id IS NOT NULL;
CREATE UNIQUE INDEX ux_reviews_collab ON reviews (application_id, author_user_id) WHERE application_id IS NOT NULL;
CREATE INDEX ix_reviews_subject_user ON reviews (subject_user_id, status);
CREATE INDEX ix_reviews_event ON reviews (event_id, status);
CREATE INDEX ix_reviews_subject_org ON reviews (subject_org_id, status);

CREATE TABLE review_replies (
    review_id       uuid PRIMARY KEY REFERENCES reviews(id) ON DELETE CASCADE,
    author_user_id  uuid        NOT NULL REFERENCES users(id),
    content         text        NOT NULL,
    created_at      timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE user_rating_stats (
    user_id        uuid PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    reviews_count  integer      NOT NULL DEFAULT 0,
    rating_sum     integer      NOT NULL DEFAULT 0,
    rating_avg     numeric(3,2),
    updated_at     timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE event_rating_stats (
    event_id       uuid PRIMARY KEY REFERENCES events(id) ON DELETE CASCADE,
    reviews_count  integer      NOT NULL DEFAULT 0,
    rating_sum     integer      NOT NULL DEFAULT 0,
    rating_avg     numeric(3,2),
    updated_at     timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE favorites (
    user_id     uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    listing_id  uuid        NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    created_at  timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, listing_id)
);

CREATE TABLE promotions (
    id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    listing_id    uuid        NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    kind          varchar(16) NOT NULL CHECK (kind IN ('FEATURED','TOP_SEARCH','HIGHLIGHT')),
    starts_at     timestamptz NOT NULL,
    ends_at       timestamptz NOT NULL,
    status        varchar(16) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('SCHEDULED','ACTIVE','ENDED','CANCELLED')),
    granted_by    uuid REFERENCES users(id),
    price_amount  numeric(10,2),
    created_at    timestamptz NOT NULL DEFAULT now(),
    CHECK (ends_at > starts_at)
);
CREATE INDEX ix_promotions_active ON promotions (listing_id, ends_at) WHERE status = 'ACTIVE';

CREATE TABLE ad_placements (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    advertiser_name  varchar(150) NOT NULL,
    image_file_id    uuid         NOT NULL REFERENCES files(id),
    target_url       varchar(500) NOT NULL,
    slot             varchar(32)  NOT NULL CHECK (slot IN ('HOME_BANNER','SEARCH_INLINE','LISTING_BOTTOM')),
    category_id      uuid REFERENCES categories(id),
    starts_at        timestamptz  NOT NULL,
    ends_at          timestamptz  NOT NULL,
    active           boolean      NOT NULL DEFAULT true,
    impressions      bigint       NOT NULL DEFAULT 0,
    clicks           bigint       NOT NULL DEFAULT 0,
    CHECK (ends_at > starts_at)
);

CREATE TABLE reports (
    id               uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_user_id uuid REFERENCES users(id) ON DELETE SET NULL,
    target_type      varchar(16) NOT NULL CHECK (target_type IN ('LISTING','REVIEW','USER','ORGANIZATION','EVENT')),
    target_id        uuid        NOT NULL,
    reason           varchar(32) NOT NULL CHECK (reason IN ('CHILD_SAFETY','ILLEGAL_CONTENT','FRAUD','IMPERSONATION','HARASSMENT','SPAM','FAKE_REVIEW','OTHER')),
    description      text,
    priority         smallint    NOT NULL DEFAULT 2 CHECK (priority BETWEEN 1 AND 3),
    status           varchar(16) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','IN_REVIEW','RESOLVED','DISMISSED')),
    assigned_to      uuid REFERENCES users(id),
    created_at       timestamptz NOT NULL DEFAULT now(),
    resolved_at      timestamptz
);
CREATE INDEX ix_reports_queue ON reports (status, priority, created_at);
CREATE INDEX ix_reports_target ON reports (target_type, target_id);

CREATE TABLE moderation_actions (
    id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    moderator_id          uuid        NOT NULL REFERENCES users(id),
    report_id             uuid REFERENCES reports(id),
    target_type           varchar(16) NOT NULL CHECK (target_type IN ('LISTING','REVIEW','USER','ORGANIZATION','EVENT','BACKGROUND_CHECK')),
    target_id             uuid        NOT NULL,
    action                varchar(16) NOT NULL CHECK (action IN ('APPROVE','REJECT','HIDE','REMOVE','RESTORE','WARN','SUSPEND','BAN')),
    statement_of_reasons  text        NOT NULL,
    expires_at            timestamptz,
    created_at            timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_moderation_actions_target ON moderation_actions (target_type, target_id);

CREATE TABLE notifications (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type        varchar(48) NOT NULL,
    payload     jsonb       NOT NULL DEFAULT '{}'::jsonb,
    read_at     timestamptz,
    created_at  timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_notifications_user ON notifications (user_id, created_at DESC);

CREATE TABLE notification_preferences (
    user_id        uuid        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type           varchar(48) NOT NULL,
    push_enabled   boolean     NOT NULL DEFAULT true,
    email_enabled  boolean     NOT NULL DEFAULT true,
    PRIMARY KEY (user_id, type)
);

CREATE TABLE push_devices (
    id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       uuid         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    platform      varchar(16)  NOT NULL CHECK (platform IN ('ANDROID','IOS','WEB')),
    token         varchar(512) NOT NULL UNIQUE,
    created_at    timestamptz  NOT NULL DEFAULT now(),
    last_seen_at  timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE audit_log (
    id               bigserial PRIMARY KEY,
    actor_user_id    uuid REFERENCES users(id) ON DELETE SET NULL,
    organization_id  uuid REFERENCES organizations(id) ON DELETE SET NULL,
    action           varchar(64) NOT NULL,
    entity_type      varchar(32) NOT NULL,
    entity_id        uuid,
    metadata         jsonb       NOT NULL DEFAULT '{}'::jsonb,
    ip_hash          char(64),
    created_at       timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_audit_log_entity ON audit_log (entity_type, entity_id);
CREATE INDEX ix_audit_log_org ON audit_log (organization_id, created_at DESC);

CREATE TABLE analytics_daily (
    day          date        NOT NULL,
    metric       varchar(64) NOT NULL,
    dimension    varchar(64) NOT NULL DEFAULT '',
    value        bigint      NOT NULL,
    PRIMARY KEY (day, metric, dimension)
);
