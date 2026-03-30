insert into users (id, email, password_hash, role, full_name, active) values
(1, 'manager@spaheaven.com', '$2y$10$OK9iYhPxZeoIM3J9zdlMEeL8PhcJ/z0gUqOK5C8TTuz523E68rXyO', 'MANAGER_ADMIN', 'Mia Manager', true),
(2, 'front@spaheaven.com', '$2y$10$OK9iYhPxZeoIM3J9zdlMEeL8PhcJ/z0gUqOK5C8TTuz523E68rXyO', 'FRONT_COUNTER', 'Faye Front', true),
(3, 'liam@spaheaven.com', '$2y$10$OK9iYhPxZeoIM3J9zdlMEeL8PhcJ/z0gUqOK5C8TTuz523E68rXyO', 'THERAPIST', 'Liam Relax', true),
(4, 'ava@spaheaven.com', '$2y$10$OK9iYhPxZeoIM3J9zdlMEeL8PhcJ/z0gUqOK5C8TTuz523E68rXyO', 'THERAPIST', 'Ava Calm', true),
(5, 'client1@spaheaven.com', '$2y$10$OK9iYhPxZeoIM3J9zdlMEeL8PhcJ/z0gUqOK5C8TTuz523E68rXyO', 'CLIENT', 'Clara Client', true),
(6, 'client2@spaheaven.com', '$2y$10$OK9iYhPxZeoIM3J9zdlMEeL8PhcJ/z0gUqOK5C8TTuz523E68rXyO', 'CLIENT', 'Noah Client', true);

insert into clients (id, preferred_therapist_gender) values (5, 'female'), (6, 'male');
insert into therapists (id, priority_weight, gender, active) values (3, 80, 'male', true), (4, 95, 'female', true);

insert into services (id, name, duration_minutes, price) values
(1, 'Swedish Massage', 60, 95.00),
(2, 'Deep Tissue Massage', 90, 145.00),
(3, 'Hot Stone Massage', 75, 130.00);
