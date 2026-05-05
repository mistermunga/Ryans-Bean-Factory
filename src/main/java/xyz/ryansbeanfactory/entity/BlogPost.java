package xyz.ryansbeanfactory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table( name = "blog_posts" )
@Getter @Setter
public class BlogPost {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long blogID;

    @Enumerated(EnumType.STRING)
    @Column(name = "blog_type")
    private BlogType blogType;

    @Column(name = "blog_title")
    private String blogTitle;

    @Column(name = "blog_content")
    private String blogContent;

    @CreationTimestamp
    @Column(name = "blog_date")
    private LocalDateTime blogDate;

}
