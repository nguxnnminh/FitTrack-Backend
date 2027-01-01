-- Exercise metadata: MIT, hasaneyldrm/exercises-dataset at 7455efae41b330c265e7cd4b78dfa848e7ce5ebd.
-- Exercise data & images: RepDB (https://repdb.co), CC BY-NC 4.0.
INSERT INTO exercises (name, alias, muscle, secondary_muscles, equipment, difficulty, tracking, bodyweight, instructions, safety, animation_slug, source_id) VALUES
('dumbbell incline bench press', 'Đẩy tạ đơn ghế dốc', 'Ngực', 'Vai trước, tay sau', 'Tạ đơn và ghế', 'INTERMEDIATE', 'REPS', 0, 'Nằm trên ghế dốc, hạ tạ hai bên ngực rồi đẩy lên có kiểm soát.', 'Giữ bàn chân vững và cổ tay thẳng.', 'incline-db-press', '0314'),
('pull-up', 'Kéo xà đơn', 'Lưng/xô', 'Tay trước', 'Xà đơn', 'INTERMEDIATE', 'REPS', 1, 'Nắm xà, kéo người lên bằng lưng rồi hạ từ từ.', 'Tránh đu người hoặc giật cổ.', 'pull-up', '0652'),
('dumbbell side lying one hand raise', 'Nâng tạ ngang nằm nghiêng', 'Vai', 'Cầu vai', 'Tạ đơn', 'INTERMEDIATE', 'REPS', 0, 'Nằm nghiêng, nâng tạ bằng tay phía trên rồi hạ từ từ. Đổi bên.', 'Chọn tạ nhẹ, tránh xoay thân.', 'side-lying-lateral-raise', '0408'),
('dumbbell biceps curl', 'Cuốn tạ đơn', 'Tay trước', 'Cẳng tay', 'Tạ đơn', 'BEGINNER', 'REPS', 0, 'Giữ khuỷu sát thân, cuốn tạ lên rồi hạ chậm.', 'Tránh lấy đà bằng lưng.', 'bicep-curl', '0294'),
('cable one arm tricep pushdown', 'Duỗi tay sau với cáp một tay', 'Tay sau', 'Cẳng tay', 'Máy cáp', 'BEGINNER', 'REPS', 0, 'Giữ khuỷu sát người, đẩy tay cầm xuống rồi đưa về có kiểm soát.', 'Giữ vai và khuỷu ổn định.', 'single-arm-tricep-pushdown', '1723'),
('wheel rollerout', 'Lăn bánh xe tập bụng', 'Bụng', 'Vai, lưng/xô', 'Bánh xe tập bụng', 'INTERMEDIATE', 'REPS', 0, 'Quỳ gối, lăn bánh xe ra trước trong tầm kiểm soát rồi kéo về.', 'Dừng trước khi lưng dưới võng.', 'ab-wheel-rollout', '0857'),
('barbell front squat', 'Squat tạ đòn trước', 'Đùi trước', 'Mông, bụng', 'Tạ đòn', 'ADVANCED', 'REPS', 0, 'Đặt tạ trước vai, hạ hông rồi đứng lên với khuỷu hướng về trước.', 'Dùng giá đỡ và mức tạ phù hợp.', 'front-squat', '0042'),
('low glute bridge on floor', 'Nâng hông trên sàn', 'Mông', 'Đùi sau', 'Không dụng cụ', 'BEGINNER', 'REPS', 1, 'Nằm ngửa, co gối, nâng hông rồi hạ chậm.', 'Tránh ưỡn lưng ở điểm cao nhất.', 'glute-bridge', '3013'),
('cable pulldown', 'Kéo cáp xuống', 'Lưng/xô', 'Tay trước', 'Máy cáp', 'BEGINNER', 'REPS', 0, 'Kéo thanh về phía ngực rồi đưa lên có kiểm soát.', 'Tránh kéo thanh ra sau cổ.', NULL, '0198'),
('dumbbell bench press', 'Đẩy tạ đơn ghế phẳng', 'Ngực', 'Tay sau, vai trước', 'Tạ đơn và ghế', 'BEGINNER', 'REPS', 0, 'Nằm trên ghế phẳng, hạ tạ hai bên ngực rồi đẩy lên.', 'Giữ bàn chân vững trên sàn.', NULL, '0289'),
('dumbbell deadlift', 'Deadlift tạ đơn', 'Đùi sau', 'Mông, lưng', 'Tạ đơn', 'INTERMEDIATE', 'REPS', 0, 'Đẩy hông ra sau, hạ tạ sát chân rồi đứng thẳng.', 'Giữ lưng trung tính.', NULL, '0300'),
('mountain climber', 'Leo núi tại chỗ', 'Bụng', 'Vai, đùi trước', 'Không dụng cụ', 'BEGINNER', 'TIME', 1, 'Chống tay, luân phiên kéo gối về ngực theo nhịp đều.', 'Giữ hông ổn định.', NULL, '0630'),
('push-up', 'Chống đẩy', 'Ngực', 'Tay sau, vai', 'Không dụng cụ', 'BEGINNER', 'REPS', 1, 'Giữ thân thẳng, hạ ngực rồi đẩy lên bằng hai tay.', 'Giữ cổ thẳng theo thân.', NULL, '0662'),
('stationary bike walk', 'Đạp xe tại chỗ', 'Đùi trước', 'Mông, bắp chân', 'Xe đạp tập', 'BEGINNER', 'TIME', 0, 'Chỉnh yên vừa tầm và đạp với nhịp đều.', 'Tăng mức kháng lực dần.', NULL, '0798'),
('dumbbell lateral raise', 'Nâng tạ ngang đứng', 'Vai', 'Cầu vai', 'Tạ đơn', 'BEGINNER', 'REPS', 0, 'Đứng vững, nâng hai tạ sang ngang đến tầm vai rồi hạ chậm.', 'Tránh nhún vai để lấy đà.', NULL, '0334'),
('3/4 sit-up', 'Gập bụng ba phần tư', 'Bụng', 'Gấp hông', 'Không dụng cụ', 'BEGINNER', 'REPS', 1, 'Nằm ngửa co gối, cuộn thân lên rồi hạ chậm.', 'Không kéo đầu bằng tay.', NULL, '0001');
