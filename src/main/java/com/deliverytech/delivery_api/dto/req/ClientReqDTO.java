package com.deliverytech.delivery_api.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public class ClientReqDTO {

    /*
    @NotBlank annotation so the user
    cannot send an empty value
    */
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be in a valid format")
    private String email;

    @NotBlank(message = "Phone is required")
    /*
    Regex (regular expression) to match the input and allow
    only valid formats into the system; it can also be used
    for searching
    */
    @Pattern(regexp = "^[0-9]{10,11}$", message = "Phone must contain only digits: area code + number")
    private String phone;

    @NotBlank(message = "Address is required")
    /*
        We use the @Schema annotation to generate
        example descriptions for our DTOs
    */
    @Schema(description = "Client's full address",
            example = "123 Flower Street - Downtown")
    @Size(max = 200, message = "Address must have at most 200 characters")
    private String address;

    // Getter and Setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

}
