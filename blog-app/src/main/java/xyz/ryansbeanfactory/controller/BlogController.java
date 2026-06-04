package xyz.ryansbeanfactory.controller;

import xyz.ryansbeanfactory.controller.weather.WeatherUpdater;
import xyz.ryansbeanfactory.entity.BlogPost;
import xyz.ryansbeanfactory.service.BlogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/blog")
public class BlogController {

    private final BlogService blogService;
    private final WeatherUpdater weatherUpdater;

    public BlogController(BlogService blogService,  WeatherUpdater weatherUpdater) {
        this.blogService = blogService;
        this.weatherUpdater = weatherUpdater;
    }

    @GetMapping
    public String blogList(Model model) {
        List<BlogPost> posts = blogService.getAllPublished();

        model.addAttribute("currentPage", "blog");
        weatherUpdater.addWeatherToModel(model);

        model.addAttribute("pageTitle", "BLOG — RYAN'S BEAN FACTORY");
        model.addAttribute("posts", posts);
        model.addAttribute("footerText", "© 2026 RYAN MUNGA — RYANSBEANFACTORY.XYZ");
        model.addAttribute("buildVersion", "BUILD 0.0.2-SNAPSHOT");

        return "blog/list";
    }

    @GetMapping("/{slug}")
    public String blogPost(@PathVariable String slug, Model model) {
        BlogPost post = blogService.getBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Post not found: " + slug));

        model.addAttribute("currentPage", "blog");

        String renderedContent = blogService.renderMarkdown(post.getBlogContent());

        weatherUpdater.addWeatherToModel(model);

        model.addAttribute("pageTitle", post.getBlogTitle() + " — RYAN'S BEAN FACTORY");
        model.addAttribute("post", post);
        model.addAttribute("renderedContent", renderedContent);
        model.addAttribute("footerText", "© 2026 RYAN MUNGA — RYANSBEANFACTORY.XYZ");
        model.addAttribute("buildVersion", "BUILD 0.0.2-SNAPSHOT");

        return "blog/post";
    }
}