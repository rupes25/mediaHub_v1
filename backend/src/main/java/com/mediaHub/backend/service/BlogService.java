package com.mediaHub.backend.service;

import com.mediaHub.backend.dto.BlogCreateReq;
import com.mediaHub.backend.dto.BlogCreateRes;
import com.mediaHub.backend.dto.RegisterRes;
import com.mediaHub.backend.model.Blog;
import com.mediaHub.backend.model.User;
import com.mediaHub.backend.repository.BlogRepository;
import com.mediaHub.backend.repository.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;
    private final UserRepository userRepository;

    public String createBlog(BlogCreateReq req, UUID userId, HttpServletResponse response){

        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        Blog blog  = new Blog();
        blog.setTitle(req.getTitle());
        blog.setDescription(req.getDescription());
        blog.setContent(req.getContent());
        blog.setCategory(req.getCategory());
        blog.setAuthor(req.getAuthor());
        blog.setImages(req.getImages());

        // Attach user to blog
        blog.setUser(user);

        Blog savedBlog = blogRepository.save(blog);
        return "Blog created successfully";
    }

//    view all blog
    public


//    view blog by id

//    delete blog by id

//    update blog by id

}
