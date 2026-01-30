USE jconnect_db;

-- Disable Foreign Key Checks to allow Truncate
SET FOREIGN_KEY_CHECKS = 0;

-- Truncate All Tables
TRUNCATE TABLE seen_group_messages;
TRUNCATE TABLE group_messages;
TRUNCATE TABLE contact_messages;
TRUNCATE TABLE group_participants;
TRUNCATE TABLE group_invitations;
TRUNCATE TABLE group_chats;
TRUNCATE TABLE contact_chats;
TRUNCATE TABLE contacts;
TRUNCATE TABLE attachments;
TRUNCATE TABLE announcements;
TRUNCATE TABLE admins;
TRUNCATE TABLE users;

-- Enable Foreign Key Checks
SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 1. INSERT USERS (10 Users with proper hashed passwords)
-- Note: Password for all users is '123456' hashed with BCrypt
-- =====================================================
INSERT INTO users (phone_number, first_name, last_name, email, password_hash, gender, country, date_of_birth, bio, status)
VALUES
('01111111111', 'Ahmed', 'Khaled', 'ahmed@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MALE', 'Egypt', '1995-03-15', 'Software Developer at ITI', 'ONLINE_AVAILABLE'),
('01222222222', 'Mohamed', 'Ali', 'mohamed@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MALE', 'Egypt', '1996-07-22', 'Backend Engineer', 'ONLINE_AVAILABLE'),
('01333333333', 'Sara', 'Hassan', 'sara@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'FEMALE', 'Egypt', '1998-01-10', 'UI/UX Designer', 'ONLINE_BUSY'),
('01444444444', 'Youssef', 'Ibrahim', 'youssef@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MALE', 'Egypt', '1994-11-05', 'Full Stack Developer', 'OFFLINE'),
('01555555555', 'Nour', 'Mahmoud', 'nour@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'FEMALE', 'Egypt', '1997-09-18', 'Data Analyst', 'ONLINE_AWAY'),
('01666666666', 'Omar', 'Mostafa', 'omar@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MALE', 'Egypt', '1993-04-30', 'DevOps Engineer', 'ONLINE_AVAILABLE'),
('01777777777', 'Fatma', 'Ahmed', 'fatma@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'FEMALE', 'Egypt', '1999-12-25', 'Mobile Developer', 'ONLINE_AVAILABLE'),
('01888888888', 'Khaled', 'Samir', 'khaled@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MALE', 'Egypt', '1992-06-08', 'Team Lead', 'ONLINE_BUSY'),
('01999999999', 'Mariam', 'Tarek', 'mariam@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'FEMALE', 'Egypt', '2000-02-14', 'Junior Developer', 'OFFLINE'),
('01012345678', 'Ali', 'Hesham', 'ali@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MALE', 'Egypt', '1991-08-20', 'Project Manager', 'ONLINE_AVAILABLE');

-- =====================================================
-- 2. INSERT CONTACTS (Who is in whose contact list)
-- =====================================================
INSERT INTO contacts (owner_id, contact_id, category) VALUES
(1, 2, 'Work'), (1, 3, 'Work'), (1, 4, 'Work'), (1, 5, 'Friends'),
(2, 1, 'Work'), (2, 3, 'Work'), (2, 6, 'Work'),
(3, 1, 'Work'), (3, 2, 'Work'), (3, 7, 'Friends'),
(4, 1, 'Work'), (4, 5, 'Friends'),
(5, 1, 'Friends'), (5, 4, 'Friends'), (5, 6, 'Work');

-- =====================================================
-- 3. INSERT CONTACT CHATS (Private chat rooms)
-- =====================================================
INSERT INTO contact_chats (first_user_id, second_user_id) VALUES
(1, 2),  -- Ahmed & Mohamed (chat_id = 1)
(1, 3),  -- Ahmed & Sara (chat_id = 2)
(1, 4),  -- Ahmed & Youssef (chat_id = 3)
(2, 3),  -- Mohamed & Sara (chat_id = 4)
(3, 7),  -- Sara & Fatma (chat_id = 5)
(5, 6),  -- Nour & Omar (chat_id = 6)
(8, 10); -- Khaled & Ali (chat_id = 7)

-- =====================================================
-- 4. INSERT CONTACT MESSAGES
-- =====================================================
-- Chat 1: Ahmed & Mohamed
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(1, 1, 'Hey Mohamed, did you finish the RMI module?', DATE_SUB(NOW(), INTERVAL 2 DAY), TRUE),
(1, 2, 'Yes Ahmed! Just pushed the changes.', DATE_SUB(NOW(), INTERVAL 2 DAY), TRUE),
(1, 1, 'Great! I will review it now.', DATE_SUB(NOW(), INTERVAL 2 DAY), TRUE),
(1, 2, 'Let me know if you find any issues.', DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE),
(1, 1, 'Found a bug in the DAO layer.', DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE),
(1, 2, 'Oh no, what is it?', DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE),
(1, 1, 'findByChatId only returns one message, should return all.', DATE_SUB(NOW(), INTERVAL 12 HOUR), TRUE),
(1, 2, 'I will fix it right now!', DATE_SUB(NOW(), INTERVAL 6 HOUR), FALSE),
(1, 1, 'Thanks! We need it for the demo.', NOW(), FALSE);

-- Chat 2: Ahmed & Sara
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(2, 3, 'Ahmed, the UI designs are ready!', DATE_SUB(NOW(), INTERVAL 3 DAY), TRUE),
(2, 1, 'Awesome Sara! Can you share the Figma link?', DATE_SUB(NOW(), INTERVAL 3 DAY), TRUE),
(2, 3, 'Sent it to your email.', DATE_SUB(NOW(), INTERVAL 3 DAY), TRUE),
(2, 1, 'Got it, looks amazing!', DATE_SUB(NOW(), INTERVAL 2 DAY), TRUE),
(2, 3, 'Thanks! Let me know about the chat view.', NOW(), FALSE);

-- Chat 3: Ahmed & Youssef
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(3, 4, 'Ahmed, when is the presentation?', DATE_SUB(NOW(), INTERVAL 5 DAY), TRUE),
(3, 1, 'Next Monday at 10 AM', DATE_SUB(NOW(), INTERVAL 5 DAY), TRUE),
(3, 4, 'Got it, I will prepare the slides.', DATE_SUB(NOW(), INTERVAL 4 DAY), TRUE);

-- Chat 4: Mohamed & Sara
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(4, 2, 'Sara, can you review the login screen?', DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE),
(4, 3, 'Sure! I will check it today.', DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE),
(4, 2, 'Thanks!', NOW(), FALSE);

-- Chat 7: Khaled & Ali
INSERT INTO contact_messages (contact_chat_id, sender_id, content, sent_at, is_seen) VALUES
(7, 8, 'Ali, the sprint planning is tomorrow.', DATE_SUB(NOW(), INTERVAL 1 DAY), TRUE),
(7, 10, 'I know, I prepared the backlog.', DATE_SUB(NOW(), INTERVAL 12 HOUR), TRUE),
(7, 8, 'Great! See you at 9 AM.', NOW(), FALSE);

-- =====================================================
-- 5. INSERT GROUP CHATS
-- =====================================================
INSERT INTO group_chats (name, description, created_by) VALUES
('ITI JETS 44', 'Java Enterprise Training Squad', 1),
('Backend Team', 'Server-side development discussions', 2),
('Project X', 'Main project team', 8);

-- =====================================================
-- 6. INSERT GROUP PARTICIPANTS
-- =====================================================
-- ITI JETS 44 (Group 1)
INSERT INTO group_participants (group_id, user_id, role) VALUES
(1, 1, 'OWNER'), (1, 2, 'ADMIN'), (1, 3, 'MEMBER'), (1, 4, 'MEMBER'), (1, 5, 'MEMBER'),
(1, 6, 'MEMBER'), (1, 7, 'MEMBER');

-- Backend Team (Group 2)
INSERT INTO group_participants (group_id, user_id, role) VALUES
(2, 2, 'OWNER'), (2, 1, 'ADMIN'), (2, 4, 'MEMBER'), (2, 6, 'MEMBER');

-- Project X (Group 3)
INSERT INTO group_participants (group_id, user_id, role) VALUES
(3, 8, 'OWNER'), (3, 10, 'ADMIN'), (3, 1, 'MEMBER'), (3, 2, 'MEMBER'), (3, 3, 'MEMBER');

-- =====================================================
-- 7. INSERT GROUP MESSAGES
-- =====================================================
-- ITI JETS 44
INSERT INTO group_messages (group_id, sender_id, content, sent_at) VALUES
(1, 1, 'Welcome everyone to the chat app project!', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(1, 2, 'Excited to start!', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(1, 3, 'The UI mockups are in Figma.', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, 4, 'I will start with the server module.', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, 1, 'Great teamwork everyone!', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- Backend Team
INSERT INTO group_messages (group_id, sender_id, content, sent_at) VALUES
(2, 2, 'RMI services are ready for testing.', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 1, 'I will test the authentication flow.', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, 6, 'Database schema looks good.', NOW());

-- =====================================================
-- 8. INSERT GROUP INVITATIONS
-- =====================================================
INSERT INTO group_invitations (inviter_id, invitee_id, target_group_id, status) VALUES
(1, 8, 1, 'PENDING'),   -- Ahmed invites Khaled to JETS 44
(2, 9, 2, 'PENDING'),   -- Mohamed invites Mariam to Backend Team
(8, 5, 3, 'ACCEPTED');  -- Khaled invited Nour to Project X (accepted)

-- =====================================================
-- 9. INSERT ADMINS
-- =====================================================
INSERT INTO admins (phone_number, first_name, last_name, email, password_hash, gender, role) VALUES
('01000000000', 'System', 'Admin', 'admin@jconnect.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MALE', 'SUPER_ADMIN');

-- =====================================================
-- 10. INSERT ANNOUNCEMENTS
-- =====================================================
INSERT INTO announcements (admin_id, title, content) VALUES
(1, 'Welcome to JConnect!', 'Thank you for joining our chat platform. Enjoy connecting with your friends!'),
(1, 'New Features Coming Soon', 'We are working on voice calls and file sharing. Stay tuned!');
