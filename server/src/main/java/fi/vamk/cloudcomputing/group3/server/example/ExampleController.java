package fi.vamk.cloudcomputing.group3.server.example;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/example")
public class ExampleController {

    private final ExampleService exampleService;

    public ExampleController(ExampleService exampleService) {
        this.exampleService = exampleService;
    }

    @GetMapping(value = "hello", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ExampleDto> example(@RequestParam(required = false) String name) {
        return ResponseEntity.ok(exampleService.getExampleDto(name));
    }
}
