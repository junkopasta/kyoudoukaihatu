package com.example.chat.repository;

import com.example.chat.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByRoomOrderByDateAsc(String room);

    @Query("SELECT COUNT(DISTINCT m.username) FROM Message m WHERE m.room = :room")
    int countDistinctUsernameByRoom(@Param("room") String room);

    @Query("SELECT COUNT(DISTINCT m.username) FROM Message m WHERE m.room = :room AND m.username = :username")
    int countDistinctUsernameByRoomAndUsername(@Param("room") String room, @Param("username") String username);
}