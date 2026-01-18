USE jconnect_db;

-- 1. INSERT USERS (Testing mandatory registration fields)
INSERT INTO users (phone_number, first_name, last_name, email, password_hash, gender, country, date_of_birth, bio, status)
VALUES
    ('01011111111', 'Ahmed', 'Ali', 'ahmed@iti.gov.eg', 'hashed_pass_1', 'MALE', 'Egypt', '1995-05-10', 'Java Developer at JETS', 'AVAILABLE'),
    ('01022222222', 'Sara', 'Zaki', 'sara@iti.gov.eg', 'hashed_pass_2', 'FEMALE', 'Egypt', '1998-08-15', 'Exploring JavaFX and CSS', 'BUSY'),
    ('01033333333', 'John', 'Doe', 'john.doe@gmail.com', 'hashed_pass_3', 'MALE', 'USA', '1992-12-01', 'Available for technical discussions', 'AWAY'),
    ('01044444444', 'Mona', 'Salem', 'mona@yahoo.com', 'hashed_pass_4', 'FEMALE', 'Egypt', '2000-01-20', 'JConnect user!', 'OFFLINE');

-- 2. INSERT CONTACT CHATS (Direct 1-on-1 chats)
INSERT INTO contact_chats (first_user_id, second_user_id)
VALUES
    (1, 2), -- Ahmed & Sara
    (1, 3); -- Ahmed & John

-- 3. INSERT ATTACHMENTS (For testing file transfer bonus)
INSERT INTO attachments (owner_id, file_path, mime_type, size_bytes)
VALUES
    (1, '/uploads/project_specs.pdf', 'application/pdf', 1048576),
    (2, '/uploads/profile_pic.png', 'image/png', 524288);

-- 4. INSERT CONTACT MESSAGES (Testing seen/unseen logic)
INSERT INTO contact_messages (contact_chat_id, sender_id, content, attachment_id, is_seen)
VALUES
    (1, 1, 'Hello Sara, did you finish the DAO?', NULL, TRUE),
    (1, 2, 'Almost done! Check this file.', 2, FALSE);

-- 5. INSERT GROUP CHATS
INSERT INTO group_chats (name, description, created_by)
VALUES
    ('Java JETS Team', 'Group for project collaboration', 1),
    ('General Chat', 'Off-topic discussions', 2);

-- 6. INSERT GROUP PARTICIPANTS (Testing ENUM roles)
INSERT INTO group_participants (group_id, user_id, role)
VALUES
    (1, 1, 'OWNER'),
    (1, 2, 'ADMIN'),
    (1, 3, 'MEMBER'),
    (2, 2, 'OWNER'),
    (2, 4, 'MEMBER');

-- 7. INSERT GROUP MESSAGES
INSERT INTO group_messages (group_id, sender_id, content)
VALUES
    (1, 1, 'Welcome everyone to the official Java Group!'),
    (1, 2, 'Thanks Ahmed!');

-- 8. INSERT INVITATIONS (Testing accept/reject flow)
INSERT INTO contact_invitations (inviter_id, invitee_id, status)
VALUES
    (1, 4, 'PENDING'),  -- Ahmed invited Mona
    (3, 2, 'ACCEPTED'); -- John invited Sara

-- 9. INSERT ADMINS & ANNOUNCEMENTS (For Server Statistics/Admin Panel)
INSERT INTO admins (phone_number, first_name, email, password_hash, gender, role)
VALUES ('00000000000', 'Super', 'admin@jconnect.com', 'admin_root', 'MALE', 'SUPER_ADMIN');

INSERT INTO announcements (admin_id, title, content)
VALUES (1, 'Maintenance', 'The server will undergo maintenance at 2:00 AM.');