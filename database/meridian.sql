drop database meridian;
create database meridian;
use meridian;

create table player (
                        id INTEGER PRIMARY KEY auto_increment,
                        name VARCHAR(60),
                        credits INTEGER
);

create table inventory (
                           id INTEGER PRIMARY KEY auto_increment,
                           player_id INTEGER UNIQUE,
                           FOREIGN KEY (player_id) REFERENCES player(id),
                           max_weight_kg DOUBLE,
                           max_slots INTEGER,
                           unlocked_slots INTEGER,
                           slot_unlock_cost INTEGER
);

create table item (
                      id INTEGER PRIMARY KEY auto_increment,
                      name VARCHAR(60),
                      weight_kg DOUBLE,
                      category VARCHAR(60),
                      hand_type VARCHAR(60),
                      max_stack INTEGER,
                      item_value INTEGER
);

create table inventory_item (
                                id INTEGER PRIMARY KEY auto_increment,
                                inventory_id INTEGER,
                                FOREIGN KEY (inventory_id) REFERENCES inventory(id),
                                slot_number INTEGER,
                                UNIQUE (inventory_id, slot_number),
                                item_id INTEGER,
                                FOREIGN KEY (item_id) REFERENCES item(id),
                                quantity INTEGER
);

create table equipment (
                           id INTEGER PRIMARY KEY auto_increment,
                           player_id INTEGER UNIQUE,
                           FOREIGN KEY (player_id) REFERENCES player(id),
                           head_inventory_item_id INTEGER,
                           FOREIGN KEY (head_inventory_item_id) REFERENCES inventory_item(id) ON DELETE SET NULL,
                           body_inventory_item_id INTEGER,
                           FOREIGN KEY (body_inventory_item_id) REFERENCES inventory_item(id) ON DELETE SET NULL,
                           primary_inventory_item_id INTEGER,
                           FOREIGN KEY (primary_inventory_item_id) REFERENCES inventory_item(id) ON DELETE SET NULL,
                           offhand_inventory_item_id INTEGER,
                           FOREIGN KEY (offhand_inventory_item_id) REFERENCES inventory_item(id) ON DELETE SET NULL
);

insert into player (name, credits)
VALUES
    ("Player 1", 400),
    ("Player 2", 250);

insert into inventory (player_id, max_weight_kg, max_slots, unlocked_slots, slot_unlock_cost)
VALUES
    (1, 60, 160, 40, 10),
    (2, 60, 160, 40, 10);

insert into item (name, weight_kg, category, hand_type, max_stack, item_value)
VALUES
    ("Hammer", 4, "TOOL", "PRIMARY", 1, 10),
    ("Wooden Shield", 2.0, "ARMOR", "OFF_HAND", 1, 25),
    ("Field Helmet", 1.5, "HELMET", "NONE", 1, 35),
    ("Protective Suit", 8.0, "ARMOR", "NONE", 1, 80),
    ("Medical Pack", 0.5, "CONSUMABLE", "NONE", 10, 15),
    ("Energy Cell", 0.75, "CONSUMABLE", "NONE", 20, 8),
    ("Pulse Rifle", 5.5, "WEAPON", "PRIMARY", 1, 120),
    ("Heavy Launcher", 7.0, "WEAPON", "TWO_HANDED", 1, 180);

insert into inventory_item (inventory_id, slot_number, item_id, quantity)
VALUES
    (1, 1, 1, 1),
    (1, 2, 2, 1),
    (1, 3, 3, 1),
    (1, 4, 4, 1),
    (1, 5, 5, 4),
    (1, 6, 6, 8),
    (1, 7, 7, 1),
    (2, 1, 3, 1),
    (2, 2, 4, 1),
    (2, 3, 8, 1),
    (2, 4, 5, 2),
    (2, 5, 6, 12);

insert into equipment (player_id, head_inventory_item_id, body_inventory_item_id,
                       primary_inventory_item_id, offhand_inventory_item_id)
VALUES
    (1, 3, 4, 7, 2),
    (2, 8, 9, 10, NULL);
