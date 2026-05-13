package xyz.ryansbeanfactory.dto;

import java.util.List;

public record SkillCategory(String name, String accentClass, List<SkillItem> skills) {
}