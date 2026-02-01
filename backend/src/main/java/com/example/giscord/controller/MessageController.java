package com.example.giscord.controller;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import com.example.giscord.entity.Attachment;
import com.example.giscord.redis.RedisMessage;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.giscord.dto.MessageDto;
import com.example.giscord.entity.Message;
import com.example.giscord.repository.MessageRepository;
import com.example.giscord.repository.UserRepository;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageRepository messageRepository;
    private final RedisTemplate<String, RedisMessage> redisMessageTemplate;
    private final UserRepository userRepository;

    public MessageController(
            MessageRepository messageRepository,
            RedisTemplate<String, RedisMessage> redisMessageTemplate,
            UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.redisMessageTemplate = redisMessageTemplate;
        this.userRepository = userRepository;
    }

    @GetMapping("/{channelId}")
    @Transactional(readOnly = true)
    public List<MessageDto> getMessages(@PathVariable Long channelId) {
        // Get persisted messages from database
        List<Message> dbMessages = messageRepository.findTop50ByChannelIdWithSenderOrderByCreatedAtDesc(channelId);

        // Get recent messages from Redis
        List<RedisMessage> redisMessages = redisMessageTemplate.opsForList().range("channel:" + channelId, 0, -1);
        if (redisMessages == null) {
            redisMessages = List.of();
        }

        // Convert database messages to DTOs
        List<MessageDto> dbMessageDtos = dbMessages.stream().map(m -> new MessageDto(
                m.getId(),
                m.getChannelId(),
                m.getSenderUserId(),
                m.getSender().getUserName(),
                m.getContent(),
                m.getCreatedAt(),
                m.getAttachments() != null
                        ? m.getAttachments().stream().map(Attachment::getId).toList()
                        : null
        )).toList();

        // Convert Redis messages to DTOs
        List<MessageDto> redisMessageDtos = redisMessages.stream()
                .filter(rm -> rm.userId() != null)
                .map(rm -> {
                    var user = userRepository.findById(rm.userId()).orElse(null);
                    return new MessageDto(
                            null, // No ID for Redis messages
                            rm.channelId(),
                            rm.userId(),
                            user != null ? user.getUserName() : "Unknown",
                            rm.content(),
                            rm.createdAt(),
                            rm.attachmentIds()
                    );
                }).toList();

        // Combine and sort by createdAt descending, then take top 50
        return Stream.concat(dbMessageDtos.stream(), redisMessageDtos.stream())
                .sorted((a, b) -> b.createdAt().compareTo(a.createdAt()))
                .limit(50)
                .toList();
    }

    @DeleteMapping("/cleanup")
    @Transactional
    public String cleanupJoinMessages() {
        List<Message> joinMessages = messageRepository.findAll().stream()
                .filter(m -> m.getContent().contains("joined the channel"))
                .toList();
        messageRepository.deleteAll(joinMessages);
        return "Deleted " + joinMessages.size() + " join messages";
    }
    
}
