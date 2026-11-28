package com.example.rental.dto;
import com.fasterxml.jackson.annotation.JsonProperty;

public record LandlordDto(@JsonProperty("Profile Id")long profileId,@JsonProperty("Owner Id")long userId,@JsonProperty("Owner name")String owner,@JsonProperty("Business name")String name){
}