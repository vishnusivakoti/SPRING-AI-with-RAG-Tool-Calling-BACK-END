CREATE TABLE IF NOT EXISTS `spring_ai_chat_memory` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `conversation_id` VARCHAR(36) NOT NULL,
  `content` TEXT NOT NULL,
  `type` VARCHAR(20) NOT NULL
    CHECK (`type` IN ('USER','ASSISTANT','SYSTEM','TOOL')),
  `timestamp` TIMESTAMP NOT NULL
);

--CREATE INDEX `idx_chat_memory_conv_ts`
--  ON `spring_ai_chat_memory` (`conversation_id`, `timestamp`);