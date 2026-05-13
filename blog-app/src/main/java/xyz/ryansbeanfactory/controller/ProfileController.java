package xyz.ryansbeanfactory.controller;

import xyz.ryansbeanfactory.dto.SkillCategory;
import xyz.ryansbeanfactory.dto.SkillItem;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProfileController {

    @GetMapping("/")
    public String profile(Model model) {

        model.addAttribute("pageTitle", "RYAN MUNGA — SOFTWARE ENGINEER");
        model.addAttribute("name", "RYAN MUNGA");
        model.addAttribute("subtitle", "SOFTWARE ENGINEER — BACKEND SYSTEMS");

        model.addAttribute("aboutParagraphs", List.of(
                "I am a driven Spring Boot developer with a focus on Software Architecture, Backend Systems, and API design. " +
                        "At the moment I am building enterprise grade applications with an emphasis on scalability and extensibility.",
                "My interests span, in no particular order, pre-modern history, strategy and role-playing games, and electronic dance music.",
                "I graduate this September and am busy building projects in the meantime."
        ));

        model.addAttribute("skillCategories", List.of(
                new SkillCategory("BACKEND", "accent-green", List.of(
                        new SkillItem("Java Spring Boot", "ADV"),
                        new SkillItem("Spring MVC", "INT"),
                        new SkillItem("Spring Data JPA", "INT"),
                        new SkillItem("REST API Design", "INT")
                )),
                new SkillCategory("DATABASE", "accent-cyan", List.of(
                        new SkillItem("PostgreSQL", "INT"),
                        new SkillItem("MySQL", "INT"),
                        new SkillItem("JDBC", "INT")
                )),
                new SkillCategory("FRONTEND", "accent-yellow", List.of(
                        new SkillItem("Thymeleaf", "LRN"),
                        new SkillItem("HTML / CSS", "INT"),
                        new SkillItem("JavaScript", "BAS")
                )),
                new SkillCategory("TOOLING & OPS", "accent-orange", List.of(
                        new SkillItem("Maven / Gradle", "INT"),
                        new SkillItem("Git / GitHub", "INT"),
                        new SkillItem("Docker", "INT"),
                        new SkillItem("Render", "INT")
                ))
        ));

        model.addAttribute("footerText", "© 2026 RYAN MUNGA — RYANSBEANFACTORY.XYZ");
        model.addAttribute("buildVersion", "BUILD 0.0.2-SNAPSHOT");

        return "profile";
    }
}