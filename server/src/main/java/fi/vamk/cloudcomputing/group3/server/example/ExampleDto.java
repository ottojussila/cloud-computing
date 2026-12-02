package fi.vamk.cloudcomputing.group3.server.example;

import java.time.LocalDateTime;

public class ExampleDto {
    private String message;
    private LocalDateTime dateTime;

    public ExampleDto() {
    }

    public ExampleDto(String message) {
        this.message = message;
        dateTime = LocalDateTime.now();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
}
