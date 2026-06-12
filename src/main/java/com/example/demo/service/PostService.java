package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    // Convert Post
    private PostResponseDTO toResponseDTO(Post post) {
        return new PostResponseDTO(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getUser().getName(),
                post.getUser().getEmail()
        );
    }

    // GET all posts
    public Page<PostResponseDTO> getAllPosts(int  page, int size, String sortBy) {
        log.info("Fetching Posts - page. {} size. {}, sortBy. {}", page, size, sortBy);

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        return postRepository.findAll(pageable)
                .map(this::toResponseDTO);
    }

    //GET posts by userID
    public Page<PostResponseDTO> getPostsByUserId(Long userId, int page,  int size) {
        log.info("Getting posts by user id {}", userId);

        Pageable  pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return postRepository.findByUserId(userId, pageable).map(this::toResponseDTO);
    }

    //GET single post
    public PostResponseDTO getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found:" + id));
        return toResponseDTO(post);
    }

    //POST - create post for a user
    public PostResponseDTO createPost(Long userId, PostRequestDTO dto) {
        log.info("Creating post for user id: {}", userId);

        User user = userRepository.findById(userId).orElseThrow(()->
                new UserNotFoundException(userId));

        Post post = new Post();
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setUser(user);

        return toResponseDTO(postRepository.save(post));
    }

    //DELETE post
    public void deletePost(Long id) {
        log.warn("Deleting post with id {}", id);
        postRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Post not found" + id));
        postRepository.deleteById(id);
    }
}
