-- Run once in pgAdmin Query Tool when upgrading an existing demo database.
-- Removes only generated demo listings whose application URLs use example.com.
DELETE FROM saved_internships
WHERE internship_id IN (SELECT id FROM internship WHERE application_url LIKE '%example.com%');
DELETE FROM student_applications
WHERE internship_id IN (SELECT id FROM internship WHERE application_url LIKE '%example.com%');
DELETE FROM internship
WHERE application_url LIKE '%example.com%';
