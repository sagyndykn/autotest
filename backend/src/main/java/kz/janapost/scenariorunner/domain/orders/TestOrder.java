package kz.janapost.scenariorunner.domain.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record TestOrder(
    @NotBlank String mailNo, @NotBlank @Pattern(regexp="[0-9]{1,18}") String orderId, @Positive long timestamp,
    @NotNull @Valid Buyer buyer, @NotNull @Valid Address address,
    @NotNull DeliveryType deliveryType, @NotNull TransportMethod transportMethod,
    String stationCode, @NotNull @Positive BigDecimal weightKg,
    @NotEmpty List<@NotNull @Valid Item> items) {
    public enum DeliveryType { DOOR, STATION }
    public enum TransportMethod { AIR, AUTO }
    public record Buyer(@NotBlank String id, @NotBlank String name, @NotBlank String phone) {}
    public record Address(@Pattern(regexp="[A-Z]{2}") @NotBlank String country,
        @NotBlank String province, @NotBlank String city, String district,
        @NotBlank String street, @NotBlank String home, String postCode) {}
    public record Item(@NotBlank String sku, @NotBlank String name, @NotBlank String category,
        @Positive int quantity, @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotBlank String currency) {}
}
