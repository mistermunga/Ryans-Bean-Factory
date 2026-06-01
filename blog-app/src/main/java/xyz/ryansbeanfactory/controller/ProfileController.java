package xyz.ryansbeanfactory.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import xyz.ryansbeanfactory.controller.weather.WeatherUpdater;

import java.util.List;

@Controller
public class ProfileController {

    String springBoot = "Spring Boot";
    String javaFx = "JavaFX";
    String psql = "PostgreSQL";
    String hibernate = "Hibernate";
    String thyme = "Thymeleaf";
    String apacheImg = "Apache Image Commons";
    String sha = "SHA-256";
    String prolog = "Prolog";
    String swi = "SWI Prolog";

    private final WeatherUpdater weatherUpdater;

    public ProfileController(WeatherUpdater weatherUpdater) {
        this.weatherUpdater = weatherUpdater;
    }

    @GetMapping("/")
    public String profile(Model model) {

        model.addAttribute("skillCategories", List.of(
                new SkillCategory("LANGUAGES", List.of(
                        "Java", "Python", "SQL", "C / C++", "Prolog"
                )),
                new SkillCategory("FRAMEWORKS", List.of(
                        "Spring Boot", "Spring Security", "Hibernate", "Jakarta EE", "Django", "JavaFX"
                )),
                new SkillCategory("DATA", List.of(
                        "PostgreSQL", "OracleDB", "SQLite", "Flyway Migrations"
                )),
                new SkillCategory("PLATFORMS", List.of(
                        "Linux (Ubuntu)", "Git & GitHub", "Docker", "REST APIs", "Gradle / Maven"
                ))
        ));

        model.addAttribute("projects", List.of(
                new ProjectInfo(
                        "LitClub",
                        "https://github.com/mistermunga/LitClub",
                        "Collaborative reading & book club platform with JWT auth, role-based access, and Open Library API integration.",
                        List.of(springBoot, javaFx, psql, hibernate)
                ),
                new ProjectInfo(
                        "HashMark",
                        "https://github.com/mistermunga/Hashmark",
                        "Cryptographic image integrity system using Merkle Trees and SHA-256 hashing embedded in PNG data.",
                        List.of(springBoot, thyme, apacheImg, sha)
                ),
                new ProjectInfo(
                        "ElderCare",
                        "https://github.com/mistermunga/ElderCare",
                        "Multirole medical records system with credential auth and REST endpoints for doctors, nurses, and patients.",
                        List.of(springBoot, psql, hibernate)
                ),
                new ProjectInfo(
                        "Royal Line of England Knowledge Base",
                        "https://github.com/mistermunga/Royal-Line-of-England-KB",
                        "Queryable genealogical knowledge base encoding the House of Normandy from Rollo to King John I.",
                        List.of(prolog, swi)
                )
        ));

        WeatherUpdater.WeatherData weather = weatherUpdater.getWeather();
        if (weather != null) {
            String weatherString = String.format(
                    "%s %.0f°C",
                    weather.weatherSymbol(),
                    weather.temperature()
            );
            model.addAttribute("weather", weatherString);
        } else {
            model.addAttribute("weather", "—");
        }

        return "profile";
    }

    public record SkillCategory(String name, List<String> skills){}

    public record ProjectInfo(String title, String link, String description, List<String> technologies){}
}