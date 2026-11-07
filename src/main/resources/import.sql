-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends on the database
-- insert into myentity (id, field) values(nextval('hibernate_sequence'), 'field-1');
-- insert into myentity (id, field) values(nextval('hibernate_sequence'), 'field-2');
-- insert into myentity (id, field) values(nextval('hibernate_sequence'), 'field-3');

INSERT INTO customer (id, firstName, lastName, email)
VALUES (100, 'Booking', 'Customer', 'booking@test.com');

INSERT INTO flight (id, flightNumber, origin, destination, price)
VALUES (100, 'BA999', 'London', 'Dubai', 500);