SELECT id, title, priority, completed FROM Task ORDER BY id DESC;
SELECT completed, COUNT(*) FROM Task GROUP BY completed;
SELECT remoteId, COUNT(*) FROM Task WHERE remoteId IS NOT NULL GROUP BY remoteId HAVING COUNT(*) > 1;
SELECT id FROM Task WHERE LENGTH(TRIM(title)) NOT BETWEEN 1 AND 100 OR LENGTH(description) > 500;
