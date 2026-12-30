-- The menu: categories, dishes and what the customer can change in a dish. Only the module menu uses these tables.
-- Other modules keep the id of a dish or option without a foreign key. An id is never used twice.
CREATE TABLE categories (
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name     VARCHAR(100) NOT NULL UNIQUE,
    position INTEGER      NOT NULL -- lowest first; with the same position, lowest id first
);

CREATE TABLE dishes (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_id         BIGINT        NOT NULL REFERENCES categories (id), -- a category with dishes cannot be deleted
    name                VARCHAR(100)  NOT NULL UNIQUE,                     -- the kitchen sees only the name
    description         VARCHAR(1000) NOT NULL,
    price               NUMERIC(8, 2) NOT NULL CHECK (price > 0),          -- euros, one portion without options
    allergens           TEXT[], -- NULL: not declared, so unknown. '{}': the restaurant checked, there are none
    meat                VARCHAR(20)   NOT NULL CHECK (meat IN ('MEAT_FREE', 'CONTAINS_MEAT', 'NOT_DECLARED')),
    spiciness           VARCHAR(20)   NOT NULL CHECK (spiciness IN ('NOT_SPICY', 'MILD', 'HOT', 'NOT_DECLARED')),
    serving_temperature VARCHAR(20)   NOT NULL CHECK (serving_temperature IN ('WARM', 'COLD', 'NOT_DECLARED')),
    position            INTEGER       NOT NULL,
    CONSTRAINT dishes_allergens_known CHECK (allergens <@ ARRAY[
        'GLUTEN', 'CRUSTACEANS', 'EGGS', 'FISH', 'PEANUTS', 'SOYBEANS', 'MILK', 'NUTS', 'CELERY', 'MUSTARD',
        'SESAME', 'SULPHITES', 'LUPIN', 'MOLLUSCS'])
);
CREATE INDEX dishes_category_id_idx ON dishes (category_id);

-- For example "Size" or "Extras". No group is mandatory: a dish can always be ordered as it is.
CREATE TABLE option_groups (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dish_id      BIGINT       NOT NULL REFERENCES dishes (id) ON DELETE CASCADE,
    name         VARCHAR(100) NOT NULL,
    max_choices  INTEGER CHECK (max_choices >= 1), -- NULL: no limit
    default_name VARCHAR(100),                     -- what the customer gets without choosing, for example "Regular"
    position     INTEGER      NOT NULL,
    UNIQUE (dish_id, name),
    -- An option takes the place of the default only when the customer can choose just one.
    -- COALESCE, because a CHECK accepts NULL and "no limit" is NULL
    CHECK (default_name IS NULL OR COALESCE(max_choices, 0) = 1)
);

CREATE TABLE dish_options (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id         BIGINT        NOT NULL REFERENCES option_groups (id) ON DELETE CASCADE,
    name             VARCHAR(100)  NOT NULL,
    price_difference NUMERIC(8, 2) NOT NULL, -- can be zero ("No basil") or negative ("Small")
    added_allergens  TEXT[],                 -- NULL: not declared, so unknown. '{}': it adds none
    added_meat       VARCHAR(20)   NOT NULL CHECK (added_meat IN ('MEAT_FREE', 'CONTAINS_MEAT', 'NOT_DECLARED')),
    position         INTEGER       NOT NULL,
    UNIQUE (group_id, name),
    CONSTRAINT dish_options_allergens_known CHECK (added_allergens <@ ARRAY[
        'GLUTEN', 'CRUSTACEANS', 'EGGS', 'FISH', 'PEANUTS', 'SOYBEANS', 'MILK', 'NUTS', 'CELERY', 'MUSTARD',
        'SESAME', 'SULPHITES', 'LUPIN', 'MOLLUSCS'])
);
