-- The sample menu. Flyway loads it once, also in production. After that, the menu belongs to the manager.
-- Never change this file after it is on main: to correct something, add a new file in this folder.
--
-- The rows find each other by name. With a wrong name the file fails, because the id is missing.
-- Allergens: NULL means not declared, so unknown. '{}' means declared: there are none.

INSERT INTO categories (position, name) VALUES
    (1, 'Starters'),
    (2, 'Pizza'),
    (3, 'Pasta'),
    (4, 'Salads'),
    (5, 'Desserts'),
    (6, 'Drinks');

INSERT INTO dishes (category_id, position, name, price, allergens, meat, spiciness, serving_temperature, description)
SELECT (SELECT id FROM categories WHERE categories.name = new.category),
       position, name, price, allergens::TEXT[], meat, spiciness, serving_temperature, description
FROM (VALUES
    ('Starters', 1, 'Vegetable soup',           5.90, '{CELERY}',                  'MEAT_FREE',     'NOT_SPICY', 'WARM',
        'Carrots, peas and celery in a slow vegetable broth.'),
    ('Starters', 2, 'Arancini',                 6.50, '{GLUTEN,EGGS,MILK,CELERY}', 'CONTAINS_MEAT', 'NOT_SPICY', 'WARM',
        'Three crisp rice balls with beef ragù and peas, on tomato sauce.'),
    ('Starters', 3, 'Burrata and tomatoes',     9.00, '{MILK}',                    'MEAT_FREE',     'NOT_SPICY', 'COLD',
        'A whole burrata with cherry tomatoes, rocket and basil oil.'),

    ('Pizza',    1, 'Margherita pizza',         8.50, '{GLUTEN,MILK}',             'MEAT_FREE',     'NOT_SPICY', 'WARM',
        'Tomato, fior di latte, basil and olive oil.'),
    ('Pizza',    2, 'Diavola pizza',           10.00, '{GLUTEN,MILK}',             'CONTAINS_MEAT', 'HOT',       'WARM',
        'Tomato, fior di latte, spicy salami and fresh chilli.'),
    ('Pizza',    3, 'Mushroom pizza',           9.50, '{GLUTEN,MILK}',             'MEAT_FREE',     'NOT_SPICY', 'WARM',
        'A white pizza with fior di latte, mushrooms and parsley.'),

    ('Pasta',    1, 'Lasagne',                 10.50, '{GLUTEN,EGGS,MILK,CELERY}', 'CONTAINS_MEAT', 'NOT_SPICY', 'WARM',
        'Fresh egg pasta, beef ragù and béchamel, baked until golden.'),
    ('Pasta',    2, 'Penne all’arrabbiata',     8.90, '{GLUTEN}',                  'MEAT_FREE',     'HOT',       'WARM',
        'Penne with tomato, garlic and plenty of chilli.'),
    ('Pasta',    3, 'Gnocchi with pesto',       9.80, '{GLUTEN,MILK,NUTS}',        'MEAT_FREE',     'NOT_SPICY', 'WARM',
        'Potato gnocchi with basil pesto, cashew nuts and pine nuts.'),

    ('Salads',   1, 'Chickpea bowl',            8.90, '{SESAME}',                  'MEAT_FREE',     'NOT_SPICY', 'COLD',
        'Chickpeas, leaves, tomatoes and red onion with a sesame dressing.'),
    ('Salads',   2, 'Niçoise salad',           10.90, '{EGGS,FISH,MUSTARD}',       'CONTAINS_MEAT', 'NOT_SPICY', 'COLD',
        'Tuna, eggs, green beans, olives and a mustard dressing.'),

    ('Desserts', 1, 'Tiramisu',                 4.20, '{GLUTEN,EGGS,MILK}',        'MEAT_FREE',     'NOT_SPICY', 'COLD',
        'Mascarpone cream, ladyfingers and strong coffee.'),
    ('Desserts', 2, 'Panna cotta with berries', 4.50, NULL,                        'NOT_DECLARED',  'NOT_SPICY', 'COLD',
        'Set cream with a raspberry and blueberry sauce.'),
    ('Desserts', 3, 'Lemon sorbet',             3.90, '{}',                        'MEAT_FREE',     'NOT_SPICY', 'COLD',
        'Lemon juice, sugar and water, churned every morning.'),

    ('Drinks',   1, 'Iced lemon tea',           3.00, '{}',                        'MEAT_FREE',     'NOT_SPICY', 'COLD',
        'Black tea brewed here, with lemon and mint.'),
    ('Drinks',   2, 'Sparkling water',          1.80, '{}',                        'MEAT_FREE',     'NOT_SPICY', 'COLD',
        'Half a litre.')
) AS new (category, position, name, price, allergens, meat, spiciness, serving_temperature, description);

-- max_choices NULL: no limit. default_name: what the customer gets without choosing
INSERT INTO option_groups (dish_id, position, name, max_choices, default_name)
SELECT (SELECT id FROM dishes WHERE dishes.name = new.dish),
       position, name, max_choices, default_name
FROM (VALUES
    ('Vegetable soup',   1, 'Size',    1,    'Regular'),
    ('Vegetable soup',   2, 'Extras',  NULL, NULL),

    ('Margherita pizza', 1, 'Size',    1,    'Regular'),
    ('Margherita pizza', 2, 'Cheese',  1,    'Fior di latte'),
    ('Margherita pizza', 3, 'Extras',  3,    NULL),
    ('Margherita pizza', 4, 'Without', NULL, NULL),

    ('Diavola pizza',    1, 'Size',    1,    'Regular'),
    ('Diavola pizza',    2, 'Cheese',  1,    'Fior di latte'),

    ('Mushroom pizza',   1, 'Size',    1,    'Regular'),
    ('Mushroom pizza',   2, 'Cheese',  1,    'Fior di latte'),
    ('Mushroom pizza',   3, 'Without', NULL, NULL)
) AS new (dish, position, name, max_choices, default_name);

INSERT INTO dish_options (group_id, position, name, price_difference, added_allergens, added_meat)
SELECT (SELECT option_groups.id
        FROM option_groups JOIN dishes ON dishes.id = option_groups.dish_id
        WHERE dishes.name = new.dish AND option_groups.name = new.group_name),
       position, name, price_difference, added_allergens::TEXT[], added_meat
FROM (VALUES
    ('Vegetable soup',   'Size',    1, 'Large',                   1.80, '{}',         'MEAT_FREE'),
    ('Vegetable soup',   'Extras',  1, 'Croutons',                0.80, '{GLUTEN}',   'MEAT_FREE'),
    ('Vegetable soup',   'Extras',  2, 'Vegetarian hard cheese',  0.90, '{MILK}',     'MEAT_FREE'),

    ('Margherita pizza', 'Size',    1, 'Small',                  -1.50, '{}',         'MEAT_FREE'),
    ('Margherita pizza', 'Size',    2, 'Large',                   2.50, '{}',         'MEAT_FREE'),
    ('Margherita pizza', 'Cheese',  1, 'Buffalo mozzarella',      2.00, '{MILK}',     'MEAT_FREE'),
    ('Margherita pizza', 'Cheese',  2, 'Vegan cheese',            1.50, '{SOYBEANS}', 'MEAT_FREE'),
    ('Margherita pizza', 'Extras',  1, 'Mushrooms',               1.00, '{}',         'MEAT_FREE'),
    ('Margherita pizza', 'Extras',  2, 'Black olives',            0.80, '{}',         'MEAT_FREE'),
    ('Margherita pizza', 'Extras',  3, 'Cherry tomatoes',         0.80, '{}',         'MEAT_FREE'),
    ('Margherita pizza', 'Extras',  4, 'Rocket',                  0.80, '{}',         'MEAT_FREE'),
    ('Margherita pizza', 'Extras',  5, 'Spicy salami',            1.80, '{}',         'CONTAINS_MEAT'),
    ('Margherita pizza', 'Without', 1, 'No basil',                0.00, '{}',         'MEAT_FREE'),

    ('Diavola pizza',    'Size',    1, 'Small',                  -1.50, '{}',         'MEAT_FREE'),
    ('Diavola pizza',    'Size',    2, 'Large',                   2.50, '{}',         'MEAT_FREE'),
    ('Diavola pizza',    'Cheese',  1, 'Vegan cheese',            1.50, '{SOYBEANS}', 'MEAT_FREE'),

    ('Mushroom pizza',   'Size',    1, 'Small',                  -1.50, '{}',         'MEAT_FREE'),
    ('Mushroom pizza',   'Size',    2, 'Large',                   2.50, '{}',         'MEAT_FREE'),
    ('Mushroom pizza',   'Cheese',  1, 'Vegan cheese',            1.50, '{SOYBEANS}', 'MEAT_FREE'),
    ('Mushroom pizza',   'Without', 1, 'No garlic',               0.00, '{}',         'MEAT_FREE')
) AS new (dish, group_name, position, name, price_difference, added_allergens, added_meat);
