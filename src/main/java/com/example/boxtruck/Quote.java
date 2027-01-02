package com.example.boxtruck;

import java.time.Instant;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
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

    // The slot this job holds, like "2027-01-15 MORNING", or empty if it isn't
    // booked. The database refuses two quotes with the same slot (see schema.sql).
    @JsonIgnore
    private String bookedSlot;

    // When the request came in.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Instant createdAt = Instant.now();

    // Private notes from the admin page.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String notes;

    // A trap for spam bots: people can't see this box, so only a bot fills it in.
    // @Transient means it's never saved.
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String website;

    @NotNull(message = "Please choose morning or afternoon")
    @Enumerated(EnumType.STRING)
    private TimeWindow timeWindow;

    @Size(max = 1000, message = "Please keep this under 1,000 characters")
    private String details;

    public Long getId() {
        return id;
    }

    // Quotes saved before statuses existed have none, so treat those as new.
    public QuoteStatus getStatus() {
        return status == null ? QuoteStatus.NEW : status;
    }

    public void setStatus(QuoteStatus status) {
        this.status = status;
        this.bookedSlot = status == QuoteStatus.BOOKED ? pickupDate + " " + getTimeWindow() : null;
    }

    // Quotes saved before time windows existed have none, so treat those as morning.
    // The check for a missing window on new quotes reads the field, not this method.
    public TimeWindow getTimeWindow() {
        return timeWindow == null ? TimeWindow.MORNING : timeWindow;
    }

    public void setTimeWindow(TimeWindow timeWindow) {
        this.timeWindow = timeWindow;
    }

    public String getBookedSlot() {
        return bookedSlot;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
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

