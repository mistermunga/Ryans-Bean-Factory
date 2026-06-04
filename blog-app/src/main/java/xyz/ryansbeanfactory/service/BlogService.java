package xyz.ryansbeanfactory.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xyz.ryansbeanfactory.repository.BlogRepository;
import xyz.ryansbeanfactory.entity.BlogPost;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.List;
import java.util.Optional;

@Service
public class BlogService {

    private final BlogRepository blogRepository;
    private final Parser parser = Parser.builder().build();
    private final HtmlRenderer htmlRenderer = HtmlRenderer.builder().build();

    public BlogService(BlogRepository blogRepository) {
        this.blogRepository = blogRepository;
    }

    @Transactional(readOnly = true)
    public List<BlogPost> getAllPublished() {
        return blogRepository.findAllByPublished(true);
    }

    @Transactional(readOnly = true)
    public Optional<BlogPost> getBySlug(String slug) {
        return blogRepository.findByBlogSlug(slug);
    }

    public String renderMarkdown(String markdown) {
        Node document = parser.parse(markdown);
        return htmlRenderer.render(document);
    }
}
