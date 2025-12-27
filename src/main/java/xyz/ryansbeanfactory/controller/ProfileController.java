package xyz.ryansbeanfactory.controller;

import xyz.ryansbeanfactory.dto.TechnicalSpec;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class ProfileController {

    @GetMapping("/")
    public String profile(Model model) {
        // Simple String attributes
        model.addAttribute("pageTitle", "RYAN MUNGA - SOFTWARE ENGINEER");
        model.addAttribute("headerLeft", "Ryan's Bean Factory");
        model.addAttribute("headerRight", "SPRING BOOT ENGINEER • NAIROBI, KE");
        model.addAttribute("name", "RYAN MUNGA");
        model.addAttribute("subtitle", "Software Engineer");

        // About paragraphs as a List
        List<String> aboutParagraphs = List.of(
                "Aspiring Java Spring Boot developer with focus on backend architecture and API design. " +
                        "Currently building enterprise-grade applications with emphasis on clean code principles " +
                        "and scalable system design.",
                "Interests span medieval history, strategy games, and technical system documentation. " +
                        "Advocates for functional design over aesthetic trends. Near graduation and actively " +
                        "building production-ready portfolio projects."
        );
        model.addAttribute("aboutParagraphs", aboutParagraphs);

        // Technical specs using DTO
        List<TechnicalSpec> technicalSpecs = List.of(
                new TechnicalSpec("PRIMARY STACK", "Java Spring Boot", "Advanced", "active", "ACTIVE"),
                new TechnicalSpec("FRAMEWORK", "Spring MVC, Spring Data JPA", "Intermediate", "active", "ACTIVE"),
                new TechnicalSpec("DATABASE", "PostgreSQL, MySQL", "Intermediate", "active", "ACTIVE"),
                new TechnicalSpec("TEMPLATE ENGINE", "Thymeleaf", "Learning", "building", "IN DEVELOPMENT"),
                new TechnicalSpec("BUILD TOOLS", "Maven, Gradle", "Intermediate", "active", "ACTIVE"),
                new TechnicalSpec("DEPLOYMENT", "Render, Docker", "Intermediate", "active", "ACTIVE"),
                new TechnicalSpec("OPERATING SYSTEM", "Windows Development Environment", "Advanced", "active", "ACTIVE"),
                new TechnicalSpec("VERSION CONTROL", "Git, GitHub", "Intermediate", "active", "ACTIVE")
        );
        model.addAttribute("technicalSpecs", technicalSpecs);

        // Color bar colors
        List<String> colorBarColors = List.of(
                "#FF0033", "#FF6A00", "#FFD400", "#00FF57",
                "#00E5FF", "#0057FF", "#9A00FF", "#FF009D"
        );
        model.addAttribute("colorBarColors", colorBarColors);

        // Footer attributes
        model.addAttribute("footerText", "© 2025 RYAN MUNGA. PRODUCED AT RYANSBEANFACTORY.XYZ");
        model.addAttribute("buildVersion", "BUILD 0.0.1-SNAPSHOT");

        return "profile";
    }
}
