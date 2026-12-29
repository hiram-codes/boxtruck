package com.example.boxtruck;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello(){
        return "Box truck API is running";
    }
    @GetMapping("/services")
    public List<String> services() {
        return List.of("Local Freight Delivery", "Palletized Freight", "Dedicated Routes");
    }
}
