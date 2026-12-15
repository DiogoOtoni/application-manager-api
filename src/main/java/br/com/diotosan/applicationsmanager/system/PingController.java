package br.com.diotosan.applicationsmanager.system;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    public record PingResponse(String message){   }

    @GetMapping("/api/v1/ping")
    public PingResponse ping(){
        return new PingResponse("pong");
    }
}
