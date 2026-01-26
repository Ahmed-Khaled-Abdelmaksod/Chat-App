USE jconnect_db;

-- Disable Foreign Key Checks to allow Truncate
SET FOREIGN_KEY_CHECKS = 0;

-- Truncate All Tables
TRUNCATE TABLE seen_group_messages;
TRUNCATE TABLE group_messages;
TRUNCATE TABLE contact_messages;
TRUNCATE TABLE group_participants;
TRUNCATE TABLE group_invitations;
TRUNCATE TABLE contact_invitations;
TRUNCATE TABLE group_chats;
TRUNCATE TABLE contact_chats;
TRUNCATE TABLE attachments;
TRUNCATE TABLE announcements;
TRUNCATE TABLE admins;
TRUNCATE TABLE users;

-- Enable Foreign Key Checks
SET FOREIGN_KEY_CHECKS = 1;

-- 1. INSERT USERS (20 Users)
INSERT INTO users (phone_number, first_name, last_name, email, password_hash, gender, country, date_of_birth, bio, status)
VALUES
('01000000001', 'Alice', 'Smith', 'alice@test.com', 'pass', 'FEMALE', 'USA', '1990-01-01', 'Love coding!', 'ONLINE_AVAILABLE'),
('01000000002', 'Bob', 'Johnson', 'bob@test.com', 'pass', 'MALE', 'Canada', '1992-02-02', 'Java Expert', 'ONLINE_BUSY'),
('01000000003', 'Charlie', 'Brown', 'charlie@test.com', 'pass', 'MALE', 'UK', '1988-03-03', 'Coffee lover', 'ONLINE_AWAY'),
('01000000004', 'Diana', 'Prince', 'diana@test.com', 'pass', 'FEMALE', 'France', '1995-04-04', 'Frontend Dev', 'OFFLINE'),
('01000000005', 'Evan', 'Wright', 'evan@test.com', 'pass', 'MALE', 'Germany', '1993-05-05', 'Backend Dev', 'ONLINE_AVAILABLE'),
('01000000006', 'Fiona', 'Green', 'fiona@test.com', 'pass', 'FEMALE', 'Italy', '1996-06-06', 'Designer', 'ONLINE_AVAILABLE'),
('01000000007', 'George', 'Black', 'george@test.com', 'pass', 'MALE', 'Spain', '1991-07-07', 'Gamer', 'ONLINE_BUSY'),
('01000000008', 'Hannah', 'White', 'hannah@test.com', 'pass', 'FEMALE', 'USA', '1998-08-08', 'Student', 'OFFLINE'),
('01000000009', 'Ian', 'Grey', 'ian@test.com', 'pass', 'MALE', 'Canada', '1985-09-09', 'Manager', 'ONLINE_AWAY'),
('01000000010', 'Julia', 'Roberts', 'julia@test.com', 'pass', 'FEMALE', 'UK', '2000-10-10', 'Artist', 'ONLINE_AVAILABLE'),
('01000000011', 'Kevin', 'Hart', 'kevin@test.com', 'pass', 'MALE', 'USA', '1989-11-11', 'Comedian', 'ONLINE_AVAILABLE'),
('01000000012', 'Luna', 'Lovegood', 'luna@test.com', 'pass', 'FEMALE', 'UK', '1999-12-12', 'Dreamer', 'OFFLINE'),
('01000000013', 'Mike', 'Ross', 'mike@test.com', 'pass', 'MALE', 'USA', '1994-01-13', 'Lawyer', 'ONLINE_BUSY'),
('01000000014', 'Nina', 'Simone', 'nina@test.com', 'pass', 'FEMALE', 'France', '1997-02-14', 'Singer', 'ONLINE_AWAY'),
('01000000015', 'Oscar', 'Wilde', 'oscar@test.com', 'pass', 'MALE', 'Ireland', '1980-03-15', 'Writer', 'ONLINE_AVAILABLE'),
('01000000016', 'Paul', 'Walker', 'paul@test.com', 'pass', 'MALE', 'USA', '1983-04-16', 'Driver', 'OFFLINE'),
('01000000017', 'Quinn', 'Fabray', 'quinn@test.com', 'pass', 'FEMALE', 'USA', '1996-05-17', 'Cheerleader', 'ONLINE_AVAILABLE'),
('01000000018', 'Rachel', 'Green', 'rachel@test.com', 'pass', 'FEMALE', 'USA', '1990-06-18', 'Fashion', 'ONLINE_BUSY'),
('01000000019', 'Steve', 'Rogers', 'steve@test.com', 'pass', 'MALE', 'USA', '1920-07-04', 'Captain', 'ONLINE_AVAILABLE'),
('01000000020', 'Tony', 'Stark', 'tony@test.com', 'pass', 'MALE', 'USA', '1970-05-29', 'Iron Man', 'ONLINE_AWAY');

-- 2. INSERT CONTACT CHATS (Pairings)
INSERT INTO contact_chats (first_user_id, second_user_id) VALUES
(1, 2), (1, 3), (1, 4), (1, 5), -- Alice chats with Bob, Charlie, Diana, Evan
(2, 3), (2, 6), (2, 7),         -- Bob chats with Charlie, Fiona, George
(3, 8), (3, 9),                 -- Charlie chats with Hannah, Ian
(4, 10), (4, 11),               -- Diana chats with Julia, Kevin
(5, 6), (5, 12),                -- Evan chats with Fiona, Luna
(6, 13),                        -- Fiona chats with Mike
(19, 20);                       -- Steve chats with Tony

-- 3. INSERT CONTACT MESSAGES
-- Chat 1: Alice & Bob
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(1, 1, 'Hi Bob, how are you?', DATE_SUB(NOW(), INTERVAL 5 DAY), TRUE),
(1, 2, 'Hey Alice! I am good, you?', DATE_SUB(NOW(), INTERVAL 5 DAY), TRUE),
(1, 1, 'Busy with the project.', DATE_SUB(NOW(), INTERVAL 4 DAY), TRUE),
(1, 2, 'Need any help?', DATE_SUB(NOW(), INTERVAL 4 DAY), FALSE),
(1, 1, 'Yes, check the repo.', NOW(), FALSE);

-- Chat 2: Alice & Charlie
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(2, 3, 'Alice, are you free?', DATE_SUB(NOW(), INTERVAL 2 DAY), TRUE),
(2, 1, 'Yes Charlie, what is up?', DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE),
(2, 3, 'Coffee tomorrow?', NOW(), FALSE);

-- Chat 19 & 20: Steve & Tony
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(7, 19, 'Tony, we need to talk.', DATE_SUB(NOW(), INTERVAL 3 HOUR), TRUE),
(7, 20, 'Not now cap.', DATE_SUB(NOW(), INTERVAL 2 HOUR), TRUE),
(7, 19, 'It is urgent.', DATE_SUB(NOW(), INTERVAL 1 HOUR), FALSE);


-- 4. INSERT GROUP CHATS
INSERT INTO group_chats (name, description, created_by) VALUES
('Avengers', 'Earths Mightiest Heroes', 20),
('JETS 44', 'Java Intake 44', 1),
('Friends', 'Central Perk Regulars', 18),
('Dev Team', 'Project X Developers', 2),
('Gaming', 'League of Legends players', 7);

-- 5. INSERT GROUP PARTICIPANTS
-- Avengers (Group 1): Tony, Steve, Alice, Bob
INSERT INTO group_participants (group_id, user_id, role) VALUES
(1, 20, 'OWNER'), (1, 19, 'ADMIN'), (1, 1, 'MEMBER'), (1, 2, 'MEMBER');

-- JETS 44 (Group 2): Alice, Bob, Charlie, Diana, Evan
INSERT INTO group_participants (group_id, user_id, role) VALUES
(2, 1, 'OWNER'), (2, 2, 'MEMBER'), (2, 3, 'MEMBER'), (2, 4, 'MEMBER'), (2, 5, 'ADMIN');

-- Friends (Group 3): Rachel, Monica(using stored ids for simplicity, lets say 18 & 13)
INSERT INTO group_participants (group_id, user_id, role) VALUES
(3, 18, 'OWNER'), (3, 13, 'MEMBER'), (3, 11, 'MEMBER'); -- Rachel, Mike, Kevin

-- 6. INSERT GROUP MESSAGES
-- Avengers
INSERT INTO group_messages (group_id, sender_id, content, sent_at) VALUES
(1, 20, 'Assemble!', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(1, 19, 'On my way.', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(1, 1, 'What is happening?', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(1, 2, 'Aliens again?', DATE_SUB(NOW(), INTERVAL 9 DAY));

-- JETS 44
INSERT INTO group_messages (group_id, sender_id, content, sent_at) VALUES
(2, 1, 'Lab deadline is tomorrow.', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 5, 'I submitted mine.', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, 3, 'Wait, which lab?', NOW());

-- 7. INSERT INVITATIONS
INSERT INTO contact_invitations (inviter_id, invitee_id, status) VALUES
(1, 20, 'PENDING'), -- Alice invites Tony
(2, 19, 'ACCEPTED'); -- Bob invites Steve

INSERT INTO group_invitations (inviter_id, invitee_id, target_group_id, status) VALUES
(20, 5, 1, 'PENDING'), -- Tony invites Evan to Avengers
(1, 6, 2, 'PENDING'); -- Alice invites Fiona to JETS

-- 8. INSERT ADMINS
INSERT INTO admins (phone_number, first_name, last_name, email, password_hash, gender, role) VALUES
('00000000000', 'Super', 'Admin', 'admin@chat.com', 'admin', 'MALE', 'SUPER_ADMIN');

-- 9. INSERT ANNOUNCEMENTS
INSERT INTO announcements (admin_id, title, content) VALUES
(1, 'Welcome', 'Welcome to the new chat app!'),
(1, 'Update', 'New features coming soon.');
