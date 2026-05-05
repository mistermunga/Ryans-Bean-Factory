package xyz.ryansbeanfactory.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class TechnicalSpec {
    private String component;
    private String specification;
    private String proficiency;
    private String statusClass;
    private String statusText;

    // Constructor
    public TechnicalSpec(String component, String specification, String proficiency,
                         String statusClass, String statusText) {
        this.component = component;
        this.specification = specification;
        this.proficiency = proficiency;
        this.statusClass = statusClass;
        this.statusText = statusText;
    }
}
