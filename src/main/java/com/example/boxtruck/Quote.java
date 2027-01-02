package com.example.boxtruck;

import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;


@Entity
@Table(name = "quotes")
public class Quote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    // READ_ONLY: customers see the status but can't set it themselves.
    @Enumerated(EnumType.STRING)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private QuoteStatus status = QuoteStatus.NEW;

    // The day this job holds the truck, or empty if it isn't booked.
    // unique = true makes the database refuse two jobs on the same day.
    @Column(unique = true)
    private LocalDate bookedDate;

    public Long getId() {
        return id;
    }

    // Quotes saved before statuses existed have none, so treat those as new.
    public QuoteStatus getStatus() {
        return status == null ? QuoteStatus.NEW : status;
    }

    public void setStatus(QuoteStatus status) {
        this.status = status;
        this.bookedDate = status == QuoteStatus.BOOKED ? pickupDate : null;
    }

    @Size(max = 255)
    private String companyName;

    @NotNull(message = "Please choose a pickup date")
    @FutureOrPresent(message = "The pickup date can't be in the past")
    private LocalDate pickupDate;

    @NotBlank(message = "Please enter your name") @Size(max = 255)
    private String contactName;

    @NotBlank(message = "Please enter an email address")
    @Email(message = "That email address doesn't look right") @Size(max = 255)
    private String email;

    @NotBlank(message = "Please enter a pickup address") @Size(max = 255)
    private String pickupAddress;

    @NotBlank(message = "Please enter a delivery address") @Size(max = 255)
    private String deliveryAddress;

    @Min(value = 1, message = "Please enter at least 1 pallet")
    @Max(value = 12, message = "Contact us for shipments more than 12 pallets.")
    private int palletCount;

    @Positive(message = "Please enter the total weight")
    @Max(value = 10000, message = "Contact us for shipments over 10,000 lbs.")
    private double weightLbs;

    private boolean liftgateNeeded;

    @NotBlank(message = "Please enter a phone number") @Size(max = 255)
    private String phone;

    public boolean isLiftgateNeeded() {
        return liftgateNeeded;
    }

    public void setLiftgateNeeded(boolean liftgateNeeded) {
        this.liftgateNeeded = liftgateNeeded;
    }

    public double getWeightLbs() {
        return weightLbs;
    }

    public void setWeightLbs(double weightLbs) {
        this.weightLbs = weightLbs;
    }

    public int getPalletCount() {
        return palletCount;
    }

    public void setPalletCount(int palletCount) {
        this.palletCount = palletCount;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(LocalDate pickupDate) {
        this.pickupDate = pickupDate;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}

