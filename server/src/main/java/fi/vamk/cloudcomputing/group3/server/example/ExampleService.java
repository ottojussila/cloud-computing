package fi.vamk.cloudcomputing.group3.server.example;

import org.springframework.stereotype.Service;

@Service
public class ExampleService {

    public ExampleDto getExampleDto(String message)
    {
        return new ExampleDto("Hello " + (message == null ? "guest" : message) + "!");
    }
}
