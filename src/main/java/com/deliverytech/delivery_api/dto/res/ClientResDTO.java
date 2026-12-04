package com.deliverytech.delivery_api.dto.res;

public class ClientResDTO {

    /*
    In this case we have the same copy of what
    we declared inside our model.
    */
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private boolean active;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

}
