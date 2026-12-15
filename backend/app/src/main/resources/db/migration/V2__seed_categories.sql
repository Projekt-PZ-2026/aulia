insert into categories (name, slug, sort_order) values
    ('Przedmioty szkolne', 'przedmioty-szkolne', 1),
    ('Języki obce', 'jezyki-obce', 2),
    ('Programowanie i robotyka', 'programowanie-i-robotyka', 3),
    ('Nauka i eksperymenty', 'nauka-i-eksperymenty', 4),
    ('Sport', 'sport', 5),
    ('Muzyka', 'muzyka', 6),
    ('Plastyka i fotografia', 'plastyka-i-fotografia', 7),
    ('Teatr i taniec', 'teatr-i-taniec', 8),
    ('Szachy i gry logiczne', 'szachy-i-gry-logiczne', 9);

insert into categories (parent_id, name, slug, sort_order)
select parent.id, child.name, child.slug, child.sort_order
from (values
    ('przedmioty-szkolne', 'Matematyka', 'matematyka', 1),
    ('przedmioty-szkolne', 'Język polski', 'jezyk-polski', 2),
    ('przedmioty-szkolne', 'Fizyka', 'fizyka', 3),
    ('przedmioty-szkolne', 'Chemia', 'chemia', 4),
    ('przedmioty-szkolne', 'Biologia', 'biologia', 5),
    ('przedmioty-szkolne', 'Geografia', 'geografia', 6),
    ('przedmioty-szkolne', 'Historia', 'historia', 7),
    ('jezyki-obce', 'Angielski', 'angielski', 1),
    ('jezyki-obce', 'Niemiecki', 'niemiecki', 2),
    ('jezyki-obce', 'Hiszpański', 'hiszpanski', 3),
    ('jezyki-obce', 'Francuski', 'francuski', 4),
    ('programowanie-i-robotyka', 'Programowanie', 'programowanie', 1),
    ('programowanie-i-robotyka', 'Robotyka', 'robotyka', 2),
    ('programowanie-i-robotyka', 'Grafika komputerowa', 'grafika-komputerowa', 3),
    ('sport', 'Piłka nożna', 'pilka-nozna', 1),
    ('sport', 'Pływanie', 'plywanie', 2),
    ('sport', 'Sztuki walki', 'sztuki-walki', 3),
    ('muzyka', 'Gra na instrumencie', 'gra-na-instrumencie', 1),
    ('muzyka', 'Śpiew', 'spiew', 2),
    ('plastyka-i-fotografia', 'Rysunek i malarstwo', 'rysunek-i-malarstwo', 1),
    ('plastyka-i-fotografia', 'Fotografia', 'fotografia', 2),
    ('teatr-i-taniec', 'Teatr', 'teatr', 1),
    ('teatr-i-taniec', 'Taniec', 'taniec', 2)
) as child (parent_slug, name, slug, sort_order)
join categories parent on parent.slug = child.parent_slug;
