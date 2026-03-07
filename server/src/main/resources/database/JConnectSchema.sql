drop database jconnect_db;
CREATE DATABASE jconnect_db;
USE jconnect_db;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone_number VARCHAR(32) UNIQUE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(255) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    picture TEXT,
    gender ENUM('MALE', 'FEMALE') NOT NULL,
    country VARCHAR(100),
    date_of_birth DATE,
    bio TEXT,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_users_phone (phone_number)
) ENGINE=InnoDB;

CREATE TABLE contact_chats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_user_id BIGINT NOT NULL,
    second_user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_pc_first_user FOREIGN KEY (first_user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_pc_second_user FOREIGN KEY (second_user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uq_contact_chats (first_user_id, second_user_id)
) ENGINE=InnoDB;

CREATE TABLE contacts (
    owner_id BIGINT NOT NULL,
    contact_id BIGINT NOT NULL,
    category VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (owner_id, contact_id),

    CONSTRAINT fk_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_contact FOREIGN KEY (contact_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_contacts_owner_id
ON contacts (owner_id);



CREATE TABLE attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT,
    file_path TEXT NOT NULL,
    mime_type VARCHAR(128),
    size_bytes BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	
    CONSTRAINT fk_attachments_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;



CREATE TABLE contact_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contact_chat_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT,
    attachment_id BIGINT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	is_seen BOOLEAN DEFAULT FALSE,
    seen_at TIMESTAMP DEFAULT NULL,
    
    CONSTRAINT fk_cm_chat FOREIGN KEY (contact_chat_id) REFERENCES contact_chats(id) ON DELETE CASCADE,
    CONSTRAINT fk_cm_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_cm_attachment FOREIGN KEY (attachment_id) REFERENCES attachments(id) ON DELETE SET NULL,

    INDEX idx_cm_chat_time (contact_chat_id, sent_at)
) ENGINE=InnoDB;



CREATE TABLE group_chats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_group_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE group_participants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role ENUM('OWNER', 'ADMIN', 'MEMBER') DEFAULT 'MEMBER',
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_gp_group FOREIGN KEY (group_id) REFERENCES group_chats(id) ON DELETE CASCADE,
    CONSTRAINT fk_gp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uq_group_user (group_id, user_id)
) ENGINE=InnoDB;

CREATE TABLE group_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_id BIGINT NOT NULL,
    sender_id BIGINT,
    content TEXT,
    resource_id BIGINT, -- don't support multimedia messages
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_gm_group FOREIGN KEY (group_id) REFERENCES group_chats(id) ON DELETE CASCADE,
    CONSTRAINT fk_gm_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_gm_resource FOREIGN KEY (resource_id) REFERENCES attachments(id) ON DELETE SET NULL,

    INDEX idx_gm_group_time (group_id, sent_at)
) ENGINE=InnoDB;

CREATE TABLE seen_group_messages (
    message_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    seen_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (message_id, user_id),
    CONSTRAINT fk_gms_msg FOREIGN KEY (message_id) REFERENCES group_messages(id) ON DELETE CASCADE,
    CONSTRAINT fk_gms_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE invitations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,          -- The user who sent the invitation
    phone_number VARCHAR(20) NOT NULL,  -- The recipient's phone number
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, ACCEPTED, REJECTED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
ALTER TABLE invitations ADD UNIQUE (sender_id, phone_number);



CREATE TABLE group_invitations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inviter_id BIGINT NOT NULL,
    invitee_id BIGINT NOT NULL,
    target_group_id BIGINT,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP NULL,

    CONSTRAINT fk_group_inviter FOREIGN KEY (inviter_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_group_invitee FOREIGN KEY (invitee_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_invite_group FOREIGN KEY (target_group_id) REFERENCES group_chats(id) ON DELETE SET NULL
) ENGINE=InnoDB;



CREATE TABLE admins (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
	phone_number VARCHAR(32),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    email VARCHAR(255) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    picture TEXT,
    gender ENUM('MALE', 'FEMALE') NOT NULL,
    country VARCHAR(100),
    date_of_birth DATE,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    role VARCHAR(64)
) ENGINE=InnoDB;


CREATE TABLE announcements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT,
    title VARCHAR(255),
    content TEXT NOT NULL,
    send_at TIMESTAMP NULL,

    CONSTRAINT fk_announcement_admin FOREIGN KEY (admin_id) REFERENCES admins(id) ON DELETE SET NULL
) ENGINE=InnoDB;

ALTER TABLE attachments ADD name VARCHAR(300) NOT NULL DEFAULT 'FILE';
