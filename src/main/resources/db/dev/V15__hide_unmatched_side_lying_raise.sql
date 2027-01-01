-- Retire the legacy demo item while preserving historical references.
UPDATE exercises
SET active = FALSE
WHERE source_id = '0408' AND animation_slug = 'side-lying-lateral-raise';