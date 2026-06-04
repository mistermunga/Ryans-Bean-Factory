package xyz.ryansbeanfactory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "blog_posts")
@Getter @Setter
public class BlogPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "INTEGER")
    private Integer blogID;

    @Enumerated(EnumType.STRING)
    @Column(name = "blog_type", nullable = false)
    private BlogType blogType;

    @Column(name = "blog_title", nullable = false)
    private String blogTitle;

    @Column(name = "blog_slug", unique = true, nullable = false)
    private String blogSlug;

    @Column(name = "blog_summary", length = 500)
    private String blogSummary;

    @Column(name = "blog_content", nullable = false, columnDefinition = "TEXT")
    private String blogContent;

    @CreationTimestamp
    @Column(name = "blog_date", updatable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime blogDate;

    @Column(name = "published", nullable = false, columnDefinition = "BOOLEAN")
    private boolean published = false;

}