package com.hotelArtichaut.back.adapter.in.web.adapter;

import com.hotelArtichaut.back.adapter.in.web.option.OptionRequest;
import com.hotelArtichaut.back.adapter.in.web.option.OptionResponse;
import com.hotelArtichaut.back.domain.model.Option;
import com.hotelArtichaut.back.domain.model.PriceMode;
import com.hotelArtichaut.back.domain.port.in.option.OptionCommandUseCase;
import com.hotelArtichaut.back.domain.port.in.option.OptionQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/options")
@RequiredArgsConstructor
public class OptionRestAdapter {

    private final OptionCommandUseCase optionCommandUseCase;
    private final OptionQueryUseCase optionQueryUseCase;

    @GetMapping
    public ResponseEntity<List<OptionResponse>> getAll() {
        List<OptionResponse> responses = optionQueryUseCase.getAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PostMapping
    public ResponseEntity<OptionResponse> create(@RequestBody OptionRequest request) {
        validatePrice(request.getPriceOption());
        Option option = new Option(
                0,
                request.getPriceOption(),
                request.getNameOption(),
                parsePriceMode(request.getPriceMode()),
                request.getDescription(),
                request.getImageUrl()
        );
        Option created = optionCommandUseCase.create(option);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<OptionResponse> update(@PathVariable int id, @RequestBody OptionRequest request) {
        validatePrice(request.getPriceOption());
        Option option = new Option(
                0,
                request.getPriceOption(),
                request.getNameOption(),
                parsePriceMode(request.getPriceMode()),
                request.getDescription(),
                request.getImageUrl()
        );
        Option updated = optionCommandUseCase.update(id, option);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        optionCommandUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OptionResponse> getById(@PathVariable int id) {
        Option option = optionQueryUseCase.getById(id);
        return ResponseEntity.ok(toResponse(option));
    }

    @GetMapping("/search")
    public ResponseEntity<List<OptionResponse>> getByName(@RequestParam String name) {
        List<OptionResponse> responses = optionQueryUseCase.getByName(name).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    private void validatePrice(int price) {
        if (price < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif : " + price);
        }
    }

    private PriceMode parsePriceMode(String value) {
        return Arrays.stream(PriceMode.values())
                .filter(mode -> mode.name().equalsIgnoreCase(value.toUpperCase()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Price mode invalide : '" + value + "'. Valeurs acceptées : " + Arrays.toString(PriceMode.values())
                ));
    }

    private OptionResponse toResponse(Option option) {
        return new OptionResponse(
                option.getId(),
                option.getPriceOption(),
                option.getNameOption(),
                option.getPriceMode() != null ? option.getPriceMode().name() : null,
                option.getDescription(),
                option.getImageUrl()
        );
    }
}
