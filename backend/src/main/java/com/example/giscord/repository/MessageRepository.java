package com.example.giscord.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.giscord.entity.Message;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long>{
    // How the hell does this work ??
    List<Message> findTop50ByChannelIdOrderByCreatedAtDesc(Long channelId);

    List<Message> findAllByChannelIdOrderByCreatedAtDesc(Long channelId);

    @Query("SELECT m FROM Message m JOIN FETCH m.sender LEFT JOIN FETCH m.attachments WHERE m.channelId = :channelId ORDER BY m.createdAt DESC")
    List<Message> findTop50ByChannelIdWithSenderOrderByCreatedAtDesc(@Param("channelId") Long channelId);
}
