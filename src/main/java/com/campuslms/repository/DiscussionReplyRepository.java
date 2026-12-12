package com.campuslms.repository;

import com.campuslms.model.DiscussionReply;
import com.campuslms.model.DiscussionThread;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscussionReplyRepository extends JpaRepository<DiscussionReply, Long> {

    List<DiscussionReply> findByThreadOrderByCreatedAtAsc(DiscussionThread thread);

    long countByThread(DiscussionThread thread);
}
