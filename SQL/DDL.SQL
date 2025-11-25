-- Drop views first
DROP FUNCTION IF EXISTS check_trainer_availability CASCADE;
DROP VIEW IF EXISTS session_enrollment_view CASCADE;
DROP VIEW IF EXISTS trainer_schedule_view CASCADE;
-- Drop tables with foreign key dependencies first
DROP TABLE IF EXISTS trainer_availability CASCADE;
DROP TABLE IF EXISTS session_members CASCADE;
DROP TABLE IF EXISTS session CASCADE;
DROP TABLE IF EXISTS health_metric CASCADE;
DROP TABLE IF EXISTS goal CASCADE;
DROP TABLE IF EXISTS trainer CASCADE;
DROP TABLE IF EXISTS administrator CASCADE;
DROP TABLE IF EXISTS member CASCADE;
DROP TABLE IF EXISTS room CASCADE;
DROP TABLE IF EXISTS time_slot CASCADE;

--First: Create tables with no dependencies
CREATE TABLE time_slot (
    slot_id SERIAL PRIMARY KEY,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    UNIQUE (start_time, end_time)
);

CREATE TABLE room (
    room_id SERIAL PRIMARY KEY,
    room_name VARCHAR(50) NOT NULL,
    capacity INT NOT NULL
);

CREATE TABLE member (
    member_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    join_date DATE DEFAULT CURRENT_DATE
);

CREATE TABLE administrator (
    admin_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE trainer (
    trainer_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

--Second: Create tables with Foreign Key dependencies--
CREATE TABLE trainer_availability (
    trainer_id INT NOT NULL,
    slot_id INT NOT NULL,
    PRIMARY KEY (trainer_id, slot_id),
    FOREIGN KEY (trainer_id) REFERENCES trainer(trainer_id)
        ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES time_slot(slot_id)
        ON DELETE CASCADE
);

CREATE TABLE goal (
    goal_id SERIAL PRIMARY KEY,
    member_id INT,
    goal_type VARCHAR(255) NOT NULL,
    target_value DECIMAL(10,2) NOT NULL,
    target_date DATE,
    is_achieved BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (member_id) REFERENCES member(member_id)
        ON DELETE CASCADE
);

CREATE TABLE health_metric (
    metric_id SERIAL PRIMARY KEY,
    member_id INT,
    height DECIMAL(10,2) NOT NULL,
    weight DECIMAL(10,2) NOT NULL,
    heart_rate DECIMAL(10,2) NOT NULL,
    body_fat_percentage DECIMAL(10,2) NOT NULL,
    recorded_date DATE DEFAULT CURRENT_DATE,
    FOREIGN KEY (member_id) REFERENCES member(member_id)
        ON DELETE CASCADE
);

CREATE TABLE session (
    session_id SERIAL PRIMARY KEY,
    session_name VARCHAR(100) NOT NULL,
    trainer_id INT,
    room_id INT,
    slot_id INT NOT NULL,
    session_date DATE NOT NULL,
    session_type VARCHAR(20) NOT NULL CHECK (session_type IN ('PT', 'Group', 'Maintenance')),
    FOREIGN KEY (trainer_id) REFERENCES trainer(trainer_id)
        ON DELETE SET NULL,
    FOREIGN KEY (room_id) REFERENCES room(room_id)
        ON DELETE SET NULL,
    FOREIGN KEY (slot_id) REFERENCES time_slot(slot_id)
        ON DELETE SET NULL,
    UNIQUE (trainer_id, slot_id, session_date),--No trainer double booking
    UNIQUE(room_id, slot_id, session_date)-- No room double booking
);

CREATE TABLE session_members (
    session_id INT,
    member_id INT,
    PRIMARY KEY (session_id, member_id),
    FOREIGN KEY (session_id) REFERENCES session(session_id)
        ON DELETE CASCADE,
    FOREIGN KEY (member_id) REFERENCES member(member_id)
        ON DELETE CASCADE
);

--VIEWS, TRIGGERS and INDEXES--

--INDEXES for better query performance on session table on non-primary key columns
CREATE INDEX idx_session_id ON session(session_id);
CREATE INDEX idx_session_date ON session(session_date);
CREATE INDEX idx_session_type ON session(session_type);
CREATE INDEX idx_session_name ON session(session_name);

--View: Member session view to see members enrolled in a session at which time, room, and with which trainer. Trainers can use this table to see their schedule
CREATE VIEW trainer_schedule_view AS
SELECT t.trainer_id, t.first_name, t.last_name, s.session_name, s.session_type, s.session_date, r.room_name, ts.start_time, ts.end_time
FROM trainer as t
JOIN session as s ON t.trainer_id = s.trainer_id
JOIN room as r ON s.room_id = r.room_id
JOIN time_slot as ts ON s.slot_id = ts.slot_id;

--View: Session enrollment view to see which members are enrolled in which sessions
CREATE VIEW session_enrollment_view AS
SELECT sm.session_id,sm.member_id,s.session_name,s.session_type,s.session_date,s.trainer_id,s.room_id,s.slot_id,m.first_name,m.last_name,m.email
FROM session_members as sm
JOIN session as s ON s.session_id = sm.session_id
JOIN member as m ON sm.member_id = m.member_id;

--Trigger function to check room capacity before enrolling session_member
CREATE OR REPLACE FUNCTION check_enrollments()
RETURNS TRIGGER AS $$
DECLARE
	enrollment_count INTEGER;
	room_capacity INTEGER;
	session_type VARCHAR(20);
BEGIN
    --Get type and capacity
    SELECT s.session_type, r.capacity
    INTO session_type, room_capacity
    FROM session as s
    LEFT JOIN room as r on s.room_id=r.room_id
    WHERE s.session_id = NEW.session_id;

    --Get enrollment count
    SELECT COUNT(*)
    INTO enrollment_count
    FROM session_members
    WHERE session_id = NEW.session_id;

    --Check PT and Group constraints
    IF session_type = 'PT' AND enrollment_count >= 1 THEN
        RAISE EXCEPTION 'PRIVATE TRAINING SESSION: Only one member per session';
    ELSIF session_type = 'Maintenance' THEN
        RAISE EXCEPTION 'MAINTENANCE: NO ENROLLMENTS ALLOWED.';
    ELSIF session_type = 'Group' AND enrollment_count >= room_capacity THEN
        RAISE EXCEPTION 'GROUP SESSION: Room capacity exceeded.';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER check_capacity_trigger
    BEFORE INSERT ON session_members
    FOR EACH ROW
    EXECUTE FUNCTION check_enrollments();


CREATE OR REPLACE FUNCTION check_trainer_availability(
    t_trainer_id INT,
    t_slot_id INT
) RETURNS BOOLEAN AS $$
BEGIN
    RETURN EXISTS (
        SELECT 1 FROM trainer_availability 
        WHERE trainer_id = t_trainer_id AND slot_id = t_slot_id
    );
END;
$$ LANGUAGE plpgsql;

-- Add check constraint to session table
ALTER TABLE session ADD CONSTRAINT chk_trainer_availability 
CHECK (
    trainer_id IS NULL OR  -- Allow NULL for maintenance sessions
    check_trainer_availability(trainer_id, slot_id) = true
);