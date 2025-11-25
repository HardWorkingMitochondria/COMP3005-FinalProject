-- First: Insert tables with no dependencies
INSERT INTO time_slot (start_time, end_time) VALUES
('08:00', '09:00'),
('09:00', '10:00'),
('10:00', '11:00'),
('11:00', '12:00'),
('12:00', '13:00'),
('13:00', '14:00'),
('14:00', '15:00'),
('15:00', '16:00'),
('16:00', '17:00'),
('17:00', '18:00'),
('18:00', '19:00'),
('19:00', '20:00');

INSERT INTO room (room_name, capacity) VALUES
('Yoga Room', 20),
('Weight Room', 15),
('Cardio Room', 25),
('Spin Room', 30),
('Pool Room', 10),
('Martial Arts Room', 3),
('Pilates Room', 25);

INSERT INTO member (first_name, last_name, email, password, join_date) VALUES
('John', 'Smith', 'john.smith@email.com', 'password123', '2025-01-15'),
('Sarah', 'Smith', 'sarah.smith@email.com', 'password123', '2025-02-20'),
('Mike', 'Brown', 'mike.brown@email.com', 'password123', '2025-03-10'),
('Emily', 'Davids', 'emily.davids@email.com', 'password123', '2025-01-25'),
('David', 'Wilson', 'david.wilson@email.com', 'password123', '2025-04-05'),
('Jennifer', 'Stens', 'jennifer.stens@email.com', 'password123', '2025-02-28'),
('Swift', 'Taylor', 'swift.taylor@email.com', 'password123', '2025-03-15'),
('Mona', 'Lisa', 'mona.lisa@email.com', 'password123', '2025-01-10'),
('James', 'Jameson', 'james.jameson@email.com', 'password123', '2025-04-12'),
('Mariana', 'Trench', 'mariana.trench@email.com', 'password123', '2025-03-22'),
('Daniel', 'Triskonof', 'daniel.triskonof@email.com', 'password123', '2025-02-14'),
('Karen', 'Harris', 'karen.harris@email.com', 'password123', '2025-04-01'),
('Christopher', 'Columbia', 'christopher.columbia@email.com', 'password123', '2025-01-30'),
('Hugh', 'Thompson', 'hugh.thompson@email.com', 'password123', '2025-03-05'),
('Martin', 'Garcia', 'martin.garcia@email.com', 'password123', '2025-02-08');

-- Second: Insert into tables that depend on previously inserted tables
-- UPDATED: Remove slot_id from trainer inserts
INSERT INTO trainer (first_name, last_name, email, password) VALUES
('Alex', 'Rodriguez', 'alex.rodriguez@gym.com', 'trainerpass'),
('Jessica', 'Lee', 'jessica.lee@gym.com', 'trainerpass'),
('Marcus', 'Chen', 'marcus.chen@gym.com', 'trainerpass'),
('Olivia', 'Rodrigo', 'olivia.rodrigo@gym.com', 'trainerpass'),
('Kevin', 'Chen', 'kevin.chen@gym.com', 'trainerpass'),
('Sophia', 'Martinez', 'sophia.martinez@gym.com', 'trainerpass');

-- NEW: Insert trainer availability (multiple slots per trainer)
INSERT INTO trainer_availability (trainer_id, slot_id) VALUES
-- Alex Rodriguez
(1, 1), (1, 2), (1, 3), (1, 7), (1, 8), (1, 9),
-- Jessica Lee
(2, 4), (2, 5), (2, 6), (2, 10), (2, 11),
-- Marcus Chen
(3, 1), (3, 2), (3, 10), (3, 11), (3, 12),
-- Olivia Rodrigo
(4, 3), (4, 4), (4, 5), (4, 6), (4, 7), (4, 8),
-- Kevin Chen
(5, 1), (5, 2), (5, 3), (5, 4),
-- Sophia Martinez
(6, 7), (6, 8), (6, 9), (6, 10), (6, 11), (6, 12);

INSERT INTO administrator (first_name, last_name, email, password) VALUES
('Admin', 'One', 'admin1@gym.com', 'adminpass'),
('Admin', 'Two', 'admin2@gym.com', 'adminpass'),
('Admin', 'Three', 'admin3@gym.com', 'adminpass');

-- Third: Insert into tables that depend on member table
INSERT INTO health_metric (member_id, height, weight, heart_rate, body_fat_percentage, recorded_date) VALUES
(1, 179.07, 185.5, 68.0, 22.3, '2025-04-01'),    
(2, 165.61, 135.2, 72.0, 25.1, '2025-04-01'),    
(3, 183.13, 200.0, 65.0, 18.5, '2025-04-01'),    
(4, 172.21, 155.8, 72.0, 21.8, '2025-04-01'),    
(5, 176.02, 180.3, 70.0, 20.1, '2025-04-01'),    
(6, 163.83, 142.6, 75.0, 26.3, '2025-04-01'),    
(7, 180.85, 195.7, 67.0, 19.2, '2025-04-01'),    
(8, 162.31, 128.9, 74.0, 27.5, '2025-04-01'),    
(9, 174.50, 175.4, 69.0, 23.4, '2025-04-01'),    
(10, 167.89, 148.2, 71.0, 24.7, '2025-04-01'),   
(11, 179.83, 182.6, 66.0, 20.8, '2025-04-01'),   
(12, 166.37, 138.9, 73.0, 26.9, '2025-04-01'),   
(13, 177.55, 178.3, 68.0, 21.5, '2025-04-01'),   
(14, 170.69, 152.7, 70.0, 25.3, '2025-04-01'),   
(15, 181.61, 188.1, 64.0, 19.8, '2025-04-01');   

-- Goals related to health metrics (excluding height)
INSERT INTO goal (member_id, goal_type, target_value, target_date, is_achieved) VALUES
-- Weight loss goals
(1, 'Weight Loss', 175.5, '2025-06-01', FALSE),
(4, 'Weight Loss', 145.8, '2025-08-01', FALSE),
(6, 'Weight Loss', 132.6, '2025-07-01', FALSE),
(8, 'Weight Loss', 120.9, '2025-09-01', FALSE),
(12, 'Weight Loss', 128.9, '2025-08-15', FALSE),

-- Weight gain/muscle building goals
(3, 'Weight Gain', 210.0, '2025-07-01', FALSE),
(5, 'Weight Gain', 190.3, '2025-10-01', FALSE),
(7, 'Weight Gain', 205.7, '2025-08-01', FALSE),
(11, 'Weight Gain', 192.6, '2025-09-15', FALSE),
(15, 'Weight Gain', 198.1, '2025-11-01', FALSE),

-- Body fat percentage goals
(1, 'Body Fat Reduction', 18.3, '2025-07-01', FALSE),
(2, 'Body Fat Reduction', 21.1, '2025-08-01', FALSE),
(6, 'Body Fat Reduction', 22.3, '2025-09-01', FALSE),
(8, 'Body Fat Reduction', 23.5, '2025-10-01', FALSE),
(12, 'Body Fat Reduction', 22.9, '2025-08-01', FALSE),

-- Heart rate improvement goals
(2, 'Resting Heart Rate', 68.0, '2025-06-01', FALSE),
(4, 'Resting Heart Rate', 68.0, '2025-07-01', FALSE),
(6, 'Resting Heart Rate', 70.0, '2025-08-01', FALSE),
(8, 'Resting Heart Rate', 69.0, '2025-09-01', FALSE),
(12, 'Resting Heart Rate', 68.0, '2025-07-15', FALSE),

-- Achieved goals
(2, 'Weight Loss', 135.2, '2025-04-01', TRUE),
(9, 'Body Fat Reduction', 23.4, '2025-04-15', TRUE),
(13, 'Resting Heart Rate', 68.0, '2025-04-30', TRUE);

-- Fourth: Insert into session table (depends on trainer, room, and time_slot tables)
INSERT INTO session (session_name, session_type, trainer_id, room_id, slot_id, session_date) VALUES
('Yoga', 'Group', 1, 1, 1, '2025-04-10'),           
('Resistance Training', 'PT', 2, 2, 4, '2025-04-11'), 
('Marathon Training', 'Group', 3, 3, 2, '2025-04-12'), 
('Spin Class', 'Group', 4, 4, 5, '2025-04-13'),      
('Swimming Lesson - Freestyle', 'PT', 5, 5, 3, '2025-04-14'),
('Martial Arts', 'Group', 6, 6, 8, '2025-04-15'),    
('Pilates Routine', 'PT', 1, 7, 7, '2025-04-16'),     
('Yoga', 'Group', 2, 1, 6, '2025-04-17'),             
('Training Routine', 'PT', 3, 2, 10, '2025-04-18'),  
('Group Cardio', 'Group', 4, 3, 4, '2025-04-19'),     
('Advanced Spin', 'Group', 5, 4, 2, '2025-04-20'),    
('Aqua Fit', 'Group', 6, 5, 9, '2025-04-21'),         
('Kickboxing', 'PT', 1, 6, 3, '2025-04-22'),          
('Group Pilates', 'Group', 2, 7, 5, '2025-04-23'),   
('Diet Management', 'PT', 3, 1, 1, '2025-04-24'),    
('MMA Basics', 'Group', 6, 6, 11, '2026-01-12');     

-- Insert a maintenance session with no members and no trainers
INSERT INTO session (session_name, session_type, trainer_id, room_id, slot_id, session_date) VALUES
('Maintenance', 'Maintenance', NULL, 7, 6, '2025-05-01');

-- Insert 1 member into each session
INSERT INTO session_members (session_id, member_id) VALUES
(1, 1),  -- Group session - Yoga
(2, 2),  -- PT session - Resistance Training
(3, 3),  -- Group session - Marathon Training
(4, 4),  -- Group session - Spin Class
(5, 5),  -- PT session - Swimming Lesson - Freestyle
(6, 6),  -- Group session - Martial Arts
(7, 7),  -- PT session - Pilates Routine
(8, 8),  -- Group session - Yoga
(9, 9),  -- PT session - Training Routine
(10, 10), -- Group session - Group Cardio
(11, 11), -- Group session - Advanced Spin
(12, 12), -- Group session - Aqua Fit
(13, 13), -- PT session - Kickboxing
(14, 14), -- Group session - Group Pilates
(15, 15), -- PT session - Diet Management
(16, 1);  -- Group session - MMA Basics

-- Insert additional members into group sessions (respecting room capacities)
INSERT INTO session_members (session_id, member_id) VALUES
(1, 2),
(1, 3),
(3, 4),  
(4, 5), 
(6, 7), 
(8, 9),
(10, 11),  
(11, 12),  
(14, 15),  
(16, 2),  
(16, 3);

-- TEST trigger for PT session capacity enforcement: uncomment lines to test or copy statement
-- INSERT INTO session_members (session_id, member_id) VALUES (2, 3);  -- Should fail: PT session already has member
-- INSERT INTO session_members (session_id, member_id) VALUES (5, 6);  -- Should fail: PT session already has member
-- INSERT INTO session_members (session_id, member_id) VALUES (13, 14); -- Should fail: PT session already has member

-- TEST trigger for Group session capacity enforcement: uncomment to test
-- INSERT INTO session_members (session_id, member_id) VALUES 
-- (6, 8), (6, 9), (6, 10), (6, 11), (6, 12), (6, 13), (6, 14), (6, 15); -- Should fail when exceeding Martial Arts room capacity of 3