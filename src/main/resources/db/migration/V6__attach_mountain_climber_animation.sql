-- Exercise data & images: RepDB (https://repdb.co), CC BY-NC 4.0.
UPDATE exercises
SET animation_slug = 'mountain-climbers'
WHERE source_id = '0630'
    AND BINARY name = 'mountain climber'
    AND animation_slug IS NULL;
