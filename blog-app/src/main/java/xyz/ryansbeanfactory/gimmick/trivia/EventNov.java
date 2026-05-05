package xyz.ryansbeanfactory.gimmick.trivia;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventNov {

    private EventType type;
    private int year;
    private String content;
    private String link;

    public enum EventType {
        EVENT,
        BIRTH,
        DEATH,
    }

}
