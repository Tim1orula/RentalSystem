package com.example.rental.dto;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PropertyResponse(
        @JsonProperty("Property Id") long id,
        @JsonProperty("Owner") String name,
        @JsonProperty("Property name") String propertyName,
        @JsonProperty("Address") String address,
        @JsonProperty("Description") String description,
        @JsonProperty("Has Image") boolean hasImage){
}
