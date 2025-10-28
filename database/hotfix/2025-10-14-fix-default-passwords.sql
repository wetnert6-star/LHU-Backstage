-- 修復既有資料庫中預設帳號的 BCrypt 密碼雜湊
-- admin / admin123
UPDATE users SET password = N'$2a$10$f7GRivXgoC70DkYdZhlt5eLUKwfQw.MFiW6iNXmk3iRIEiwL26mx.' WHERE student_id = N'admin';
-- user / user123
UPDATE users SET password = N'$2a$10$0OSmaZlPwYDOQNNDTTf3WuWZdD9UoCq9PMWDGr/X05AZgFZgPHhYG' WHERE student_id = N'user';
-- student / student123
UPDATE users SET password = N'$2a$10$Lp7Opft6/JuN5z.NL1exXO9fHxktgrtehg1dS7/sAwxKkSB1D3puW' WHERE student_id = N'student';
PRINT N'✓ 已更新 admin/user/student 的預設密碼雜湊';
