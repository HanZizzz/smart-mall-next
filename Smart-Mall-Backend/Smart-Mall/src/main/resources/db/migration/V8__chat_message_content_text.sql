-- chat_message.content 扩展为 TEXT，支持 AI 长回复
ALTER TABLE chat_message
    MODIFY COLUMN content TEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL;
