INSERT INTO public.activities_lifestyle (id, date, person_id, exercise_mins, caffeine_intake_mg, screen_time_before_bed_mins) VALUES (1, '2024-04-12', 1860, 86, 87, 116);
INSERT INTO public.activities_lifestyle (id, date, person_id, exercise_mins, caffeine_intake_mg, screen_time_before_bed_mins) VALUES (2, '2024-11-04', 1769, 32, 21, 88);

INSERT INTO public.demographics (id, date, person_id, age, gender) VALUES (1, '2024-04-12', 1860, 25, 'M');
INSERT INTO public.demographics (id, date, person_id, age, gender) VALUES  (2, '2024-11-04', 1769, 30, 'F');

INSERT INTO public.emotional_stress (id, date, person_id, mood_score, stress_level) VALUES (1, '2024-04-12', 1860, 3, 6);
INSERT INTO public.emotional_stress (id, date, person_id, mood_score, stress_level) VALUES (2, '2024-11-04', 1769, 3, 7);

INSERT INTO public.sleep_metrics (id, date, person_id, sleep_start_time, sleep_end_time, total_sleep_hours, sleep_quality) VALUES (1, '2024-04-12', 1860, 22.0, 6.0,  8.0, 4.5);
INSERT INTO public.sleep_metrics (id, date, person_id, sleep_start_time, sleep_end_time, total_sleep_hours, sleep_quality) VALUES (2, '2024-11-04', 1769, 23.5, 7.25, 7.75, 3.8);

INSERT INTO public.work_productivity (id, date, person_id, work_hours, productivity_score) VALUES (1, '2024-04-12', 1860, 8.0,  0.85);
INSERT INTO public.work_productivity (id, date, person_id, work_hours, productivity_score) VALUES (2, '2024-11-04', 1769, 7.5,  0.92);


