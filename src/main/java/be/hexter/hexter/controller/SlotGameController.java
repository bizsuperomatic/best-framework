package be.hexter.hexter.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import be.hexter.hexter.model.SlotGameSpinRequest;
import be.hexter.hexter.model.SlotGameSpinResult;
import be.hexter.hexter.model.SlotGameVersion;
import be.hexter.hexter.service.SlotGameService;

@RestController
@RequestMapping("/api/slot")
public class SlotGameController {

    private final SlotGameService slotGameService;

    public SlotGameController(SlotGameService slotGameService) {
        this.slotGameService = slotGameService;
    }

    @GetMapping("/versions")
    public ResponseEntity<List<SlotGameVersion>> getVersions() {
        return ResponseEntity.ok(slotGameService.getAvailableVersions());
    }

    @PostMapping("/spin")
    public ResponseEntity<?> spin(@RequestBody SlotGameSpinRequest request) {
        try {
            final SlotGameSpinResult result = slotGameService.spin(request.getVersionId(), request.getBet());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }
}
