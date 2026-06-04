package xyz.ryansbeanfactory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import xyz.ryansbeanfactory.entity.BlogPost;

import java.util.List;
import java.util.Optional;

public interface BlogRepository extends JpaRepository<BlogPost, Long> {

    List<BlogPost> findAllByPublished(boolean published);

    Optional<BlogPost> findByBlogSlug(String slug);
}
